package planificador;

import metricas.Metricas;
import modelo.Dominio;
import modelo.Proceso;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComparacionTest {
    private final Configuracion cfg = new Configuracion();

    private List<Proceso> procesos() {
        int[] rafagas = {10, 6, 14, 4};
        int[] prioridades = {3, 1, 4, 2};
        List<Proceso> ps = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            ps.add(new Proceso(i, "P" + (i + 1), 0, rafagas[i], prioridades[i], 1, "", Dominio.USUARIO));
        }
        return ps;
    }

    private Metricas correr(Planificador alg, List<Proceso> ps) {
        return Metricas.calcular(alg.planificar(ps), ps, true);
    }

    @Test
    void fifo() {
        List<Proceso> ps = procesos();
        Metricas m = correr(new PlanificadorFIFO(cfg.getMatriz(), false), ps);
        assertEquals(22.5, m.getPromedioTR(), 0.001);
        assertEquals(14.0, m.getPromedioTE(), 0.001);
    }

    @Test
    void sjf() {
        List<Proceso> ps = procesos();
        Metricas m = correr(new PlanificadorSJF(cfg.getMatriz(), false), ps);
        assertEquals(17.0, m.getPromedioTR(), 0.001);
        assertEquals(8.5, m.getPromedioTE(), 0.001);
    }

    @Test
    void roundRobin3() {
        List<Proceso> ps = procesos();
        Metricas m = correr(new PlanificadorRR(cfg.getMatriz(), 3, false), ps);
        assertEquals(25.75, m.getPromedioTR(), 0.001);
        assertEquals(17.25, m.getPromedioTE(), 0.001);
        assertEquals(4.5, m.getPromedioRespuesta(), 0.001);
    }

    @Test
    void prioridades() {
        List<Proceso> ps = procesos();
        Metricas m = correr(new PlanificadorPrioridades(cfg.getMatriz()), ps);
        assertEquals(17.5, m.getPromedioTR(), 0.001);
        assertEquals(9.0, m.getPromedioTE(), 0.001);
    }
}
