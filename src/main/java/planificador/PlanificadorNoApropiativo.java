package planificador;

import modelo.Proceso;
import modelo.Resultado;
import seguridad.MatrizAcceso;

import java.util.List;

public abstract class PlanificadorNoApropiativo extends PlanificadorBase {
    protected static final int FIFO = 1;
    protected static final int LIFO = 2;
    protected static final int SJF = 3;

    private final String nombre;
    private final int criterio;
    private final boolean usarPrioridad;

    protected PlanificadorNoApropiativo(MatrizAcceso matriz, String nombre, int criterio, boolean usarPrioridad) {
        super(matriz);
        this.nombre = nombre;
        this.criterio = criterio;
        this.usarPrioridad = usarPrioridad;
    }

    public String getNombre() {
        return nombre;
    }

    public Resultado planificar(List<Proceso> procesos) {
        preparar(procesos);
        Resultado resultado = new Resultado(nombre);
        int n = procesos.size();
        boolean[] terminado = new boolean[n];
        int reloj = 0;
        int hechos = 0;
        for (int i = 0; i < n; i++) {
            if (procesos.get(i).isRechazado()) {
                terminado[i] = true;
                hechos++;
            }
        }

        while (hechos < n) {
            int pSel = -1;
            for (int i = 0; i < n; i++) {
                if (!terminado[i] && procesos.get(i).getLlegada() <= reloj) {
                    if (pSel == -1 || esMejor(procesos.get(i), procesos.get(pSel))) {
                        pSel = i;
                    }
                }
            }

            if (pSel == -1) {
                int prox = -1;
                for (int i = 0; i < n; i++) {
                    if (!terminado[i] && (prox == -1 || procesos.get(i).getLlegada() < prox)) {
                        prox = procesos.get(i).getLlegada();
                    }
                }
                if (!resultado.getBloques().isEmpty()) resultado.agregarBloque(null, reloj, prox);
                reloj = prox;
            } else {
                Proceso p = procesos.get(pSel);
                resultado.agregarBloque(p, reloj, reloj + p.getRafaga());
                reloj = reloj + p.getRafaga();
                p.setFin(reloj);
                terminado[pSel] = true;
                hechos++;
            }
        }
        return resultado;
    }

    private boolean esMejor(Proceso a, Proceso b) {
        if (usarPrioridad && a.getPrioridad() != b.getPrioridad()) {
            return a.getPrioridad() < b.getPrioridad();
        }
        if (criterio == FIFO) {
            if (a.getLlegada() != b.getLlegada()) return a.getLlegada() < b.getLlegada();
            return a.getIndice() < b.getIndice();
        }
        if (criterio == LIFO) {
            if (a.getLlegada() != b.getLlegada()) return a.getLlegada() > b.getLlegada();
            return a.getIndice() > b.getIndice();
        }
        if (criterio == SJF) {
            if (a.getRafaga() != b.getRafaga()) return a.getRafaga() < b.getRafaga();
            if (a.getLlegada() != b.getLlegada()) return a.getLlegada() < b.getLlegada();
            return a.getIndice() < b.getIndice();
        }
        return a.getIndice() < b.getIndice();
    }
}
