package logica;

import java.sql.Date;

public class TorneoCompetitivo extends Torneo {
	private static final long serialVersionUID = 5613588469133417106L;
	private double tarifaInscripcion;
	private double totalRecaudado;
	private java.util.ArrayList<ParticipanteTorneo> participantesPagados;

	public TorneoCompetitivo(String idTorneo, String nombre, String categoriaNivel, int cuposTotales, Date fecha, FormatoCompetencia formato, DeporteConjunto deporte, DisciplinaIndividual disciplina, double tarifaInscripcion) throws Exception {
		super(idTorneo, nombre, categoriaNivel, cuposTotales, fecha, formato, deporte, disciplina);

		if(tarifaInscripcion < 0) {
			throw new Exception("Tarifa invalida");
		}

		this.tarifaInscripcion = tarifaInscripcion;
		this.totalRecaudado = 0;
		this.participantesPagados = new java.util.ArrayList<ParticipanteTorneo>();
	}

	public double getTarifaInscripcion() {
		return tarifaInscripcion;
	}

	public double getTotalRecaudado() {
		return totalRecaudado;
	}

	public void registrarPago(ParticipanteTorneo participante, double valor) throws Exception {
		boolean inscrito = false;
		for(InscripcionTorneo inscripcion : this.inscripciones) {
			if(inscripcion.getParticipante() == participante) inscrito = true;
		}
		if(!inscrito) throw new Exception("El participante no esta inscrito");
		if(this.participantesPagados == null) this.participantesPagados = new java.util.ArrayList<ParticipanteTorneo>();
		if(this.participantesPagados.contains(participante)) throw new Exception("La inscripcion ya fue pagada");
		if(valor != this.tarifaInscripcion) throw new Exception("Valor de inscripcion invalido");
		this.totalRecaudado += valor;
		this.participantesPagados.add(participante);
	}

	public double calcularPremio() {
		return this.totalRecaudado;
	}

	public boolean puedeRecibirPremio(boolean empleado) {
		if(empleado) {
			return false;
		}

		return true;
	}
	@Override
	public String getTipoTorneo() {
		return "Competitivo";
	}

}
