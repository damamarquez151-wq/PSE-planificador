package planificador;

import modelo.Dominio;
import modelo.Estado;
import modelo.Proceso;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TableroTest {
    private Proceso ficha(int indice, int casilla) {
        Proceso p = new Proceso(indice, "P" + indice, 0, 10, 1, 1, "", Dominio.USUARIO);
        p.setEstado(Estado.LISTO);
        p.setCasilla(casilla);
        return p;
    }

    @Test
    void escalera() {
        Tablero t = new Tablero(100, "3:12", "15:4");
        Proceso p = ficha(0, 0);
        List<Proceso> todos = new ArrayList<>();
        todos.add(p);
        t.mover(p, 3, todos);
        assertEquals(12, p.getCasilla());
    }

    @Test
    void serpiente() {
        Tablero t = new Tablero(100, "3:12", "15:4");
        Proceso p = ficha(0, 12);
        List<Proceso> todos = new ArrayList<>();
        todos.add(p);
        t.mover(p, 3, todos);
        assertEquals(4, p.getCasilla());
    }

    @Test
    void choque() {
        Tablero t = new Tablero(100, "", "");
        Proceso llega = ficha(0, 5);
        Proceso estaba = ficha(1, 8);
        List<Proceso> todos = new ArrayList<>();
        todos.add(llega);
        todos.add(estaba);
        t.mover(llega, 3, todos);
        assertEquals(8, llega.getCasilla());
        assertEquals(5, estaba.getCasilla());
    }

    @Test
    void sinChoqueEnElTope() {
        Tablero t = new Tablero(100, "", "");
        Proceso a = ficha(0, 98);
        Proceso b = ficha(1, 100);
        List<Proceso> todos = new ArrayList<>();
        todos.add(a);
        todos.add(b);
        t.mover(a, 6, todos);
        assertEquals(100, a.getCasilla());
        assertEquals(100, b.getCasilla());
    }
}
