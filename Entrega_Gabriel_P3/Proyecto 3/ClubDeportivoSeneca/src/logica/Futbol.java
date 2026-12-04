package logica;

import java.io.Serializable;

public class Futbol extends DeporteConjunto implements Serializable {
	public Futbol() {
		super("Futbol", 7);
	}

	@Override
	public String[] getEstadisticasDisponibles() {
		return new String[] {"Goles", "Asistencias", "Tarjetas amarillas", "Tarjetas rojas"};
	}
}
