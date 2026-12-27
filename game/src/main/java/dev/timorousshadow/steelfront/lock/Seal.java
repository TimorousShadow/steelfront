package dev.timorousshadow.steelfront.lock;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class Seal {
    private static final byte[] CONTEXT = "steelfront/seal/1".getBytes(StandardCharsets.UTF_8);
    private static final SecureRandom RANDOM = new SecureRandom();

    private Seal() {
    }

    public static byte[] random(int size) {
        byte[] out = new byte[size];
        RANDOM.nextBytes(out);
        return out;
    }

    public static KeyPair pair() throws GeneralSecurityException {
        return KeyPairGenerator.getInstance("X25519").generateKeyPair();
    }

    public static PublicKey publicKey(String kind, byte[] der) throws GeneralSecurityException {
        return KeyFactory.getInstance(kind).generatePublic(new X509EncodedKeySpec(der));
    }

    public static PrivateKey privateKey(byte[] der) throws GeneralSecurityException {
        return KeyFactory.getInstance("Ed25519").generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    public static byte[] transcript(byte[] challenge, byte[] nonce, byte[] theirs, byte[] ours, UUID player) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : new byte[][]{CONTEXT, challenge, nonce, theirs, ours, player.toString().getBytes(StandardCharsets.UTF_8)}) {
            out.write(part.length >>> 8);
            out.write(part.length);
            out.writeBytes(part);
        }
        return out.toByteArray();
    }

    public static byte[] sign(PrivateKey key, byte[] text) throws GeneralSecurityException {
        Signature s = Signature.getInstance("Ed25519");
        s.initSign(key);
        s.update(text);
        return s.sign();
    }

    public static boolean verify(PublicKey key, byte[] text, byte[] signature) {
        try {
            Signature s = Signature.getInstance("Ed25519");
            s.initVerify(key);
            s.update(text);
            return s.verify(signature);
        } catch (GeneralSecurityException e) {
            return false;
        }
    }

    public static byte[] shared(PrivateKey mine, byte[] theirs, byte[] transcript) throws GeneralSecurityException {
        KeyAgreement agreement = KeyAgreement.getInstance("X25519");
        agreement.init(mine);
        agreement.doPhase(publicKey("X25519", theirs), true);
        return mac(CONTEXT, agreement.generateSecret(), transcript);
    }

    public static byte[] derive(byte[] secret, String use) throws GeneralSecurityException {
        return mac(secret, use.getBytes(StandardCharsets.UTF_8), new byte[]{1});
    }

    public static byte[] mac(byte[] key, byte[]... parts) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        for (byte[] part : parts) {
            mac.update(part);
        }
        return mac.doFinal();
    }

    public static byte[] encrypt(byte[] key, byte[] plain) throws GeneralSecurityException {
        byte[] iv = random(12);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        byte[] body = cipher.doFinal(plain);
        byte[] out = Arrays.copyOf(iv, 12 + body.length);
        System.arraycopy(body, 0, out, 12, body.length);
        return out;
    }

    public static byte[] decrypt(byte[] key, byte[] sealed) throws GeneralSecurityException {
        if (sealed.length < 28) {
            throw new GeneralSecurityException("short");
        }
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, sealed, 0, 12));
        return cipher.doFinal(sealed, 12, sealed.length - 12);
    }

    public static PublicKey pinned() {
        String given = net.minecraftforge.fml.loading.FMLEnvironment.production ? null : System.getProperty("steelfront.pin");
        try (java.io.InputStream in = given != null ? java.nio.file.Files.newInputStream(java.nio.file.Path.of(given)) : Seal.class.getResourceAsStream("/steelfront/server.pub")) {
            return in == null ? null : publicKey("Ed25519", in.readAllBytes());
        } catch (IOException | GeneralSecurityException e) {
            throw new IllegalStateException("server.pub", e);
        }
    }

    public static boolean on() {
        return net.minecraftforge.fml.loading.FMLEnvironment.production || Boolean.getBoolean("steelfront.lock");
    }
}
