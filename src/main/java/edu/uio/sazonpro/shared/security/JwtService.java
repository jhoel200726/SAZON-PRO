package edu.uio.sazonpro.shared.security;

import tools.jackson.databind.json.JsonMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** JWT HS256 sin librerías externas: header.payload.firma. La clave viene de la variable de entorno JWT_SECRET. */
public class JwtService {
    public record Sesion(String username, String nombre, String rol) { }

    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();
    private final byte[] clave;
    private final long segundos;
    private final JsonMapper json;

    public JwtService(String secreto, long horas, JsonMapper json) {
        if (secreto == null || secreto.length() < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 caracteres (variable de entorno o .env)");
        }
        this.clave = secreto.getBytes(StandardCharsets.UTF_8);
        this.segundos = horas * 3600;
        this.json = json;
    }

    public String crear(Sesion s) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", s.username());
        payload.put("nombre", s.nombre());
        payload.put("rol", s.rol());
        payload.put("exp", Instant.now().getEpochSecond() + segundos);
        String h = B64.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String p = B64.encodeToString(json.writeValueAsBytes(payload));
        return h + "." + p + "." + firmar(h + "." + p);
    }

    /** Devuelve la sesión si la firma es válida y no venció; si no, vacío (-> 401). */
    @SuppressWarnings("unchecked")
    public Optional<Sesion> validar(String token) {
        try {
            String[] t = token.split("\\.");
            if (t.length != 3) return Optional.empty();
            byte[] esperado = firmar(t[0] + "." + t[1]).getBytes(StandardCharsets.UTF_8);
            if (!MessageDigest.isEqual(esperado, t[2].getBytes(StandardCharsets.UTF_8))) return Optional.empty();
            Map<String, Object> p = json.readValue(Base64.getUrlDecoder().decode(t[1]), Map.class);
            if (((Number) p.get("exp")).longValue() < Instant.now().getEpochSecond()) return Optional.empty();
            return Optional.of(new Sesion((String) p.get("sub"), (String) p.get("nombre"), (String) p.get("rol")));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private String firmar(String datos) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(clave, "HmacSHA256"));
            return B64.encodeToString(mac.doFinal(datos.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
