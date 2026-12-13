package seguridad;

import modelo.Proceso;

public class SysPlanifica {
    private final MatrizAcceso matriz;
    private final LogCifrado log;

    public SysPlanifica(MatrizAcceso matriz, LogCifrado log) {
        this.matriz = matriz;
        this.log = log;
    }

    public boolean llamar(Proceso p, String momento, int tick) {
        boolean ok = matriz.permite(p.getDominio(), "CPU", "ejecutar");
        if (!ok || momento.equals("ingreso")) {
            log.registrar("tick " + tick + " | " + p.getNombre() + " (" + p.getDominio() + ") | "
                    + momento + " | " + (ok ? "PERMITIDO" : "DENEGADO"));
        }
        if (!ok) p.setRechazado(true);
        return ok;
    }

    public boolean puedeLeerLog(modelo.Dominio lector) {
        return matriz.permite(lector, "Log cifrado", "leer");
    }

    public MatrizAcceso getMatriz() { return matriz; }
    public LogCifrado getLog() { return log; }
}
