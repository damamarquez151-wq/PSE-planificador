package seguridad;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LogCifradoTest {
    @Test
    void cifrarYDescifrar() {
        LogCifrado log = new LogCifrado();
        String cifrado = log.cifrar("tick 0 | P5 (Invitado) | ingreso | DENEGADO");
        assertFalse(cifrado.contains("DENEGADO"));
        assertEquals("tick 0 | P5 (Invitado) | ingreso | DENEGADO", log.descifrar(cifrado));
    }

    @Test
    void cifradoDistintoCadaVez() {
        LogCifrado log = new LogCifrado();
        assertNotEquals(log.cifrar("hola"), log.cifrar("hola"));
    }

    @Test
    void lineaAlterada() {
        LogCifrado log = new LogCifrado();
        String cifrado = log.cifrar("tick 3 | P1 | turno | PERMITIDO");
        char c = cifrado.charAt(30) == 'A' ? 'B' : 'A';
        String alterado = cifrado.substring(0, 30) + c + cifrado.substring(31);
        assertEquals("[línea dañada o alterada]", log.descifrar(alterado));
    }

    @Test
    void registrarLineas() {
        LogCifrado log = new LogCifrado();
        log.registrar("linea 1");
        log.registrar("linea 2");
        List<String> claras = log.getLineasClaras();
        assertEquals(2, claras.size());
        assertEquals("linea 2", claras.get(1));
        assertNotEquals("linea 1", log.getLineasCifradas().get(0));
    }
}
