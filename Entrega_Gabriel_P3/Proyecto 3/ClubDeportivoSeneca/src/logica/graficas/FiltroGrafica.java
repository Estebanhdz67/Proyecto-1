package logica.graficas;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Filtros que el usuario escoge en la interfaz. Cada grafica usa los que
 * necesita: rango de fechas, equipo o jugador, tipo de competencia,
 * disciplina, estadistica, tipo de instalacion o tipo de torneo. Un valor null significa
 * "sin filtro" (todos).
 */
public class FiltroGrafica {
	private LocalDate fechaInicio;
	private LocalDate fechaFin;
	private String nombreEquipo;
	private String idSocio;
	private TipoCompetencia tipoCompetencia;
	private String disciplina;
	private String estadistica;
	private String tipoInstalacion;
	private String tipoTorneo;

	public FiltroGrafica(LocalDate fechaInicio, LocalDate fechaFin) {
		this.fechaInicio = fechaInicio;
		this.fechaFin = fechaFin;
		this.tipoCompetencia = TipoCompetencia.TODAS;
	}

	public LocalDate getFechaInicio() {
		return fechaInicio;
	}

	public LocalDate getFechaFin() {
		return fechaFin;
	}

	public String getNombreEquipo() {
		return nombreEquipo;
	}

	public void setNombreEquipo(String nombreEquipo) {
		this.nombreEquipo = nombreEquipo;
	}

	public String getIdSocio() {
		return idSocio;
	}

	public void setIdSocio(String idSocio) {
		this.idSocio = idSocio;
	}

	public TipoCompetencia getTipoCompetencia() {
		return tipoCompetencia;
	}

	public void setTipoCompetencia(TipoCompetencia tipoCompetencia) {
		this.tipoCompetencia = tipoCompetencia;
	}

	public String getDisciplina() {
		return disciplina;
	}

	public void setDisciplina(String disciplina) {
		this.disciplina = disciplina;
	}

	public String getEstadistica() {
		return estadistica;
	}

	public void setEstadistica(String estadistica) {
		this.estadistica = estadistica;
	}

	public String getTipoInstalacion() {
		return tipoInstalacion;
	}

	public void setTipoInstalacion(String tipoInstalacion) {
		this.tipoInstalacion = tipoInstalacion;
	}

	public String getTipoTorneo() {
		return tipoTorneo;
	}

	public void setTipoTorneo(String tipoTorneo) {
		this.tipoTorneo = tipoTorneo;
	}

	public void validarRango() throws Exception {
		if(this.fechaInicio == null || this.fechaFin == null) {
			throw new Exception("Debe escoger la fecha inicial y la fecha final");
		}
		if(this.fechaInicio.isAfter(this.fechaFin)) {
			throw new Exception("La fecha inicial no puede ser posterior a la fecha final");
		}
	}

	/**
	 * Indica si una fecha del modelo esta dentro del rango (incluye los extremos).
	 */
	public boolean incluye(Date fecha) {
		if(fecha == null) {
			return false;
		}
		LocalDate dia = fecha.toLocalDate();
		return !dia.isBefore(this.fechaInicio) && !dia.isAfter(this.fechaFin);
	}
}
