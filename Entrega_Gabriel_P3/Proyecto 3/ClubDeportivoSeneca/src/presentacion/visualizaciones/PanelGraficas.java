package presentacion.visualizaciones;

import java.awt.BorderLayout;
import java.awt.event.HierarchyEvent;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import logica.ClubDeportivoSeneca;

/**
 * Panel con todas las graficas, una por pestana. Es lo que muestra la
 * ventana principal (VentanaClub) en la opcion "Graficas"; tambien se
 * puede abrir solo con VentanaGraficas.
 *
 * Cada vez que el panel o una de sus pestanas se muestra, la grafica se
 * vuelve a generar, asi siempre refleja lo ultimo que se registro en el club.
 */
public class PanelGraficas extends JPanel {
	private JTabbedPane pestanas;
	private PanelGraficaConFiltros[] paneles;

	public PanelGraficas(ClubDeportivoSeneca club) {
		this.setLayout(new BorderLayout());

		this.paneles = new PanelGraficaConFiltros[] {
				new PanelGraficaResultados(club),
				new PanelGraficaDesempeno(club),
				new PanelGraficaEvolucion(club),
				new PanelGraficaOcupacion(club),
				new PanelGraficaTorneos(club)
		};

		this.pestanas = new JTabbedPane();
		this.pestanas.addTab("Resultados (pastel)", this.paneles[0]);
		this.pestanas.addTab("Desempeño e ingresos (barras)", this.paneles[1]);
		this.pestanas.addTab("Evolución semanal (líneas)", this.paneles[2]);
		this.pestanas.addTab("Ocupación de instalaciones", this.paneles[3]);
		this.pestanas.addTab("Inscritos en torneos", this.paneles[4]);
		this.pestanas.addChangeListener(e -> this.recargarPestanaActual());
		this.add(this.pestanas, BorderLayout.CENTER);

		this.addHierarchyListener(e -> {
			if((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && this.isShowing()) {
				this.recargarPestanaActual();
			}
		});
		this.recargarPestanaActual();
	}

	public void recargarPestanaActual() {
		this.paneles[this.pestanas.getSelectedIndex()].recargar();
	}

	public void seleccionarPestana(int posicion) {
		this.pestanas.setSelectedIndex(posicion);
	}

	public PanelGraficaConFiltros getPanel(int posicion) {
		return this.paneles[posicion];
	}
}
