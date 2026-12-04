package presentacion.visualizaciones;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import logica.ClubDeportivoSeneca;
import logica.graficas.DatosGrafica;
import logica.graficas.FiltroGrafica;
import logica.graficas.GeneradorDatosGraficas;
import logica.graficas.TipoCompetencia;

/**
 * Grafica 2 - Barras, con dos modos:
 * - Estadistica por jugador: compara goles, puntos, aces, etc. entre los
 *   jugadores de un equipo (filtros: equipo, estadistica, competencia, fechas).
 * - Ingresos netos: compara tienda, cafeteria y mensualidades dia por dia en
 *   un rango de 5 dias, ya sin impuestos (filtro: fecha inicial).
 */
public class PanelGraficaDesempeno extends PanelGraficaConFiltros {
	private static final String MODO_ESTADISTICA = "Estadística por jugador";
	private static final String MODO_INGRESOS = "Ingresos netos (5 días)";
	private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private JComboBox<String> modo;
	private JComboBox<OpcionFiltro> equipo;
	private JComboBox<String> estadistica;
	private JComboBox<TipoCompetencia> tipoCompetencia;
	private SelectorFecha inicioIngresos;
	private JLabel finIngresos;

	private JPanel campoEquipo;
	private JPanel campoEstadistica;
	private JPanel campoCompetencia;
	private JPanel campoInicioIngresos;

	public PanelGraficaDesempeno(ClubDeportivoSeneca club) {
		super(club, new GraficaBarras());

		this.modo = new JComboBox<String>(new String[] {MODO_ESTADISTICA, MODO_INGRESOS});
		this.modo.addActionListener(e -> this.cambiarModo());
		this.equipo = this.crearCombo();
		this.equipo.addActionListener(e -> this.recargarEstadisticas());
		this.estadistica = this.crearCombo();
		this.tipoCompetencia = this.crearCombo();
		this.tipoCompetencia.addItem(TipoCompetencia.TODAS);
		this.tipoCompetencia.addItem(TipoCompetencia.INTERNO);
		this.tipoCompetencia.addItem(TipoCompetencia.COMPETENCIA);

		this.inicioIngresos = new SelectorFecha(LocalDate.now().minusDays(GeneradorDatosGraficas.DIAS_REPORTE_INGRESOS - 1));
		this.finIngresos = new JLabel();
		this.inicioIngresos.alCambiar(e -> {
			this.mostrarFinIngresos();
			this.actualizar();
		});

		this.agregarFiltro("Ver", this.modo);
		this.campoEquipo = this.agregarFiltro("Equipo", this.equipo);
		this.campoEstadistica = this.agregarFiltro("Estadística", this.estadistica);
		this.campoCompetencia = this.agregarFiltro("Competencia", this.tipoCompetencia);
		this.agregarRangoFechas();
		this.campoInicioIngresos = this.agregarFiltro("Desde", this.inicioIngresos);
		this.campoInicioIngresos.add(this.finIngresos);
		this.agregarBotonActualizar();

		this.mostrarFinIngresos();
		this.mostrarFiltrosDelModo();
		this.terminarConstruccion();
	}

	private boolean esModoIngresos() {
		return MODO_INGRESOS.equals(this.modo.getSelectedItem());
	}

	private void cambiarModo() {
		this.mostrarFiltrosDelModo();
		this.actualizar();
	}

	private void mostrarFiltrosDelModo() {
		boolean ingresos = this.esModoIngresos();
		this.campoEquipo.setVisible(!ingresos);
		this.campoEstadistica.setVisible(!ingresos);
		this.campoCompetencia.setVisible(!ingresos);
		this.campoDesde.setVisible(!ingresos);
		this.campoHasta.setVisible(!ingresos);
		this.campoInicioIngresos.setVisible(ingresos);
	}

	private void mostrarFinIngresos() {
		LocalDate fin = this.inicioIngresos.getFecha().plusDays(GeneradorDatosGraficas.DIAS_REPORTE_INGRESOS - 1);
		this.finIngresos.setText("hasta " + fin.format(FORMATO));
	}

	@Override
	protected void recargarOpciones() throws Exception {
		this.llenarCombo(this.equipo, this.generador().getOpcionesEquipos(), null);
		this.cargarEstadisticas();
	}

	private void recargarEstadisticas() {
		this.ejecutarSinActualizar(() -> this.cargarEstadisticas());
	}

	/**
	 * Las estadisticas dependen del deporte del equipo (goles en futbol,
	 * puntos en baloncesto...).
	 */
	private void cargarEstadisticas() {
		Object anterior = this.estadistica.getSelectedItem();
		this.estadistica.removeAllItems();
		String nombreEquipo = this.valorSeleccionado(this.equipo);
		if(nombreEquipo == null) {
			return;
		}
		try {
			for(String nombre : this.generador().getEstadisticasDisponibles(nombreEquipo)) {
				this.estadistica.addItem(nombre);
				if(nombre.equals(anterior)) {
					this.estadistica.setSelectedItem(nombre);
				}
			}
		}catch(Exception e) {
			// El equipo ya no existe: el combo queda vacio.
		}
	}

	@Override
	protected DatosGrafica generarDatos() throws Exception {
		if(this.esModoIngresos()) {
			return this.generador().generarIngresosNetos(this.inicioIngresos.getFecha());
		}
		FiltroGrafica filtro = this.crearFiltroFechas();
		filtro.setNombreEquipo(this.valorObligatorio(this.equipo, "No hay equipos registrados"));
		filtro.setEstadistica((String) this.estadistica.getSelectedItem());
		filtro.setTipoCompetencia((TipoCompetencia) this.tipoCompetencia.getSelectedItem());
		return this.generador().generarEstadisticaJugadores(filtro);
	}
}
