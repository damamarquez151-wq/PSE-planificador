package planificador;

public class EjecucionDetenida extends RuntimeException {
    public EjecucionDetenida() {
        super("Ejecución detenida por el usuario");
    }
}
