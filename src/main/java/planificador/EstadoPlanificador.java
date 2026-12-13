package planificador;

import modelo.Dominio;
import modelo.Estado;
import modelo.Proceso;

import java.util.ArrayList;
import java.util.List;

public class EstadoPlanificador {
    public static class VistaProceso {
        public final String nombre;
        public final int indice;
        public final Estado estado;
        public final int casilla;
        public final int pendiente;
        public final int hebras;
        public final Dominio dominio;
        public final boolean rechazado;

        VistaProceso(Proceso p) {
            nombre = p.getNombre();
            indice = p.getIndice();
            estado = p.getEstado();
            casilla = p.getCasilla();
            pendiente = p.getPendiente();
            hebras = p.getHebras();
            dominio = p.getDominio();
            rechazado = p.isRechazado();
        }
    }

    public final int tiempo;
    public final int ronda;
    public final String enEjecucion;
    public final String evento;
    public final List<VistaProceso> procesos = new ArrayList<>();
    public final List<VistaProceso> colaListos = new ArrayList<>();
    public final boolean terminado;

    EstadoPlanificador(int tiempo, int ronda, String enEjecucion, String evento,
                       List<Proceso> todos, List<Proceso> colaOrdenada, boolean terminado) {
        this.tiempo = tiempo;
        this.ronda = ronda;
        this.enEjecucion = enEjecucion;
        this.evento = evento;
        this.terminado = terminado;
        for (Proceso p : todos) procesos.add(new VistaProceso(p));
        for (Proceso p : colaOrdenada) colaListos.add(new VistaProceso(p));
    }
}
