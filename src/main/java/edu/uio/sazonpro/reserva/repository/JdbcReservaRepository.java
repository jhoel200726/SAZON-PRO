package edu.uio.sazonpro.reserva.repository;

import edu.uio.sazonpro.reserva.model.Reserva;
import edu.uio.sazonpro.shared.exception.AccesoDatosException;
import edu.uio.sazonpro.shared.exception.ErroresSql;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

/**
 * Guarda reservas en MySQL usando JDBC puro (tabla reservas).
 */
@Repository
public class JdbcReservaRepository implements ReservaRepository {
    private static final String SELECT =
            "SELECT t.id, t.fecha_hora, t.personas, t.notas, t.estado, t.cliente_id, c.nombre AS cliente_nombre, "
                    + "t.mesa_id, m.numero AS mesa_numero, t.codigo, t.origen "
                    + "FROM reservas t "
                    + "JOIN clientes c ON c.id = t.cliente_id "
                    + "JOIN mesas m ON m.id = t.mesa_id";

    // Spring entrega el DataSource configurado en application.properties.
    private final DataSource dataSource;

    public JdbcReservaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Reserva> findAll() {
        String sql = SELECT + " ORDER BY t.fecha_hora DESC";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Reserva> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo listar reservas", e);
        }
    }

    @Override
    public Optional<Reserva> findById(Long id) {
        String sql = SELECT + " WHERE t.id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar la reserva " + id, e);
        }
    }

    @Override
    public Optional<Reserva> findByCodigo(String codigo) {
        String sql = SELECT + " WHERE t.codigo = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar la reserva por código", e);
        }
    }

    // ¿La mesa ya tiene otra reserva activa (PENDIENTE o CONFIRMADA) que se cruce con [inicio, fin)?
    // Cada reserva dura ReservaService.DURACION_MINUTOS.
    @Override
    public boolean existeCruce(Long mesaId, LocalDateTime inicio, LocalDateTime fin, Long excluirId) {
        String sql = "SELECT EXISTS (SELECT 1 FROM reservas "
                + "WHERE mesa_id = ? AND estado IN ('PENDIENTE', 'CONFIRMADA') AND id <> ? "
                + "AND fecha_hora < ? AND DATE_ADD(fecha_hora, INTERVAL ? MINUTE) > ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, mesaId);
            ps.setLong(2, excluirId == null ? 0L : excluirId);
            ps.setObject(3, fin);
            ps.setLong(4, java.time.Duration.between(inicio, fin).toMinutes());
            ps.setObject(5, inicio);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar la disponibilidad de la mesa", e);
        }
    }

    @Override
    public Reserva save(Reserva reserva) {
        // Transacción: inserta y asigna el código RES-<id>; si algo falla, rollback (todo o nada).
        String sql = "INSERT INTO reservas (fecha_hora, personas, notas, estado, cliente_id, mesa_id, origen) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = dataSource.getConnection()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setObject(1, reserva.fechaHora());
                ps.setInt(2, reserva.personas());
                ps.setString(3, reserva.notas());
                ps.setString(4, reserva.estado());
                ps.setLong(5, reserva.clienteId());
                ps.setLong(6, reserva.mesaId());
                ps.setString(7, reserva.origen() == null ? "WEB" : reserva.origen());
                ps.executeUpdate();
                long id;
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getLong(1);
                }
                try (PreparedStatement cod = conexion.prepareStatement("UPDATE reservas SET codigo = ? WHERE id = ?")) {
                    cod.setString(1, "RES-" + id);
                    cod.setLong(2, id);
                    cod.executeUpdate();
                }
                conexion.commit();
                return findById(id).orElseThrow();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo guardar la reserva");
        }
    }

    @Override
    public boolean update(Reserva reserva) {
        String sql = "UPDATE reservas SET fecha_hora = ?, personas = ?, notas = ?, estado = ?, cliente_id = ?, mesa_id = ? WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setObject(1, reserva.fechaHora());
            ps.setInt(2, reserva.personas());
            ps.setString(3, reserva.notas());
            ps.setString(4, reserva.estado());
            ps.setLong(5, reserva.clienteId());
            ps.setLong(6, reserva.mesaId());
            ps.setLong(7, reserva.id());
            return ps.executeUpdate() > 0; // filas afectadas: 1 = existía, 0 = no existía
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo actualizar la reserva " + reserva.id());
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM reservas WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se puede eliminar la reserva " + id);
        }
    }

    // Convierte la fila actual del ResultSet en un objeto Reserva.
    private Reserva mapear(ResultSet rs) throws SQLException {
        return new Reserva(
                rs.getLong("id"),
                rs.getObject("fecha_hora", LocalDateTime.class),
                rs.getInt("personas"),
                rs.getString("notas"),
                rs.getString("estado"),
                rs.getLong("cliente_id"),
                rs.getString("cliente_nombre"),
                rs.getLong("mesa_id"),
                rs.getInt("mesa_numero"),
                rs.getString("codigo"),
                rs.getString("origen")
        );
    }
}
