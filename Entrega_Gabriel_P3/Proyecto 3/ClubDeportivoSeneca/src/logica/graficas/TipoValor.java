package logica.graficas;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 * Que representan los numeros de una grafica. Sirve para mostrarlos con el
 * formato correcto (pesos, porcentaje, horas, etc.).
 */
public enum TipoValor {
	CANTIDAD(""),
	DINERO("$ "),
	PORCENTAJE("%"),
	PUNTAJE(" pts"),
	HORAS(" h");

	private String simbolo;

	private TipoValor(String simbolo) {
		this.simbolo = simbolo;
	}

	public String formatear(double valor) {
		if(Double.isNaN(valor)) {
			return "Sin datos";
		}
		DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
		simbolos.setGroupingSeparator('.');
		simbolos.setDecimalSeparator(',');

		if(this == DINERO) {
			return this.simbolo + new DecimalFormat("#,##0", simbolos).format(valor);
		}
		if(this == PORCENTAJE) {
			return new DecimalFormat("0.#", simbolos).format(valor) + this.simbolo;
		}
		if(this == HORAS) {
			return new DecimalFormat("0.#", simbolos).format(valor) + this.simbolo;
		}
		if(this == PUNTAJE) {
			return new DecimalFormat("#,##0", simbolos).format(valor) + this.simbolo;
		}
		return new DecimalFormat("#,##0.#", simbolos).format(valor);
	}
}
