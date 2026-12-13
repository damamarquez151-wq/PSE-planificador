package modelo;

public class BloqueGantt {
    private final Proceso proceso;
    private final int inicio;
    private final int fin;

    public BloqueGantt(Proceso proceso, int inicio, int fin) {
        this.proceso = proceso;
        this.inicio = inicio;
        this.fin = fin;
    }

    public Proceso getProceso() { return proceso; }
    public int getInicio() { return inicio; }
    public int getFin() { return fin; }
    public boolean esOcio() { return proceso == null; }
}
