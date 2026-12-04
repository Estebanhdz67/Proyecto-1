package presentacion.visualizaciones;

import javax.swing.table.AbstractTableModel;

import logica.graficas.DatosGrafica;

/**
 * Muestra los mismos datos de la grafica como tabla: una fila por categoria
 * y una columna por serie. Sirve para leer los valores exactos y para quien
 * no distingue bien los colores.
 */
public class TablaDatosGrafica extends AbstractTableModel {
	private DatosGrafica datos;

	public void setDatos(DatosGrafica datos) {
		this.datos = datos;
		this.fireTableStructureChanged();
	}

	@Override
	public int getRowCount() {
		if(this.datos == null) {
			return 0;
		}
		return this.datos.getCategorias().size();
	}

	@Override
	public int getColumnCount() {
		if(this.datos == null) {
			return 0;
		}
		return this.datos.getSeries().size() + 1;
	}

	@Override
	public String getColumnName(int columna) {
		if(columna == 0) {
			return this.datos.getEtiquetaEjeX();
		}
		return this.datos.getSeries().get(columna - 1).getNombre();
	}

	@Override
	public Object getValueAt(int fila, int columna) {
		if(columna == 0) {
			return this.datos.getCategorias().get(fila);
		}
		return this.datos.formatear(this.datos.getSeries().get(columna - 1).getValor(fila));
	}
}
