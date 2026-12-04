package presentacion.grafica;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import logica.*;

public class PanelGraficas extends JPanel implements ActionListener {
    private ClubDeportivoSeneca club;
    private JComboBox<String> cEquipo;
    private JTextField tFecha;
    private JButton bActualizar;
    private PanelGraficaPastel pPastel;
    private PanelGraficaBarras pBarras;
    private PanelGraficaLineas pLineas;
    private PanelGraficaComplementaria pComplementaria;

    public PanelGraficas(ClubDeportivoSeneca club) {
        this.club = club;
        this.setLayout(new BorderLayout(10, 12));
        this.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        this.setBackground(Colores.FONDO);
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Equipo:"));
        this.cEquipo = new JComboBox<String>();
        this.cEquipo.addItem("Todos");
        for (Equipo equipo : club.getEquipos().values()) this.cEquipo.addItem(equipo.getNombre());
        filtros.add(this.cEquipo);
        filtros.add(new JLabel("Inicio ingresos (AAAA-MM-DD):"));
        this.tFecha = new JTextField(11);
        this.tFecha.setText(new Date(System.currentTimeMillis()).toString());
        filtros.add(this.tFecha);
        this.bActualizar = new JButton("Actualizar gráficas");
        this.bActualizar.addActionListener(this);
        filtros.add(this.bActualizar);
        this.add(filtros, BorderLayout.NORTH);
        JTabbedPane pestanas = new JTabbedPane();
        this.pPastel = new PanelGraficaPastel();
        this.pBarras = new PanelGraficaBarras();
        this.pLineas = new PanelGraficaLineas();
        this.pComplementaria = new PanelGraficaComplementaria();
        pestanas.addTab("Resultados", this.pPastel);
        pestanas.addTab("Ingresos netos", this.pBarras);
        pestanas.addTab("Asistencia", this.pLineas);
        pestanas.addTab("Torneos", this.pComplementaria);
        this.add(pestanas, BorderLayout.CENTER);
        this.actualizarGraficas();
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == this.bActualizar) {
            try { this.actualizarGraficas(); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Filtros", JOptionPane.ERROR_MESSAGE); }
        }
    }
    private void actualizarGraficas() {
        String nombre = (String)this.cEquipo.getSelectedItem();
        int victorias = 0, derrotas = 0, empates = 0;
        for (PartidoInterno partido : this.club.getPartidosInternos()) {
            if (partido.getMarcador() == null) continue;
            if (!nombre.equals("Todos") && !partido.getLocal().getNombre().equals(nombre)
                    && !partido.getVisitante().getNombre().equals(nombre)) continue;
            int[] marcador = leerMarcador(partido.getMarcador());
            if (marcador == null) continue;
            boolean local = nombre.equals("Todos") || partido.getLocal().getNombre().equals(nombre);
            if (marcador[0] == marcador[1]) empates++;
            else if ((marcador[0] > marcador[1]) == local) victorias++;
            else derrotas++;
        }
        for (PartidoCompetencia partido : this.club.getPartidosCompetencia()) {
            if (partido.getMarcador() == null) continue;
            if (!nombre.equals("Todos") && !partido.getEquipo().getNombre().equals(nombre)) continue;
            int[] marcador = leerMarcador(partido.getMarcador());
            if (marcador == null) continue;
            if (marcador[0] == marcador[1]) empates++;
            else if (marcador[0] > marcador[1]) victorias++;
            else derrotas++;
        }
        this.pPastel.actualizar(new String[]{"Victorias", "Derrotas", "Empates"}, new double[]{victorias, derrotas, empates});

        long inicio = Date.valueOf(this.tFecha.getText().trim()).getTime();
        long fin = inicio + 5L * 24 * 60 * 60 * 1000;
        double tienda = 0, cafeteria = 0, mensualidades = 0;
        for (Venta venta : this.club.getVentas()) {
            long fecha = venta.getFecha().getTime();
            if (fecha >= inicio && fecha < fin) {
                if (venta instanceof VentaTienda) tienda += Math.max(0, venta.getSubtotal() - venta.getDescuento() - venta.getPuntosRedimidos());
                else if (venta instanceof VentaCafeteria) cafeteria += Math.max(0, venta.getSubtotal() - venta.getPuntosRedimidos());
            }
        }
        for (Socio socio : this.club.getSocios().values()) {
            for (Mensualidad mensualidad : socio.getMensualidades()) {
                long fecha = mensualidad.getFechaPago().getTime();
                if (fecha >= inicio && fecha < fin) mensualidades += mensualidad.getValor();
            }
        }
        this.pBarras.actualizar(new String[]{"Tienda", "Cafetería", "Mensualidad"}, new double[]{tienda, cafeteria, mensualidades});

        // Agrupar asistencias por intervalos consecutivos de siete días a partir de la primera sesión.
        ArrayList<SesionEntrenamiento> sesiones = new ArrayList<SesionEntrenamiento>();
        for (SesionEntrenamiento sesion : this.club.getSesiones()) {
            if (nombre.equals("Todos") || (sesion.getEquipo() != null && sesion.getEquipo().getNombre().equals(nombre))) {
                sesiones.add(sesion);
            }
        }
        long primera = Long.MAX_VALUE;
        for (SesionEntrenamiento sesion : sesiones) {
            if (sesion.getFecha().getTime() < primera) primera = sesion.getFecha().getTime();
        }
        int semanas = 0;
        for (SesionEntrenamiento sesion : sesiones) {
            int semana = (int)((sesion.getFecha().getTime() - primera) / (7L * 24 * 60 * 60 * 1000));
            if (semana + 1 > semanas) semanas = semana + 1;
        }
        semanas = Math.min(semanas, 15);
        String[] etiquetas = new String[semanas];
        double[] numeros = new double[semanas];
        for (int i = 0; i < semanas; i++) etiquetas[i] = "S" + (i + 1);
        for (SesionEntrenamiento sesion : sesiones) {
            int semana = (int)((sesion.getFecha().getTime() - primera) / (7L * 24 * 60 * 60 * 1000));
            if (semana >= semanas) continue;
            for (AsistenciaEntrenamiento asistencia : sesion.getAsistencias()) {
                if (asistencia.getEstado().equalsIgnoreCase("Asistio") || asistencia.getEstado().equalsIgnoreCase("Tarde")) numeros[semana]++;
            }
        }
        this.pLineas.actualizar(etiquetas, numeros);

        ArrayList<String> nombres = new ArrayList<String>();
        for (Torneo torneo : this.club.getTorneos().values()) nombres.add(torneo.getNombre());
        Collections.sort(nombres);
        int n = Math.min(nombres.size(), 10);
        String[] nombresTorneo = new String[n];
        double[] inscritos = new double[n];
        for (int i = 0; i < n; i++) {
            nombresTorneo[i] = nombres.get(i);
            for (Torneo torneo : this.club.getTorneos().values()) {
                if (torneo.getNombre().equals(nombresTorneo[i])) {
                    inscritos[i] = torneo.getInscripciones().size(); break;
                }
            }
        }
        this.pComplementaria.actualizar(nombresTorneo, inscritos);
    }
    private int[] leerMarcador(String texto) {
        String limpio = texto.trim().replace(":", "-").replace(" ", "");
        String[] numeros = limpio.split("-");
        if (numeros.length != 2) return null;
        try { return new int[]{Integer.parseInt(numeros[0]), Integer.parseInt(numeros[1])}; }
        catch (NumberFormatException ex) { return null; }
    }
}
