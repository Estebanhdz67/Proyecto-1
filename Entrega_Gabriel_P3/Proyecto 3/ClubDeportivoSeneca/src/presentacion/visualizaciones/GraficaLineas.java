package presentacion.visualizaciones;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

import logica.graficas.DatosGrafica;
import logica.graficas.SerieDatos;
import logica.graficas.TipoValor;

/**
 * Diagrama de lineas: una linea por serie, con un punto por categoria (por
 * ejemplo, por semana). Si una categoria no tiene datos (NaN) la linea se
 * corta en ese punto. Al pasar el mouse sobre una columna se muestra una linea
 * guia vertical y un tooltip con el valor de todas las series.
 */
public class GraficaLineas extends GraficaBase {

	@Override
	protected void dibujarContenido(Graphics2D g2, Rectangle area) {
		DatosGrafica datos = this.getDatos();
		int cantidad = datos.getCategorias().size();

		double minimo;
		double maximo;
		double paso;
		if(datos.getTipoValor() == TipoValor.PORCENTAJE) {
			minimo = 0;
			maximo = 100;
			paso = 20;
		}else {
			// Para el ranking el eje no empieza en cero: se ajusta a los valores
			// con algo de margen, para que los cambios se alcancen a ver.
			double menor = datos.calcularMinimo();
			double mayor = datos.calcularMaximo();
			double margen = Math.max((mayor - menor) * 0.15, 10);
			paso = this.calcularPaso(mayor - menor + 2 * margen);
			minimo = Math.floor((menor - margen) / paso) * paso;
			maximo = Math.ceil((mayor + margen) / paso) * paso;
			if(datos.getTipoValor() != TipoValor.PUNTAJE && minimo < 0) {
				minimo = 0;
			}
		}

		int altoEtiquetasX = 24;
		Rectangle zonaEje = new Rectangle(area.x, area.y + 8, area.width, area.height - altoEtiquetasX - 8);
		int anchoEje = this.dibujarEjeY(g2, zonaEje, minimo, maximo, paso);
		Rectangle zonaLineas = new Rectangle(zonaEje.x + anchoEje + 12, zonaEje.y, zonaEje.width - anchoEje - 24, zonaEje.height);
		double separacion = cantidad > 1 ? zonaLineas.width / (double) (cantidad - 1) : 0;

		// Zonas interactivas: una columna por categoria.
		int resaltada = -1;
		for(int c = 0; c < cantidad; c++) {
			double x = this.posicionX(zonaLineas, c, separacion, cantidad);
			double anchoColumna = cantidad > 1 ? separacion : zonaLineas.width;
			Rectangle2D.Double columna = new Rectangle2D.Double(x - anchoColumna / 2, zonaLineas.y, anchoColumna, zonaLineas.height);
			String texto = "<b>" + datos.getCategorias().get(c) + "</b>";
			for(SerieDatos serie : datos.getSeries()) {
				texto += "\n" + (datos.getSeries().size() > 1 ? serie.getNombre() + ": " : "") + datos.formatear(serie.getValor(c));
			}
			if(this.agregarZona(columna, texto) == this.getZonaResaltada()) {
				resaltada = c;
			}
		}
		if(resaltada >= 0) {
			double x = this.posicionX(zonaLineas, resaltada, separacion, cantidad);
			g2.setColor(EstiloGraficas.EJE);
			g2.setStroke(new BasicStroke(1));
			g2.draw(new Line2D.Double(x, zonaLineas.y, x, zonaLineas.y + zonaLineas.height));
		}

		for(int s = 0; s < datos.getSeries().size(); s++) {
			SerieDatos serie = datos.getSeries().get(s);
			Path2D.Double linea = new Path2D.Double();
			boolean dibujando = false;
			for(int c = 0; c < cantidad; c++) {
				double valor = serie.getValor(c);
				if(Double.isNaN(valor)) {
					dibujando = false;
					continue;
				}
				double x = this.posicionX(zonaLineas, c, separacion, cantidad);
				double y = this.convertirY(valor, zonaLineas, minimo, maximo);
				if(dibujando) {
					linea.lineTo(x, y);
				}else {
					linea.moveTo(x, y);
					dibujando = true;
				}
			}
			g2.setColor(EstiloGraficas.colorSerie(s));
			g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.draw(linea);

			for(int c = 0; c < cantidad; c++) {
				double valor = serie.getValor(c);
				if(Double.isNaN(valor)) {
					continue;
				}
				double x = this.posicionX(zonaLineas, c, separacion, cantidad);
				double y = this.convertirY(valor, zonaLineas, minimo, maximo);
				double tamano = c == resaltada ? 11 : 8;
				Ellipse2D.Double punto = new Ellipse2D.Double(x - tamano / 2, y - tamano / 2, tamano, tamano);
				g2.setColor(EstiloGraficas.colorSerie(s));
				g2.fill(punto);
				// Anillo de 2px del color del fondo alrededor del punto.
				g2.setColor(EstiloGraficas.FONDO);
				g2.setStroke(new BasicStroke(2));
				g2.draw(punto);
			}
			this.dibujarUltimoValor(g2, serie, zonaLineas, separacion, cantidad, minimo, maximo);
		}

		int cada = Math.max(1, (int) Math.ceil(cantidad / (zonaLineas.width / 70.0)));
		for(int c = 0; c < cantidad; c += cada) {
			double x = this.posicionX(zonaLineas, c, separacion, cantidad);
			this.dibujarEtiquetaX(g2, datos.getCategorias().get(c), x, zonaLineas.y + zonaLineas.height + 6, 70);
		}
	}

	/**
	 * Escribe el valor del ultimo punto con datos de cada serie (etiqueta
	 * directa), sin llenar la grafica de numeros.
	 */
	private void dibujarUltimoValor(Graphics2D g2, SerieDatos serie, Rectangle zona, double separacion, int cantidad, double minimo, double maximo) {
		for(int c = cantidad - 1; c >= 0; c--) {
			double valor = serie.getValor(c);
			if(!Double.isNaN(valor)) {
				double x = this.posicionX(zona, c, separacion, cantidad);
				double y = this.convertirY(valor, zona, minimo, maximo);
				g2.setFont(EstiloGraficas.TEXTO_NEGRILLA);
				g2.setColor(EstiloGraficas.TEXTO_PRINCIPAL);
				String texto = this.getDatos().formatear(valor);
				int ancho = g2.getFontMetrics().stringWidth(texto);
				double xTexto = Math.min(x - ancho / 2.0, zona.x + zona.width + 12 - ancho);
				g2.drawString(texto, (float) xTexto, (float) (y - 10));
				return;
			}
		}
	}

	private double posicionX(Rectangle zona, int posicion, double separacion, int cantidad) {
		if(cantidad == 1) {
			return zona.x + zona.width / 2.0;
		}
		return zona.x + posicion * separacion;
	}
}
