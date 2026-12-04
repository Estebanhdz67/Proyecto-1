package logica.graficas;

import java.util.ArrayList;

/**
 * Una serie de valores de una grafica (por ejemplo "Tienda" en la grafica de
 * ingresos). Tiene un valor por cada categoria de la grafica, en el mismo
 * orden. Double.NaN significa que para esa categoria no hay datos.
 */
public class SerieDatos {
	private String nombre;
	private ArrayList<Double> valores;

	public SerieDatos(String nombre) {
		this.nombre = nombre;
		this.valores = new ArrayList<Double>();
	}

	public String getNombre() {
		return nombre;
	}

	public ArrayList<Double> getValores() {
		return valores;
	}

	public void agregarValor(double valor) {
		this.valores.add(valor);
	}

	public double getValor(int posicion) {
		return this.valores.get(posicion);
	}

	public void sumarValor(int posicion, double valor) {
		this.valores.set(posicion, this.valores.get(posicion) + valor);
	}

	/**
	 * Suma de los valores que si tienen datos.
	 */
	public double calcularTotal() {
		double total = 0;
		for(Double valor : this.valores) {
			if(!valor.isNaN()) {
				total += valor;
			}
		}
		return total;
	}

	public boolean tieneDatos() {
		for(Double valor : this.valores) {
			if(!valor.isNaN() && valor != 0) {
				return true;
			}
		}
		return false;
	}
}
