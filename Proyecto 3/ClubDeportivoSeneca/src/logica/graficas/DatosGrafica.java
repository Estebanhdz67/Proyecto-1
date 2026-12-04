package logica.graficas;

import java.util.ArrayList;

/**
 * Todo lo que necesita la interfaz para dibujar una grafica: titulo, nombres
 * de los ejes, categorias (eje X o porciones del pastel) y series de valores.
 * La logica arma este objeto y la interfaz solo lo dibuja, asi la interfaz no
 * tiene que recorrer el modelo del club.
 */
public class DatosGrafica {
	private String titulo;
	private String etiquetaEjeX;
	private String etiquetaEjeY;
	private TipoValor tipoValor;
	private ArrayList<String> categorias;
	private ArrayList<SerieDatos> series;
	private String resumen;

	public DatosGrafica(String titulo, String etiquetaEjeX, String etiquetaEjeY, TipoValor tipoValor) {
		this.titulo = titulo;
		this.etiquetaEjeX = etiquetaEjeX;
		this.etiquetaEjeY = etiquetaEjeY;
		this.tipoValor = tipoValor;
		this.categorias = new ArrayList<String>();
		this.series = new ArrayList<SerieDatos>();
		this.resumen = "";
	}

	public String getTitulo() {
		return titulo;
	}

	public String getEtiquetaEjeX() {
		return etiquetaEjeX;
	}

	public String getEtiquetaEjeY() {
		return etiquetaEjeY;
	}

	public TipoValor getTipoValor() {
		return tipoValor;
	}

	public ArrayList<String> getCategorias() {
		return categorias;
	}

	public ArrayList<SerieDatos> getSeries() {
		return series;
	}

	public String getResumen() {
		return resumen;
	}

	public void setResumen(String resumen) {
		this.resumen = resumen;
	}

	public void agregarCategoria(String categoria) {
		this.categorias.add(categoria);
	}

	/**
	 * Crea una serie con un valor inicial para cada categoria ya agregada.
	 */
	public SerieDatos agregarSerie(String nombre, double valorInicial) {
		SerieDatos serie = new SerieDatos(nombre);
		for(int i = 0; i < this.categorias.size(); i++) {
			serie.agregarValor(valorInicial);
		}
		this.series.add(serie);
		return serie;
	}

	public SerieDatos buscarSerie(String nombre) {
		for(SerieDatos serie : this.series) {
			if(serie.getNombre().equals(nombre)) {
				return serie;
			}
		}
		return null;
	}

	/**
	 * Una grafica esta vacia si ninguna serie tiene un valor distinto de cero.
	 */
	public boolean estaVacia() {
		for(SerieDatos serie : this.series) {
			if(serie.tieneDatos()) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Mayor valor de todas las series, para escalar el eje Y.
	 */
	public double calcularMaximo() {
		double maximo = 0;
		for(SerieDatos serie : this.series) {
			for(Double valor : serie.getValores()) {
				if(!valor.isNaN() && valor > maximo) {
					maximo = valor;
				}
			}
		}
		return maximo;
	}

	/**
	 * Menor valor de todas las series (para graficas de lineas como el ranking,
	 * donde el eje no tiene que empezar en cero).
	 */
	public double calcularMinimo() {
		double minimo = Double.MAX_VALUE;
		for(SerieDatos serie : this.series) {
			for(Double valor : serie.getValores()) {
				if(!valor.isNaN() && valor < minimo) {
					minimo = valor;
				}
			}
		}
		if(minimo == Double.MAX_VALUE) {
			return 0;
		}
		return minimo;
	}

	public String formatear(double valor) {
		return this.tipoValor.formatear(valor);
	}
}
