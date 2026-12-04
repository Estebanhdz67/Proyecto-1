package presentacion.visualizaciones;

import java.awt.BasicStroke;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Arc2D;
import java.util.ArrayList;

import logica.graficas.DatosGrafica;
import logica.graficas.SerieDatos;

/**
 * Diagrama de pastel: cada categoria es una porcion proporcional a su valor.
 * Usa la primera serie de los datos. Al lado se muestra cada categoria con su
 * cantidad y su porcentaje, asi el color no es la unica forma de leerla.
 */
public class GraficaPastel extends GraficaBase {

	@Override
	protected ArrayList<String> getNombresLeyenda() {
		// La lista de la derecha ya funciona como leyenda.
		return new ArrayList<String>();
	}

	@Override
	protected void dibujarContenido(Graphics2D g2, Rectangle area) {
		DatosGrafica datos = this.getDatos();
		SerieDatos serie = datos.getSeries().get(0);
		double total = serie.calcularTotal();

		int anchoLista = 230;
		int diametro = Math.min(Math.min(area.height - 10, area.width - anchoLista - 40), 400);
		diametro = Math.max(diametro, 80);
		int x = area.x + (area.width - anchoLista - diametro) / 2;
		int y = area.y + (area.height - diametro) / 2;

		double angulo = 90;
		for(int i = 0; i < datos.getCategorias().size(); i++) {
			double valor = serie.getValor(i);
			if(valor <= 0) {
				continue;
			}
			double extension = -valor / total * 360;
			Arc2D.Double porcion = new Arc2D.Double(x, y, diametro, diametro, angulo, extension, Arc2D.PIE);
			int zona = this.agregarZona(porcion, "<b>" + datos.getCategorias().get(i) + "</b>\n" + datos.formatear(valor) + " ("
					+ this.porcentaje(valor, total) + ")");

			g2.setColor(EstiloGraficas.colorSerie(i));
			if(zona == this.getZonaResaltada()) {
				// La porcion resaltada se separa un poco del centro.
				double medio = Math.toRadians(angulo + extension / 2);
				Arc2D.Double separada = new Arc2D.Double(x + Math.cos(medio) * 8, y - Math.sin(medio) * 8, diametro, diametro, angulo, extension, Arc2D.PIE);
				g2.fill(separada);
			}else {
				g2.fill(porcion);
			}
			// Espacio de 2px del color del fondo entre porciones.
			g2.setColor(EstiloGraficas.FONDO);
			g2.setStroke(new BasicStroke(2));
			g2.draw(porcion);

			this.dibujarPorcentajeDentro(g2, x, y, diametro, angulo + extension / 2, valor, total, i);
			angulo += extension;
		}

		this.dibujarLista(g2, x + diametro + 40, area, serie, total);
	}

	private void dibujarPorcentajeDentro(Graphics2D g2, int x, int y, int diametro, double anguloMedio, double valor, double total, int posicion) {
		if(valor / total < 0.06) {
			return;
		}
		double radianes = Math.toRadians(anguloMedio);
		double radio = diametro * 0.32;
		double cx = x + diametro / 2.0 + Math.cos(radianes) * radio;
		double cy = y + diametro / 2.0 - Math.sin(radianes) * radio;
		g2.setFont(EstiloGraficas.TEXTO_NEGRILLA);
		// Texto oscuro sobre el amarillo (posicion 3) y blanco sobre los demas.
		g2.setColor(posicion == 3 ? EstiloGraficas.TEXTO_PRINCIPAL : EstiloGraficas.FONDO);
		FontMetrics metricas = g2.getFontMetrics();
		String texto = this.porcentaje(valor, total);
		g2.drawString(texto, (float) (cx - metricas.stringWidth(texto) / 2.0), (float) (cy + metricas.getAscent() / 2.0 - 1));
	}

	private void dibujarLista(Graphics2D g2, int x, Rectangle area, SerieDatos serie, double total) {
		DatosGrafica datos = this.getDatos();
		g2.setFont(EstiloGraficas.TEXTO);
		FontMetrics metricas = g2.getFontMetrics();
		int alto = metricas.getHeight() * 2 + 10;
		int y = area.y + (area.height - alto * datos.getCategorias().size()) / 2;
		for(int i = 0; i < datos.getCategorias().size(); i++) {
			double valor = serie.getValor(i);
			g2.setColor(EstiloGraficas.colorSerie(i));
			g2.fillRoundRect(x, y + 2, 12, 12, 4, 4);
			g2.setFont(EstiloGraficas.TEXTO_NEGRILLA);
			g2.setColor(EstiloGraficas.TEXTO_PRINCIPAL);
			g2.drawString(datos.getCategorias().get(i), x + 20, y + metricas.getAscent());
			g2.setFont(EstiloGraficas.TEXTO);
			g2.setColor(EstiloGraficas.TEXTO_SECUNDARIO);
			g2.drawString(datos.formatear(valor) + " (" + this.porcentaje(valor, total) + ")", x + 20, y + metricas.getHeight() + metricas.getAscent());
			y += alto;
		}
		g2.setColor(EstiloGraficas.TEXTO_SECUNDARIO);
		g2.drawString("Total: " + datos.formatear(total), x, y + metricas.getAscent());
	}

	private String porcentaje(double valor, double total) {
		if(total == 0) {
			return "0%";
		}
		return Math.round(valor * 100 / total) + "%";
	}
}
