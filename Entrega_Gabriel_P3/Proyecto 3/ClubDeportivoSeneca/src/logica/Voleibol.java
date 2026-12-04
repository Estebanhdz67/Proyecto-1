package logica;

import java.io.Serializable;

public class Voleibol extends DeporteConjunto implements Serializable {
	public Voleibol() {
		super("Voleibol", 6);
	}

	@Override
	public String[] getEstadisticasDisponibles() {
		return new String[] {"Aces", "Bloqueos"};
	}
}
