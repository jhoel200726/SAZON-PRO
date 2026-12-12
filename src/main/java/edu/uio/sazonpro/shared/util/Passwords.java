package edu.uio.sazonpro.shared.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hash de contraseñas con PBKDF2-HMAC-SHA256 + sal aleatoria por usuario (sesión S30).
 * Formato guardado: iteraciones:sal:hash (Base64).
 * MD5 o SHA-256 simples NO sirven: son rápidos (la fuerza bruta es barata) y sin sal
 * dos usuarios con la misma clave tendrían el mismo hash (tablas arcoíris).
 */
public final class Passwords {
    private static final int ITER = 210_000, BITS = 256;

    private Passwords() { }

    public static String hash(char[] clave) {
        try {
            byte[] sal = new byte[16];
            new SecureRandom().nextBytes(sal);
            byte[] h = pbkdf2(clave, sal, ITER);
            Base64.Encoder b = Base64.getEncoder();
            return ITER + ":" + b.encodeToString(sal) + ":" + b.encodeToString(h);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular el hash", e);
        }
    }

    public static boolean verify(char[] clave, String guardado) {
        try {
            String[] p = guardado.split(":");
            if (p.length != 3) return false;
            Base64.Decoder d = Base64.getDecoder();
            byte[] esperado = d.decode(p[2]);
            byte[] calculado = pbkdf2(clave, d.decode(p[1]), Integer.parseInt(p[0]));
            return MessageDigest.isEqual(esperado, calculado); // comparación en tiempo constante
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] clave, byte[] sal, int it) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(clave, sal, it, BITS);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }
}
