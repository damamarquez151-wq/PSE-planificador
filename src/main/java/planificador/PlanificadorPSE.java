package planificador;

import modelo.Estado;
import modelo.Proceso;
import modelo.Resultado;
import seguridad.SysPlanifica;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlanificadorPSE extends PlanificadorBase {
    private final Configuracion config;
    private final SysPlanifica sys;
    private final String escaleras;
    private final String serpientes;
    private final int semilla;

    private ObservadorPlanificador observador;
    private ControlEjecucion control = new ControlEjecucion();

    private List<Proceso> procesos;
    private Resultado resultado;
    private StringBuilder bitacora;
    private Tablero tablero;
    private Dado dado;
    private Cpu cpu;
    private Map<Proceso, List<HebraProceso>> hebrasDe;
    private int tiempo;
    private int ronda;
    private int terminados;
    private int ticksOciosos;
    private String enEjecucion;

    public PlanificadorPSE(Configuracion config, SysPlanifica sys, String escaleras, String serpientes, int semilla) {
        super(sys.getMatriz());
        this.config = config;
        this.sys = sys;
        this.escaleras = escaleras;
        this.serpientes = serpientes;
        this.semilla = semilla;
    }

    public String getNombre() {
        return "PSE";
    }

    public void setObservador(ObservadorPlanificador observador) { this.observador = observador; }
    public void setControl(ControlEjecucion control) { this.control = control; }

    public Resultado planificar(List<Proceso> lista) {
        procesos = lista;
        preparar(procesos);
        resultado = new Resultado("PSE");
        bitacora = new StringBuilder();
        sys.getLog().reiniciar();
        tablero = new Tablero(config.getTope(), escaleras, serpientes);
        dado = new Dado(config.getCaras(), semilla, config.isDadoAleatorio());
        cpu = new Cpu();
        hebrasDe = new HashMap<>();
        tiempo = 0;
        ronda = 0;
        terminados = 0;
        ticksOciosos = 0;
        enEjecucion = "-";

        for (Proceso p : procesos) {
            int[] arr = Dado.armaArregloTiros(p.getTiros(), config.getCaras());
            p.setTirosFijos(arr == null ? new int[0] : arr);
        }

        try {
            avisar(null);
            correr();
            resultado.setBitacora(bitacora.toString());
            enEjecucion = "-";
            avisar("Todos los procesos terminaron en el tick " + tiempo, true);
        } finally {
            cerrarHebras();
        }
        return resultado;
    }

    private void correr() {
        int n = procesos.size();

        while (terminados < n) {
            for (Proceso p : procesos) {
                if (p.getEstado() == Estado.NUEVO && p.getLlegada() <= tiempo) {
                    if (sys.llamar(p, "ingreso", tiempo)) {
                        p.setCasilla(0);
                        crearHebras(p);
                        bitacora.append(p.getNombre() + " llega y entra en la casilla 0\n");
                        cambiarEstado(p, Estado.LISTO, "entra en la casilla 0");
                    } else {
                        terminados++;
                        bitacora.append(p.getNombre() + " RECHAZADO: el dominio " + p.getDominio() + " no puede usar la CPU\n");
                        cambiarEstado(p, Estado.TERMINADO, "rechazado por sysPlanifica(): dominio " + p.getDominio());
                    }
                }
                if (p.getEstado() == Estado.BLOQUEADO && p.getDespierta() <= tiempo) {
                    bitacora.append(p.getNombre() + " sale de E/S en tick " + tiempo + " -> Listo\n");
                    cambiarEstado(p, Estado.LISTO, "terminó su E/S");
                }
            }

            Proceso[] listos = new Proceso[n];
            int cantListos = 0;
            for (Proceso p : procesos) {
                if (p.getEstado() == Estado.LISTO) {
                    listos[cantListos] = p;
                    cantListos++;
                }
            }

            if (cantListos == 0) {
                int prox = -1;
                for (Proceso p : procesos) {
                    if (p.getEstado() == Estado.NUEVO && (prox == -1 || p.getLlegada() < prox)) {
                        prox = p.getLlegada();
                    }
                    if (p.getEstado() == Estado.BLOQUEADO && (prox == -1 || p.getDespierta() < prox)) {
                        prox = p.getDespierta();
                    }
                }
                if (prox >= 0) {
                    resultado.agregarBloque(null, tiempo, prox);
                    ticksOciosos = ticksOciosos + (prox - tiempo);
                    bitacora.append("CPU ociosa ticks " + tiempo + "-" + prox + "\n");
                    enEjecucion = "CPU ociosa";
                    while (tiempo < prox) {
                        control.puntoDeControl();
                        tiempo++;
                        avisar(null);
                    }
                    enEjecucion = "-";
                }
                continue;
            }

            ronda++;
            ordenar(listos, cantListos);

            bitacora.append("--- Ronda " + ronda + ", orden:");
            for (int k = 0; k < cantListos; k++) {
                bitacora.append(" " + listos[k].getNombre() + "(" + listos[k].getCasilla() + ")");
            }
            bitacora.append("\n");
            avisar("Ronda " + ronda + " empieza");

            boolean soloQuedaUno = (n - terminados == 1) && cantListos == 1;

            for (int k = 0; k < cantListos; k++) {
                Proceso actual = listos[k];
                if (soloQuedaUno) {
                    correrHastaTerminar(actual);
                } else if (sys.llamar(actual, "turno", tiempo)) {
                    turno(actual);
                } else {
                    terminados++;
                    bitacora.append(actual.getNombre() + " ABORTADO: perdió el permiso de CPU\n");
                    cambiarEstado(actual, Estado.TERMINADO, "abortado: perdió el permiso de CPU");
                }
            }
        }
    }

    private void correrHastaTerminar(Proceso p) {
        int inicio = tiempo;
        int uso = p.getPendiente();
        cambiarEstado(p, Estado.EJECUCION, "es el último proceso (R10)");
        resultado.agregarBloque(p, inicio, inicio + uso);
        usarCpu(p, uso);
        p.setFin(tiempo);
        terminados++;
        bitacora.append(p.getNombre() + " es el último proceso, corre " + uso +
                " ticks (" + inicio + "-" + tiempo + ") -> TERMINA en el tick " + tiempo + "\n");
        cambiarEstado(p, Estado.TERMINADO, "terminó en el tick " + tiempo);
    }

    private void turno(Proceso p) {
        cambiarEstado(p, Estado.EJECUCION, "le toca su turno (casilla " + p.getCasilla() + ")");
        int d = dado.tirar(p);
        int uso = Math.min(d, p.getPendiente());
        int inicio = tiempo;

        resultado.agregarBloque(p, inicio, inicio + uso);
        int[] porHebra = usarCpu(p, uso);

        String texto = "hebras:";
        for (int h = 0; h < porHebra.length; h++) {
            texto += " h" + (h + 1) + "=" + porHebra[h];
        }
        bitacora.append(p.getNombre() + " dado=" + d + " ticks " + inicio + "-" + tiempo + " " + texto);

        if (p.getPendiente() == 0) {
            p.setFin(tiempo);
            terminados++;
            bitacora.append(" -> TERMINA en el tick " + tiempo);
            cambiarEstado(p, Estado.TERMINADO, "terminó en el tick " + tiempo);
        } else {
            bitacora.append(tablero.mover(p, d, procesos));
            if (d == p.getUltimoDado()) {
                p.setDespierta(tiempo + config.getBloqueoTicks());
                p.sumarES(config.getBloqueoTicks());
                bitacora.append(" | repitió " + d + " -> bloqueado hasta tick " + p.getDespierta());
                cambiarEstado(p, Estado.BLOQUEADO, "repitió el " + d + ": E/S hasta el tick " + p.getDespierta());
            } else {
                cambiarEstado(p, Estado.LISTO, "usó " + uso + " ticks, avanza a la casilla " + p.getCasilla());
            }
        }
        p.setUltimoDado(d);
        bitacora.append("\n");
    }

    private int[] usarCpu(Proceso p, int ticks) {
        List<HebraProceso> hebras = hebrasDe.get(p);
        int[] porHebra = new int[p.getHebras()];
        for (int t = 0; t < ticks; t++) {
            control.puntoDeControl();
            int h = p.getIndiceHebra() % p.getHebras();
            p.avanzarHebra();
            cpu.ejecutarTick(hebras.get(h));
            porHebra[h]++;
            p.restarPendiente(1);
            tiempo++;
            enEjecucion = hebras.get(h).getName();
            avisar(null);
        }
        enEjecucion = "-";
        return porHebra;
    }

    private void crearHebras(Proceso p) {
        List<HebraProceso> lista = new ArrayList<>();
        for (int h = 0; h < p.getHebras(); h++) {
            HebraProceso hebra = new HebraProceso(cpu, p, h);
            hebra.start();
            lista.add(hebra);
        }
        hebrasDe.put(p, lista);
    }

    private void cerrarHebras() {
        if (cpu != null) cpu.cerrar();
        if (hebrasDe == null) return;
        for (List<HebraProceso> lista : hebrasDe.values()) {
            for (HebraProceso h : lista) {
                try {
                    h.join(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private void cambiarEstado(Proceso p, Estado nuevo, String detalle) {
        Estado antes = p.getEstado();
        p.setEstado(nuevo);
        avisar("tick " + tiempo + " | " + p.getNombre() + ": " + antes + " -> " + nuevo + " (" + detalle + ")");
    }

    private void avisar(String evento) {
        avisar(evento, false);
    }

    private void avisar(String evento, boolean terminado) {
        if (observador == null) return;
        List<Proceso> cola = new ArrayList<>();
        for (Proceso p : procesos) {
            if (p.getEstado() == Estado.LISTO) cola.add(p);
        }
        for (int a = 0; a < cola.size() - 1; a++) {
            for (int b = a + 1; b < cola.size(); b++) {
                if (vaDespues(cola.get(a), cola.get(b))) {
                    Proceso aux = cola.get(a);
                    cola.set(a, cola.get(b));
                    cola.set(b, aux);
                }
            }
        }
        observador.alCambiar(new EstadoPlanificador(tiempo, ronda, enEjecucion, evento, procesos, cola, terminado));
    }

    private void ordenar(Proceso[] listos, int cuantos) {
        for (int a = 0; a < cuantos - 1; a++) {
            for (int b = a + 1; b < cuantos; b++) {
                if (vaDespues(listos[a], listos[b])) {
                    Proceso aux = listos[a];
                    listos[a] = listos[b];
                    listos[b] = aux;
                }
            }
        }
    }

    private boolean vaDespues(Proceso a, Proceso b) {
        if (a.getCasilla() != b.getCasilla()) return a.getCasilla() < b.getCasilla();
        if (a.getLlegada() != b.getLlegada()) return a.getLlegada() > b.getLlegada();
        return a.getIndice() > b.getIndice();
    }

}
