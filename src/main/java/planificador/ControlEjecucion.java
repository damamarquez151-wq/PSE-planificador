package planificador;

public class ControlEjecucion {
    private int retardoMs = 0;
    private boolean pausado = false;
    private boolean detenido = false;
    private int pasosPermitidos = 0;

    public synchronized void setRetardoMs(int ms) { retardoMs = ms; }
    public synchronized int getRetardoMs() { return retardoMs; }
    public synchronized boolean isPausado() { return pausado; }

    public synchronized void pausar() {
        pausado = true;
    }

    public synchronized void reanudar() {
        pausado = false;
        pasosPermitidos = 0;
        notifyAll();
    }

    public synchronized void paso() {
        pausado = true;
        pasosPermitidos++;
        notifyAll();
    }

    public synchronized void detener() {
        detenido = true;
        notifyAll();
    }

    public void puntoDeControl() {
        int espera;
        synchronized (this) {
            while (pausado && pasosPermitidos == 0 && !detenido) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new EjecucionDetenida();
                }
            }
            if (detenido) throw new EjecucionDetenida();
            if (pausado && pasosPermitidos > 0) pasosPermitidos--;
            espera = retardoMs;
        }
        if (espera > 0) {
            try {
                Thread.sleep(espera);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new EjecucionDetenida();
            }
        }
    }
}
