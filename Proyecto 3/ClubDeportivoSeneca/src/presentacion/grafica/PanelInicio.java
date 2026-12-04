package presentacion.grafica;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import logica.ClubDeportivoSeneca;

public class PanelInicio extends JPanel {
    public PanelInicio(ClubDeportivoSeneca club) {
        this.setLayout(new BorderLayout(15, 15));
        this.setBackground(Colores.FONDO);
        this.setBorder(BorderFactory.createEmptyBorder(35, 35, 35, 35));
        JLabel titulo = new JLabel("Bienvenido al Club Deportivo Séneca");
        titulo.setFont(new Font("Arial", Font.BOLD, 28));
        titulo.setForeground(Colores.AZUL);
        this.add(titulo, BorderLayout.NORTH);
        JPanel tarjetas = new JPanel(new GridLayout(2, 2, 15, 15));
        tarjetas.setOpaque(false);
        tarjetas.add(this.tarjeta("Socios registrados", club.getSocios().size()));
        tarjetas.add(this.tarjeta("Equipos", club.getEquipos().size()));
        tarjetas.add(this.tarjeta("Torneos", club.getTorneos().size()));
        tarjetas.add(this.tarjeta("Ventas", club.getVentas().size()));
        this.add(tarjetas, BorderLayout.CENTER);
        this.add(new JLabel("Los indicadores se calculan con los registros del sistema."), BorderLayout.SOUTH);
    }
    private JPanel tarjeta(String texto, int numero) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Colores.BLANCO);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new java.awt.Color(218, 227, 235)), BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        JLabel titulo = new JLabel(texto, SwingConstants.CENTER);
        JLabel valor = new JLabel(String.valueOf(numero), SwingConstants.CENTER);
        titulo.setForeground(Colores.TEXTO);
        valor.setForeground(Colores.AZUL);
        valor.setFont(new Font("Arial", Font.BOLD, 48));
        panel.add(titulo, BorderLayout.NORTH);
        panel.add(valor, BorderLayout.CENTER);
        return panel;
    }
}
