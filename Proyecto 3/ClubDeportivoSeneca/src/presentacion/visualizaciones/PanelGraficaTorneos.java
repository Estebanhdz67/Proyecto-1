package presentacion.visualizaciones;

import java.time.LocalDate;
import java.util.LinkedHashMap;

import javax.swing.JComboBox;

import logica.ClubDeportivoSeneca;
import logica.graficas.DatosGrafica;
import logica.graficas.FiltroGrafica;

/**
 * Grafica complementaria - Barras: inscritos y cupos libres de cada torneo.
 * Le muestra a la administracion que torneos se estan llenando y cuales
 * necesitan mas difusion. Filtros: tipo de torneo y fechas del torneo.
 */
public class PanelGraficaTorneos extends PanelGraficaConFiltros {
	private JComboBox<OpcionFiltro> tipoTorneo;

	public PanelGraficaTorneos(ClubDeportivoSeneca club) {
		super(club, new GraficaBarras());

		// Los torneos suelen estar programados hacia adelante, asi que el rango
		// por defecto incluye los proximos dos meses.
		this.fechaHasta.setFecha(LocalDate.now().plusMonths(2));

		this.tipoTorneo = this.crearCombo();
		this.agregarFiltro("Tipo de torneo", this.tipoTorneo);
		this.agregarRangoFechas();
		this.agregarBotonActualizar();
		this.terminarConstruccion();
	}

	@Override
	protected void recargarOpciones() throws Exception {
		LinkedHashMap<String, String> opciones = new LinkedHashMap<String, String>();
		opciones.put("Recreativo", "Recreativo");
		opciones.put("Competitivo", "Competitivo");
		this.llenarCombo(this.tipoTorneo, opciones, "Todos");
	}

	@Override
	protected DatosGrafica generarDatos() throws Exception {
		FiltroGrafica filtro = this.crearFiltroFechas();
		filtro.setTipoTorneo(this.valorSeleccionado(this.tipoTorneo));
		return this.generador().generarInscritosTorneos(filtro);
	}
}
