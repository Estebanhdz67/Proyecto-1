
package presentacion.grafica;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PanelMenu extends JPanel implements ActionListener {

    private VentanaClub ventana;

    private JButton bInicio;
    private JButton bAcceso;
    private JButton bSocio;
    private JButton bEmpleado;
    private JButton bAdministrador;
    private JButton bGraficas;

    public PanelMenu(VentanaClub ventana) {

        this.ventana = ventana;

        this.setLayout(new BorderLayout());
        this.setBackground(Colores.AZUL);
        this.setPreferredSize(new Dimension(245, 700));
        this.setBorder(BorderFactory.createEmptyBorder(22, 12, 22, 12));

        JLabel titulo = new JLabel("CLUB SÉNECA", SwingConstants.CENTER);
        titulo.setForeground(Colores.BLANCO);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        this.add(titulo, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(9, 1, 0, 10));
        botones.setOpaque(false);

        this.bInicio = this.crearBoton("Inicio");
        this.bAcceso = this.crearBoton("Acceso / salir");
        this.bSocio = this.crearBoton("Socio / Jugador");
        this.bEmpleado = this.crearBoton("Empleado");
        this.bAdministrador = this.crearBoton("Administrador");
        this.bGraficas = this.crearBoton("Gráficas");

        botones.add(this.bInicio);
        botones.add(this.bAcceso);
        botones.add(this.bSocio);
        botones.add(this.bEmpleado);
        botones.add(this.bAdministrador);
        botones.add(this.bGraficas);

        this.add(botones, BorderLayout.CENTER);

        JLabel aviso = new JLabel("Club Deportivo Séneca", SwingConstants.CENTER);
        aviso.setForeground(Colores.BLANCO);

        this.add(aviso, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto) {

        JButton boton = new JButton(texto);

        boton.setBackground(Colores.BLANCO);
        boton.setForeground(Colores.AZUL);
        boton.setFont(new Font("Arial", Font.BOLD, 15));

        boton.setOpaque(true);
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(true);
        boton.setBorder(BorderFactory.createLineBorder(Colores.AZUL_CLARO));

        boton.addActionListener(this);

        return boton;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == this.bInicio) {
            this.ventana.mostrarInicio();

        } else if (e.getSource() == this.bAcceso) {
            this.ventana.mostrarAcceso();

        } else if (e.getSource() == this.bSocio) {
            this.ventana.mostrarSocio();

        } else if (e.getSource() == this.bEmpleado) {
            this.ventana.mostrarEmpleado();

        } else if (e.getSource() == this.bAdministrador) {
            this.ventana.mostrarAdministrador();

        } else if (e.getSource() == this.bGraficas) {
            this.ventana.mostrarGraficas();
        }
    }
}

