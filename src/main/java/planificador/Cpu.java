package planificador;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Cpu {
    private final ReentrantLock candado = new ReentrantLock();
    private final Condition cambio = candado.newCondition();
    private HebraProceso turno;
    private boolean tickTerminado = true;
    private boolean cerrada = false;

    public void ejecutarTick(HebraProceso h) {
        candado.lock();
        try {
            turno = h;
            tickTerminado = false;
            cambio.signalAll();
            while (!tickTerminado) {
                cambio.awaitUninterruptibly();
            }
        } finally {
            candado.unlock();
        }
    }

    boolean esperarTurno(HebraProceso h) {
        candado.lock();
        try {
            while (turno != h && !cerrada) {
                cambio.awaitUninterruptibly();
            }
            return !cerrada;
        } finally {
            candado.unlock();
        }
    }

    void terminarTick() {
        candado.lock();
        try {
            turno = null;
            tickTerminado = true;
            cambio.signalAll();
        } finally {
            candado.unlock();
        }
    }

    public void cerrar() {
        candado.lock();
        try {
            cerrada = true;
            cambio.signalAll();
        } finally {
            candado.unlock();
        }
    }
}
