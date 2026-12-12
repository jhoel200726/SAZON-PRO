package edu.uio.sazonpro.usuario.model;

/** Usuario del sistema. password guarda el HASH PBKDF2 (nunca la clave en texto plano). */
public record Usuario(String username, String password, String nombreCompleto, String rol) {
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getRol() { return rol; }
}
