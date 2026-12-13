package metricas;

import modelo.Proceso;
import modelo.Resultado;
import planificador.Planificador;

import java.util.ArrayList;
import java.util.List;

public class Comparador {
    public List<Metricas> comparar(List<Planificador> algoritmos, List<Proceso> procesos, boolean retornoProfesor) {
        List<Metricas> lista = new ArrayList<>();
        for (Planificador alg : algoritmos) {
            Resultado r = alg.planificar(procesos);
            lista.add(Metricas.calcular(r, procesos, retornoProfesor));
        }
        return lista;
    }

    public static Metricas mejorTR(List<Metricas> lista) {
        Metricas mejor = lista.get(0);
        for (Metricas m : lista) {
            if (m.getPromedioTR() < mejor.getPromedioTR()) mejor = m;
        }
        return mejor;
    }

    public static Metricas mejorTE(List<Metricas> lista) {
        Metricas mejor = lista.get(0);
        for (Metricas m : lista) {
            if (m.getPromedioTE() < mejor.getPromedioTE()) mejor = m;
        }
        return mejor;
    }
}
