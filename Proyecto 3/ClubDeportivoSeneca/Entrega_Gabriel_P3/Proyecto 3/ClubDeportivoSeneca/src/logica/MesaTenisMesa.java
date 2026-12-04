package logica;

import java.io.Serializable;

public class MesaTenisMesa extends Instalacion implements Serializable {
	private static final long serialVersionUID = 1L;

	public MesaTenisMesa(String id, int capacidad, boolean techada) {
		super(id, capacidad, techada);
	}

	@Override
	public String getTipo() {
		return "Mesa de tenis de mesa";
	}
}
