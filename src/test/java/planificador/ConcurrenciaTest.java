package planificador;

import modelo.Dominio;
import modelo.Proceso;
import org.junit.jupiter.api.Test;
import seguridad.LogCifrado;
import seguridad.SysPlanifica;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrenciaTest {
    private final Configuracion cfg = new Configuracion();
    private final SysPlanifica sys = new SysPlanifica(cfg.getMatriz(), new LogCifrado());

    private List<Proceso> casoManual() {
        List<Proceso> ps = new ArrayList<>();
        ps.add(new Proceso(0, "P1", 0, 10, 3, 1, "3,6,1", Dominio.USUARIO));
        ps.add(new Proceso(1, "P2", 0, 6, 1, 2, "5,3", Dominio.USUARIO));
        ps.add(new Proceso(2, "P3", 0, 14, 4, 1, "3,5,5", Dominio.USUARIO));
        ps.add(new Proceso(3, "P4", 0, 4, 2, 1, "2,3", Dominio.USUARIO));
        return ps;
    }

    private PlanificadorPSE nuevoPSE() {
        return new PlanificadorPSE(cfg, sys, cfg.getEscaleras(), cfg.getSerpientes(), cfg.getSemilla());
    }

    private Set<String> hilosDeProcesos() {
        Set<String> nombres = new HashSet<>();
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            if (t.isAlive() && t.getName().matches("P\\d+-h\\d+")) nombres.add(t.getName());
        }
        return nombres;
    }

    @Test
    void hilosReales() {
        final Set<String> vistos = new HashSet<>();
        PlanificadorPSE pse = nuevoPSE();
        pse.setObservador(new ObservadorPlanificador() {
            public void alCambiar(EstadoPlanificador e) {
                vistos.addAll(hilosDeProcesos());
            }
        });
        pse.planificar(casoManual());
        assertTrue(vistos.contains("P1-h1"));
        assertTrue(vistos.contains("P2-h1"));
        assertTrue(vistos.contains("P2-h2"));
    }

    @Test
    void sinHebrasVivas() {
        nuevoPSE().planificar(casoManual());
        assertEquals(0, hilosDeProcesos().size());
    }

    @Test
    void rotacionDeHebras() {
        final List<String> orden = new ArrayList<>();
        PlanificadorPSE pse = nuevoPSE();
        pse.setObservador(new ObservadorPlanificador() {
            public void alCambiar(EstadoPlanificador e) {
                if (e.enEjecucion.startsWith("P2")) orden.add(e.enEjecucion);
            }
        });
        pse.planificar(casoManual());

        assertEquals("P2-h1", orden.get(0));
        assertEquals("P2-h2", orden.get(1));
        assertEquals("P2-h1", orden.get(2));
        assertEquals("P2-h2", orden.get(3));
        assertEquals("P2-h1", orden.get(4));
    }

    @Test
    void observadorYTransiciones() {
        final Set<Integer> ticks = new HashSet<>();
        final StringBuilder eventos = new StringBuilder();
        final boolean[] fin = {false};
        PlanificadorPSE pse = nuevoPSE();
        pse.setObservador(new ObservadorPlanificador() {
            public void alCambiar(EstadoPlanificador e) {
                ticks.add(e.tiempo);
                if (e.evento != null) eventos.append(e.evento).append("\n");
                if (e.terminado) fin[0] = true;
            }
        });
        pse.planificar(casoManual());
        assertEquals(37, ticks.size());
        assertTrue(fin[0]);
        String todo = eventos.toString();
        assertTrue(todo.contains("NUEVO -> LISTO"));
        assertTrue(todo.contains("LISTO -> EJECUCION"));
        assertTrue(todo.contains("EJECUCION -> LISTO"));
        assertTrue(todo.contains("EJECUCION -> BLOQUEADO"));
        assertTrue(todo.contains("BLOQUEADO -> LISTO"));
        assertTrue(todo.contains("EJECUCION -> TERMINADO"));
    }

    @Test
    void detenerEjecucion() {
        ControlEjecucion control = new ControlEjecucion();
        control.detener();
        PlanificadorPSE pse = nuevoPSE();
        pse.setControl(control);
        assertThrows(EjecucionDetenida.class, () -> pse.planificar(casoManual()));
        assertEquals(0, hilosDeProcesos().size());
    }
}
