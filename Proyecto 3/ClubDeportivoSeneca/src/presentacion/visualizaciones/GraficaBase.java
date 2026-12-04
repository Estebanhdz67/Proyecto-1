package presentacion.visualizaciones;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;

import javax.swing.JPanel;
import javax.swing.ToolTipManager;

import logica.graficas.DatosGrafica;
import logica.graficas.SerieDatos;

/**
 * Componente Swing que dibuja una grafica con Java2D a partir de un objeto
 * DatosGrafica. Tiene lo que comparten todas las graficas: titulo, leyenda,
 * mensaje cuando no hay datos y la interaccion con el mouse (al pasar sobre
 * una barra, porcion o punto se resalta y aparece un tooltip con el valor).
 *
 * Cada tipo de grafica (pastel, barras, lineas) solo implementa como dibujar
 * su contenido dentro del area que le queda.
 */
public abstract class GraficaBase extends JPanel {
	protected static final int MARGEN = 16;

	private DatosGrafica datos;
	private String mensajeError;
	private ArrayList<Shape> zonas;
	private ArrayList<String> textosZonas;
	private int zonaResaltada;

	public GraficaBase() {
		this.zonas = new ArrayList<Shape>();
		this.textosZonas = new ArrayList<String>();
		this.zonaResaltada = -1;
		this.setBackground(EstiloGraficas.FONDO);
		this.setPreferredSize(new Dimension(760, 420));
		ToolTipManager.sharedInstance().registerComponent(this);
		ToolTipManager.sharedInstance().setInitialDelay(0);

		MouseAdapter raton = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent evento) {
				actualizarResaltado(evento.getX(), evento.getY());
			}

			@Override
			public void mouseExited(MouseEvent evento) {
				actualizarResaltado(-1, -1);
			}
		};
		this.addMouseListener(raton);
		this.addMouseMotionListener(raton);
	}

	public DatosGrafica getDatos() {
		return datos;
	}

	public void setDatos(DatosGrafica datos) {
		this.datos = datos;
		this.mensajeError = null;
		this.zonaResaltada = -1;
		this.repaint();
	}

	/**
	 * Muestra un mensaje en lugar de la grafica (por ejemplo, si el filtro es invalido).
	 */
	public void mostrarError(String mensaje) {
		this.datos = null;
		this.mensajeError = mensaje;
		this.zonaResaltada = -1;
		this.repaint();
	}

	protected int getZonaResaltada() {
		return zonaResaltada;
	}

	/**
	 * Registra un area interactiva (una barra, una porcion, un punto) con el
	 * texto que se muestra cuando el mouse pasa por encima. Devuelve su numero.
	 */
	protected int agregarZona(Shape zona, String texto) {
		this.zonas.add(zona);
		this.textosZonas.add(texto);
		return this.zonas.size() - 1;
	}

	private void actualizarResaltado(int x, int y) {
		int nueva = this.buscarZona(x, y);
		if(nueva != this.zonaResaltada) {
			this.zonaResaltada = nueva;
			this.repaint();
		}
	}

	protected int buscarZona(int x, int y) {
		for(int i = this.zonas.size() - 1; i >= 0; i--) {
			if(this.zonas.get(i).contains(x, y)) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public String getToolTipText(MouseEvent evento) {
		int zona = this.buscarZona(evento.getX(), evento.getY());
		if(zona < 0) {
			return null;
		}
		return "<html>" + this.textosZonas.get(zona).replace("\n", "<br>") + "</html>";
	}

	// ------------------------------------------------------------------
	// Dibujo
	// ------------------------------------------------------------------

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

		this.zonas.clear();
		this.textosZonas.clear();

		if(this.datos == null) {
			this.dibujarMensaje(g2, this.mensajeError == null ? "Escoja los filtros para ver la grafica" : this.mensajeError,
					this.mensajeError == null ? EstiloGraficas.TEXTO_SECUNDARIO : EstiloGraficas.ERROR);
			g2.dispose();
			return;
		}

		int y = MARGEN;
		g2.setFont(EstiloGraficas.TITULO);
		g2.setColor(EstiloGraficas.TEXTO_PRINCIPAL);
		FontMetrics metricas = g2.getFontMetrics();
		g2.drawString(this.datos.getTitulo(), MARGEN, y + metricas.getAscent());
		y += metricas.getHeight() + 6;

		if(this.datos.estaVacia()) {
			this.dibujarMensaje(g2, "No hay datos para los filtros seleccionados", EstiloGraficas.TEXTO_SECUNDARIO);
			g2.dispose();
			return;
		}

		y = this.dibujarLeyenda(g2, y);
		Rectangle area = new Rectangle(MARGEN, y + 4, this.getWidth() - 2 * MARGEN, this.getHeight() - y - 4 - MARGEN);
		this.dibujarContenido(g2, area);
		g2.dispose();
	}

	/**
	 * Cada grafica dibuja su contenido (ejes, barras, porciones, lineas)
	 * dentro del area. Debe registrar con agregarZona lo que es interactivo.
	 */
	protected abstract void dibujarContenido(Graphics2D g2, Rectangle area);

	/**
	 * Nombres que aparecen en la leyenda. Por defecto son las series; el
	 * pastel la reemplaza por sus categorias.
	 */
	protected ArrayList<String> getNombresLeyenda() {
		ArrayList<String> nombres = new ArrayList<String>();
		for(SerieDatos serie : this.datos.getSeries()) {
			nombres.add(serie.getNombre());
		}
		return nombres;
	}

	/**
	 * La leyenda solo aparece si hay 2 o mas elementos (con una sola serie el
	 * titulo ya dice que es). Va en una fila arriba de la grafica.
	 */
	private int dibujarLeyenda(Graphics2D g2, int y) {
		ArrayList<String> nombres = this.getNombresLeyenda();
		if(nombres.size() < 2) {
			return y;
		}
		g2.setFont(EstiloGraficas.TEXTO);
		FontMetrics metricas = g2.getFontMetrics();
		int x = MARGEN;
		for(int i = 0; i < nombres.size(); i++) {
			int ancho = 18 + metricas.stringWidth(nombres.get(i)) + 18;
			if(x + ancho > this.getWidth() - MARGEN && x > MARGEN) {
				x = MARGEN;
				y += metricas.getHeight() + 4;
			}
			g2.setColor(EstiloGraficas.colorSerie(i));
			g2.fill(new RoundRectangle2D.Double(x, y + (metricas.getHeight() - 12) / 2.0, 12, 12, 4, 4));
			g2.setColor(EstiloGraficas.TEXTO_SECUNDARIO);
			g2.drawString(nombres.get(i), x + 18, y + metricas.getAscent());
			x += ancho;
		}
		return y + metricas.getHeight() + 8;
	}

	protected void dibujarMensaje(Graphics2D g2, String mensaje, Color color) {
		g2.setFont(EstiloGraficas.TEXTO);
		g2.setColor(color);
		FontMetrics metricas = g2.getFontMetrics();
		int x = (this.getWidth() - metricas.stringWidth(mensaje)) / 2;
		g2.drawString(mensaje, Math.max(MARGEN, x), this.getHeight() / 2);
	}

	// ------------------------------------------------------------------
	// Utilidades para graficas con ejes (barras y lineas)
	// ------------------------------------------------------------------

	/**
	 * Calcula un paso "bonito" para las marcas del eje (1, 2, 2.5 o 5 por una
	 * potencia de 10) para tener mas o menos 5 lineas de cuadricula.
	 */
	protected double calcularPaso(double rango) {
		if(rango <= 0) {
			return 1;
		}
		double aproximado = rango / 5;
		double potencia = Math.pow(10, Math.floor(Math.log10(aproximado)));
		double[] multiplos = {1, 2, 2.5, 5, 10};
		for(double multiplo : multiplos) {
			if(multiplo * potencia >= aproximado) {
				return multiplo * potencia;
			}
		}
		return 10 * potencia;
	}

	/**
	 * Dibuja la cuadricula horizontal y los valores del eje Y. Devuelve el
	 * ancho que ocuparon las etiquetas, para correr el area de la grafica.
	 */
	protected int dibujarEjeY(Graphics2D g2, Rectangle area, double minimo, double maximo, double paso) {
		g2.setFont(EstiloGraficas.TEXTO_PEQUENO);
		FontMetrics metricas = g2.getFontMetrics();
		int anchoEtiquetas = 0;
		for(double valor = minimo; valor <= maximo + paso / 1000; valor += paso) {
			anchoEtiquetas = Math.max(anchoEtiquetas, metricas.stringWidth(this.textoEje(valor)));
		}
		int x0 = area.x + anchoEtiquetas + 8;
		for(double valor = minimo; valor <= maximo + paso / 1000; valor += paso) {
			double y = this.convertirY(valor, area, minimo, maximo);
			g2.setColor(valor == minimo ? EstiloGraficas.EJE : EstiloGraficas.CUADRICULA);
			g2.setStroke(new BasicStroke(1));
			g2.draw(new Line2D.Double(x0, y, area.x + area.width, y));
			g2.setColor(EstiloGraficas.TEXTO_SECUNDARIO);
			String texto = this.textoEje(valor);
			g2.drawString(texto, x0 - 8 - metricas.stringWidth(texto), (float) (y + metricas.getAscent() / 2.0 - 1));
		}
		return anchoEtiquetas + 8;
	}

	protected String textoEje(double valor) {
		return this.datos.formatear(valor);
	}

	protected double convertirY(double valor, Rectangle area, double minimo, double maximo) {
		if(maximo == minimo) {
			return area.y + area.height;
		}
		return area.y + area.height - (valor - minimo) / (maximo - minimo) * area.height;
	}

	/**
	 * Escribe una etiqueta del eje X centrada; si no cabe la parte en dos
	 * lineas y, si aun asi no cabe, la recorta con "...".
	 */
	protected void dibujarEtiquetaX(Graphics2D g2, String texto, double centro, int y, double anchoDisponible) {
		g2.setFont(EstiloGraficas.TEXTO_PEQUENO);
		g2.setColor(EstiloGraficas.TEXTO_SECUNDARIO);
		FontMetrics metricas = g2.getFontMetrics();
		ArrayList<String> lineas = new ArrayList<String>();
		if(metricas.stringWidth(texto) <= anchoDisponible || !texto.contains(" ")) {
			lineas.add(texto);
		}else {
			int espacio = texto.indexOf(' ');
			lineas.add(texto.substring(0, espacio));
			lineas.add(texto.substring(espacio + 1));
		}
		for(int i = 0; i < lineas.size(); i++) {
			String linea = this.recortar(lineas.get(i), metricas, anchoDisponible);
			g2.drawString(linea, (float) (centro - metricas.stringWidth(linea) / 2.0), y + metricas.getAscent() + i * metricas.getHeight());
		}
	}

	private String recortar(String texto, FontMetrics metricas, double ancho) {
		if(metricas.stringWidth(texto) <= ancho) {
			return texto;
		}
		String recortado = texto;
		while(recortado.length() > 1 && metricas.stringWidth(recortado + "...") > ancho) {
			recortado = recortado.substring(0, recortado.length() - 1);
		}
		return recortado + "...";
	}
}
