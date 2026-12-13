package planificador;

import modelo.Proceso;
import modelo.Resultado;

import java.util.List;

public interface Planificador {
    String getNombre();

    Resultado planificar(List<Proceso> procesos);
}
