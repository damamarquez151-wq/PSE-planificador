package planificador;

import modelo.Proceso;

public class HebraProceso extends Thread {
    private final Cpu cpu;
    private volatile int ticksEjecutados = 0;

    public HebraProceso(Cpu cpu, Proceso proceso, int numero) {
        super(proceso.getNombre() + "-h" + (numero + 1));
        this.cpu = cpu;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (cpu.esperarTurno(this)) {
            ticksEjecutados++;
            cpu.terminarTick();
        }
    }

    public int getTicksEjecutados() { return ticksEjecutados; }
}
