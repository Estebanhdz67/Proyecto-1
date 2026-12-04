package logica;

import java.io.Serializable;

public class CanchaTenis extends Instalacion implements Serializable {
	private static final long serialVersionUID = 1L;

	public CanchaTenis(String id, int capacidad, boolean techada) {
		super(id, capacidad, techada);
	}

	@Override
	public String getTipo() {
		return "Cancha de tenis";
	}
}
