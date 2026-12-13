package planificador;

import seguridad.MatrizAcceso;

public class PlanificadorSJF extends PlanificadorNoApropiativo {
    public PlanificadorSJF(MatrizAcceso matriz, boolean usarPrioridad) {
        super(matriz, usarPrioridad ? "SJF con Prioridad" : "SJF no apropiativo", SJF, usarPrioridad);
    }
}
