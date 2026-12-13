package planificador;

import seguridad.MatrizAcceso;

public class PlanificadorLIFO extends PlanificadorNoApropiativo {
    public PlanificadorLIFO(MatrizAcceso matriz) {
        super(matriz, "LIFO", LIFO, false);
    }
}
