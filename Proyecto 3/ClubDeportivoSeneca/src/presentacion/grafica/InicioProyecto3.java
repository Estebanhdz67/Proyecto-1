package presentacion.grafica;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import logica.ClubDeportivoSeneca;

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
                new VentanaClub(club);
            }
        });
    }
}
