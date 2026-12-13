package planificador;

import modelo.Dominio;
import seguridad.MatrizAcceso;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Properties;

public class Configuracion {
    public static final String ARCHIVO = "pse.properties";

    public Configuracion() { }

    private boolean dadoAleatorio = false;
    private int semilla = 42;
    private int caras = 6;
    private int tope = 100;
    private int bloqueoTicks = 3;
    private String escaleras = "3:12,8:20";
    private String serpientes = "15:4,22:9";
    private final MatrizAcceso matriz = new MatrizAcceso();

    public static Configuracion cargar(String rutaArchivo) {
        Configuracion cfg = new Configuracion();
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            cfg.crearPorDefecto(archivo);
            return cfg;
        }
        Properties prop = new Properties();
        try {
            InputStreamReader lector = new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8);
            prop.load(lector);
            lector.close();
        } catch (Exception ex) {
            System.err.println("No se pudo leer " + rutaArchivo + ", uso los valores por defecto.");
            return cfg;
        }

        cfg.dadoAleatorio = prop.getProperty("dado.modo", "fijo").trim().equalsIgnoreCase("aleatorio");
        cfg.semilla = leerEntero(prop, "dado.semilla", cfg.semilla);
        cfg.caras = leerEntero(prop, "dado.caras", cfg.caras);
        cfg.tope = leerEntero(prop, "tablero.tope", cfg.tope);
        cfg.bloqueoTicks = leerEntero(prop, "bloqueo.ticks", cfg.bloqueoTicks);
        cfg.escaleras = prop.getProperty("tablero.escaleras", cfg.escaleras).trim();
        cfg.serpientes = prop.getProperty("tablero.serpientes", cfg.serpientes).trim();

        for (Dominio d : Dominio.values()) {
            for (int c = 0; c < MatrizAcceso.CLAVES.length; c++) {
                String clave = "matriz." + d.getNombre() + "." + MatrizAcceso.CLAVES[c];
                cfg.matriz.setCelda(d, c, prop.getProperty(clave, cfg.matriz.getCelda(d, c)));
            }
        }
        return cfg;
    }

    private static int leerEntero(Properties prop, String clave, int porDefecto) {
        try {
            return Integer.parseInt(prop.getProperty(clave, "" + porDefecto).trim());
        } catch (NumberFormatException ex) {
            System.err.println("Valor inválido en " + clave + ", uso " + porDefecto);
            return porDefecto;
        }
    }

    private void crearPorDefecto(File archivo) {
        StringBuilder t = new StringBuilder();
        t.append("# Configuración de PSE (Planificación Serpientes y Escaleras)\n");
        t.append("# dado.modo: fijo = cada proceso usa su lista de tiros; aleatorio = tiros al azar con la semilla\n");
        t.append("dado.modo=fijo\n");
        t.append("dado.semilla=" + semilla + "\n");
        t.append("dado.caras=" + caras + "\n");
        t.append("tablero.tope=" + tope + "\n");
        t.append("tablero.escaleras=" + escaleras + "\n");
        t.append("tablero.serpientes=" + serpientes + "\n");
        t.append("# ticks que dura la E/S de un proceso bloqueado\n");
        t.append("bloqueo.ticks=" + bloqueoTicks + "\n");
        t.append("# Matriz de acceso: matriz.<dominio>.<recurso>=acciones separadas por coma\n");
        t.append("# recursos: cpu, cola (cola de listos), config (configuración), log (log cifrado), sys (sysPlanifica)\n");
        for (Dominio d : Dominio.values()) {
            for (int c = 0; c < MatrizAcceso.CLAVES.length; c++) {
                t.append("matriz." + d.getNombre() + "." + MatrizAcceso.CLAVES[c] + "=" + matriz.getCelda(d, c) + "\n");
            }
        }
        try {
            Files.write(archivo.toPath(), t.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            System.err.println("No se pudo crear " + archivo.getName());
        }
    }

    public boolean isDadoAleatorio() { return dadoAleatorio; }
    public int getSemilla() { return semilla; }
    public int getCaras() { return caras; }
    public int getTope() { return tope; }
    public int getBloqueoTicks() { return bloqueoTicks; }
    public String getEscaleras() { return escaleras; }
    public String getSerpientes() { return serpientes; }
    public MatrizAcceso getMatriz() { return matriz; }

    public void setDadoAleatorio(boolean dadoAleatorio) { this.dadoAleatorio = dadoAleatorio; }
    public void setBloqueoTicks(int bloqueoTicks) { this.bloqueoTicks = bloqueoTicks; }
    public void setSemilla(int semilla) { this.semilla = semilla; }
    public void setEscaleras(String escaleras) { this.escaleras = escaleras; }
    public void setSerpientes(String serpientes) { this.serpientes = serpientes; }
}
