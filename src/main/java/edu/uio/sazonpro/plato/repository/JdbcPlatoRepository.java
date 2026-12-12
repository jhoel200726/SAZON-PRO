package edu.uio.sazonpro.plato.repository;

import edu.uio.sazonpro.plato.model.Plato;
import edu.uio.sazonpro.shared.exception.AccesoDatosException;
import edu.uio.sazonpro.shared.exception.ErroresSql;
import java.math.BigDecimal;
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
 * Guarda platos en MySQL usando JDBC puro (tabla platos).
 */
@Repository
public class JdbcPlatoRepository implements PlatoRepository {
    private static final String SELECT =
            "SELECT id, nombre, descripcion, precio, categoria, destacado, activo FROM platos";

    // Spring entrega el DataSource configurado en application.properties.
    private final DataSource dataSource;

    public JdbcPlatoRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Plato> findAll() {
        String sql = SELECT + " ORDER BY id";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Plato> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo listar platos", e);
        }
    }

    @Override
    public Optional<Plato> findById(Long id) {
        String sql = SELECT + " WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el plato " + id, e);
        }
    }

    @Override
    public List<Plato> findActivos() {
        String sql = SELECT + " WHERE activo = TRUE ORDER BY id";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Plato> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo listar la carta", e);
        }
    }

    @Override
    public Plato save(Plato plato) {
        // RETURN_GENERATED_KEYS: MySQL devuelve el id AUTO_INCREMENT que acaba de generar.
        String sql = "INSERT INTO platos (nombre, descripcion, precio, categoria, destacado, activo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql, new String[]{"id"})) {
            ps.setString(1, plato.nombre());
            ps.setString(2, plato.descripcion());
            ps.setBigDecimal(3, plato.precio());
            ps.setString(4, plato.categoria());
            ps.setBoolean(5, plato.destacado());
            ps.setBoolean(6, plato.activo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return findById(rs.getLong(1)).orElseThrow();
            }
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo guardar el plato");
        }
    }

    @Override
    public boolean update(Plato plato) {
        String sql = "UPDATE platos SET nombre = ?, descripcion = ?, precio = ?, categoria = ?, destacado = ?, activo = ? WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, plato.nombre());
            ps.setString(2, plato.descripcion());
            ps.setBigDecimal(3, plato.precio());
            ps.setString(4, plato.categoria());
            ps.setBoolean(5, plato.destacado());
            ps.setBoolean(6, plato.activo());
            ps.setLong(7, plato.id());
            return ps.executeUpdate() > 0; // filas afectadas: 1 = existía, 0 = no existía
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo actualizar el plato " + plato.id());
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM platos WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se puede eliminar el plato " + id);
        }
    }

    // Convierte la fila actual del ResultSet en un objeto Plato.
    private Plato mapear(ResultSet rs) throws SQLException {
        return new Plato(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getBigDecimal("precio"),
                rs.getString("categoria"),
                rs.getBoolean("destacado"),
                rs.getBoolean("activo")
        );
    }
}
