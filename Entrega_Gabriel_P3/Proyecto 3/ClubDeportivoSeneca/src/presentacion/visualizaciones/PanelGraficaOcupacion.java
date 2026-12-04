package presentacion.visualizaciones;

import java.util.LinkedHashMap;

import javax.swing.JComboBox;

import logica.ClubDeportivoSeneca;
import logica.graficas.DatosGrafica;
import logica.graficas.FiltroGrafica;

/**
 * Grafica complementaria - Barras: horas de uso de cada instalacion por dia
 * de la semana (reservas de socios + entrenamientos). Le muestra a la
 * administracion que instalaciones y que dias estan subutilizados o llenos,
 * algo que no cubren las graficas base.
 * Filtros: tipo de instalacion y fechas.
 */
public class PanelGraficaOcupacion extends PanelGraficaConFiltros {
	private JComboBox<OpcionFiltro> tipoInstalacion;

	public PanelGraficaOcupacion(ClubDeportivoSeneca club) {
		super(club, new GraficaBarras());

		this.tipoInstalacion = this.crearCombo();
		this.agregarFiltro("Tipo de instalación", this.tipoInstalacion);
		this.agregarRangoFechas();
		this.agregarBotonActualizar();
		this.terminarConstruccion();
	}

	@Override
	protected void recargarOpciones() throws Exception {
		LinkedHashMap<String, String> opciones = new LinkedHashMap<String, String>();
		for(String tipo : this.generador().getTiposInstalacion()) {
			opciones.put(tipo, tipo);
		}
		this.llenarCombo(this.tipoInstalacion, opciones, "Todas");
	}

	@Override
	protected DatosGrafica generarDatos() throws Exception {
		FiltroGrafica filtro = this.crearFiltroFechas();
		filtro.setTipoInstalacion(this.valorSeleccionado(this.tipoInstalacion));
		return this.generador().generarOcupacionInstalaciones(filtro);
	}
}
