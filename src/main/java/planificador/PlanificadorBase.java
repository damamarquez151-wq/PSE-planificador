package planificador;

import modelo.Proceso;
import seguridad.MatrizAcceso;

import java.util.List;

public abstract class PlanificadorBase implements Planificador {
    protected final MatrizAcceso matriz;

    protected PlanificadorBase(MatrizAcceso matriz) {
        this.matriz = matriz;
    }

    protected void preparar(List<Proceso> procesos) {
        for (Proceso p : procesos) {
            p.reiniciar();
            p.setRechazado(!matriz.permite(p.getDominio(), "CPU", "ejecutar"));
        }
    }
}
