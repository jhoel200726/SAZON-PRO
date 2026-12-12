package edu.uio.sazonpro.usuario.repository;

import edu.uio.sazonpro.shared.exception.AccesoDatosException;
import edu.uio.sazonpro.shared.exception.ErroresSql;
import edu.uio.sazonpro.usuario.model.Usuario;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Usuarios en MySQL (tabla usuarios) con JDBC puro. */
@Repository
public class JdbcUsuarioRepository implements UsuarioRepository {
    private final DataSource dataSource;

    public JdbcUsuarioRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Usuario> findByUsername(String username) {
        String sql = "SELECT username, password, nombre_completo, rol FROM usuarios WHERE username = ?";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new Usuario(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo buscar el usuario", e);
        }
    }

    @Override
    public void save(Usuario u) {
        String sql = "INSERT INTO usuarios (username, password, nombre_completo, rol) VALUES (?, ?, ?, ?)";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.username());
            ps.setString(2, u.password());
            ps.setString(3, u.nombreCompleto());
            ps.setString(4, u.rol());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw ErroresSql.traducir(e, "No se pudo guardar el usuario");
        }
    }

    @Override
    public void updatePassword(String username, String hash) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE usuarios SET password = ? WHERE username = ?")) {
            ps.setString(1, hash);
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar la clave", e);
        }
    }
}
