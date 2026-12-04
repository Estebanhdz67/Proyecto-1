package logica;

import java.io.Serializable;

public class EstadisticaFutbol extends EstadisticaConjunto implements Serializable {
	private int goles;
	private int asistencias;
	private int tarjetasAmarillas;
	private int tarjetasRojas;

	public EstadisticaFutbol(Socio socio, Partido partido, int goles, int asistencias, int amarillas, int rojas) {
		super(socio, partido);
		this.goles = goles;
		this.asistencias = asistencias;
		this.tarjetasAmarillas = amarillas;
		this.tarjetasRojas = rojas;
	}

	public int getGoles() {
		return goles;
	}

	public int getAsistencias() {
		return asistencias;
	}

	public int getTarjetasAmarillas() {
		return tarjetasAmarillas;
	}

	public int getTarjetasRojas() {
		return tarjetasRojas;
	}

	@Override
	public double getValor(String nombreEstadistica) {
		if(nombreEstadistica.equals("Goles")) {
			return this.goles;
		}
		if(nombreEstadistica.equals("Asistencias")) {
			return this.asistencias;
		}
		if(nombreEstadistica.equals("Tarjetas amarillas")) {
			return this.tarjetasAmarillas;
		}
		if(nombreEstadistica.equals("Tarjetas rojas")) {
			return this.tarjetasRojas;
		}
		return 0;
	}
}
