package logica;

import java.io.Serializable;

import java.sql.Date;

public class PartidoCompetencia extends Partido implements Serializable {
	private Equipo equipo;
	private Competencia competencia;
	private String institucionRival;
	private String escenario;

	public PartidoCompetencia(Date fecha, Equipo equipo, Competencia competencia, String rival, String escenario) {
		super(fecha);
		this.equipo = equipo;
		this.competencia = competencia;
		this.institucionRival = rival;
		this.escenario = escenario;
	}

	public Equipo getEquipo() {
		return equipo;
	}

	public Competencia getCompetencia() {
		return competencia;
	}

	public String getInstitucionRival() {
		return institucionRival;
	}

	public String getEscenario() {
		return escenario;
	}

	@Override
	public boolean participa(Equipo equipo) {
		return this.equipo.getNombre().equals(equipo.getNombre());
	}

	/**
	 * El marcador se registra como "golesEquipo-golesRival".
	 */
	@Override
	public String resultadoPara(Equipo equipo) {
		int[] marcador = this.leerMarcador();
		if(marcador == null || !this.participa(equipo)) {
			return null;
		}
		return this.compararMarcador(marcador[0], marcador[1]);
	}
}
