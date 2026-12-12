package edu.uio.sazonpro.usuario.config;

import edu.uio.sazonpro.shared.util.Passwords;
import edu.uio.sazonpro.usuario.model.Usuario;
import edu.uio.sazonpro.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Al arrancar sincroniza la clave del administrador con la variable de entorno ADMIN_PASSWORD (nunca va en el código). */
@Component
public class AdminInicializador implements ApplicationRunner {
    private final UsuarioRepository repo;
    private final String clave;

    public AdminInicializador(UsuarioRepository repo, @Value("${app.admin.password}") String clave) {
        this.repo = repo;
        this.clave = clave;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (clave == null || clave.length() < 8) {
            throw new IllegalStateException("ADMIN_PASSWORD debe tener al menos 8 caracteres");
        }
        var admin = repo.findByUsername("admin");
        if (admin.isEmpty()) {
            repo.save(new Usuario("admin", Passwords.hash(clave.toCharArray()), "Administrador", "ADMIN"));
        } else if (!Passwords.verify(clave.toCharArray(), admin.get().getPassword())) {
            repo.updatePassword("admin", Passwords.hash(clave.toCharArray()));
        }
    }
}
