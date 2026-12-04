package presentacion.visualizaciones;

import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import logica.ClubDeportivoSeneca;
import presentacion.DatosHistoricos;
import presentacion.DatosIniciales;

/**
 * Ventana con el panel de graficas. La ventana del administrador la abre con
 * new VentanaGraficas(club).setVisible(true), pasandole el mismo club que ya
 * esta usando, asi las graficas muestran los datos en memoria.
 *
 * El main sirve para abrir solo las graficas mientras se integra el resto de
 * la interfaz: carga el archivo de datos y, si esta vacio (o es del formato
 * viejo), carga los datos iniciales e historicos y los guarda.
 */
public class VentanaGraficas extends JFrame {

	public VentanaGraficas(ClubDeportivoSeneca club) {
		super("Club Deportivo Séneca - Gráficas");
		this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		this.add(new PanelGraficas(club));
		this.setMinimumSize(new Dimension(900, 600));
		this.setSize(1180, 720);
		this.setLocationRelativeTo(null);
	}

	public static void main(String[] args) {
		ClubDeportivoSeneca club = new ClubDeportivoSeneca();
		club.leerSerializable();
		if(club.getUsuarios().isEmpty()) {
			DatosIniciales.cargar(club);
			DatosHistoricos.cargar(club);
			club.escribirSerializable();
		}

		SwingUtilities.invokeLater(() -> {
			try {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			}catch(Exception e) {
				// Si no se puede, se usa el aspecto por defecto de Swing.
			}
			VentanaGraficas ventana = new VentanaGraficas(club);
			ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			ventana.setVisible(true);
		});
	}
}
