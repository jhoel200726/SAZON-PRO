package edu.uio.sazonpro.usuario.service;

import edu.uio.sazonpro.shared.security.JwtService;
import edu.uio.sazonpro.shared.util.Passwords;
import edu.uio.sazonpro.usuario.model.Usuario;
import edu.uio.sazonpro.usuario.repository.UsuarioRepository;

import java.util.Optional;

/** Regla de negocio del login: el usuario existe, el hash coincide y se emite el JWT. */
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    public Optional<Usuario> autenticar(String username, String password) {
        return usuarioRepository.findByUsername(username.trim())
                .filter(u -> Passwords.verify(password.toCharArray(), u.getPassword()));
    }

    public String emitirToken(Usuario u) {
        return jwtService.crear(new JwtService.Sesion(u.getUsername(), u.getNombreCompleto(), u.getRol()));
    }
}
