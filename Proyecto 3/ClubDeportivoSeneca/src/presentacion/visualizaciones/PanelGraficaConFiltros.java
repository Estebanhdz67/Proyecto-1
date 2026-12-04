package presentacion.visualizaciones;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;

import logica.ClubDeportivoSeneca;
import logica.graficas.DatosGrafica;
import logica.graficas.FiltroGrafica;
import logica.graficas.GeneradorDatosGraficas;

/**
 * Pestana de graficas con su fila de filtros arriba, la grafica (o su tabla)
 * en el centro y un resumen en texto abajo. Cada vez que cambia un filtro la
 * grafica se vuelve a generar con la informacion actual del club.
 *
 * Las subclases crean sus filtros en el constructor y definen como cargar las
 * opciones de los combos y que metodo del generador llamar.
 */
public abstract class PanelGraficaConFiltros extends JPanel {
	protected static final int SEMANAS_POR_DEFECTO = 8;

	protected ClubDeportivoSeneca club;
	private JPanel panelFiltros;
	private GraficaBase grafica;
	private TablaDatosGrafica modeloTabla;
	private JLabel resumen;
	private boolean cargando;

	protected SelectorFecha fechaDesde;
	protected SelectorFecha fechaHasta;
	protected JPanel campoDesde;
	protected JPanel campoHasta;

	public PanelGraficaConFiltros(ClubDeportivoSeneca club, GraficaBase grafica) {
		this.club = club;
		this.grafica = grafica;
		this.setLayout(new BorderLayout(0, 8));
		this.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		this.panelFiltros = new JPanel(new FilaFiltrosLayout(FlowLayout.LEFT, 10, 4));
		this.add(this.panelFiltros, BorderLayout.NORTH);

		this.modeloTabla = new TablaDatosGrafica();
		JTable tabla = new JTable(this.modeloTabla);
		tabla.setFillsViewportHeight(true);
		JTabbedPane vistas = new JTabbedPane(JTabbedPane.BOTTOM);
		vistas.addTab("Gráfica", grafica);
		vistas.addTab("Tabla de datos", new JScrollPane(tabla));
		this.add(vistas, BorderLayout.CENTER);

		this.resumen = new JLabel(" ");
		this.resumen.setFont(EstiloGraficas.TEXTO);
		this.add(this.resumen, BorderLayout.SOUTH);

		this.fechaDesde = new SelectorFecha(LocalDate.now().minusWeeks(SEMANAS_POR_DEFECTO));
		this.fechaHasta = new SelectorFecha(LocalDate.now());
		this.fechaDesde.alCambiar(e -> this.actualizar());
		this.fechaHasta.alCambiar(e -> this.actualizar());

		// Mientras la subclase arma sus filtros no se dibuja nada.
		this.cargando = true;
	}

	/**
	 * Cada subclase lo llama al final de su constructor, cuando ya creo todos
	 * sus filtros. Desde ese momento los cambios en los filtros redibujan.
	 */
	protected void terminarConstruccion() {
		this.cargando = false;
	}

	/**
	 * Vuelve a llenar los combos con la informacion actual del club
	 * (por ejemplo, si se creo un equipo nuevo).
	 */
	protected abstract void recargarOpciones() throws Exception;

	/**
	 * Le pide al generador de la logica los datos segun los filtros actuales.
	 */
	protected abstract DatosGrafica generarDatos() throws Exception;

	// ------------------------------------------------------------------

	/**
	 * Recarga las opciones de los filtros y vuelve a dibujar la grafica.
	 */
	public void recargar() {
		this.cargando = true;
		try {
			this.recargarOpciones();
		}catch(Exception e) {
			this.mostrarError(e.getMessage());
		}finally {
			this.cargando = false;
		}
		this.actualizar();
	}

	/**
	 * Genera otra vez la grafica con los filtros actuales.
	 */
	public void actualizar() {
		if(this.cargando) {
			return;
		}
		try {
			DatosGrafica datos = this.generarDatos();
			this.grafica.setDatos(datos);
			this.modeloTabla.setDatos(datos);
			this.resumen.setForeground(EstiloGraficas.TEXTO_PRINCIPAL);
			this.resumen.setText(datos.getResumen());
		}catch(Exception e) {
			this.mostrarError(e.getMessage());
		}
	}

	private void mostrarError(String mensaje) {
		this.grafica.mostrarError(mensaje);
		this.modeloTabla.setDatos(null);
		this.resumen.setForeground(EstiloGraficas.ERROR);
		this.resumen.setText(mensaje);
	}

	/**
	 * Mientras se llenan los combos no se debe redibujar en cada cambio.
	 */
	protected void ejecutarSinActualizar(Runnable accion) {
		boolean estabaCargando = this.cargando;
		this.cargando = true;
		try {
			accion.run();
		}finally {
			this.cargando = estabaCargando;
		}
	}

	protected GeneradorDatosGraficas generador() {
		return this.club.getGeneradorGraficas();
	}

	public GraficaBase getGrafica() {
		return grafica;
	}

	// ------------------------------------------------------------------
	// Ayudas para construir los filtros
	// ------------------------------------------------------------------

	/**
	 * Agrega una etiqueta y su componente a la fila de filtros. Devuelve el
	 * panelito que los contiene, para poder ocultarlos juntos.
	 */
	protected JPanel agregarFiltro(String etiqueta, JComponent componente) {
		JPanel campo = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
		campo.add(new JLabel(etiqueta));
		campo.add(componente);
		this.panelFiltros.add(campo);
		return campo;
	}

	protected void agregarRangoFechas() {
		this.campoDesde = this.agregarFiltro("Desde", this.fechaDesde);
		this.campoHasta = this.agregarFiltro("Hasta", this.fechaHasta);
	}

	protected void agregarBotonActualizar() {
		JButton boton = new JButton("Actualizar");
		boton.setToolTipText("Vuelve a leer la información del club");
		boton.addActionListener(e -> this.recargar());
		this.panelFiltros.add(boton);
	}

	protected <T> JComboBox<T> crearCombo() {
		JComboBox<T> combo = new JComboBox<T>();
		combo.addActionListener(e -> this.actualizar());
		return combo;
	}

	protected FiltroGrafica crearFiltroFechas() {
		return new FiltroGrafica(this.fechaDesde.getFecha(), this.fechaHasta.getFecha());
	}

	/**
	 * Llena un combo con las opciones (valor -> texto) y deja seleccionado el
	 * mismo valor que tenia antes, si todavia existe.
	 */
	protected void llenarCombo(JComboBox<OpcionFiltro> combo, LinkedHashMap<String, String> opciones, String textoTodos) {
		String anterior = this.valorSeleccionado(combo);
		combo.removeAllItems();
		if(textoTodos != null) {
			combo.addItem(new OpcionFiltro(null, textoTodos));
		}
		for(Map.Entry<String, String> opcion : opciones.entrySet()) {
			OpcionFiltro item = new OpcionFiltro(opcion.getKey(), opcion.getValue());
			combo.addItem(item);
			if(opcion.getKey().equals(anterior)) {
				combo.setSelectedItem(item);
			}
		}
	}

	protected String valorSeleccionado(JComboBox<OpcionFiltro> combo) {
		OpcionFiltro opcion = (OpcionFiltro) combo.getSelectedItem();
		if(opcion == null) {
			return null;
		}
		return opcion.getValor();
	}

	/**
	 * Valor obligatorio de un combo; si no hay nada que escoger lanza una
	 * excepcion con un mensaje para el usuario.
	 */
	protected String valorObligatorio(JComboBox<OpcionFiltro> combo, String mensaje) throws Exception {
		String valor = this.valorSeleccionado(combo);
		if(valor == null) {
			throw new Exception(mensaje);
		}
		return valor;
	}
}
