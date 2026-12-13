package interfaz;

import modelo.Estado;
import planificador.EstadoPlanificador;
import planificador.Tablero;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TableroPanel extends JPanel {
    private int celda = 40;
    private final Tablero tablero;
    private List<EstadoPlanificador.VistaProceso> procesos = new ArrayList<>();

    public TableroPanel(Tablero tablero) {
        this.tablero = tablero;
        setPreferredSize(new Dimension(420, 480));
        setBackground(Color.WHITE);
    }

    public void actualizar(List<EstadoPlanificador.VistaProceso> procesos) {
        this.procesos = procesos;
        repaint();
    }

    private Point centro(int casilla) {
        if (casilla <= 0) return new Point(10 + 30, 10 + celda * 10 + 28);
        int fila = (casilla - 1) / 10;
        int col = (fila % 2 == 0) ? (casilla - 1) % 10 : 9 - (casilla - 1) % 10;
        return new Point(10 + col * celda + celda / 2, 10 + (9 - fila) * celda + celda / 2);
    }

    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        celda = Math.max(20, Math.min((getWidth() - 20) / 10, (getHeight() - 70) / 10));
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int c = 1; c <= 100; c++) {
            Point p = centro(c);
            g.setColor(c % 2 == 0 ? new Color(232, 240, 250) : new Color(214, 228, 245));
            g.fillRect(p.x - celda / 2, p.y - celda / 2, celda, celda);
            g.setColor(new Color(170, 185, 205));
            g.drawRect(p.x - celda / 2, p.y - celda / 2, celda, celda);
            g.setColor(Color.GRAY);
            g.drawString(String.valueOf(c), p.x - celda / 2 + 3, p.y - celda / 2 + 12);
        }

        Point s = centro(0);
        g.setColor(new Color(255, 243, 205));
        g.fillRect(10, 10 + celda * 10 + 6, 130, 44);
        g.setColor(new Color(170, 185, 205));
        g.drawRect(10, 10 + celda * 10 + 6, 130, 44);
        g.setColor(Color.DARK_GRAY);
        g.drawString("Salida (casilla 0)", 14, 10 + celda * 10 + 18);

        g.setStroke(new BasicStroke(3f));
        for (int c = 1; c < tablero.getTope(); c++) {
            int destino = tablero.destinoDe(c);
            if (destino == c) continue;
            Point a = centro(c);
            Point b = centro(destino);
            g.setColor(destino > c ? new Color(46, 160, 67, 170) : new Color(210, 50, 50, 170));
            g.drawLine(a.x, a.y, b.x, b.y);
        }
        g.setStroke(new BasicStroke(1f));

        int[] enCasilla = new int[101];
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        for (EstadoPlanificador.VistaProceso p : procesos) {
            if (p.estado == Estado.NUEVO || p.estado == Estado.TERMINADO) continue;
            Point c = centro(p.casilla);
            int k = enCasilla[Math.min(p.casilla, 100)]++;
            int d = Math.max(16, celda / 2);
            int x = c.x - d / 2 + (k % 2) * (d / 2) - (p.casilla == 0 ? 0 : d / 4) + (p.casilla == 0 ? k * (d + 4) : 0);
            int y = c.y - d / 2 + (k / 2) * (d / 2);
            g.setColor(VentanaPrincipal.PALETA[p.indice % VentanaPrincipal.PALETA.length]);
            g.fillOval(x, y, d, d);
            g.setColor(p.estado == Estado.EJECUCION ? Color.RED : (p.estado == Estado.BLOQUEADO ? Color.GRAY : Color.BLACK));
            g.setStroke(new BasicStroke(p.estado == Estado.EJECUCION ? 3f : 1f));
            g.drawOval(x, y, d, d);
            g.setStroke(new BasicStroke(1f));
            g.setColor(Color.BLACK);
            g.drawString(p.nombre, x + d / 2 - g.getFontMetrics().stringWidth(p.nombre) / 2, y + d / 2 + 4);
        }
    }
}
