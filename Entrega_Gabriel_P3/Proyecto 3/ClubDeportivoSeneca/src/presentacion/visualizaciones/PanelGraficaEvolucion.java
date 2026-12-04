package presentacion.visualizaciones;

import java.util.LinkedHashMap;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import logica.ClubDeportivoSeneca;
import logica.graficas.DatosGrafica;
import logica.graficas.FiltroGrafica;

/**
 * Grafica 3 - Lineas, semana por semana, con dos modos:
 * - Ranking de un jugador de disciplina individual (filtros: jugador,
 *   disciplina, fechas). Si no se escoge disciplina sale una linea por cada una.
 * - Asistencia de un equipo a los entrenamientos (filtros: equipo, fechas).
 */
public class PanelGraficaEvolucion extends PanelGraficaConFiltros {
	private static final String MODO_RANKING = "Ranking de jugador";
	private static final String MODO_ASISTENCIA = "Asistencia de equipo";

	private JComboBox<String> modo;
	private JComboBox<OpcionFiltro> jugador;
	private JComboBox<OpcionFiltro> disciplina;
	private JComboBox<OpcionFiltro> equipo;

	private JPanel campoJugador;
	private JPanel campoDisciplina;
	private JPanel campoEquipo;

	public PanelGraficaEvolucion(ClubDeportivoSeneca club) {
		super(club, new GraficaLineas());

		this.modo = new JComboBox<String>(new String[] {MODO_RANKING, MODO_ASISTENCIA});
		this.modo.addActionListener(e -> this.cambiarModo());
		this.jugador = this.crearCombo();
		this.jugador.addActionListener(e -> this.recargarDisciplinas());
		this.disciplina = this.crearCombo();
		this.equipo = this.crearCombo();

		this.agregarFiltro("Ver", this.modo);
		this.campoJugador = this.agregarFiltro("Jugador", this.jugador);
		this.campoDisciplina = this.agregarFiltro("Disciplina", this.disciplina);
		this.campoEquipo = this.agregarFiltro("Equipo", this.equipo);
		this.agregarRangoFechas();
		this.agregarBotonActualizar();

		this.mostrarFiltrosDelModo();
		this.terminarConstruccion();
	}

	private boolean esModoRanking() {
		return MODO_RANKING.equals(this.modo.getSelectedItem());
	}

	private void cambiarModo() {
		this.mostrarFiltrosDelModo();
		this.actualizar();
	}

	private void mostrarFiltrosDelModo() {
		boolean ranking = this.esModoRanking();
		this.campoJugador.setVisible(ranking);
		this.campoDisciplina.setVisible(ranking);
		this.campoEquipo.setVisible(!ranking);
	}

	@Override
	protected void recargarOpciones() throws Exception {
		this.llenarCombo(this.jugador, this.generador().getOpcionesJugadoresIndividuales(), null);
		this.llenarCombo(this.equipo, this.generador().getOpcionesEquipos(), null);
		this.cargarDisciplinas();
	}

	private void recargarDisciplinas() {
		this.ejecutarSinActualizar(() -> this.cargarDisciplinas());
	}

	private void cargarDisciplinas() {
		LinkedHashMap<String, String> opciones = new LinkedHashMap<String, String>();
		String idSocio = this.valorSeleccionado(this.jugador);
		if(idSocio != null) {
			try {
				for(String nombre : this.generador().getDisciplinasDeSocio(idSocio)) {
					opciones.put(nombre, nombre);
				}
			}catch(Exception e) {
				// Si el socio ya no existe se deja la lista vacia.
			}
		}
		this.llenarCombo(this.disciplina, opciones, "Todas");
	}

	@Override
	protected DatosGrafica generarDatos() throws Exception {
		FiltroGrafica filtro = this.crearFiltroFechas();
		if(this.esModoRanking()) {
			filtro.setIdSocio(this.valorObligatorio(this.jugador, "No hay jugadores de disciplinas individuales con ranking"));
			filtro.setDisciplina(this.valorSeleccionado(this.disciplina));
			return this.generador().generarEvolucionRanking(filtro);
		}
		filtro.setNombreEquipo(this.valorObligatorio(this.equipo, "No hay equipos registrados"));
		return this.generador().generarAsistenciaEquipo(filtro);
	}
}
