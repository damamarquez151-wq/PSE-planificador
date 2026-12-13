package interfaz;

import modelo.Estado;
import planificador.ControlEjecucion;
import planificador.EstadoPlanificador;
import planificador.Tablero;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class PanelTiempoReal extends JPanel {
    private final ControlEjecucion control;
    private final JLabel lblEstado = new JLabel("Preparando...");
    private final JButton btnPausa = new JButton("Pausar");
    private final JButton btnPaso = new JButton("Paso a paso");
    private final JButton btnDetener = new JButton("Detener");
    private final JSlider velocidad = new JSlider(0, 800, 150);

    private final DefaultTableModel modeloCola = new DefaultTableModel(
            new String[]{"Orden", "Proceso", "Casilla (prioridad)", "Falta (ticks)"}, 0);
    private final DefaultTableModel modeloProcesos = new DefaultTableModel(
            new String[]{"Proceso", "Estado", "Casilla", "Falta", "Dominio"}, 0);
    private final JTextArea areaTransiciones = new JTextArea();
    private final TableroPanel tableroPanel;
    private final List<Integer> indicesCola = new ArrayList<>();

    public PanelTiempoReal(ControlEjecucion control, Tablero tablero) {
        this.control = control;
        this.tableroPanel = new TableroPanel(tablero);
        setLayout(new BorderLayout(6, 6));
        setBackground(VentanaPrincipal.FONDO);

        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblEstado.setForeground(VentanaPrincipal.AZUL);
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controles.setOpaque(false);
        controles.add(btnPausa);
        controles.add(btnPaso);
        controles.add(btnDetener);
        controles.add(new JLabel("Velocidad: rápido"));
        velocidad.setPreferredSize(new Dimension(160, 24));
        velocidad.setOpaque(false);
        controles.add(velocidad);
        controles.add(new JLabel("lento"));
        controles.add(lblEstado);
        estilo(btnPausa, new Color(239, 108, 0));
        estilo(btnPaso, new Color(25, 118, 210));
        estilo(btnDetener, new Color(198, 40, 40));

        btnPausa.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (PanelTiempoReal.this.control.isPausado()) {
                    PanelTiempoReal.this.control.reanudar();
                    btnPausa.setText("Pausar");
                } else {
                    PanelTiempoReal.this.control.pausar();
                    btnPausa.setText("Reanudar");
                }
            }
        });
        btnPaso.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PanelTiempoReal.this.control.paso();
                btnPausa.setText("Reanudar");
            }
        });
        btnDetener.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PanelTiempoReal.this.control.detener();
            }
        });
        control.setRetardoMs(velocidad.getValue());
        velocidad.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                PanelTiempoReal.this.control.setRetardoMs(velocidad.getValue());
            }
        });

        JTable tablaCola = new JTable(modeloCola);
        configurar(tablaCola);
        tablaCola.setDefaultRenderer(Object.class, new EstiloCeldas() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int fila, int col) {
                Component c = super.getTableCellRendererComponent(t, v, s, f, fila, col);
                if (col == 0) {
                    c.setBackground(fila % 2 == 0 ? Color.WHITE : VentanaPrincipal.FILA_CLARA);
                    c.setFont(new Font("SansSerif", Font.PLAIN, 13));
                } else if (col == 1 && fila < indicesCola.size()) {
                    c.setBackground(VentanaPrincipal.PALETA[indicesCola.get(fila) % VentanaPrincipal.PALETA.length]);
                    c.setFont(new Font("SansSerif", Font.BOLD, 13));
                }
                return c;
            }
        });
        JScrollPane scrollCola = new JScrollPane(tablaCola);
        scrollCola.setBorder(titulo("Cola de listos (orden de la siguiente ronda)"));

        JTable tablaProcesos = new JTable(modeloProcesos);
        configurar(tablaProcesos);
        JScrollPane scrollProcesos = new JScrollPane(tablaProcesos);
        scrollProcesos.setBorder(titulo("Procesos y sus estados"));

        JPanel izquierda = new JPanel(new GridLayout(2, 1, 6, 6));
        izquierda.setOpaque(false);
        izquierda.add(scrollCola);
        izquierda.add(scrollProcesos);

        areaTransiciones.setEditable(false);
        areaTransiciones.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollTrans = new JScrollPane(areaTransiciones);
        scrollTrans.setBorder(titulo("Transiciones de estado"));
        scrollTrans.setPreferredSize(new Dimension(100, 110));

        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setOpaque(false);
        derecha.setBorder(titulo("Tablero"));
        derecha.add(tableroPanel, BorderLayout.CENTER);

        add(controles, BorderLayout.NORTH);
        add(izquierda, BorderLayout.CENTER);
        add(derecha, BorderLayout.EAST);
        add(scrollTrans, BorderLayout.SOUTH);
    }

    private void estilo(JButton b, Color c) {
        b.setBackground(c);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
    }

    private void configurar(JTable t) {
        t.setDefaultRenderer(Object.class, new EstiloCeldas());
        t.setRowHeight(24);
        t.setGridColor(new Color(190, 205, 225));
        t.getTableHeader().setBackground(VentanaPrincipal.AZUL);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        t.setEnabled(false);
    }

    private javax.swing.border.TitledBorder titulo(String texto) {
        javax.swing.border.TitledBorder b = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(VentanaPrincipal.AZUL), texto);
        b.setTitleColor(VentanaPrincipal.AZUL);
        b.setTitleFont(new Font("SansSerif", Font.BOLD, 13));
        return b;
    }

    public void actualizar(EstadoPlanificador e) {
        lblEstado.setText("   Tick " + e.tiempo + "  |  Ronda " + e.ronda + "  |  CPU: " + e.enEjecucion);

        modeloCola.setRowCount(0);
        indicesCola.clear();
        int orden = 1;
        for (EstadoPlanificador.VistaProceso p : e.colaListos) {
            modeloCola.addRow(new Object[]{orden++, p.nombre, p.casilla, p.pendiente});
            indicesCola.add(p.indice);
        }

        modeloProcesos.setRowCount(0);
        for (EstadoPlanificador.VistaProceso p : e.procesos) {
            modeloProcesos.addRow(new Object[]{p.nombre, p.rechazado ? "Rechazado" : textoEstado(p.estado), p.casilla, p.pendiente, p.dominio});
        }

        tableroPanel.actualizar(e.procesos);

        if (e.evento != null) {
            areaTransiciones.append(e.evento + "\n");
            areaTransiciones.setCaretPosition(areaTransiciones.getDocument().getLength());
        }
    }

    private String textoEstado(Estado estado) {
        switch (estado) {
            case NUEVO: return "Nuevo";
            case LISTO: return "Listo";
            case EJECUCION: return "Ejecución";
            case BLOQUEADO: return "Bloqueado (E/S)";
            default: return "Terminado";
        }
    }

    public void terminar(String mensaje) {
        btnPausa.setEnabled(false);
        btnPaso.setEnabled(false);
        btnDetener.setEnabled(false);
        areaTransiciones.append(mensaje + "\n");
        areaTransiciones.setCaretPosition(areaTransiciones.getDocument().getLength());
    }
}
