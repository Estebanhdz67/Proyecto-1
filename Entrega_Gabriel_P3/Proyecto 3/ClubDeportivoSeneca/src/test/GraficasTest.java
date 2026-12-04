package test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import logica.ArticuloTienda;
import logica.Bebida;
import logica.CanchaConjunto;
import logica.CanchaTenis;
import logica.ClubDeportivoSeneca;
import logica.Futbol;
import logica.Padel;
import logica.ParticipanteExterno;
import logica.PartidoCompetencia;
import logica.PartidoInterno;
import logica.PartidoPractica;
import logica.Ranking;
import logica.Reserva;
import logica.SesionEntrenamiento;
import logica.Socio;
import logica.Tenis;
import logica.UbicacionInventario;
import logica.VentaCafeteria;
import logica.VentaTienda;
import logica.graficas.DatosGrafica;
import logica.graficas.FiltroGrafica;
import logica.graficas.GeneradorDatosGraficas;
import logica.graficas.TipoCompetencia;

/**
 * Pruebas de los cambios de la logica para el Proyecto 3 (historial de
 * ranking, ganador de practica, ingresos sin impuestos, resultado por equipo)
 * y de los datos que arma GeneradorDatosGraficas para cada grafica con sus
 * filtros.
 */
public class GraficasTest {
	private static final double DELTA = 0.001;

	private ClubDeportivoSeneca club;
	private GeneradorDatosGraficas generador;

	@BeforeEach
	public void setUp() throws Exception {
		this.club = new ClubDeportivoSeneca();
		this.club.crearEntrenador("e1", "123", "Entrenador 1", "E1", "DESC1", "Futbol");
		this.club.agregarInstalacion(new CanchaConjunto("CC1", 30, false));
		this.club.agregarInstalacion(new CanchaTenis("CT1", 4, false));
		this.club.agregarDisciplina(new Tenis(2));

		this.club.crearEquipo("Equipo A", 10, new Futbol(), "Mayores");
		this.club.crearEquipo("Equipo B", 10, new Futbol(), "Mayores");
		for(int i = 1; i <= 7; i++) {
			this.club.crearSocio("a" + i, "123", "Jugador A" + i, "A" + i, Date.valueOf("2000-01-10"));
			this.club.inscribirJugadorEquipo("A" + i, "Equipo A", "Campo", i);
			this.club.crearSocio("b" + i, "123", "Jugador B" + i, "B" + i, Date.valueOf("2000-01-10"));
			this.club.inscribirJugadorEquipo("B" + i, "Equipo B", "Campo", i);
		}

		this.club.crearSocio("t1", "123", "Tenista Uno", "T1", Date.valueOf("2000-01-10"));
		this.club.crearSocio("t2", "123", "Tenista Dos", "T2", Date.valueOf("2000-01-10"));
		this.club.inscribirAcademia("T1", "Tenis", "Intermedio");
		this.club.inscribirAcademia("T2", "Tenis", "Intermedio");

		this.club.agregarProducto(new ArticuloTienda("Balon", 100000, "Implementos"));
		this.club.agregarProducto(new Bebida("Cafe", 5000, "Caliente"));
		this.club.agregarUbicacion(new UbicacionInventario("Tienda"));
		this.club.crearExistencia("Balon", "Tienda", 10);

		this.generador = this.club.getGeneradorGraficas();
	}

	private FiltroGrafica filtro(String desde, String hasta) {
		return new FiltroGrafica(LocalDate.parse(desde), LocalDate.parse(hasta));
	}

	private PartidoPractica jugarPractica(String fecha, String ganador, String perdedor) throws Exception {
		Reserva reserva = this.club.reservarInstalacion("T1", "Tenis", "CT1", Date.valueOf(fecha), Time.valueOf("10:00:00"),
				Time.valueOf("11:30:00"), 2, "Sencillos");
		ArrayList<Socio> jugadores = new ArrayList<Socio>();
		jugadores.add(this.club.getSocio("T1"));
		jugadores.add(this.club.getSocio("T2"));
		PartidoPractica partido = this.club.programarPartidoPractica(reserva, jugadores);
		this.club.registrarResultadoPractica(partido, "6-4", this.club.getSocio(ganador), this.club.getSocio(perdedor));
		return partido;
	}

	private PartidoInterno jugarInterno(String fecha, String local, String visitante, String marcador) throws Exception {
		PartidoInterno partido = this.club.programarPartidoInterno(Date.valueOf(fecha), local, visitante);
		this.club.registrarResultadoInterno(partido, marcador);
		return partido;
	}

	// ------------------------------------------------------------------
	// Cambios en la logica
	// ------------------------------------------------------------------

	@Test
	public void rankingCalculaPuntajeEnUnaFechaTest() {
		Socio socio = new Socio("x", "123", "X", "X1", Date.valueOf("2000-01-10"));
		Tenis tenis = new Tenis(2);
		Ranking ranking = new Ranking(1000, Date.valueOf("2026-11-01"), socio, tenis);

		// Se registran en desorden a proposito: el calculo depende de la fecha, no del orden.
		ranking.sumarPuntos(20, Date.valueOf("2026-11-20"), "Victoria");
		ranking.restarPuntos(20, Date.valueOf("2026-11-05"), "Derrota");
		ranking.sumarPuntos(20, Date.valueOf("2026-11-10"), "Victoria");

		assertEquals(1020, ranking.getPuntajeELO(), DELTA);
		assertEquals(3, ranking.getHistorial().size());
		assertEquals(1000, ranking.calcularPuntajeEn(LocalDate.parse("2026-11-04")), DELTA);
		assertEquals(980, ranking.calcularPuntajeEn(LocalDate.parse("2026-11-05")), DELTA);
		assertEquals(1000, ranking.calcularPuntajeEn(LocalDate.parse("2026-11-15")), DELTA);
		assertEquals(1020, ranking.calcularPuntajeEn(LocalDate.parse("2026-11-30")), DELTA);
	}

	@Test
	public void practicaGuardaGanadorYRankingConFechaDelPartidoTest() throws Exception {
		PartidoPractica partido = this.jugarPractica("2026-11-03", "T2", "T1");

		assertEquals("T2", partido.getGanador().getIdSocio());
		assertEquals("Victoria", partido.resultadoPara(this.club.getSocio("T2")));
		assertEquals("Derrota", partido.resultadoPara(this.club.getSocio("T1")));
		Ranking ranking = this.club.getSocio("T2").getRankings().get(0);
		assertEquals(Date.valueOf("2026-11-03"), ranking.getHistorial().get(0).getFecha());
	}

	@Test
	public void ventaTiendaIngresoNetoSinIvaTest() throws Exception {
		HashMap<String, Integer> cantidades = new HashMap<String, Integer>();
		cantidades.put("Balon", 1);
		VentaTienda venta = this.club.registrarVentaTienda("A1", "Tienda", cantidades, null, 0);

		assertEquals(119000, venta.getTotal(), DELTA);
		assertEquals(100000, venta.calcularIngresoNeto(), DELTA);
		assertEquals(19000, venta.calcularImpuestos(), DELTA);
	}

	@Test
	public void ventaCafeteriaIngresoNetoSinImpuestoNiPropinaTest() throws Exception {
		HashMap<String, Integer> cantidades = new HashMap<String, Integer>();
		cantidades.put("Cafe", 2);
		VentaCafeteria venta = this.club.registrarVentaCafeteria("A1", cantidades, 0.10, 0);

		// 10.000 de base + 800 de impoconsumo + 1.000 de propina
		assertEquals(11800, venta.getTotal(), DELTA);
		assertEquals(10000, venta.calcularIngresoNeto(), DELTA);
		assertEquals(800, venta.calcularImpuestos(), DELTA);
	}

	@Test
	public void resultadoPartidoInternoSegunEquipoTest() throws Exception {
		PartidoInterno partido = this.jugarInterno("2026-11-07", "Equipo A", "Equipo B", "3-1");
		assertEquals("Victoria", partido.resultadoPara(this.club.getEquipo("Equipo A")));
		assertEquals("Derrota", partido.resultadoPara(this.club.getEquipo("Equipo B")));

		PartidoInterno empate = this.jugarInterno("2026-11-14", "Equipo A", "Equipo B", "2:2");
		assertEquals("Empate", empate.resultadoPara(this.club.getEquipo("Equipo B")));

		PartidoInterno sinMarcador = this.club.programarPartidoInterno(Date.valueOf("2026-11-21"), "Equipo A", "Equipo B");
		assertNull(sinMarcador.resultadoPara(this.club.getEquipo("Equipo A")));
	}

	// ------------------------------------------------------------------
	// Grafica 1: pastel de resultados
	// ------------------------------------------------------------------

	@Test
	public void resultadosEquipoFiltraPorTipoYFechasTest() throws Exception {
		this.jugarInterno("2026-11-07", "Equipo A", "Equipo B", "3-1");
		this.jugarInterno("2026-11-14", "Equipo B", "Equipo A", "2-0");
		this.jugarInterno("2026-12-20", "Equipo A", "Equipo B", "1-1");

		ArrayList<Socio> nomina = new ArrayList<Socio>();
		for(int i = 1; i <= 7; i++) {
			nomina.add(this.club.getSocio("A" + i));
		}
		this.club.crearCompetencia("Liga ASCUN", "ASCUN", "2026", new Futbol(), "Mayores", "Liga");
		this.club.inscribirEquipoCompetencia("Liga ASCUN", "Equipo A", nomina);
		PartidoCompetencia oficial = this.club.programarPartidoCompetencia(Date.valueOf("2026-11-11"), "Equipo A", "Liga ASCUN", "Rival", "CC1");
		this.club.registrarResultadoCompetencia(oficial, "1-1");

		FiltroGrafica filtro = this.filtro("2026-11-01", "2026-11-30");
		filtro.setNombreEquipo("Equipo A");
		DatosGrafica datos = this.generador.generarResultadosEquipo(filtro);
		// Noviembre: una victoria, una derrota (como visitante) y un empate oficial.
		assertEquals(1, datos.getSeries().get(0).getValor(0), DELTA);
		assertEquals(1, datos.getSeries().get(0).getValor(1), DELTA);
		assertEquals(1, datos.getSeries().get(0).getValor(2), DELTA);

		filtro.setTipoCompetencia(TipoCompetencia.INTERNO);
		datos = this.generador.generarResultadosEquipo(filtro);
		assertEquals(0, datos.getSeries().get(0).getValor(2), DELTA);
		assertEquals(2, datos.getSeries().get(0).calcularTotal(), DELTA);
	}

	@Test
	public void resultadosJugadorIndividualTest() throws Exception {
		this.jugarPractica("2026-11-03", "T1", "T2");
		this.jugarPractica("2026-11-10", "T1", "T2");
		this.jugarPractica("2026-11-17", "T2", "T1");

		FiltroGrafica filtro = this.filtro("2026-11-01", "2026-11-30");
		filtro.setIdSocio("T1");
		DatosGrafica datos = this.generador.generarResultadosJugador(filtro);

		assertEquals(2, datos.getSeries().get(0).getValor(0), DELTA);
		assertEquals(1, datos.getSeries().get(0).getValor(1), DELTA);
		assertTrue(datos.getResumen().contains("67% de victorias"));
	}

	// ------------------------------------------------------------------
	// Grafica 2: barras de estadisticas e ingresos
	// ------------------------------------------------------------------

	@Test
	public void estadisticaJugadoresSumaLosPartidosDelRangoTest() throws Exception {
		PartidoInterno primero = this.jugarInterno("2026-11-07", "Equipo A", "Equipo B", "3-1");
		this.club.registrarEstadisticaFutbol(primero, this.club.getSocio("A1"), 2, 0, 0, 0);
		this.club.registrarEstadisticaFutbol(primero, this.club.getSocio("A2"), 1, 1, 0, 0);
		PartidoInterno segundo = this.jugarInterno("2026-11-14", "Equipo A", "Equipo B", "1-0");
		this.club.registrarEstadisticaFutbol(segundo, this.club.getSocio("A1"), 1, 0, 0, 0);
		PartidoInterno fueraDeRango = this.jugarInterno("2026-12-20", "Equipo A", "Equipo B", "5-0");
		this.club.registrarEstadisticaFutbol(fueraDeRango, this.club.getSocio("A2"), 5, 0, 0, 0);

		FiltroGrafica filtro = this.filtro("2026-11-01", "2026-11-30");
		filtro.setNombreEquipo("Equipo A");
		filtro.setEstadistica("Goles");
		DatosGrafica datos = this.generador.generarEstadisticaJugadores(filtro);

		assertEquals(7, datos.getCategorias().size());
		assertEquals("Jugador A1", datos.getCategorias().get(0));
		assertEquals(3, datos.getSeries().get(0).getValor(0), DELTA);
		assertEquals(1, datos.getSeries().get(0).getValor(1), DELTA);
		assertTrue(datos.getResumen().contains("Líder: Jugador A1"));
	}

	@Test
	public void estadisticaDeOtroDeporteLanzaExcepcionTest() {
		FiltroGrafica filtro = this.filtro("2026-11-01", "2026-11-30");
		filtro.setNombreEquipo("Equipo A");
		filtro.setEstadistica("Aces");

		Exception excepcion = assertThrows(Exception.class, () -> this.generador.generarEstadisticaJugadores(filtro));
		assertEquals("Debe escoger una estadística de Futbol", excepcion.getMessage());
	}

	@Test
	public void ingresosNetosDeCincoDiasTest() throws Exception {
		HashMap<String, Integer> balon = new HashMap<String, Integer>();
		balon.put("Balon", 1);
		HashMap<String, Integer> cafe = new HashMap<String, Integer>();
		cafe.put("Cafe", 2);

		this.club.registrarVentaTiendaEnFecha(Date.valueOf("2026-11-02"), "A1", "Tienda", balon, null, 0);
		this.club.registrarVentaCafeteriaEnFecha(Date.valueOf("2026-11-04"), "A2", cafe, 0.10, 0);
		this.club.registrarVentaCafeteriaEnFecha(Date.valueOf("2026-11-07"), "A2", cafe, 0, 0);
		this.club.registrarMensualidad("A3", "Noviembre", 150000, Date.valueOf("2026-11-06"));

		DatosGrafica datos = this.generador.generarIngresosNetos(LocalDate.parse("2026-11-02"));

		assertEquals(5, datos.getCategorias().size());
		assertEquals(100000, datos.buscarSerie(GeneradorDatosGraficas.TIENDA).getValor(0), DELTA);
		assertEquals(10000, datos.buscarSerie(GeneradorDatosGraficas.CAFETERIA).getValor(2), DELTA);
		assertEquals(150000, datos.buscarSerie(GeneradorDatosGraficas.MENSUALIDADES).getValor(4), DELTA);
		// La venta del 7 de noviembre queda fuera de los 5 dias.
		assertEquals(10000, datos.buscarSerie(GeneradorDatosGraficas.CAFETERIA).calcularTotal(), DELTA);
	}

	// ------------------------------------------------------------------
	// Grafica 3: lineas de ranking y asistencia
	// ------------------------------------------------------------------

	@Test
	public void evolucionRankingPorSemanaTest() throws Exception {
		this.jugarPractica("2026-11-03", "T1", "T2");
		this.jugarPractica("2026-11-10", "T1", "T2");
		this.jugarPractica("2026-11-17", "T2", "T1");

		FiltroGrafica filtro = this.filtro("2026-11-02", "2026-11-22");
		filtro.setIdSocio("T1");
		DatosGrafica datos = this.generador.generarEvolucionRanking(filtro);

		assertEquals(3, datos.getCategorias().size());
		assertEquals("Tenis", datos.getSeries().get(0).getNombre());
		assertEquals(1020, datos.getSeries().get(0).getValor(0), DELTA);
		assertEquals(1040, datos.getSeries().get(0).getValor(1), DELTA);
		assertEquals(1020, datos.getSeries().get(0).getValor(2), DELTA);
	}

	@Test
	public void asistenciaEquipoPorSemanaTest() throws Exception {
		SesionEntrenamiento sesion = this.club.crearSesion(Date.valueOf("2026-11-03"), Time.valueOf("08:00:00"), 90, "E1", "CC1",
				this.club.getEquipo("Equipo A"), null);
		this.club.convocarEquipo(sesion, this.club.getEquipo("Equipo A"));
		for(int i = 1; i <= 5; i++) {
			this.club.registrarAsistencia(sesion, "A" + i, "Asistio");
		}
		this.club.registrarAsistencia(sesion, "A6", "Tarde");
		this.club.registrarAsistencia(sesion, "A7", "Falto");

		FiltroGrafica filtro = this.filtro("2026-11-02", "2026-11-15");
		filtro.setNombreEquipo("Equipo A");
		DatosGrafica datos = this.generador.generarAsistenciaEquipo(filtro);

		assertEquals(2, datos.getCategorias().size());
		assertEquals(6 * 100.0 / 7, datos.getSeries().get(0).getValor(0), DELTA);
		// La segunda semana no tuvo entrenamientos: queda sin dato.
		assertTrue(Double.isNaN(datos.getSeries().get(0).getValor(1)));
	}

	// ------------------------------------------------------------------
	// Grafica complementaria: ocupacion de instalaciones
	// ------------------------------------------------------------------

	@Test
	public void ocupacionSumaReservasYEntrenamientosPorDiaTest() throws Exception {
		this.jugarPractica("2026-11-03", "T1", "T2");
		this.club.crearSesion(Date.valueOf("2026-11-06"), Time.valueOf("08:00:00"), 120, "E1", "CC1", this.club.getEquipo("Equipo A"), null);

		DatosGrafica datos = this.generador.generarOcupacionInstalaciones(this.filtro("2026-11-01", "2026-11-30"));
		assertEquals(7, datos.getCategorias().size());
		// 3 de noviembre de 2026 es martes y el 6 es viernes.
		assertEquals(1.5, datos.buscarSerie("CT1").getValor(1), DELTA);
		assertEquals(2, datos.buscarSerie("CC1").getValor(4), DELTA);

		FiltroGrafica soloTenis = this.filtro("2026-11-01", "2026-11-30");
		soloTenis.setTipoInstalacion("Cancha de tenis");
		datos = this.generador.generarOcupacionInstalaciones(soloTenis);
		assertEquals(1, datos.getSeries().size());
	}

	// ------------------------------------------------------------------
	// Grafica complementaria: inscritos en torneos
	// ------------------------------------------------------------------

	@Test
	public void inscritosTorneosAumentaAlInscribirTest() throws Exception {
		this.club.crearTorneo("T1", "Copa Padel", "Intermedio", 10, Date.valueOf("2026-11-20"), "Recreativo", "Liga", null, new Padel(4), 0.10);
		FiltroGrafica filtro = this.filtro("2026-11-01", "2026-11-30");

		DatosGrafica antes = this.generador.generarInscritosTorneos(filtro);
		assertEquals(0, antes.buscarSerie("Inscritos").getValor(0), DELTA);
		assertEquals(10, antes.buscarSerie("Cupos libres").getValor(0), DELTA);

		ParticipanteExterno participante = new ParticipanteExterno("100", "Paula", 1200);
		this.club.registrarNivelTorneo("T1", participante, "Intermedio");
		this.club.inscribirParticipanteTorneo("T1", participante, false);

		DatosGrafica despues = this.club.getGeneradorGraficas().generarInscritosTorneos(filtro);
		assertEquals(1, despues.buscarSerie("Inscritos").getValor(0), DELTA);
		assertEquals(9, despues.buscarSerie("Cupos libres").getValor(0), DELTA);

		filtro.setTipoTorneo("Competitivo");
		assertEquals(0, this.generador.generarInscritosTorneos(filtro).getCategorias().size());
	}

	@Test
	public void filtroConFechasInvertidasLanzaExcepcionTest() {
		FiltroGrafica filtro = this.filtro("2026-11-30", "2026-11-01");
		filtro.setNombreEquipo("Equipo A");

		Exception excepcion = assertThrows(Exception.class, () -> this.generador.generarResultadosEquipo(filtro));
		assertEquals("La fecha inicial no puede ser posterior a la fecha final", excepcion.getMessage());
	}
}
