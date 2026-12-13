package interfaz;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class EstiloCeldas extends DefaultTableCellRenderer {
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean sel, boolean foco, int fila, int col) {
        super.getTableCellRendererComponent(tabla, valor, sel, foco, fila, col);
        setHorizontalAlignment(CENTER);
        setForeground(Color.BLACK);
        setFont(new Font("SansSerif", Font.PLAIN, 13));

        if (col == 0) {
            setBackground(VentanaPrincipal.PALETA[fila % VentanaPrincipal.PALETA.length]);
            setFont(new Font("SansSerif", Font.BOLD, 13));
        } else if (fila % 2 == 0) {
            setBackground(Color.WHITE);
        } else {
            setBackground(VentanaPrincipal.FILA_CLARA);
        }
        return this;
    }
}
