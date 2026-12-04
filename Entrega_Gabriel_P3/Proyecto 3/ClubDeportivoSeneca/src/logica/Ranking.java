package logica;

import java.io.Serializable;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;

public class Ranking implements Serializable {
	private static final long serialVersionUID = 1L;

	private double puntajeELO;
	private double puntajeInicial;
	private Date fechaActualizacion;
	private Socio socio;
	private DisciplinaIndividual disciplina;
	private ArrayList<RegistroRanking> historial;

	public Ranking(double puntajeELO, Date fechaActualizacion, Socio socio, DisciplinaIndividual disciplina) {
		this.puntajeELO = puntajeELO;
		this.puntajeInicial = puntajeELO;
		this.fechaActualizacion = fechaActualizacion;
		this.socio = socio;
		this.disciplina = disciplina;
		this.historial = new ArrayList<RegistroRanking>();
	}

	public double getPuntajeELO() {
		return puntajeELO;
	}

	public double getPuntajeInicial() {
		return puntajeInicial;
	}

	public Date getFechaActualizacion() {
		return fechaActualizacion;
	}

	public Socio getSocio() {
		return socio;
	}

	public DisciplinaIndividual getDisciplina() {
		return disciplina;
	}

	public ArrayList<RegistroRanking> getHistorial() {
		return historial;
	}

	public void sumarPuntos(double puntos) {
		this.sumarPuntos(puntos, new Date(System.currentTimeMillis()), "Ajuste");
	}

	public void restarPuntos(double puntos) {
		this.restarPuntos(puntos, new Date(System.currentTimeMillis()), "Ajuste");
	}

	/**
	 * Suma puntos y deja el cambio en el historial con la fecha en que
	 * ocurrio (por ejemplo, la fecha del partido y no la fecha de hoy).
	 */
	public void sumarPuntos(double puntos, Date fecha, String motivo) {
		this.registrarCambio(puntos, fecha, motivo);
	}

	public void restarPuntos(double puntos, Date fecha, String motivo) {
		this.registrarCambio(-puntos, fecha, motivo);
	}

	private void registrarCambio(double variacion, Date fecha, String motivo) {
		this.puntajeELO += variacion;
		this.historial.add(new RegistroRanking(fecha, variacion, motivo));
		if(this.fechaActualizacion == null || !fecha.before(this.fechaActualizacion)) {
			this.fechaActualizacion = fecha;
		}
	}

	/**
	 * Puntaje que tenia el socio al final del dia indicado. Se calcula como el
	 * puntaje inicial mas todas las variaciones ocurridas hasta esa fecha, asi
	 * que no importa el orden en que se registraron los resultados.
	 */
	public double calcularPuntajeEn(LocalDate fecha) {
		double puntaje = this.puntajeInicial;
		for(RegistroRanking registro : this.historial) {
			if(!registro.getFecha().toLocalDate().isAfter(fecha)) {
				puntaje += registro.getVariacion();
			}
		}
		return puntaje;
	}

	@Override
	public String toString() {
		return this.socio.getNombre()+"\t"+this.disciplina.getNombre()+"\t"+this.puntajeELO;
	}
}
