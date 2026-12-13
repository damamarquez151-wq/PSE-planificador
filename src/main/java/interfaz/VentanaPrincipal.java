package interfaz;

import metricas.Comparador;
import metricas.Metricas;
import modelo.Dominio;
import modelo.Proceso;
import modelo.Resultado;
import planificador.*;
import seguridad.LogCifrado;
import seguridad.MatrizAcceso;
import seguridad.SysPlanifica;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.List;

public class VentanaPrincipal extends JFrame implements ActionListener {
    static final Color AZUL = new Color(30, 80, 150);
    static final Color FONDO = new Color(232, 240, 250);
    static final Color FILA_CLARA = new Color(225, 236, 250);

    static final Color[] PALETA = {
            new Color(255, 214, 102), new Color(129, 212, 250), new Color(165, 214, 167),
            new Color(244, 143, 177), new Color(206, 147, 216), new Color(255, 171, 145),
            new Color(128, 222, 234), new Color(197, 225, 165)
    };

    static final int MAX_PROCS = 20;
    static final String ARCHIVO_LOG = "log_seguridad.cif";

    private final List<Proceso> procesos = new ArrayList<>();
    private final Configuracion config;
    private final LogCifrado log = new LogCifrado();
    private final SysPlanifica sys;

    private final JTextField txtNombre = new JTextField("P1", 6);
    private final JSpinner spnLlegada = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
    private final JSpinner spnRafaga = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JSpinner spnPrioridad = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final JSpinner spnQuantum = new JSpinner(new SpinnerNumberModel(2, 1, 999, 1));
    private final JSpinner spnHebras = new JSpinner(new SpinnerNumberModel(1, 1, 16, 1));
    private final JTextField txtTiros = new JTextField(8);
    private final JTextField txtEscaleras = new JTextField(9);
    private final JTextField txtSerpientes = new JTextField(9);
    private final JSpinner spnSemilla = new JSpinner(new SpinnerNumberModel(42, 0, 99999, 1));
    private final JComboBox<Dominio> cmbDominio = new JComboBox<>(new Dominio[]{
            Dominio.USUARIO, Dominio.ADMINISTRADOR, Dominio.KERNEL, Dominio.INVITADO});
    private final JButton btnAgregar = new JButton("Agregar proceso");
    private final JButton btnQuitar = new JButton("Quitar último");
    private final JButton btnLimpiar = new JButton("Limpiar todo");

    private final DefaultTableModel modeloProcesos = new DefaultTableModel(
            new String[]{"Proceso", "Llegada", "Ráfaga", "Prioridad", "Hebras", "Tiros", "Dominio"}, 0);

    private final JComboBox<String> cmbMetodo = new JComboBox<>(new String[]{
            "FIFO", "LIFO", "SJF no apropiativo", "Round Robin", "Prioridades",
            "PSE (Serpientes y Escaleras)", "Resolver todos", "Comparar y buscar el mejor"
    });
    private final JButton btnResolver = new JButton("Resolver");
    private final JButton btnTiempoReal = new JButton("PSE en tiempo real");
    private final JCheckBox chkProfesor = new JCheckBox("Retorno como lo calcula el profesor (TR = TF)", true);
    private final JCheckBox chkPrioridad = new JCheckBox("Usar Prioridad", false);
    private final JTabbedPane pestanas = new JTabbedPane();

    public VentanaPrincipal() {
        super("Simulador de Planificación de Procesos - TESH");
        config = Configuracion.cargar(Configuracion.ARCHIVO);
        sys = new SysPlanifica(config.getMatriz(), log);
        txtEscaleras.setText(config.getEscaleras());
        txtSerpientes.setText(config.getSerpientes());
        spnSemilla.setValue(config.getSemilla());

        setLayout(new BorderLayout(8, 8));

        JLabel lblLogo = new JLabel();
        try {
            java.net.URL url = getClass().getResource("/logo.png");
            if (url != null) {
                ImageIcon icon = new ImageIcon(url);
                Image escalada = icon.getImage().getScaledInstance(150, 60, Image.SCALE_SMOOTH);
                lblLogo.setIcon(new ImageIcon(escalada));
            } else {
                lblLogo.setText("TESH HUIXQUILUCAN");
                lblLogo.setFont(new Font("SansSerif", Font.BOLD, 18));
                lblLogo.setForeground(AZUL);
            }
        } catch (Exception ex) {
            lblLogo.setText("TESH HUIXQUILUCAN");
            lblLogo.setFont(new Font("SansSerif", Font.BOLD, 18));
            lblLogo.setForeground(AZUL);
        }

        JPanel panelLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelLogo.setOpaque(false);
        panelLogo.add(lblLogo);

        JPanel renglonDatos = new JPanel(new FlowLayout(FlowLayout.LEFT));
        renglonDatos.setOpaque(false);
        renglonDatos.add(new JLabel("Nombre:"));
        renglonDatos.add(txtNombre);
        renglonDatos.add(new JLabel("Llegada:"));
        renglonDatos.add(spnLlegada);
        renglonDatos.add(new JLabel("Ráfaga:"));
        renglonDatos.add(spnRafaga);
        renglonDatos.add(new JLabel("Prioridad (1 = más alta):"));
        renglonDatos.add(spnPrioridad);
        renglonDatos.add(new JLabel("Quantum:"));
        renglonDatos.add(spnQuantum);
        renglonDatos.add(new JLabel("Dominio:"));
        renglonDatos.add(cmbDominio);

        JPanel renglonPSE = new JPanel(new FlowLayout(FlowLayout.LEFT));
        renglonPSE.setOpaque(false);
        renglonPSE.add(new JLabel("PSE -> Hebras:"));
        renglonPSE.add(spnHebras);
        renglonPSE.add(new JLabel("Tiros del dado (opcional, ej. 3,6,1):"));
        renglonPSE.add(txtTiros);
        renglonPSE.add(new JLabel("Escaleras:"));
        renglonPSE.add(txtEscaleras);
        renglonPSE.add(new JLabel("Serpientes:"));
        renglonPSE.add(txtSerpientes);
        renglonPSE.add(new JLabel("Semilla:"));
        renglonPSE.add(spnSemilla);

        JPanel renglonBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        renglonBotones.setOpaque(false);
        renglonBotones.add(btnAgregar);
        renglonBotones.add(btnQuitar);
        renglonBotones.add(btnLimpiar);

        JPanel panelCaptura = new JPanel(new GridLayout(3, 1));
        panelCaptura.setOpaque(false);
        panelCaptura.setBorder(bordeConTitulo("Captura de procesos"));
        panelCaptura.add(renglonDatos);
        panelCaptura.add(renglonPSE);
        panelCaptura.add(renglonBotones);

        JPanel panelNorte = new JPanel(new BorderLayout(5, 5));
        panelNorte.setOpaque(false);
        panelNorte.add(panelLogo, BorderLayout.WEST);
        panelNorte.add(panelCaptura, BorderLayout.CENTER);

        JTable tablaProcesos = new JTable(modeloProcesos);
        configurarTabla(tablaProcesos);
        JScrollPane scrollProcesos = new JScrollPane(tablaProcesos);
        scrollProcesos.setPreferredSize(new Dimension(360, 100));
        scrollProcesos.setBorder(bordeConTitulo("Procesos capturados"));
        scrollProcesos.getViewport().setBackground(Color.WHITE);

        JPanel renglonMetodo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        renglonMetodo.setOpaque(false);
        renglonMetodo.add(new JLabel("Método:"));
        renglonMetodo.add(cmbMetodo);
        renglonMetodo.add(chkPrioridad);
        renglonMetodo.add(btnResolver);
        renglonMetodo.add(btnTiempoReal);
        renglonMetodo.add(chkProfesor);

        pestanas.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        pestanas.setBackground(new Color(200, 218, 240));
        pestanas.setForeground(AZUL);

        JPanel panelResultados = new JPanel(new BorderLayout());
        panelResultados.setOpaque(false);
        panelResultados.add(renglonMetodo, BorderLayout.NORTH);
        panelResultados.add(pestanas, BorderLayout.CENTER);

        JLabel lblNombres = new JLabel("Elaborado por: Damaris Marquez Toral y Brenda Lili Aguirre Alvarado", JLabel.CENTER);
        lblNombres.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblNombres.setForeground(AZUL);

        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelFooter.setOpaque(false);
        panelFooter.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        panelFooter.add(lblNombres);

        add(panelNorte, BorderLayout.NORTH);
        add(scrollProcesos, BorderLayout.WEST);
        add(panelResultados, BorderLayout.CENTER);
        add(panelFooter, BorderLayout.SOUTH);

        getContentPane().setBackground(FONDO);

        estiloBoton(btnAgregar, new Color(46, 125, 50));
        estiloBoton(btnQuitar, new Color(239, 108, 0));
        estiloBoton(btnLimpiar, new Color(198, 40, 40));
        estiloBoton(btnResolver, new Color(25, 118, 210));
        estiloBoton(btnTiempoReal, new Color(106, 27, 154));

        btnAgregar.addActionListener(this);
        btnQuitar.addActionListener(this);
        btnLimpiar.addActionListener(this);
        btnResolver.addActionListener(this);
        btnTiempoReal.addActionListener(this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(1300, Math.min(800, pantalla.height - 60));
        setLocationRelativeTo(null);
    }

    private TitledBorder bordeConTitulo(String titulo) {
        TitledBorder b = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(AZUL), titulo);
        b.setTitleColor(AZUL);
        b.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        return b;
    }

    private void estiloBoton(JButton boton, Color color) {
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 13));
        boton.setFocusPainted(false);
    }

    private void configurarTabla(JTable tabla) {
        tabla.setDefaultRenderer(Object.class, new EstiloCeldas());
        tabla.setRowHeight(24);
        tabla.setGridColor(new Color(190, 205, 225));
        tabla.getTableHeader().setBackground(AZUL);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabla.setEnabled(false);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnAgregar) {
            agregarProceso();
        } else if (e.getSource() == btnQuitar) {
            if (!procesos.isEmpty()) {
                procesos.remove(procesos.size() - 1);
                modeloProcesos.removeRow(procesos.size());
            }
        } else if (e.getSource() == btnLimpiar) {
            procesos.clear();
            modeloProcesos.setRowCount(0);
            pestanas.removeAll();
            txtNombre.setText("P1");
        } else if (e.getSource() == btnResolver) {
            resolver();
        } else if (e.getSource() == btnTiempoReal) {
            iniciarTiempoReal();
        }
    }

    private void agregarProceso() {
        String nom = txtNombre.getText().trim();
        if (nom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el nombre del proceso.");
            return;
        }
        if (procesos.size() >= MAX_PROCS) {
            JOptionPane.showMessageDialog(this, "Límite de procesos alcanzado.");
            return;
        }

        String entradaTiros = txtTiros.getText().trim();
        if (!entradaTiros.isEmpty() && Dado.armaArregloTiros(entradaTiros, config.getCaras()) == null) {
            JOptionPane.showMessageDialog(this, "Los tiros deben ser números del 1 al " + config.getCaras()
                    + " separados por comas. Ejemplo: 3,6,1");
            return;
        }

        Proceso p = new Proceso(procesos.size(), nom, (int) spnLlegada.getValue(), (int) spnRafaga.getValue(),
                (int) spnPrioridad.getValue(), (int) spnHebras.getValue(), entradaTiros,
                (Dominio) cmbDominio.getSelectedItem());
        procesos.add(p);

        modeloProcesos.addRow(new Object[]{
                p.getNombre(), p.getLlegada(), p.getRafaga(), p.getPrioridad(), p.getHebras(),
                entradaTiros.isEmpty() ? "azar" : entradaTiros, p.getDominio()
        });

        txtNombre.setText("P" + (procesos.size() + 1));
        txtTiros.setText("");
    }

    private void resolver() {
        if (procesos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero agrega al menos un proceso.");
            return;
        }
        int quantum = (int) spnQuantum.getValue();
        boolean prio = chkPrioridad.isSelected();
        pestanas.removeAll();

        MatrizAcceso matriz = config.getMatriz();
        Planificador pse = new PlanificadorPSE(config, sys, txtEscaleras.getText(), txtSerpientes.getText(),
                (int) spnSemilla.getValue());
        avisarErroresTablero();

        int op = cmbMetodo.getSelectedIndex();
        if (op == 0) {
            mostrar(new PlanificadorFIFO(matriz, prio));
        } else if (op == 1) {
            mostrar(new PlanificadorLIFO(matriz));
        } else if (op == 2) {
            mostrar(new PlanificadorSJF(matriz, prio));
        } else if (op == 3) {
            mostrar(new PlanificadorRR(matriz, quantum, prio));
        } else if (op == 4) {
            mostrar(new PlanificadorPrioridades(matriz));
        } else if (op == 5) {
            mostrar(pse);
        } else if (op == 6) {
            for (Planificador p : listaDeAlgoritmos(matriz, quantum, prio, pse)) {
                mostrar(p);
            }
        } else if (op == 7) {
            List<Metricas> lista = new Comparador().comparar(
                    listaDeAlgoritmos(matriz, quantum, prio, pse), procesos, chkProfesor.isSelected());
            mostrarPestanaComparacion(lista);
        }
    }

    private void iniciarTiempoReal() {
        if (procesos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero agrega al menos un proceso.");
            return;
        }
        avisarErroresTablero();
        pestanas.removeAll();

        final ControlEjecucion control = new ControlEjecucion();
        final Tablero vista = new Tablero(config.getTope(), txtEscaleras.getText(), txtSerpientes.getText());
        final PanelTiempoReal panel = new PanelTiempoReal(control, vista);
        pestanas.addTab("Tiempo real", panel);

        final PlanificadorPSE pse = new PlanificadorPSE(config, sys, txtEscaleras.getText(), txtSerpientes.getText(),
                (int) spnSemilla.getValue());
        pse.setControl(control);
        pse.setObservador(new ObservadorPlanificador() {
            public void alCambiar(final EstadoPlanificador estado) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        panel.actualizar(estado);
                    }
                });
            }
        });

        habilitarControles(false);
        new SwingWorker<Resultado, Void>() {
            protected Resultado doInBackground() {
                return pse.planificar(procesos);
            }

            protected void done() {
                try {
                    Resultado r = get();
                    panel.terminar("Ejecución terminada.");
                    mostrarResultados(r);
                    agregarPestanaBitacora(r);
                    log.guardarEnArchivo(ARCHIVO_LOG);
                    mostrarSeguridad();
                } catch (ExecutionException ex) {
                    if (ex.getCause() instanceof EjecucionDetenida) {
                        panel.terminar("Ejecución detenida por el usuario.");
                    } else {
                        JOptionPane.showMessageDialog(VentanaPrincipal.this, "Error: " + ex.getCause());
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    habilitarControles(true);
                }
            }
        }.execute();
    }

    private void habilitarControles(boolean activo) {
        btnAgregar.setEnabled(activo);
        btnQuitar.setEnabled(activo);
        btnLimpiar.setEnabled(activo);
        btnResolver.setEnabled(activo);
        btnTiempoReal.setEnabled(activo);
    }

    private List<Planificador> listaDeAlgoritmos(MatrizAcceso matriz, int quantum, boolean prio, Planificador pse) {
        List<Planificador> lista = new ArrayList<>();
        lista.add(new PlanificadorFIFO(matriz, false));
        if (prio) lista.add(new PlanificadorFIFO(matriz, true));
        lista.add(new PlanificadorLIFO(matriz));
        lista.add(new PlanificadorSJF(matriz, false));
        if (prio) lista.add(new PlanificadorSJF(matriz, true));
        lista.add(new PlanificadorRR(matriz, quantum, false));
        if (prio) lista.add(new PlanificadorRR(matriz, quantum, true));
        lista.add(new PlanificadorPrioridades(matriz));
        lista.add(pse);
        return lista;
    }

    private void avisarErroresTablero() {
        Tablero prueba = new Tablero(config.getTope(), txtEscaleras.getText(), txtSerpientes.getText());
        for (String error : prueba.getErrores()) {
            JOptionPane.showMessageDialog(this, error);
        }
    }

    private void mostrar(Planificador alg) {
        Resultado r = alg.planificar(procesos);
        mostrarResultados(r);
        if (alg instanceof PlanificadorPSE) {
            agregarPestanaBitacora(r);
            log.guardarEnArchivo(ARCHIVO_LOG);
            mostrarSeguridad();
        }
    }

    private void mostrarResultados(Resultado r) {
        Metricas m = Metricas.calcular(r, procesos, chkProfesor.isSelected());
        String[] columnas = {"Proceso", "Llegada", "Ráfaga", "Prioridad", "Fin (TF)", "Retorno (TR)", "Espera (TE)", "Respuesta"};
        Object[][] datos = new Object[procesos.size()][];

        for (int i = 0; i < procesos.size(); i++) {
            Proceso p = procesos.get(i);
            if (p.isRechazado()) {
                datos[i] = new Object[]{p.getNombre(), p.getLlegada(), p.getRafaga(), p.getPrioridad(),
                        "Rechazado", "-", "-", "-"};
            } else {
                datos[i] = new Object[]{p.getNombre(), p.getLlegada(), p.getRafaga(), p.getPrioridad(),
                        p.getFin(), Metricas.retorno(p, chkProfesor.isSelected()), Metricas.espera(p), p.getRespuesta()};
            }
        }

        JTable tabla = new JTable(datos, columnas);
        configurarTabla(tabla);
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.getViewport().setBackground(Color.WHITE);

        JLabel promedios = new JLabel(
                "  Promedios:   TR = " + String.format("%.2f", m.getPromedioTR()) +
                        " u.t.   |   TE = " + String.format("%.2f", m.getPromedioTE()) + " u.t."
        );
        promedios.setFont(new Font("SansSerif", Font.BOLD, 15));
        promedios.setForeground(AZUL);

        JLabel otras = new JLabel(
                "  Respuesta = " + String.format("%.2f", m.getPromedioRespuesta()) +
                        "   |   Throughput = " + String.format("%.3f", m.getThroughput()) + " procesos/tick" +
                        "   |   CPU ociosa = " + String.format("%.1f", m.getPorcentajeOcio()) + "%" +
                        "   |   Espera máx. entre turnos = " + m.getMaxEntreTurnos()
        );
        otras.setFont(new Font("SansSerif", Font.BOLD, 13));
        otras.setForeground(AZUL);

        JPanel panelEtiquetas = new JPanel(new GridLayout(2, 1));
        panelEtiquetas.setOpaque(false);
        panelEtiquetas.add(promedios);
        panelEtiquetas.add(otras);

        JScrollPane scrollGantt = new JScrollPane(new PanelGantt(r));
        scrollGantt.setPreferredSize(new Dimension(100, 140));
        scrollGantt.setBorder(bordeConTitulo("Diagrama de Gantt"));

        JPanel panelAbajo = new JPanel(new BorderLayout());
        panelAbajo.setOpaque(false);
        panelAbajo.add(panelEtiquetas, BorderLayout.NORTH);
        panelAbajo.add(scrollGantt, BorderLayout.CENTER);

        JPanel pestana = new JPanel(new BorderLayout(5, 5));
        pestana.setBackground(FONDO);
        pestana.add(scrollTabla, BorderLayout.CENTER);
        pestana.add(panelAbajo, BorderLayout.SOUTH);
        pestanas.addTab(r.getNombreAlgoritmo(), pestana);
    }

    private void agregarPestanaBitacora(Resultado r) {
        JTextArea area = new JTextArea(r.getBitacora());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(bordeConTitulo("Bitácora PSE"));
        pestanas.addTab("PSE bitácora", scroll);
    }

    private void mostrarPestanaComparacion(List<Metricas> lista) {
        if (lista.isEmpty()) return;

        String[] columnas = {"Algoritmo Evaluado", "Promedio Retorno (TR)", "Promedio Espera (TE)",
                "Respuesta", "CPU ociosa", "Espera máx. entre turnos"};
        Object[][] datos = new Object[lista.size()][6];

        for (int i = 0; i < lista.size(); i++) {
            Metricas m = lista.get(i);
            datos[i][0] = m.getAlgoritmo();
            datos[i][1] = String.format("%.2f u.t.", m.getPromedioTR());
            datos[i][2] = String.format("%.2f u.t.", m.getPromedioTE());
            datos[i][3] = String.format("%.2f", m.getPromedioRespuesta());
            datos[i][4] = String.format("%.1f%%", m.getPorcentajeOcio());
            datos[i][5] = m.getMaxEntreTurnos();
        }
        Metricas mejorTR = Comparador.mejorTR(lista);
        Metricas mejorTE = Comparador.mejorTE(lista);

        JTable tablaComp = new JTable(datos, columnas);
        configurarTabla(tablaComp);
        JScrollPane scrollComp = new JScrollPane(tablaComp);
        scrollComp.getViewport().setBackground(Color.WHITE);

        JTextArea txtConclusion = new JTextArea();
        txtConclusion.setEditable(false);
        txtConclusion.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtConclusion.setBackground(FONDO);
        txtConclusion.setText(
                "Resultados de la comparación:\n\n" +
                        "Menor retorno promedio (TR): " + mejorTR.getAlgoritmo() +
                        " (" + String.format("%.2f", mejorTR.getPromedioTR()) + " u.t.)\n" +
                        "Menor espera promedio (TE): " + mejorTE.getAlgoritmo() +
                        " (" + String.format("%.2f", mejorTE.getPromedioTE()) + " u.t.)\n\n" +
                        "Observación: SJF o prioridades con procesos cortos suelen bajar los promedios\n" +
                        "porque atienden primero las ráfagas pequeñas y reducen la espera acumulada.\n" +
                        "PSE no busca el mejor promedio: busca respuesta rápida y una espera máxima\n" +
                        "entre turnos acotada, porque cada proceso listo corre una vez por ronda."
        );

        JPanel pestanaComp = new JPanel(new BorderLayout(10, 10));
        pestanaComp.setBackground(FONDO);
        pestanaComp.setBorder(bordeConTitulo("Comparativa General de Algoritmos"));
        pestanaComp.add(scrollComp, BorderLayout.CENTER);
        pestanaComp.add(txtConclusion, BorderLayout.SOUTH);

        pestanas.addTab("Comparación y Mejor", pestanaComp);
    }

    private void mostrarSeguridad() {
        String[] columnas = new String[MatrizAcceso.RECURSOS.length + 1];
        columnas[0] = "Dominio";
        for (int c = 0; c < MatrizAcceso.RECURSOS.length; c++) columnas[c + 1] = MatrizAcceso.RECURSOS[c];

        Object[][] datos = new Object[Dominio.values().length][MatrizAcceso.RECURSOS.length + 1];
        for (Dominio d : Dominio.values()) {
            datos[d.ordinal()][0] = d.getNombre();
            for (int c = 0; c < MatrizAcceso.RECURSOS.length; c++) {
                String celda = config.getMatriz().getCelda(d, c);
                datos[d.ordinal()][c + 1] = celda.isEmpty() ? "-" : celda;
            }
        }
        JTable tablaMatriz = new JTable(datos, columnas);
        configurarTabla(tablaMatriz);
        JScrollPane scrollMatriz = new JScrollPane(tablaMatriz);
        scrollMatriz.setBorder(bordeConTitulo("Matriz de acceso"));
        scrollMatriz.setPreferredSize(new Dimension(100, 150));

        final JTextArea areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setLineWrap(true);
        areaLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        mostrarLogCifrado(areaLog);
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setBorder(bordeConTitulo("Log de sysPlanifica() (cifrado con AES-GCM, guardado en " + ARCHIVO_LOG + ")"));

        final JComboBox<Dominio> cmbLector = new JComboBox<>(Dominio.values());
        JButton btnDescifrar = new JButton("Descifrar");
        JButton btnCifrado = new JButton("Ver cifrado");
        estiloBoton(btnDescifrar, new Color(25, 118, 210));
        estiloBoton(btnCifrado, new Color(90, 90, 90));
        btnDescifrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Dominio lector = (Dominio) cmbLector.getSelectedItem();
                if (sys.puedeLeerLog(lector)) {
                    StringBuilder claro = new StringBuilder();
                    for (String linea : log.getLineasClaras()) {
                        claro.append(linea).append("\n");
                    }
                    areaLog.setText(claro.toString());
                } else {
                    JOptionPane.showMessageDialog(areaLog, "Acceso denegado: el dominio " + lector
                            + " no puede leer el log.");
                }
            }
        });
        btnCifrado.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mostrarLogCifrado(areaLog);
            }
        });

        JPanel renglonLector = new JPanel(new FlowLayout(FlowLayout.LEFT));
        renglonLector.setOpaque(false);
        renglonLector.add(new JLabel("Leer el log como:"));
        renglonLector.add(cmbLector);
        renglonLector.add(btnDescifrar);
        renglonLector.add(btnCifrado);

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(FONDO);
        panel.add(scrollMatriz, BorderLayout.NORTH);
        panel.add(scrollLog, BorderLayout.CENTER);
        panel.add(renglonLector, BorderLayout.SOUTH);
        pestanas.addTab("Seguridad", panel);
    }

    private void mostrarLogCifrado(JTextArea area) {
        StringBuilder texto = new StringBuilder();
        for (String linea : log.getLineasCifradas()) {
            texto.append(linea).append("\n");
        }
        area.setText(texto.toString());
        area.setCaretPosition(0);
    }
}
