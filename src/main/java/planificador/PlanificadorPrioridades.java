package planificador;

import seguridad.MatrizAcceso;

public class PlanificadorPrioridades extends PlanificadorNoApropiativo {
    public PlanificadorPrioridades(MatrizAcceso matriz) {
        super(matriz, "Prioridades", FIFO, true);
    }
}
