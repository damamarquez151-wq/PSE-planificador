package planificador;

import metricas.Metricas;
import modelo.Dominio;
import modelo.Estado;
import modelo.Proceso;
import modelo.Resultado;
import org.junit.jupiter.api.Test;
import seguridad.LogCifrado;
import seguridad.SysPlanifica;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlanificadorPSETest {
    private Configuracion cfg = new Configuracion();
    private LogCifrado log = new LogCifrado();
    private SysPlanifica sys = new SysPlanifica(cfg.getMatriz(), log);

    private List<Proceso> casoManual(boolean conInvitado) {
        List<Proceso> ps = new ArrayList<>();
        ps.add(new Proceso(0, "P1", 0, 10, 3, 1, "3,6,1", Dominio.USUARIO));
        ps.add(new Proceso(1, "P2", 0, 6, 1, 2, "5,3", Dominio.USUARIO));
        ps.add(new Proceso(2, "P3", 0, 14, 4, 1, "3,5,5", Dominio.USUARIO));
        ps.add(new Proceso(3, "P4", 0, 4, 2, 1, "2,3", Dominio.USUARIO));
        if (conInvitado) ps.add(new Proceso(4, "P5", 0, 5, 1, 1, "", Dominio.INVITADO));
        return ps;
    }

    private Resultado correr(List<Proceso> ps) {
        PlanificadorPSE pse = new PlanificadorPSE(cfg, sys, cfg.getEscaleras(), cfg.getSerpientes(), cfg.getSemilla());
        return pse.planificar(ps);
    }

    @Test
    void casoManual() {
        List<Proceso> ps = casoManual(false);
        Resultado r = correr(ps);
        Metricas m = Metricas.calcular(r, ps, true);
        assertEquals(36, m.getTiempoTotal());
        assertEquals(27.25, m.getPromedioTR(), 0.001);
        assertEquals(18.0, m.getPromedioTE(), 0.001);
        assertEquals(5.5, m.getPromedioRespuesta(), 0.001);
    }

    @Test
    void cpuOciosa() {
        List<Proceso> ps = casoManual(false);
        Metricas m = Metricas.calcular(correr(ps), ps, true);
        assertEquals(5.56, m.getPorcentajeOcio(), 0.01);
        assertEquals(0.111, m.getThroughput(), 0.001);
    }

    @Test
    void bloqueoPorES() {
        List<Proceso> ps = casoManual(false);
        correr(ps);
        Proceso p3 = ps.get(2);
        assertEquals(cfg.getBloqueoTicks(), p3.getTiempoES());
        assertEquals(36, p3.getFin());
    }

    @Test
    void esperaMaximaEntreTurnos() {
        List<Proceso> ps = casoManual(false);
        Metricas m = Metricas.calcular(correr(ps), ps, true);
        int cota = 12 * (ps.size() - 1);
        assertTrue(m.getMaxEntreTurnos() <= cota);
        assertEquals(18, m.getMaxEntreTurnos());
    }

    @Test
    void dadoAleatorioTodosTerminan() {
        cfg.setDadoAleatorio(true);
        for (int semilla = 0; semilla < 50; semilla++) {
            List<Proceso> ps = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                ps.add(new Proceso(i, "X" + i, i * 2, 3 + i * 2, 1, 1 + i % 3, "", Dominio.USUARIO));
            }
            new PlanificadorPSE(cfg, sys, cfg.getEscaleras(), cfg.getSerpientes(), semilla).planificar(ps);
            for (Proceso p : ps) {
                assertEquals(Estado.TERMINADO, p.getEstado());
                assertTrue(p.getFin() > 0);
            }
        }
    }

    @Test
    void invitadoRechazado() {
        List<Proceso> ps = casoManual(true);
        Resultado r = correr(ps);
        assertTrue(ps.get(4).isRechazado());
        Metricas m = Metricas.calcular(r, ps, true);
        assertEquals(4, m.getAceptados());
        assertEquals(27.25, m.getPromedioTR(), 0.001);
        assertTrue(log.getLineasClaras().get(4).contains("DENEGADO"));
    }
}
