package planificador;

import modelo.Proceso;

import java.util.Random;

public class Dado {
    private final Random azar;
    private final int caras;
    private final boolean aleatorio;

    public Dado(int caras, int semilla, boolean aleatorio) {
        this.caras = caras;
        this.azar = new Random(semilla);
        this.aleatorio = aleatorio;
    }

    public static int[] armaArregloTiros(String texto, int caras) {
        if (texto == null || texto.trim().isEmpty()) return new int[0];
        String[] partes = texto.split(",");
        int[] tiros = new int[partes.length];
        try {
            for (int i = 0; i < partes.length; i++) {
                int num = Integer.parseInt(partes[i].trim());
                if (num < 1 || num > caras) return null;
                tiros[i] = num;
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return tiros;
    }

    public int tirar(Proceso p) {
        int[] fijos = p.getTirosFijos();
        if (!aleatorio && fijos.length > 0) {
            int tiro = fijos[p.getIndiceTiro() % fijos.length];
            p.avanzarTiro();
            return tiro;
        }
        return azar.nextInt(caras) + 1;
    }

}
