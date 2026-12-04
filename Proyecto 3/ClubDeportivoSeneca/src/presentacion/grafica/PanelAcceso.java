package presentacion.grafica;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import logica.Administrador;
import logica.Empleado;
import logica.Socio;
import logica.Usuario;

public class PanelAcceso extends JPanel implements ActionListener {
    private JTextField tLogin;
    private JPasswordField tPassword;
    private JButton bEntrar;
    private JButton bSalir;
    private JButton bInicializar;
    private VentanaClub ventana;

    public PanelAcceso(VentanaClub ventana) {
        this.ventana = ventana;
        this.setLayout(new BorderLayout(10, 10));
        this.setBackground(Colores.FONDO);
        this.setBorder(BorderFactory.createEmptyBorder(45, 65, 45, 65));
        JLabel titulo = new JLabel("Ingreso al Club Deportivo Séneca");
        titulo.setForeground(Colores.AZUL);
        titulo.setFont(titulo.getFont().deriveFont(26f));
        this.add(titulo, BorderLayout.NORTH);
        JPanel formulario = new JPanel(new GridLayout(4, 1, 10, 12));
        formulario.setOpaque(false);
        this.tLogin = new JTextField();
        this.tPassword = new JPasswordField();
        formulario.add(new JLabel("Usuario")); formulario.add(this.tLogin);
        formulario.add(new JLabel("Contraseña")); formulario.add(this.tPassword);
        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setOpaque(false);
        cuerpo.add(formulario, BorderLayout.NORTH);
        this.add(cuerpo, BorderLayout.CENTER);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.setOpaque(false);
        this.bEntrar = new JButton("Iniciar sesión");
        this.bSalir = new JButton("Cerrar sesión");
        this.bEntrar.addActionListener(this); this.bSalir.addActionListener(this);
        botones.add(this.bEntrar); botones.add(this.bSalir);
        if (this.ventana.getClub().getUsuarios().isEmpty()) {
            this.bInicializar = new JButton("Registrar primer administrador");
            this.bInicializar.addActionListener(this);
            botones.add(this.bInicializar);
        }
        this.add(botones, BorderLayout.SOUTH);
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == this.bInicializar) {
            JTextField tNombre = new JTextField();
            JTextField tId = new JTextField();
            JPanel formulario = new JPanel(new GridLayout(2, 2, 8, 8));
            formulario.add(new JLabel("Nombre:")); formulario.add(tNombre);
            formulario.add(new JLabel("ID:")); formulario.add(tId);
            int r = JOptionPane.showConfirmDialog(this, formulario, "Primer administrador", JOptionPane.OK_CANCEL_OPTION);
            if (r != JOptionPane.OK_OPTION) return;
            try {
                this.ventana.getClub().crearAdministrador(this.tLogin.getText().trim(), new String(this.tPassword.getPassword()), tNombre.getText().trim(), tId.getText().trim());
                this.ventana.getClub().escribirSerializable();
                JOptionPane.showMessageDialog(this, "Administrador creado. Ya puedes ingresar con el usuario y contraseña indicados.");
                this.ventana.mostrarAcceso();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == this.bSalir) {
            this.ventana.cerrarSesion();
        } else if (e.getSource() == this.bEntrar) {
            try {
                Usuario usuario = this.ventana.getClub().iniciarSesion(this.tLogin.getText().trim(), new String(this.tPassword.getPassword()));
                JOptionPane.showMessageDialog(this, "Bienvenido, " + usuario.getNombre());
                if (usuario instanceof Administrador) this.ventana.mostrarAdministrador();
                else if (usuario instanceof Empleado) this.ventana.mostrarEmpleado();
                else if (usuario instanceof Socio) this.ventana.mostrarSocio();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
