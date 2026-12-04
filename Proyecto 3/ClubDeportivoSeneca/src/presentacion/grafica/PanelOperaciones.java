package presentacion.grafica;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import logica.*;

public class PanelOperaciones extends JPanel implements ActionListener {
    private VentanaClub ventana;
    private String rol;
    private JPanel botones;
    private JTextArea resultado;

    public PanelOperaciones(VentanaClub ventana, String rol) {
        this.ventana = ventana;
        this.rol = rol;
        this.setLayout(new BorderLayout(10, 12));
        this.setBackground(Colores.FONDO);
        this.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));
        JLabel titulo = new JLabel("Operaciones · " + rol);
        titulo.setForeground(Colores.AZUL);
        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        this.add(titulo, BorderLayout.NORTH);
        this.botones = new JPanel(new GridLayout(0, 3, 10, 10));
        this.botones.setOpaque(false);
        if (rol.equals("Socio")) {
            crearBoton("Mis equipos"); crearBoton("Mis entrenamientos");
            crearBoton("Mis mensualidades"); crearBoton("Torneos disponibles");
            crearBoton("Inscribirme a torneo"); crearBoton("Retirarme de torneo"); crearBoton("Historial de torneo");
            crearBoton("Consultar inventario");
            crearBoton("Inscribir academia"); crearBoton("Reservar instalación");
            crearBoton("Ver reservas"); crearBoton("Ver productos");
            crearBoton("Comprar tienda"); crearBoton("Comprar cafetería");
        } else if (rol.equals("Empleado")) {
            crearBoton("Mis turnos"); crearBoton("Equipos");
            crearBoton("Torneos disponibles"); crearBoton("Consultar inventario");
            crearBoton("Registrar asistencia"); crearBoton("Evaluar entrenamiento");
            crearBoton("Sugerir producto");
            crearBoton("Solicitar cambio de turno"); crearBoton("Mis solicitudes");
            crearBoton("Ver instalaciones"); crearBoton("Ver productos");
            crearBoton("Comprar tienda"); crearBoton("Comprar cafetería");
        } else {
            crearBoton("Consultar usuarios"); crearBoton("Consultar equipos");
            crearBoton("Consultar torneos"); crearBoton("Inventario");
            crearBoton("Competencias"); crearBoton("Reporte deportivo");
            crearBoton("Reporte ventas"); crearBoton("Crear socio");
            crearBoton("Crear administrador"); crearBoton("Crear entrenador");
            crearBoton("Crear equipo"); crearBoton("Inscribir jugador equipo");
            crearBoton("Crear torneo"); crearBoton("Inscribir a torneo");
            crearBoton("Iniciar torneo"); crearBoton("Finalizar torneo");
            crearBoton("Historial de torneo"); crearBoton("Registrar nivel torneo");
            crearBoton("Liberar cupos preferenciales"); crearBoton("Registrar pago torneo");
            crearBoton("Registrar mensualidad"); crearBoton("Baja de socio");
            crearBoton("Baja de equipo"); crearBoton("Revisar cobertura personal");
            crearBoton("Crear competencia"); crearBoton("Programar partido interno");
            crearBoton("Resultado partido interno"); crearBoton("Registrar estadística futbol");
            crearBoton("Asignar turno"); crearBoton("Crear sesión");
            crearBoton("Convocar equipo"); crearBoton("Registrar asistencia");
            crearBoton("Evaluar entrenamiento");
            crearBoton("Crear instalación"); crearBoton("Ver instalaciones");
            crearBoton("Inscribir academia"); crearBoton("Reservar instalación");
            crearBoton("Ver reservas"); crearBoton("Crear producto");
            crearBoton("Ver productos"); crearBoton("Crear ubicación");
            crearBoton("Cargar inventario"); crearBoton("Mover inventario");
            crearBoton("Reabastecer inventario");
            crearBoton("Comprar tienda"); crearBoton("Comprar cafetería");
            crearBoton("Solicitar cambio de turno"); crearBoton("Mis solicitudes");
            crearBoton("Revisar cambio de turno"); crearBoton("Revisar sugerencia");
            crearBoton("Retirar participante torneo");
            crearBoton("Inscribir equipo competencia");
            crearBoton("Programar partido competencia"); crearBoton("Resultado partido competencia");
            crearBoton("Configurar cupos preferenciales");
            crearBoton("Crear encuentro torneo"); crearBoton("Resultado encuentro torneo");
            crearBoton("Consultar premio torneo"); crearBoton("Generar bono torneo");
            crearBoton("Guardar datos"); crearBoton("Recuperar datos");
        }
        JPanel centro = new JPanel(new BorderLayout(10, 10));
        centro.setOpaque(false);
        JScrollPane desplazamiento = new JScrollPane(this.botones);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.getVerticalScrollBar().setUnitIncrement(20);
        centro.add(desplazamiento, BorderLayout.CENTER);

        JPanel panelResultado = new JPanel(new BorderLayout(5, 5));
        panelResultado.setOpaque(false);
        JLabel lResultado = new JLabel("Resultado de la operación");
        lResultado.setFont(new Font("Arial", Font.BOLD, 15));
        lResultado.setForeground(Colores.AZUL);
        panelResultado.add(lResultado, BorderLayout.NORTH);

        this.resultado = new JTextArea(8, 55);
        this.resultado.setEditable(false);
        this.resultado.setFont(new Font("Monospaced", Font.PLAIN, 13));
        this.resultado.setText("Selecciona una operación. Aquí aparecerá el resultado.\n");
        this.resultado.setLineWrap(true);
        this.resultado.setWrapStyleWord(true);
        JScrollPane desplazarResultado = new JScrollPane(this.resultado);
        panelResultado.add(desplazarResultado, BorderLayout.CENTER);
        centro.add(panelResultado, BorderLayout.SOUTH);
        this.add(centro, BorderLayout.CENTER);
    }

    private void crearBoton(String nombre) {
        JButton boton = new JButton(nombre);
        boton.setBackground(Colores.BLANCO);
        boton.setForeground(Colores.AZUL);
        boton.setFocusPainted(false);
        boton.addActionListener(this);
        this.botones.add(boton);
    }

    private String[] pedir(String titulo, String... campos) {
        JPanel panel = new JPanel(new GridLayout(campos.length, 2, 8, 8));
        JTextField[] textos = new JTextField[campos.length];
        for (int i = 0; i < campos.length; i++) {
            textos[i] = new JTextField(18);
            panel.add(new JLabel(campos[i]));
            panel.add(textos[i]);
        }
        int respuesta = JOptionPane.showConfirmDialog(this, panel, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) return null;
        String[] valores = new String[campos.length];
        for (int i = 0; i < campos.length; i++) valores[i] = textos[i].getText().trim();
        return valores;
    }
    private String texto(String titulo, String campo) {
        String[] datos = pedir(titulo, campo);
        if (datos == null) return null;
        return datos[0];
    }
    private DeporteConjunto crearDeporte(String nombre) throws Exception {
        if (nombre.equalsIgnoreCase("Futbol")) return new Futbol();
        if (nombre.equalsIgnoreCase("Baloncesto")) return new Baloncesto();
        if (nombre.equalsIgnoreCase("Voleibol")) return new Voleibol();
        throw new Exception("Deporte inválido: Futbol, Baloncesto o Voleibol");
    }
    private ParticipanteTorneo participante(String tipo, String id) throws Exception {
        ClubDeportivoSeneca club = this.ventana.getClub();
        if (tipo.equalsIgnoreCase("Socio")) return club.getSocio(id);
        if (tipo.equalsIgnoreCase("Equipo")) return club.getEquipo(id);
        if (tipo.equalsIgnoreCase("Empleado")) return club.getEmpleado(id);
        throw new Exception("Tipo de participante inválido: Socio, Equipo o Empleado");
    }
    private String socioActual() throws Exception {
        if (!(this.ventana.getClub().getUsuarioActual() instanceof Socio))
            throw new Exception("La sesión no es de un socio");
        return ((Socio) this.ventana.getClub().getUsuarioActual()).getIdSocio();
    }
    private String empleadoActual() throws Exception {
        if (!(this.ventana.getClub().getUsuarioActual() instanceof Empleado))
            throw new Exception("La sesión no es de un empleado");
        return ((Empleado) this.ventana.getClub().getUsuarioActual()).getIdEmpleado();
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        String op = ((JButton)e.getSource()).getText();
        ClubDeportivoSeneca c = this.ventana.getClub();
        String respuesta = "";
        String[] v;
        try {
            if (op.equals("Mis equipos")) respuesta = c.consultarEquiposSocio(socioActual());
            else if (op.equals("Mis entrenamientos")) respuesta = c.consultarEntrenamientos(socioActual());
            else if (op.equals("Mis mensualidades")) respuesta = c.consultarMensualidades(socioActual());
            else if (op.equals("Mis turnos")) respuesta = c.consultarTurnos(empleadoActual());
            else if (op.equals("Equipos") || op.equals("Consultar equipos")) respuesta = c.consultarEquipos();
            else if (op.equals("Consultar usuarios")) respuesta = c.consultarUsuarios();
            else if (op.equals("Torneos disponibles") || op.equals("Consultar torneos")) respuesta = c.consultarTorneos();
            else if (op.equals("Inventario") || op.equals("Consultar inventario")) respuesta = c.consultarInventario();
            else if (op.equals("Competencias")) respuesta = c.consultarCompetencias();
            else if (op.equals("Reporte deportivo")) respuesta = c.generarReporteDeportivo();
            else if (op.equals("Reporte ventas")) respuesta = c.generarReporteVentas();
            else if (op.equals("Revisar cobertura personal")) respuesta = "¿Cobertura de personal adecuada? " + c.cumpleMinimoPersonal();
            else if (op.equals("Crear socio")) {
                v = pedir(op, "Login", "Contraseña", "Nombre", "ID de socio", "Nacimiento (AAAA-MM-DD)");
                if (v == null) return;
                c.crearSocio(v[0], v[1], v[2], v[3], Date.valueOf(v[4]));
                respuesta = "Socio creado correctamente.";
            } else if (op.equals("Crear administrador")) {
                v = pedir(op, "Login", "Contraseña", "Nombre", "ID de administrador");
                if (v == null) return;
                c.crearAdministrador(v[0], v[1], v[2], v[3]); respuesta = "Administrador creado correctamente.";
            } else if (op.equals("Crear entrenador")) {
                v = pedir(op, "Login", "Contraseña", "Nombre", "ID empleado", "Código", "Especialidad");
                if (v == null) return;
                c.crearEntrenador(v[0], v[1], v[2], v[3], v[4], v[5]); respuesta = "Entrenador creado.";
            } else if (op.equals("Crear equipo")) {
                v = pedir(op, "Nombre", "Cupo", "Deporte (Futbol/Baloncesto/Voleibol)", "Categoría (Sub13/Sub15/Sub17/Mayores)");
                if (v == null) return;
                c.crearEquipo(v[0], Integer.parseInt(v[1]), this.crearDeporte(v[2]), v[3]);
                respuesta = "Equipo creado correctamente.";
            } else if (op.equals("Inscribir jugador equipo")) {
                v = pedir(op, "ID socio", "Nombre del equipo", "Posición", "Número de camiseta");
                if (v == null) return;
                c.inscribirJugadorEquipo(v[0], v[1], v[2], Integer.parseInt(v[3]));
                respuesta = "Jugador inscrito.";
            } else if (op.equals("Crear torneo")) {
                v = pedir(op, "ID", "Nombre", "Nivel", "Cupos", "Fecha AAAA-MM-DD", "Tipo (Recreativo/Competitivo)", "Formato (Liga/ASCUN)", "Deporte de equipo (o vacío)", "Disciplina individual (o vacío)", "Valor");
                if (v == null) return;
                DeporteConjunto deporte = null;
                DisciplinaIndividual disciplina = null;
                if (!v[7].isEmpty()) {
                    deporte = this.crearDeporte(v[7]);
                }
                if (!v[8].isEmpty()) disciplina = c.getDisciplina(v[8]);
                c.crearTorneo(v[0], v[1], v[2], Integer.parseInt(v[3]), Date.valueOf(v[4]), v[5], v[6], deporte, disciplina, Double.parseDouble(v[9]));
                respuesta = "Torneo creado correctamente.";
            } else if (op.equals("Inscribir a torneo") || op.equals("Inscribirme a torneo")) {
                v = pedir(op, "ID torneo", "Tipo (Socio/Equipo/Empleado)", "ID socio o nombre equipo o ID empleado", "Preferencial (si/no)");
                if (v == null) return;
                if (op.equals("Inscribirme a torneo")) { v[1] = "Socio"; v[2] = socioActual(); }
                c.inscribirParticipanteTorneo(v[0], participante(v[1], v[2]), v[3].equalsIgnoreCase("si"));
                respuesta = "Inscripción registrada.";
            } else if (op.equals("Iniciar torneo") || op.equals("Finalizar torneo") || op.equals("Historial de torneo") || op.equals("Liberar cupos preferenciales")) {
                String id = texto(op, "ID torneo");
                if (id == null) return;
                if (op.equals("Iniciar torneo")) { c.iniciarTorneo(id); respuesta = "Torneo iniciado."; }
                else if (op.equals("Finalizar torneo")) { c.finalizarTorneo(id); respuesta = "Torneo finalizado."; }
                else if (op.equals("Historial de torneo")) respuesta = c.consultarHistorialTorneo(id);
                else { c.liberarCuposPreferencialesTorneo(id); respuesta = "Cupos liberados."; }
            } else if (op.equals("Registrar nivel torneo")) {
                v = pedir(op, "ID torneo", "Tipo (Socio/Equipo/Empleado)", "ID participante", "Nivel validado");
                if (v == null) return;
                c.registrarNivelTorneo(v[0], participante(v[1], v[2]), v[3]);
                respuesta = "Nivel verificado registrado.";
            } else if (op.equals("Registrar pago torneo")) {
                v = pedir(op, "ID torneo", "Tipo (Socio/Equipo)", "ID participante", "Valor");
                if (v == null) return;
                c.registrarPagoTorneo(v[0], participante(v[1], v[2]), Double.parseDouble(v[3]));
                respuesta = "Pago registrado.";
            } else if (op.equals("Registrar mensualidad")) {
                v = pedir(op, "ID socio", "Mes", "Valor", "Fecha AAAA-MM-DD");
                if (v == null) return;
                c.registrarMensualidad(v[0], v[1], Double.parseDouble(v[2]), Date.valueOf(v[3]));
                respuesta = "Mensualidad registrada.";
            } else if (op.equals("Baja de socio") || op.equals("Baja de equipo")) {
                String id = texto(op, op.equals("Baja de socio") ? "ID socio" : "Nombre del equipo");
                if (id == null) return;
                int r = JOptionPane.showConfirmDialog(this, "¿Confirmas esta operación?", op, JOptionPane.YES_NO_OPTION);
                if (r != JOptionPane.YES_OPTION) return;
                if (op.equals("Baja de socio")) c.darBajaSocio(id);
                else c.darBajaEquipo(id);
                respuesta = "Baja procesada.";
            } else if (op.equals("Guardar datos")) {
                c.escribirSerializable(); c.escribirUsuarios(); respuesta = "Datos guardados.";
            } else if (op.equals("Recuperar datos")) {
                int confirmar = JOptionPane.showConfirmDialog(this, "Esto reemplaza el estado actual con los datos guardados. ¿Continuar?", "Recuperar", JOptionPane.YES_NO_OPTION);
                if (confirmar != JOptionPane.YES_OPTION) return;
                c.leerSerializable(); respuesta = "Datos recuperados.";
            } else if (op.equals("Sugerir producto")) {
                String descripcion = texto(op, "Descripción del producto");
                if (descripcion == null) return;
                c.sugerirProducto(empleadoActual(), descripcion);
                respuesta = "Sugerencia registrada.";
            } else if (op.equals("Crear competencia")) {
                v = pedir(op, "Nombre", "Entidad", "Temporada", "Deporte (Futbol/Baloncesto/Voleibol)", "Categoría", "Formato (Liga/ASCUN)");
                if (v == null) return;
                c.crearCompetencia(v[0], v[1], v[2], crearDeporte(v[3]), v[4], v[5]);
                respuesta = "Competencia creada.";
            } else if (op.equals("Programar partido interno")) {
                v = pedir(op, "Fecha AAAA-MM-DD", "Equipo local", "Equipo visitante");
                if (v == null) return;
                c.programarPartidoInterno(Date.valueOf(v[0]), v[1], v[2]);
                respuesta = "Partido programado correctamente.";
            } else if (op.equals("Resultado partido interno")) {
                v = pedir(op, "Número de partido (comienza en 1)", "Marcador (ej. 2-1)");
                if (v == null) return;
                PartidoInterno partido = c.getPartidosInternos().get(Integer.parseInt(v[0]) - 1);
                c.registrarResultadoInterno(partido, v[1]); respuesta = "Resultado registrado.";
            } else if (op.equals("Registrar estadística futbol")) {
                v = pedir(op, "Número de partido interno", "ID socio", "Goles", "Asistencias", "Amarillas", "Rojas");
                if (v == null) return;
                PartidoInterno partido = c.getPartidosInternos().get(Integer.parseInt(v[0]) - 1);
                c.registrarEstadisticaFutbol(partido, c.getSocio(v[1]), Integer.parseInt(v[2]), Integer.parseInt(v[3]), Integer.parseInt(v[4]), Integer.parseInt(v[5]));
                respuesta = "Estadística registrada.";
            } else if (op.equals("Asignar turno")) {
                v = pedir(op, "ID empleado", "Día de la semana", "Inicio HH:MM:SS", "Final HH:MM:SS");
                if (v == null) return;
                c.asignarTurno(v[0], v[1], java.sql.Time.valueOf(v[2]), java.sql.Time.valueOf(v[3]));
                respuesta = "Turno asignado.";
            } else if (op.equals("Crear sesión")) {
                v = pedir(op, "Fecha AAAA-MM-DD", "Hora HH:MM:SS", "Duración (min)", "ID entrenador", "ID instalación", "Equipo (vacío si individual)", "Disciplina (vacío si equipo)");
                if (v == null) return;
                Equipo equipo = v[5].isEmpty() ? null : c.getEquipo(v[5]);
                DisciplinaIndividual disciplina = v[6].isEmpty() ? null : c.getDisciplina(v[6]);
                c.crearSesion(Date.valueOf(v[0]), java.sql.Time.valueOf(v[1]), Integer.parseInt(v[2]), v[3], v[4], equipo, disciplina);
                respuesta = "Sesión creada.";
            } else if (op.equals("Convocar equipo")) {
                v = pedir(op, "Número de sesión (comienza en 1)", "Nombre del equipo");
                if (v == null) return;
                c.convocarEquipo(c.getSesiones().get(Integer.parseInt(v[0])-1), c.getEquipo(v[1]));
                respuesta = "Equipo convocado.";
            } else if (op.equals("Registrar asistencia")) {
                v = pedir(op, "Número de sesión (comienza en 1)", "ID socio", "Estado (Asistio/Falto/Tarde)");
                if (v == null) return;
                c.registrarAsistencia(c.getSesiones().get(Integer.parseInt(v[0])-1), v[1], v[2]);
                respuesta = "Asistencia registrada.";
            } else if (op.equals("Evaluar entrenamiento")) {
                v = pedir(op, "Número de sesión (comienza en 1)", "ID socio", "Nota", "Comentario");
                if (v == null) return;
                c.registrarEvaluacion(c.getSesiones().get(Integer.parseInt(v[0])-1), v[1], Double.parseDouble(v[2]), v[3]);
                respuesta = "Evaluación registrada.";
            }
            else if (OperacionesAdicionales.esAdicional(op)) {
                respuesta = new OperacionesAdicionales(this.ventana).ejecutar(op);
                if (respuesta == null) return;
            }
            // Guardar automaticamente despues de cada operacion completada.
            // Las consultas tambien son seguras: simplemente conservan el estado actual.
            // Recuperar datos ya lee el archivo existente y no necesita volver a escribirlo.
            if (!op.equals("Recuperar datos")) {
                c.escribirSerializable();
            }
            if (respuesta == null || respuesta.trim().isEmpty()) {
                respuesta = "La operación no devolvió información.";
            }
            this.resultado.setText(op + "\n\n" + respuesta);
            this.resultado.setCaretPosition(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
