package modelo;

import java.util.ArrayList;
import java.util.List;

public class Resultado {
    private final String nombreAlgoritmo;
    private final List<BloqueGantt> bloques = new ArrayList<>();
    private String bitacora = "";

    public Resultado(String nombreAlgoritmo) {
        this.nombreAlgoritmo = nombreAlgoritmo;
    }

    public void agregarBloque(Proceso p, int inicio, int fin) {
        bloques.add(new BloqueGantt(p, inicio, fin));
    }

    public String getNombreAlgoritmo() { return nombreAlgoritmo; }
    public List<BloqueGantt> getBloques() { return bloques; }
    public String getBitacora() { return bitacora; }
    public void setBitacora(String bitacora) { this.bitacora = bitacora; }
}
