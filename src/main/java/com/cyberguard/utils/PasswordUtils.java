package com.cyberguard.utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hachage PBKDF2, format « itérations:sel:empreinte ». */
public final class PasswordUtils {
    private static final int ITERATIONS = 120_000;

    private PasswordUtils() { }

    public static String hacher(String motDePasse) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        Base64.Encoder b64 = Base64.getEncoder();
        return ITERATIONS + ":" + b64.encodeToString(sel) + ":"
                + b64.encodeToString(pbkdf2(motDePasse, sel, ITERATIONS));
    }

    public static boolean verifier(String motDePasse, String stocke) {
        String[] parties = stocke.split(":");
        Base64.Decoder b64 = Base64.getDecoder();
        byte[] calcule = pbkdf2(motDePasse, b64.decode(parties[1]), Integer.parseInt(parties[0]));
        return MessageDigest.isEqual(calcule, b64.decode(parties[2]));
    }

    private static byte[] pbkdf2(String motDePasse, byte[] sel, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, iterations, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
