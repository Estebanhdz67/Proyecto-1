package presentacion.visualizaciones;

/**
 * Elemento de un JComboBox de filtro: guarda el valor que entiende la logica
 * (por ejemplo el id del socio) y el texto que ve el usuario. Un valor null
 * representa la opcion "Todos/Todas".
 */
public class OpcionFiltro {
	private String valor;
	private String texto;

	public OpcionFiltro(String valor, String texto) {
		this.valor = valor;
		this.texto = texto;
	}

	public String getValor() {
		return valor;
	}

	@Override
	public String toString() {
		return this.texto;
	}
}
