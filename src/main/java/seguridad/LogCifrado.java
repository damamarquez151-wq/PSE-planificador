package seguridad;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

public class LogCifrado {
    private final SecretKey llave;
    private final SecureRandom azar = new SecureRandom();
    private List<String> lineas = new ArrayList<>();

    public LogCifrado() {
        try {
            KeyGenerator gen = KeyGenerator.getInstance("AES");
            gen.init(256);
            llave = gen.generateKey();
        } catch (Exception ex) {
            throw new RuntimeException("No se pudo crear la llave del log", ex);
        }
    }

    public String cifrar(String texto) {
        try {
            byte[] iv = new byte[12];
            azar.nextBytes(iv);
            Cipher cif = Cipher.getInstance("AES/GCM/NoPadding");
            cif.init(Cipher.ENCRYPT_MODE, llave, new GCMParameterSpec(128, iv));
            byte[] cuerpo = cif.doFinal(texto.getBytes(StandardCharsets.UTF_8));
            byte[] todo = new byte[iv.length + cuerpo.length];
            System.arraycopy(iv, 0, todo, 0, iv.length);
            System.arraycopy(cuerpo, 0, todo, iv.length, cuerpo.length);
            return Base64.getEncoder().encodeToString(todo);
        } catch (Exception ex) {
            throw new RuntimeException("Error al cifrar el log", ex);
        }
    }

    public String descifrar(String base64) {
        try {
            byte[] todo = Base64.getDecoder().decode(base64);
            byte[] iv = Arrays.copyOfRange(todo, 0, 12);
            byte[] cuerpo = Arrays.copyOfRange(todo, 12, todo.length);
            Cipher cif = Cipher.getInstance("AES/GCM/NoPadding");
            cif.init(Cipher.DECRYPT_MODE, llave, new GCMParameterSpec(128, iv));
            return new String(cif.doFinal(cuerpo), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            return "[línea dañada o alterada]";
        }
    }

    public synchronized void registrar(String linea) {
        lineas.add(cifrar(linea));
    }

    public synchronized void reiniciar() {
        lineas = new ArrayList<>();
    }

    public synchronized List<String> getLineasCifradas() {
        return new ArrayList<>(lineas);
    }

    public synchronized List<String> getLineasClaras() {
        List<String> claras = new ArrayList<>();
        for (String l : lineas) claras.add(descifrar(l));
        return claras;
    }

    public synchronized boolean guardarEnArchivo(String nombreArchivo) {
        try {
            Files.write(Paths.get(nombreArchivo), lineas, StandardCharsets.UTF_8);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
