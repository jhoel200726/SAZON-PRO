package edu.uio.sazonpro.usuario.repository;

import edu.uio.sazonpro.usuario.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository {
    Optional<Usuario> findByUsername(String username);
    void save(Usuario usuario);
    void updatePassword(String username, String hash);
}
