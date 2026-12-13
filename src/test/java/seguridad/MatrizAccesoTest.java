package seguridad;

import modelo.Dominio;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatrizAccesoTest {
    private final MatrizAcceso matriz = new MatrizAcceso();

    @Test
    void usuarioYAdminEjecutan() {
        assertTrue(matriz.permite(Dominio.USUARIO, "CPU", "ejecutar"));
        assertTrue(matriz.permite(Dominio.ADMINISTRADOR, "CPU", "ejecutar"));
    }

    @Test
    void invitadoSinPermisos() {
        assertFalse(matriz.permite(Dominio.INVITADO, "CPU", "ejecutar"));
        assertFalse(matriz.permite(Dominio.INVITADO, "Log cifrado", "leer"));
    }

    @Test
    void soloAdminLeeElLog() {
        assertTrue(matriz.permite(Dominio.ADMINISTRADOR, "Log cifrado", "leer"));
        assertFalse(matriz.permite(Dominio.USUARIO, "Log cifrado", "leer"));
        assertFalse(matriz.permite(Dominio.KERNEL, "Log cifrado", "leer"));
        assertTrue(matriz.permite(Dominio.ADMINISTRADOR, "Configuración", "escribir"));
        assertFalse(matriz.permite(Dominio.USUARIO, "Configuración", "escribir"));
    }

    @Test
    void recursoInexistente() {
        assertFalse(matriz.permite(Dominio.KERNEL, "Impresora", "leer"));
    }
}
