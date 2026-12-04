package presentacion.visualizaciones;

import java.util.LinkedHashMap;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import logica.ClubDeportivoSeneca;
import logica.graficas.DatosGrafica;
import logica.graficas.FiltroGrafica;
import logica.graficas.TipoCompetencia;

/**
 * Grafica 1 - Pastel: distribucion de victorias, derrotas y empates de un
 * equipo o de un jugador de disciplina individual.
 * Filtros: equipo o jugador, tipo de competencia, disciplina y fechas.
 */
public class PanelGraficaResultados extends PanelGraficaConFiltros {
	private static final String EQUIPO = "Equipo";
	private static final String JUGADOR = "Jugador individual";

	private JComboBox<String> tipoSujeto;
	private JComboBox<OpcionFiltro> sujeto;
	private JComboBox<TipoCompetencia> tipoCompetencia;
	private JComboBox<OpcionFiltro> disciplina;
	private JPanel campoDisciplina;

	public PanelGraficaResultados(ClubDeportivoSeneca club) {
		super(club, new GraficaPastel());

		this.tipoSujeto = new JComboBox<String>(new String[] {EQUIPO, JUGADOR});
		this.tipoSujeto.addActionListener(e -> this.cambiarTipoSujeto());
		this.sujeto = this.crearCombo();
		this.sujeto.addActionListener(e -> this.recargarDisciplinas());
		this.tipoCompetencia = this.crearCombo();
		this.disciplina = this.crearCombo();

		this.agregarFiltro("Ver", this.tipoSujeto);
		this.agregarFiltro("", this.sujeto);
		this.agregarFiltro("Competencia", this.tipoCompetencia);
		this.campoDisciplina = this.agregarFiltro("Disciplina", this.disciplina);
		this.agregarRangoFechas();
		this.agregarBotonActualizar();
		this.terminarConstruccion();
	}

	private boolean esEquipo() {
		return EQUIPO.equals(this.tipoSujeto.getSelectedItem());
	}

	private void cambiarTipoSujeto() {
		this.ejecutarSinActualizar(() -> {
			this.sujeto.removeAllItems();
			this.cargarSujetos();
			this.cargarTiposCompetencia();
			this.recargarDisciplinasSinActualizar();
		});
		this.actualizar();
	}

	@Override
	protected void recargarOpciones() throws Exception {
		this.cargarSujetos();
		this.cargarTiposCompetencia();
		this.recargarDisciplinasSinActualizar();
	}

	private void cargarSujetos() {
		LinkedHashMap<String, String> opciones;
		if(this.esEquipo()) {
			opciones = this.generador().getOpcionesEquipos();
		}else {
			opciones = this.generador().getOpcionesJugadoresIndividuales();
		}
		this.llenarCombo(this.sujeto, opciones, null);
	}

	private void cargarTiposCompetencia() {
		TipoCompetencia anterior = (TipoCompetencia) this.tipoCompetencia.getSelectedItem();
		TipoCompetencia[] opciones = this.esEquipo() ? TipoCompetencia.opcionesEquipo() : TipoCompetencia.opcionesJugador();
		this.tipoCompetencia.removeAllItems();
		for(TipoCompetencia opcion : opciones) {
			this.tipoCompetencia.addItem(opcion);
			if(opcion == anterior) {
				this.tipoCompetencia.setSelectedItem(opcion);
			}
		}
	}

	private void recargarDisciplinas() {
		this.ejecutarSinActualizar(() -> this.recargarDisciplinasSinActualizar());
	}

	/**
	 * La disciplina solo aplica a jugadores individuales: se ofrecen las
	 * disciplinas en las que el jugador escogido tiene ranking.
	 */
	private void recargarDisciplinasSinActualizar() {
		this.campoDisciplina.setVisible(!this.esEquipo());
		LinkedHashMap<String, String> opciones = new LinkedHashMap<String, String>();
		String idSocio = this.valorSeleccionado(this.sujeto);
		if(!this.esEquipo() && idSocio != null) {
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
		filtro.setTipoCompetencia((TipoCompetencia) this.tipoCompetencia.getSelectedItem());
		if(this.esEquipo()) {
			filtro.setNombreEquipo(this.valorObligatorio(this.sujeto, "No hay equipos registrados"));
			return this.generador().generarResultadosEquipo(filtro);
		}
		filtro.setIdSocio(this.valorObligatorio(this.sujeto, "No hay jugadores de disciplinas individuales con ranking"));
		filtro.setDisciplina(this.valorSeleccionado(this.disciplina));
		return this.generador().generarResultadosJugador(filtro);
	}
}
