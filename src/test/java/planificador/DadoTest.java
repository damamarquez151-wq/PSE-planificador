package planificador;

import modelo.Dominio;
import modelo.Proceso;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DadoTest {
    @Test
    void tirosValidos() {
        assertArrayEquals(new int[]{3, 6, 1}, Dado.armaArregloTiros("3, 6,1", 6));
        assertEquals(0, Dado.armaArregloTiros("", 6).length);
    }

    @Test
    void tirosInvalidos() {
        assertNull(Dado.armaArregloTiros("7", 6));
        assertNull(Dado.armaArregloTiros("0,2", 6));
        assertNull(Dado.armaArregloTiros("a,b", 6));
    }

    @Test
    void tirosFijosSeRepiten() {
        Proceso p = new Proceso(0, "P1", 0, 10, 1, 1, "2,5", Dominio.USUARIO);
        p.setTirosFijos(Dado.armaArregloTiros("2,5", 6));
        Dado dado = new Dado(6, 42, false);
        assertEquals(2, dado.tirar(p));
        assertEquals(5, dado.tirar(p));
        assertEquals(2, dado.tirar(p));
    }

    @Test
    void mismaSemilla() {
        Proceso p = new Proceso(0, "P1", 0, 10, 1, 1, "", Dominio.USUARIO);
        Dado a = new Dado(6, 7, true);
        Dado b = new Dado(6, 7, true);
        for (int i = 0; i < 20; i++) {
            int x = a.tirar(p);
            assertEquals(x, b.tirar(p));
            assertTrue(x >= 1 && x <= 6);
        }
    }
}
