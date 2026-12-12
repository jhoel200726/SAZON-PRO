package edu.uio.sazonpro.cliente.repository;

import edu.uio.sazonpro.cliente.model.Cliente;
import edu.uio.sazonpro.shared.exception.AccesoDatosException;
import edu.uio.sazonpro.shared.exception.ErroresSql;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

/**
 * Guarda clientes en MySQL usando JDBC puro (tabla clientes).
 */
@Repository
public class JdbcClienteRepository implements ClienteRepository {
    private static final String SELECT =
            "SELECT id, nombre, correo, telefono, cedula FROM clientes";

    // Spring entrega el DataSource configurado en application.properties.
    private final DataSource dataSource;

    public JdbcClienteRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Cliente> findAll() {
        String sql = SELECT + " ORDER BY nombre";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Cliente> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo listar clientes", e);
        }
    }

    @Override
    public Optional<Cliente> findById(Long id) {
        String sql = SELECT + " WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el cliente " + id, e);
        }
    }

    @Override
    public boolean existsByCorreo(String correo) {
        String sql = "SELECT EXISTS (SELECT 1 FROM clientes WHERE correo = ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar el dato duplicado", e);
        }
    }

    @Override
    public boolean existsByCorreoAndIdNot(String correo, Long id) {
        String sql = "SELECT EXISTS (SELECT 1 FROM clientes WHERE correo = ? AND id <> ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setLong(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar el dato duplicado", e);
        }
    }

    @Override
    public Optional<Cliente> findByCorreo(String correo) {
        String sql = SELECT + " WHERE correo = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el cliente por correo", e);
        }
    }

    @Override
    public boolean existsByCedula(String cedula) {
        return existe("SELECT EXISTS (SELECT 1 FROM clientes WHERE cedula = ?)", cedula, null);
    }

    @Override
    public boolean existsByCedulaAndIdNot(String cedula, Long id) {
        return existe("SELECT EXISTS (SELECT 1 FROM clientes WHERE cedula = ? AND id <> ?)", cedula, id);
    }

    private boolean existe(String sql, String cedula, Long id) {
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cedula);
            if (id != null) {
                ps.setLong(2, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar la cédula", e);
        }
    }

    @Override
    public Cliente save(Cliente cliente) {
        // RETURN_GENERATED_KEYS: MySQL devuelve el id AUTO_INCREMENT que acaba de generar.
        String sql = "INSERT INTO clientes (nombre, correo, telefono, cedula) VALUES (?, ?, ?, ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql, new String[]{"id"})) {
            ps.setString(1, cliente.nombre());
            ps.setString(2, cliente.correo());
            ps.setString(3, cliente.telefono());
            ps.setString(4, cliente.cedula());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return findById(rs.getLong(1)).orElseThrow();
            }
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo guardar el cliente");
        }
    }

    @Override
    public boolean update(Cliente cliente) {
        String sql = "UPDATE clientes SET nombre = ?, correo = ?, telefono = ?, cedula = ? WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, cliente.nombre());
            ps.setString(2, cliente.correo());
            ps.setString(3, cliente.telefono());
            ps.setString(4, cliente.cedula());
            ps.setLong(5, cliente.id());
            return ps.executeUpdate() > 0; // filas afectadas: 1 = existía, 0 = no existía
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo actualizar el cliente " + cliente.id());
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se puede eliminar el cliente " + id);
        }
    }

    // Convierte la fila actual del ResultSet en un objeto Cliente.
    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getString("correo"),
                rs.getString("telefono"),
                rs.getString("cedula")
        );
    }
}
