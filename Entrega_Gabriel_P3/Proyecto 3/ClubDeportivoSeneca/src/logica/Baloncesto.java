package logica;

import java.io.Serializable;

public class Baloncesto extends DeporteConjunto implements Serializable {
	public Baloncesto() {
		super("Baloncesto", 5);
	}

	@Override
	public String[] getEstadisticasDisponibles() {
		return new String[] {"Puntos", "Rebotes"};
	}
}
