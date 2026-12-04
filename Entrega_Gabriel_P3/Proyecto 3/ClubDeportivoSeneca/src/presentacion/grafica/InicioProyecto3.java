package presentacion.grafica;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import logica.ClubDeportivoSeneca;
import presentacion.DatosHistoricos;
import presentacion.DatosIniciales;

public class InicioProyecto3 {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("No se pudo cambiar el aspecto de Swing");
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ClubDeportivoSeneca club = new ClubDeportivoSeneca();
                club.leerSerializable();
                // Si no hay archivo de datos (o es de una version anterior que ya no se
                // puede leer), se cargan los datos iniciales y el historico para las graficas.
                if (club.getUsuarios().isEmpty()) {
                    DatosIniciales.cargar(club);
                    DatosHistoricos.cargar(club);
                    club.escribirSerializable();
                }
                new VentanaClub(club);
            }
        });
    }
}
