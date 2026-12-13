package planificador;

import modelo.Proceso;
import modelo.Resultado;
import seguridad.MatrizAcceso;

import java.util.List;

public class PlanificadorRR extends PlanificadorBase {
    private final int quantum;
    private final boolean conPrioridad;

    public PlanificadorRR(MatrizAcceso matriz, int quantum, boolean conPrioridad) {
        super(matriz);
        this.quantum = quantum;
        this.conPrioridad = conPrioridad;
    }

    public String getNombre() {
        return conPrioridad ? "Round Robin con Prioridad" : "Round Robin";
    }

    public Resultado planificar(List<Proceso> procesos) {
        preparar(procesos);
        Resultado resultado = new Resultado(getNombre());
        int n = procesos.size();
        int[] restante = new int[n];
        int[] turno = new int[n];
        boolean[] yaEntro = new boolean[n];
        boolean[] yaSalio = new boolean[n];
        int sigTurno = 0;
        int reloj = 0;
        int hechos = 0;
        for (int i = 0; i < n; i++) {
            restante[i] = procesos.get(i).getRafaga();
            if (procesos.get(i).isRechazado()) {
                yaEntro[i] = true;
                yaSalio[i] = true;
                hechos++;
            }
        }

        while (hechos < n) {
            sigTurno = meterLlegados(procesos, yaEntro, turno, sigTurno, reloj);

            int pSel = -1;
            for (int i = 0; i < n; i++) {
                if (yaEntro[i] && !yaSalio[i]) {
                    if (pSel == -1) {
                        pSel = i;
                    } else if (conPrioridad && procesos.get(i).getPrioridad() != procesos.get(pSel).getPrioridad()) {
                        if (procesos.get(i).getPrioridad() < procesos.get(pSel).getPrioridad()) pSel = i;
                    } else if (turno[i] < turno[pSel]) {
                        pSel = i;
                    }
                }
            }

            if (pSel == -1) {
                int prox = -1;
                for (int i = 0; i < n; i++) {
                    if (!yaEntro[i] && (prox == -1 || procesos.get(i).getLlegada() < prox)) {
                        prox = procesos.get(i).getLlegada();
                    }
                }
                if (!resultado.getBloques().isEmpty()) resultado.agregarBloque(null, reloj, prox);
                reloj = prox;
            } else {
                int paso = restante[pSel] < quantum ? restante[pSel] : quantum;
                resultado.agregarBloque(procesos.get(pSel), reloj, reloj + paso);
                reloj = reloj + paso;
                restante[pSel] = restante[pSel] - paso;

                sigTurno = meterLlegados(procesos, yaEntro, turno, sigTurno, reloj);

                if (restante[pSel] == 0) {
                    procesos.get(pSel).setFin(reloj);
                    yaSalio[pSel] = true;
                    hechos++;
                } else {
                    turno[pSel] = sigTurno++;
                }
            }
        }
        return resultado;
    }

    private int meterLlegados(List<Proceso> procesos, boolean[] yaEntro, int[] turno, int sigTurno, int reloj) {
        while (true) {
            int nuevo = -1;
            for (int i = 0; i < procesos.size(); i++) {
                if (!yaEntro[i] && procesos.get(i).getLlegada() <= reloj) {
                    if (nuevo == -1 || procesos.get(i).getLlegada() < procesos.get(nuevo).getLlegada()) {
                        nuevo = i;
                    }
                }
            }
            if (nuevo == -1) break;
            yaEntro[nuevo] = true;
            turno[nuevo] = sigTurno++;
        }
        return sigTurno;
    }
}
