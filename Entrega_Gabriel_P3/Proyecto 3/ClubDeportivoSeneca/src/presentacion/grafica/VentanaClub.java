package presentacion.grafica;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import logica.Administrador;
import logica.Empleado;
import logica.Socio;
import logica.Usuario;
import logica.ClubDeportivoSeneca;
import presentacion.visualizaciones.PanelGraficas;

public class VentanaClub extends JFrame {
    private ClubDeportivoSeneca club;
    private PanelMenu pMenu;
    private JPanel pContenido;

    public VentanaClub(ClubDeportivoSeneca club) {
        this.club = club;
        this.setTitle("Club Deportivo Séneca | Gestión deportiva");
        this.setLayout(new BorderLayout());
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setMinimumSize(new Dimension(980, 650));
        this.setSize(1250, 770);
        this.setLocationRelativeTo(null);
        this.pMenu = new PanelMenu(this);
        this.add(this.pMenu, BorderLayout.WEST);
        this.mostrarInicio();
        this.setVisible(true);
    }

    public ClubDeportivoSeneca getClub() { return this.club; }

    private void cambiarPanel(JPanel panel) {
        if (this.pContenido != null) this.remove(this.pContenido);
        this.pContenido = panel;
        this.add(this.pContenido, BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }

    public void mostrarInicio() { this.cambiarPanel(new PanelInicio(this.club)); }
    public void mostrarAcceso() { this.cambiarPanel(new PanelAcceso(this)); }

    public void mostrarSocio() {
        if (this.validarRol("Socio")) this.cambiarPanel(new PanelOperaciones(this, "Socio"));
    }
    public void mostrarEmpleado() {
        if (this.validarRol("Empleado")) this.cambiarPanel(new PanelOperaciones(this, "Empleado"));
    }
    public void mostrarAdministrador() {
        if (this.validarRol("Administrador")) this.cambiarPanel(new PanelOperaciones(this, "Administrador"));
    }
    public void mostrarGraficas() { this.cambiarPanel(new PanelGraficas(this.club)); }

    private boolean validarRol(String rol) {
        Usuario usuario = this.club.getUsuarioActual();
        if (usuario == null) {
            JOptionPane.showMessageDialog(this, "Primero debes iniciar sesión.");
            this.mostrarAcceso();
            return false;
        }
        if (rol.equals("Socio") && usuario instanceof Socio) return true;
        if (rol.equals("Empleado") && usuario instanceof Empleado) return true;
        if (rol.equals("Administrador") && usuario instanceof Administrador) return true;
        JOptionPane.showMessageDialog(this, "Tu usuario no tiene el rol solicitado.");
        return false;
    }
    public void cerrarSesion() {
        this.club.cerrarSesion();
        this.mostrarInicio();
    }
}
