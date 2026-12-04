package test;

import javax.swing.SwingUtilities;
import java.sql.Date;
import logica.ClubDeportivoSeneca;
import presentacion.visualizaciones.PanelGraficas;
import presentacion.grafica.PanelInicio;

public class PruebaInterfazP3 {
    public static void main(String[] args) throws Exception {
        ClubDeportivoSeneca club = new ClubDeportivoSeneca();
        if (club.getSocios().size() != 0) throw new Exception("Estado inicial incorrecto");
        club.crearSocio("prueba", "clave", "Persona de prueba", "P3-1", Date.valueOf("2001-06-01"));
        if (club.getSocios().size() != 1) throw new Exception("No se creó socio");
        if (club.iniciarSesion("prueba", "clave") == null) throw new Exception("No se inició sesión");
        club.cerrarSesion();
        boolean duplicado = false;
        try { club.crearSocio("prueba", "clave", "Otra", "P3-2", Date.valueOf("2001-01-01")); }
        catch (Exception e) { duplicado = true; }
        if (!duplicado) throw new Exception("No se detectó duplicado");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                PanelInicio inicio = new PanelInicio(club);
                PanelGraficas graficas = new PanelGraficas(club);
                if (inicio.getComponentCount() == 0 || graficas.getComponentCount() == 0)
                    throw new RuntimeException("La interfaz no construyó sus paneles");
            }
        });
        System.out.println("OK: 5 verificaciones de lógica/interfaz (sin modificar datos guardados).");
    }
}
