package metricas;

import modelo.BloqueGantt;
import modelo.Proceso;
import modelo.Resultado;

import java.util.List;

public class Metricas {
    private final String algoritmo;
    private double promedioTR;
    private double promedioTE;
    private double promedioRespuesta;
    private double throughput;
    private double porcentajeOcio;
    private int maxEntreTurnos;
    private int aceptados;
    private int tiempoTotal;

    private Metricas(String algoritmo) {
        this.algoritmo = algoritmo;
    }

    public static int retorno(Proceso p, boolean retornoProfesor) {
        return retornoProfesor ? p.getFin() : (p.getFin() - p.getLlegada());
    }

    public static int espera(Proceso p) {
        return p.getFin() - p.getLlegada() - p.getRafaga() - p.getTiempoES();
    }

    public static Metricas calcular(Resultado resultado, List<Proceso> procesos, boolean retornoProfesor) {
        Metricas m = new Metricas(resultado.getNombreAlgoritmo());
        int n = procesos.size();
        int[] ultimoFin = new int[n];
        boolean[] yaCorrio = new boolean[n];
        int finTotal = 0;
        int ticksLibres = 0;
        m.maxEntreTurnos = 0;

        for (Proceso p : procesos) {
            p.setRespuesta(0);
            if (!p.isRechazado()) m.aceptados++;
        }

        for (BloqueGantt b : resultado.getBloques()) {
            if (b.getFin() > finTotal) finTotal = b.getFin();

            if (b.esOcio()) {
                ticksLibres += b.getFin() - b.getInicio();
                continue;
            }
            int i = procesos.indexOf(b.getProceso());
            if (!yaCorrio[i]) {
                yaCorrio[i] = true;
                b.getProceso().setRespuesta(b.getInicio() - b.getProceso().getLlegada());
            } else {
                int esperaTurno = b.getInicio() - ultimoFin[i];
                if (esperaTurno > m.maxEntreTurnos) m.maxEntreTurnos = esperaTurno;
            }
            ultimoFin[i] = b.getFin();
        }

        double sumaTR = 0;
        double sumaTE = 0;
        double sumaResp = 0;
        for (Proceso p : procesos) {
            if (p.isRechazado()) continue;
            sumaTR += retorno(p, retornoProfesor);
            sumaTE += espera(p);
            sumaResp += p.getRespuesta();
        }
        if (m.aceptados > 0) {
            m.promedioTR = sumaTR / m.aceptados;
            m.promedioTE = sumaTE / m.aceptados;
            m.promedioRespuesta = sumaResp / m.aceptados;
        }
        m.tiempoTotal = finTotal;
        if (finTotal > 0) {
            m.throughput = (double) m.aceptados / finTotal;
            m.porcentajeOcio = 100.0 * ticksLibres / finTotal;
        }
        return m;
    }

    public String getAlgoritmo() { return algoritmo; }
    public double getPromedioTR() { return promedioTR; }
    public double getPromedioTE() { return promedioTE; }
    public double getPromedioRespuesta() { return promedioRespuesta; }
    public double getThroughput() { return throughput; }
    public double getPorcentajeOcio() { return porcentajeOcio; }
    public int getMaxEntreTurnos() { return maxEntreTurnos; }
    public int getAceptados() { return aceptados; }
    public int getTiempoTotal() { return tiempoTotal; }
}
