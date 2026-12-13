package planificador;

import modelo.Estado;
import modelo.Proceso;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class Tablero {
    private final int tope;
    private final int[] salto;
    private final List<String> errores = new ArrayList<>();
    private final ReentrantLock candado = new ReentrantLock();

    public Tablero(int tope, String escaleras, String serpientes) {
        this.tope = tope;
        salto = new int[tope + 1];
        for (int c = 0; c <= tope; c++) {
            salto[c] = c;
        }
        agregarSaltos(escaleras);
        agregarSaltos(serpientes);
    }

    private void agregarSaltos(String campo) {
        if (campo == null || campo.trim().isEmpty()) return;
        for (String par : campo.split(",")) {
            try {
                String[] ab = par.trim().split(":");
                int desde = Integer.parseInt(ab[0].trim());
                int hasta = Integer.parseInt(ab[1].trim());
                if (desde > 0 && desde < tope && hasta >= 0 && hasta <= tope) {
                    salto[desde] = hasta;
                }
            } catch (Exception e) {
                errores.add("Formato inválido: \"" + par + "\". Usa inicio:fin, por ejemplo 3:12");
            }
        }
    }

    public String mover(Proceso p, int d, List<Proceso> todos) {
        candado.lock();
        try {
            StringBuilder texto = new StringBuilder();
            int origen = p.getCasilla();
            int destino = Math.min(origen + d, tope);
            texto.append(" | casilla ").append(origen).append("+").append(d).append("=").append(destino);

            if (salto[destino] != destino) {
                texto.append(salto[destino] > destino ? " ESCALERA a " : " SERPIENTE a ").append(salto[destino]);
                destino = salto[destino];
            }

            if (destino != 0 && destino != tope) {
                for (Proceso otro : todos) {
                    boolean activo = otro.getEstado() == Estado.LISTO || otro.getEstado() == Estado.BLOQUEADO;
                    if (otro != p && otro.getCasilla() == destino && activo) {
                        otro.setCasilla(origen);
                        texto.append(" | CHOQUE: ").append(otro.getNombre()).append(" regresa a ").append(origen);
                    }
                }
            }
            p.setCasilla(destino);
            return texto.toString();
        } finally {
            candado.unlock();
        }
    }

    public int getTope() { return tope; }

    public int destinoDe(int casilla) {
        return salto[casilla];
    }
    public List<String> getErrores() { return errores; }
}
