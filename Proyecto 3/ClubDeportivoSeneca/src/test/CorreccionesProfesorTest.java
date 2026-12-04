package test;

import static org.junit.jupiter.api.Assertions.*;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import logica.*;

public class CorreccionesProfesorTest {

    @Test
    public void clasificacionPreferencialSoloParaLosMejores() throws Exception {
        ClubDeportivoSeneca club = new ClubDeportivoSeneca();
        Torneo torneo = club.crearTorneo("A", "Padel", "Intermedio", 10, Date.valueOf("2026-11-09"),
                "Recreativo", "Liga", null, new Padel(4), 0.1);
        ArrayList<ParticipanteTorneo> participantes = new ArrayList<ParticipanteTorneo>();
        for(int i = 0; i < 10; i++) {
            ParticipanteExterno p = new ParticipanteExterno("" + i, "P" + i, 1000 - i * 20);
            torneo.registrarNivelParticipante(p, "Intermedio");
            participantes.add(p);
        }
        torneo.configurarClasificacionPreferencial(participantes);
        assertThrows(Exception.class, () -> torneo.inscribir(participantes.get(8), true));
        assertNotNull(torneo.inscribir(participantes.get(0), true));
    }

    @Test
    public void nivelIncompatibleSeRechaza() throws Exception {
        Torneo torneo = new TorneoRecreativo("T", "Padel", "Intermedio", 10, Date.valueOf("2026-11-09"), new Liga(),
                null, new Padel(4), .1);
        ParticipanteExterno p = new ParticipanteExterno("1", "Ana", 900);
        torneo.registrarNivelParticipante(p, "Avanzado");
        assertThrows(Exception.class, () -> torneo.inscribir(p, false));
    }

    @Test
    public void pagoSoloUnaVezYConInscripcion() throws Exception {
        TorneoCompetitivo torneo = new TorneoCompetitivo("T", "Padel", "Intermedio", 8, Date.valueOf("2026-11-09"),
                new Liga(), null, new Padel(4), 50000);
        ParticipanteExterno p = new ParticipanteExterno("1", "Ana", 900);
        torneo.registrarNivelParticipante(p, "Intermedio");
        assertThrows(Exception.class, () -> torneo.registrarPago(p, 50000));
        torneo.inscribir(p, false);
        torneo.registrarPago(p, 50000);
        assertThrows(Exception.class, () -> torneo.registrarPago(p, 50000));
        assertEquals(50000, torneo.getTotalRecaudado(), .001);
    }

    @Test
    public void bonoSoloAlCampeonYNoRepetido() throws Exception {
        TorneoRecreativo torneo = new TorneoRecreativo("T", "Padel", "Intermedio", 8,
                Date.valueOf("2026-11-09"), new Liga(), null, new Padel(4), .1);
        ParticipanteExterno a = new ParticipanteExterno("1", "Ana", 900);
        ParticipanteExterno b = new ParticipanteExterno("2", "Beto", 800);
        torneo.registrarNivelParticipante(a, "Intermedio");
        torneo.registrarNivelParticipante(b, "Intermedio");
        torneo.inscribir(a, false);
        torneo.inscribir(b, false);
        EncuentroTorneo encuentro = new EncuentroTorneo(Date.valueOf("2026-11-09"), a, b);
        torneo.agregarEncuentro(encuentro);
        torneo.iniciarTorneo();
        torneo.finalizarTorneo();
        assertThrows(Exception.class, () -> torneo.generarBono(a));
        encuentro.registrarResultado("2-1");
        assertThrows(Exception.class, () -> torneo.generarBono(b));
        assertNotNull(torneo.generarBono(a));
        assertThrows(Exception.class, () -> torneo.generarBono(a));
    }

    @Test
    public void posicionesPorResultadosNoPorInscripcion() throws Exception {
        TorneoRecreativo torneo = new TorneoRecreativo("T", "Padel", "Intermedio", 8,
                Date.valueOf("2026-11-09"), new Liga(), null, new Padel(4), .1);
        ParticipanteExterno a = new ParticipanteExterno("1", "Ana", 900);
        ParticipanteExterno b = new ParticipanteExterno("2", "Beto", 800);
        torneo.registrarNivelParticipante(a, "Intermedio");
        torneo.registrarNivelParticipante(b, "Intermedio");
        torneo.inscribir(a, false);
        torneo.inscribir(b, false);
        EncuentroTorneo encuentro = new EncuentroTorneo(Date.valueOf("2026-11-09"), a, b);
        encuentro.registrarResultado("0-1");
        torneo.agregarEncuentro(encuentro);
        String resultado = torneo.consultarHistorial();
        assertTrue(resultado.contains("1. Beto - 3 puntos"));
        assertTrue(resultado.contains("2. Ana - 0 puntos"));
    }

    @Test
    public void coberturaDetectaHuecoDeQuinceMinutos() throws Exception {
        ClubDeportivoSeneca club = new ClubDeportivoSeneca();
        club.crearEntrenador("e1", "123", "Entrenador A", "E1", "D1", "Futbol");
        club.crearEntrenador("e2", "123", "Entrenador B", "E2", "D2", "Futbol");
        club.crearFisioterapeuta("f1", "123", "Fisio A", "F1", "D3", "General");
        String[] dias = {"Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado", "Domingo"};
        for(String d : dias) {
            club.asignarTurno("E1", d, Time.valueOf("06:00:00"), Time.valueOf("22:00:00"));
            club.asignarTurno("E2", d, Time.valueOf("06:00:00"), Time.valueOf("22:00:00"));
            if(d.equals("Lunes")) {
                club.asignarTurno("F1", d, Time.valueOf("06:00:00"), Time.valueOf("10:15:00"));
                club.asignarTurno("F1", d, Time.valueOf("10:45:00"), Time.valueOf("22:00:00"));
            }else club.asignarTurno("F1", d, Time.valueOf("06:00:00"), Time.valueOf("22:00:00"));
        }
        assertFalse(club.cumpleMinimoPersonal());
    }

    @Test
    public void estadisticaRechazaSocioAjenoYDuplicado() throws Exception {
        ClubDeportivoSeneca club = new ClubDeportivoSeneca();
        Socio ajeno = new Socio("x", "1", "Ajeno", "X", Date.valueOf("2000-01-01"));
        Equipo a = new Equipo("A", 15, new Futbol(), "Mayores");
        Equipo b = new Equipo("B", 15, new Futbol(), "Mayores");
        // PartidoCompetencia no exige minimo de jugadores; permite verificar centralmente la membresia.
        Partido partido = new PartidoCompetencia(Date.valueOf("2026-11-09"), a, null, "Rival", "Cancha");
        assertThrows(Exception.class, () -> club.registrarEstadisticaFutbol(partido, ajeno, 1, 0, 0, 0));
        assertEquals(0, partido.getEstadisticas().size());
    }
}
