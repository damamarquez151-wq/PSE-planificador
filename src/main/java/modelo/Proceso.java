package modelo;

public class Proceso {
    private final int indice;
    private final String nombre;
    private final int llegada;
    private final int rafaga;
    private final int prioridad;
    private final int hebras;
    private final String tiros;
    private final Dominio dominio;

    private Estado estado;
    private int pendiente;
    private int casilla;
    private int ultimoDado;
    private int despierta;
    private int tiempoES;
    private int indiceTiro;
    private int indiceHebra;
    private int[] tirosFijos = new int[0];
    private int fin;
    private int respuesta;
    private boolean rechazado;

    public Proceso(int indice, String nombre, int llegada, int rafaga, int prioridad,
                   int hebras, String tiros, Dominio dominio) {
        this.indice = indice;
        this.nombre = nombre;
        this.llegada = llegada;
        this.rafaga = rafaga;
        this.prioridad = prioridad;
        this.hebras = hebras;
        this.tiros = tiros == null ? "" : tiros;
        this.dominio = dominio;
        reiniciar();
    }

    public void reiniciar() {
        estado = Estado.NUEVO;
        pendiente = rafaga;
        casilla = 0;
        ultimoDado = -1;
        despierta = 0;
        tiempoES = 0;
        indiceTiro = 0;
        indiceHebra = 0;
        fin = 0;
        respuesta = 0;
        rechazado = false;
    }

    public int getIndice() { return indice; }
    public String getNombre() { return nombre; }
    public int getLlegada() { return llegada; }
    public int getRafaga() { return rafaga; }
    public int getPrioridad() { return prioridad; }
    public int getHebras() { return hebras; }
    public String getTiros() { return tiros; }
    public Dominio getDominio() { return dominio; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public int getPendiente() { return pendiente; }
    public void restarPendiente(int ticks) { pendiente -= ticks; }
    public int getCasilla() { return casilla; }
    public void setCasilla(int casilla) { this.casilla = casilla; }
    public int getUltimoDado() { return ultimoDado; }
    public void setUltimoDado(int ultimoDado) { this.ultimoDado = ultimoDado; }
    public int getDespierta() { return despierta; }
    public void setDespierta(int despierta) { this.despierta = despierta; }
    public int getTiempoES() { return tiempoES; }
    public void sumarES(int ticks) { tiempoES += ticks; }
    public int getIndiceTiro() { return indiceTiro; }
    public void avanzarTiro() { indiceTiro++; }
    public int getIndiceHebra() { return indiceHebra; }
    public void avanzarHebra() { indiceHebra++; }
    public int[] getTirosFijos() { return tirosFijos; }
    public void setTirosFijos(int[] tirosFijos) { this.tirosFijos = tirosFijos; }
    public int getFin() { return fin; }
    public void setFin(int fin) { this.fin = fin; }
    public int getRespuesta() { return respuesta; }
    public void setRespuesta(int respuesta) { this.respuesta = respuesta; }
    public boolean isRechazado() { return rechazado; }
    public void setRechazado(boolean rechazado) { this.rechazado = rechazado; }

    @Override
    public String toString() {
        return nombre;
    }
}
