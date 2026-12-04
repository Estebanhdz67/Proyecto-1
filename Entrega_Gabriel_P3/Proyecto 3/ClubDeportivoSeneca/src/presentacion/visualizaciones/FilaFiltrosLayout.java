package presentacion.visualizaciones;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;

import javax.swing.SwingUtilities;

/**
 * FlowLayout que si se queda sin espacio pasa los filtros a otra fila y
 * ademas le avisa al contenedor que necesita mas alto. El FlowLayout normal
 * tambien parte la fila, pero sigue pidiendo el alto de una sola fila y los
 * filtros de abajo quedan cortados cuando la ventana es angosta.
 */
public class FilaFiltrosLayout extends FlowLayout {

	public FilaFiltrosLayout(int alineacion, int espacioHorizontal, int espacioVertical) {
		super(alineacion, espacioHorizontal, espacioVertical);
	}

	/**
	 * Si al acomodar los filtros cambio el numero de filas, se pide que la
	 * ventana vuelva a calcular el espacio de la fila de filtros.
	 */
	@Override
	public void layoutContainer(Container contenedor) {
		super.layoutContainer(contenedor);
		int altoNecesario = this.preferredLayoutSize(contenedor).height;
		if(contenedor.getHeight() != altoNecesario) {
			SwingUtilities.invokeLater(() -> contenedor.revalidate());
		}
	}

	@Override
	public Dimension preferredLayoutSize(Container contenedor) {
		return this.calcularTamano(contenedor, true);
	}

	@Override
	public Dimension minimumLayoutSize(Container contenedor) {
		Dimension minimo = this.calcularTamano(contenedor, false);
		minimo.width -= this.getHgap() + 1;
		return minimo;
	}

	private Dimension calcularTamano(Container contenedor, boolean preferido) {
		synchronized (contenedor.getTreeLock()) {
			int anchoDisponible = contenedor.getSize().width;
			Container padre = contenedor;
			while(anchoDisponible == 0 && padre.getParent() != null) {
				padre = padre.getParent();
				anchoDisponible = padre.getSize().width;
			}
			if(anchoDisponible == 0) {
				anchoDisponible = Integer.MAX_VALUE;
			}

			Insets bordes = contenedor.getInsets();
			int anchoMaximo = anchoDisponible - (bordes.left + bordes.right + this.getHgap() * 2);
			Dimension total = new Dimension(0, 0);
			int anchoFila = 0;
			int altoFila = 0;

			for(Component componente : contenedor.getComponents()) {
				if(!componente.isVisible()) {
					continue;
				}
				Dimension tamano = preferido ? componente.getPreferredSize() : componente.getMinimumSize();
				if(anchoFila + tamano.width > anchoMaximo && anchoFila > 0) {
					this.agregarFila(total, anchoFila, altoFila);
					anchoFila = 0;
					altoFila = 0;
				}
				if(anchoFila > 0) {
					anchoFila += this.getHgap();
				}
				anchoFila += tamano.width;
				altoFila = Math.max(altoFila, tamano.height);
			}
			this.agregarFila(total, anchoFila, altoFila);

			total.width += bordes.left + bordes.right + this.getHgap() * 2;
			total.height += bordes.top + bordes.bottom + this.getVgap() * 2;
			return total;
		}
	}

	private void agregarFila(Dimension total, int anchoFila, int altoFila) {
		total.width = Math.max(total.width, anchoFila);
		if(total.height > 0) {
			total.height += this.getVgap();
		}
		total.height += altoFila;
	}
}
