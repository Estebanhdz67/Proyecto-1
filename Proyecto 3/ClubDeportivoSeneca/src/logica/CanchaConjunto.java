package logica;

import java.io.Serializable;

public class CanchaConjunto extends Instalacion implements Serializable {
	private static final long serialVersionUID = 1L;

	public CanchaConjunto(String id, int capacidad, boolean techada) {
		super(id, capacidad, techada);
	}

	@Override
	public String getTipo() {
		return "Cancha de deportes de conjunto";
	}
}
