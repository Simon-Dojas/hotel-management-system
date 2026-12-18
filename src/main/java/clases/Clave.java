package clases;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class Clave {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERACIONES = 600_000;
    private static final String PREFIJO = "pbkdf2-sha256$" + ITERACIONES + "$";

    private Clave() {}

    public static String generar(String clave) {
        if (clave == null || clave.isBlank()) throw new IllegalArgumentException("Contraseña vacía");
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        Base64.Encoder base64 = Base64.getEncoder().withoutPadding();
        return PREFIJO + base64.encodeToString(sal) + "$" + base64.encodeToString(derivar(clave, sal));
    }

    public static boolean verificar(String clave, String almacenada) {
        if (clave == null || clave.isBlank() || almacenada == null || !almacenada.startsWith(PREFIJO)) {
            return false;
        }
        String[] partes = almacenada.substring(PREFIJO.length()).split("\\$", -1);
        if (partes.length != 2) return false;
        try {
            byte[] sal = Base64.getDecoder().decode(partes[0]);
            byte[] esperado = Base64.getDecoder().decode(partes[1]);
            return sal.length == 16 && esperado.length == 32
                    && MessageDigest.isEqual(esperado, derivar(clave, sal));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derivar(String clave, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo proteger la contraseña", e);
        } finally {
            spec.clearPassword();
        }
    }
}
