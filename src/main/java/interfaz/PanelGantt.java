package interfaz;

import modelo.BloqueGantt;
import modelo.Resultado;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PanelGantt extends JPanel {
    private static final int ANCHO = 60;
    private final String[] etiquetas;
    private final int[] colores;
    private final int[] inicios;
    private final int[] fines;

    public PanelGantt(Resultado resultado) {
        List<BloqueGantt> bloques = resultado.getBloques();
        int n = bloques.size();
        etiquetas = new String[n];
        colores = new int[n];
        inicios = new int[n];
        fines = new int[n];
        for (int i = 0; i < n; i++) {
            BloqueGantt b = bloques.get(i);
            etiquetas[i] = b.esOcio() ? "--" : b.getProceso().getNombre();
            colores[i] = b.esOcio() ? -1 : b.getProceso().getIndice();
            inicios[i] = b.getInicio();
            fines[i] = b.getFin();
        }
        setPreferredSize(new Dimension(30 + n * ANCHO, 80));
        setBackground(Color.WHITE);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));

        for (int i = 0; i < etiquetas.length; i++) {
            int x = 15 + i * ANCHO;
            g.setColor(colores[i] == -1 ? Color.LIGHT_GRAY : VentanaPrincipal.PALETA[colores[i] % VentanaPrincipal.PALETA.length]);
            g.fillRect(x, 10, ANCHO, 40);
            g.setColor(Color.BLACK);
            g.drawRect(x, 10, ANCHO, 40);

            int anchoTexto = g.getFontMetrics().stringWidth(etiquetas[i]);
            g.drawString(etiquetas[i], x + (ANCHO - anchoTexto) / 2, 35);
            g.drawString(String.valueOf(inicios[i]), x - 3, 68);
        }

        if (etiquetas.length > 0) {
            int xFin = 15 + etiquetas.length * ANCHO;
            g.drawString(String.valueOf(fines[etiquetas.length - 1]), xFin - 3, 68);
        }
    }
}
