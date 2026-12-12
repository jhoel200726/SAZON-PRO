package edu.uio.sazonpro.mesa.repository;

import edu.uio.sazonpro.mesa.model.Mesa;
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
 * Guarda mesas en MySQL usando JDBC puro (tabla mesas).
 */
@Repository
public class JdbcMesaRepository implements MesaRepository {
    private static final String SELECT =
            "SELECT id, numero, capacidad, zona, activo FROM mesas";

    // Spring entrega el DataSource configurado en application.properties.
    private final DataSource dataSource;

    public JdbcMesaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Mesa> findAll() {
        String sql = SELECT + " ORDER BY numero";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Mesa> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo listar mesas", e);
        }
    }

    @Override
    public Optional<Mesa> findById(Long id) {
        String sql = SELECT + " WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar la mesa " + id, e);
        }
    }

    @Override
    public boolean existsByNumero(Integer numero) {
        String sql = "SELECT EXISTS (SELECT 1 FROM mesas WHERE numero = ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar el dato duplicado", e);
        }
    }

    @Override
    public boolean existsByNumeroAndIdNot(Integer numero, Long id) {
        String sql = "SELECT EXISTS (SELECT 1 FROM mesas WHERE numero = ? AND id <> ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numero);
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
    public List<Mesa> findDisponibles(int personas) {
        String sql = SELECT + " WHERE activo = TRUE AND capacidad >= ? ORDER BY capacidad, numero";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, personas);
            try (ResultSet rs = ps.executeQuery()) {
                List<Mesa> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo listar las mesas disponibles", e);
        }
    }

    @Override
    public Mesa save(Mesa mesa) {
        // RETURN_GENERATED_KEYS: MySQL devuelve el id AUTO_INCREMENT que acaba de generar.
        String sql = "INSERT INTO mesas (numero, capacidad, zona, activo) VALUES (?, ?, ?, ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql, new String[]{"id"})) {
            ps.setInt(1, mesa.numero());
            ps.setInt(2, mesa.capacidad());
            ps.setString(3, mesa.zona());
            ps.setBoolean(4, mesa.activo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return findById(rs.getLong(1)).orElseThrow();
            }
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo guardar la mesa");
        }
    }

    @Override
    public boolean update(Mesa mesa) {
        String sql = "UPDATE mesas SET numero = ?, capacidad = ?, zona = ?, activo = ? WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, mesa.numero());
            ps.setInt(2, mesa.capacidad());
            ps.setString(3, mesa.zona());
            ps.setBoolean(4, mesa.activo());
            ps.setLong(5, mesa.id());
            return ps.executeUpdate() > 0; // filas afectadas: 1 = existía, 0 = no existía
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo actualizar la mesa " + mesa.id());
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM mesas WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se puede eliminar la mesa " + id);
        }
    }

    // Convierte la fila actual del ResultSet en un objeto Mesa.
    private Mesa mapear(ResultSet rs) throws SQLException {
        return new Mesa(
                rs.getLong("id"),
                rs.getInt("numero"),
                rs.getInt("capacidad"),
                rs.getString("zona"),
                rs.getBoolean("activo")
        );
    }
}
