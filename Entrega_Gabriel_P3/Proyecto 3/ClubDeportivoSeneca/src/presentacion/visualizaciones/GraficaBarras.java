package presentacion.visualizaciones;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

import logica.graficas.DatosGrafica;
import logica.graficas.SerieDatos;

/**
 * Diagrama de barras verticales. Si hay varias series, las barras de cada
 * categoria van una al lado de la otra (barras agrupadas). Todas salen de la
 * misma linea base en cero.
 */
public class GraficaBarras extends GraficaBase {
	private static final int ANCHO_MAXIMO_BARRA = 24;
	private static final int SEPARACION = 2;

	@Override
	protected void dibujarContenido(Graphics2D g2, Rectangle area) {
		DatosGrafica datos = this.getDatos();
		int cantidadCategorias = datos.getCategorias().size();
		int cantidadSeries = datos.getSeries().size();

		double paso = this.calcularPaso(datos.calcularMaximo());
		double maximo = Math.ceil(datos.calcularMaximo() / paso) * paso;
		if(maximo == 0) {
			maximo = paso;
		}

		int altoEtiquetasX = 34;
		Rectangle zonaEje = new Rectangle(area.x, area.y + 14, area.width, area.height - altoEtiquetasX - 14);
		int anchoEje = this.dibujarEjeY(g2, zonaEje, 0, maximo, paso);
		Rectangle zonaBarras = new Rectangle(zonaEje.x + anchoEje, zonaEje.y, zonaEje.width - anchoEje, zonaEje.height);

		double anchoGrupo = zonaBarras.width / (double) cantidadCategorias;
		double anchoBarra = Math.min(ANCHO_MAXIMO_BARRA, (anchoGrupo * 0.7 - SEPARACION * (cantidadSeries - 1)) / cantidadSeries);
		anchoBarra = Math.max(anchoBarra, 3);
		double anchoBarras = anchoBarra * cantidadSeries + SEPARACION * (cantidadSeries - 1);
		boolean mostrarValores = cantidadCategorias * cantidadSeries <= 12;
		double base = zonaBarras.y + zonaBarras.height;

		for(int c = 0; c < cantidadCategorias; c++) {
			double inicioGrupo = zonaBarras.x + c * anchoGrupo;
			Rectangle2D.Double grupo = new Rectangle2D.Double(inicioGrupo, zonaBarras.y, anchoGrupo, zonaBarras.height);
			String textoGrupo = "<b>" + datos.getCategorias().get(c) + "</b>";
			for(SerieDatos serie : datos.getSeries()) {
				textoGrupo += "\n" + (cantidadSeries > 1 ? serie.getNombre() + ": " : "") + datos.formatear(serie.getValor(c));
			}
			int zona = this.agregarZona(grupo, textoGrupo);
			if(zona == this.getZonaResaltada()) {
				g2.setColor(EstiloGraficas.RESALTADO);
				g2.fill(grupo);
			}

			double x = inicioGrupo + (anchoGrupo - anchoBarras) / 2;
			for(int s = 0; s < cantidadSeries; s++) {
				double valor = datos.getSeries().get(s).getValor(c);
				if(!Double.isNaN(valor) && valor > 0) {
					double y = this.convertirY(valor, zonaBarras, 0, maximo);
					g2.setColor(EstiloGraficas.colorSerie(s));
					g2.fill(this.barraRedondeada(x, y, anchoBarra, base - y));
					if(mostrarValores) {
						this.dibujarValor(g2, datos.formatear(valor), x + anchoBarra / 2, y);
					}
				}
				x += anchoBarra + SEPARACION;
			}
			this.dibujarEtiquetaX(g2, datos.getCategorias().get(c), inicioGrupo + anchoGrupo / 2, (int) base + 6, anchoGrupo - 4);
		}
	}

	/**
	 * Barra con las esquinas de arriba redondeadas (4px) y la base recta.
	 */
	private Path2D.Double barraRedondeada(double x, double y, double ancho, double alto) {
		double radio = Math.min(4, Math.min(ancho / 2, alto));
		Path2D.Double barra = new Path2D.Double();
		barra.moveTo(x, y + alto);
		barra.lineTo(x, y + radio);
		barra.quadTo(x, y, x + radio, y);
		barra.lineTo(x + ancho - radio, y);
		barra.quadTo(x + ancho, y, x + ancho, y + radio);
		barra.lineTo(x + ancho, y + alto);
		barra.closePath();
		return barra;
	}

	private void dibujarValor(Graphics2D g2, String texto, double centro, double y) {
		g2.setFont(EstiloGraficas.TEXTO_PEQUENO);
		g2.setColor(EstiloGraficas.TEXTO_PRINCIPAL);
		FontMetrics metricas = g2.getFontMetrics();
		g2.drawString(texto, (float) (centro - metricas.stringWidth(texto) / 2.0), (float) (y - 4));
	}

	@Override
	protected String textoEje(double valor) {
		return this.getDatos().formatear(valor);
	}
}
