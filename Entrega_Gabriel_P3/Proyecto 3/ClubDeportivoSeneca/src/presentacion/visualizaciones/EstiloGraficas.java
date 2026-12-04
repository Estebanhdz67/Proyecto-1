package presentacion.visualizaciones;

import java.awt.Color;
import java.awt.Font;

/**
 * Colores y fuentes que comparten todas las graficas. Los colores de las
 * series siempre se asignan en el mismo orden (la serie 1 siempre es azul,
 * la 2 naranja, etc.) y ese orden esta escogido para que las series vecinas
 * se distingan tambien para personas con daltonismo.
 */
public class EstiloGraficas {
	public static final Color[] COLORES_SERIES = {
			new Color(0x257DE0), // azul
			new Color(0xF47230), // naranja
			new Color(0x00B894), // aguamarina
			new Color(0xF2A600), // amarillo
			new Color(0xEE7FAC), // magenta
			new Color(0x008A17), // verde
			new Color(0x6A4CE2), // violeta
			new Color(0xEC4647)  // rojo
	};

	public static final Color FONDO = Color.WHITE;
	public static final Color TEXTO_PRINCIPAL = new Color(0x191919);
	public static final Color TEXTO_SECUNDARIO = new Color(0x666666);
	public static final Color CUADRICULA = new Color(0xE7E7E7);
	public static final Color EJE = new Color(0xC2C2C2);
	public static final Color RESALTADO = new Color(25, 25, 25, 18);
	public static final Color ERROR = new Color(0xB3261E);

	public static final Font TITULO = new Font("SansSerif", Font.BOLD, 16);
	public static final Font TEXTO = new Font("SansSerif", Font.PLAIN, 12);
	public static final Font TEXTO_PEQUENO = new Font("SansSerif", Font.PLAIN, 11);
	public static final Font TEXTO_NEGRILLA = new Font("SansSerif", Font.BOLD, 12);

	/**
	 * Color de la serie en la posicion indicada. Si hubiera mas de 8 series se
	 * repiten, pero ninguna grafica del sistema genera tantas.
	 */
	public static Color colorSerie(int posicion) {
		return COLORES_SERIES[posicion % COLORES_SERIES.length];
	}
}
