package logica;

import java.sql.Date;
import java.util.ArrayList;

public class TorneoRecreativo extends Torneo {
	private static final long serialVersionUID = 6328865055268171740L;
	private double porcentajeBono;
	private ArrayList<BonoDescuento> bonos;

	public TorneoRecreativo(String idTorneo, String nombre, String categoriaNivel, int cuposTotales, Date fecha, FormatoCompetencia formato, DeporteConjunto deporte, DisciplinaIndividual disciplina, double porcentajeBono) throws Exception {
		super(idTorneo, nombre, categoriaNivel, cuposTotales, fecha, formato, deporte, disciplina);
		this.porcentajeBono = porcentajeBono;
		this.bonos = new ArrayList<BonoDescuento>();
	}

	public double getPorcentajeBono() {
		return porcentajeBono;
	}

	public ArrayList<BonoDescuento> getBonos() {
		return bonos;
	}

	public BonoDescuento generarBono(ParticipanteTorneo ganador) throws Exception {
		if(!this.estado.equals("Finalizado")) {
			throw new Exception("El torneo no ha finalizado");
		}

		boolean inscrito = false;
		for(InscripcionTorneo inscripcion : this.inscripciones) if(inscripcion.getParticipante() == ganador) inscrito = true;
		if(!inscrito) throw new Exception("El ganador no esta inscrito");
		if(this.encuentros.isEmpty()) throw new Exception("No hay resultados para definir un ganador");
		for(EncuentroTorneo encuentro : this.encuentros) {
			if(!encuentro.tieneResultado()) throw new Exception("Faltan encuentros por terminar");
			if(this.ganadorEncuentro(encuentro) == null && !encuentro.getResultado().matches("\\s*\\d+\\s*[-:]\\s*\\d+\\s*")) {
				throw new Exception("Hay resultados no evaluables");
			}
		}
		int mejorPuntaje = 0;
		int cantidadMejores = 0;
		for(InscripcionTorneo inscripcion : this.inscripciones) {
			int puntos = this.puntosParticipante(inscripcion.getParticipante());
			if(puntos > mejorPuntaje) { mejorPuntaje = puntos; cantidadMejores = 1; }
			else if(puntos == mejorPuntaje) cantidadMejores++;
		}
		if(mejorPuntaje == 0 || cantidadMejores != 1 || this.puntosParticipante(ganador) != mejorPuntaje) {
			throw new Exception("El participante no es el ganador unico del torneo");
		}
		for(BonoDescuento bono : this.bonos) {
			if(bono.getBeneficiario() == ganador) throw new Exception("Ya se genero un bono para este ganador");
		}
		String codigo = "BONO-" + this.idTorneo + "-" + (this.bonos.size() + 1);
		BonoDescuento bonoDescuento = new BonoDescuento(codigo, this.porcentajeBono, ganador);
		this.bonos.add(bonoDescuento);
		return bonoDescuento;
	}
	@Override
	public String getTipoTorneo() {
		return "Recreativo";
	}

}
