package presentacion.grafica;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelRol extends JPanel {
    public PanelRol(String nombre, String[] operaciones) {
        this.setLayout(new BorderLayout(12, 12));
        this.setBackground(Colores.FONDO);
        this.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        JLabel titulo = new JLabel("Panel " + nombre);
        titulo.setFont(titulo.getFont().deriveFont(24f));
        titulo.setForeground(Colores.AZUL);
        this.add(titulo, BorderLayout.NORTH);
        JPanel botones = new JPanel(new GridLayout(0, 2, 12, 12));
        botones.setBackground(Colores.FONDO);
        for (String operacion : operaciones) {
            JButton boton = new JButton(operacion);
            boton.setEnabled(false);
            boton.setToolTipText("Pendiente: conectar con logica de dominio");
            botones.add(boton);
        }
        this.add(botones, BorderLayout.CENTER);
        this.add(new JLabel("Los botones estan desactivados hasta implementar y probar sus operaciones"), BorderLayout.SOUTH);
    }
}
