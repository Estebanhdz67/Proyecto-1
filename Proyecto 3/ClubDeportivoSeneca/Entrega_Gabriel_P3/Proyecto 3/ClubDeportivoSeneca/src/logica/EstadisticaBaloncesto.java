package logica;

import java.io.Serializable;

public class EstadisticaBaloncesto extends EstadisticaConjunto implements Serializable {
	private int puntos;
	private int rebotes;

	public EstadisticaBaloncesto(Socio socio, Partido partido, int puntos, int rebotes) {
		super(socio, partido);
		this.puntos = puntos;
		this.rebotes = rebotes;
	}

	public int getPuntos() {
		return puntos;
	}

	public int getRebotes() {
		return rebotes;
	}

	@Override
	public double getValor(String nombreEstadistica) {
		if(nombreEstadistica.equals("Puntos")) {
			return this.puntos;
		}
		if(nombreEstadistica.equals("Rebotes")) {
			return this.rebotes;
		}
		return 0;
	}
}
