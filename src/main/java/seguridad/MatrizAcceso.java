package seguridad;

import modelo.Dominio;

public class MatrizAcceso {
    public static final String[] RECURSOS = {"CPU", "Cola de listos", "Configuración", "Log cifrado", "sysPlanifica()"};

    public static final String[] CLAVES = {"cpu", "cola", "config", "log", "sys"};

    private final String[][] celdas = {
            {"asignar,ejecutar", "leer,escribir", "leer", "escribir", "ejecutar"},
            {"ejecutar", "leer", "leer,escribir", "leer", "invocar"},
            {"ejecutar", "", "", "", "invocar"},
            {"", "", "", "", ""}
    };

    public boolean permite(Dominio dominio, String recurso, String accion) {
        int c = indiceRecurso(recurso);
        if (dominio == null || c < 0) return false;
        for (String acc : celdas[dominio.ordinal()][c].split(",")) {
            if (acc.trim().equals(accion)) return true;
        }
        return false;
    }

    public String getCelda(Dominio dominio, int recurso) {
        return celdas[dominio.ordinal()][recurso];
    }

    public void setCelda(Dominio dominio, int recurso, String acciones) {
        celdas[dominio.ordinal()][recurso] = acciones.trim();
    }

    private int indiceRecurso(String recurso) {
        for (int i = 0; i < RECURSOS.length; i++) {
            if (RECURSOS[i].equals(recurso)) return i;
        }
        return -1;
    }
}
