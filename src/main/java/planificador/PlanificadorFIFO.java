package planificador;

import seguridad.MatrizAcceso;

public class PlanificadorFIFO extends PlanificadorNoApropiativo {
    public PlanificadorFIFO(MatrizAcceso matriz, boolean usarPrioridad) {
        super(matriz, usarPrioridad ? "FIFO con Prioridad" : "FIFO", FIFO, usarPrioridad);
    }
}
