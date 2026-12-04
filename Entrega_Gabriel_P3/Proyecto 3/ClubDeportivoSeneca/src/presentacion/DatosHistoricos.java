package presentacion;

import java.sql.Date;
import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

import logica.Baloncesto;
import logica.ClubDeportivoSeneca;
import logica.Equipo;
import logica.InscripcionEquipo;
import logica.ParticipanteExterno;
import logica.Partido;
import logica.PartidoCompetencia;
import logica.PartidoInterno;
import logica.PartidoPractica;
import logica.Reserva;
import logica.SesionEntrenamiento;
import logica.Socio;

/**
 * Actividad de las ultimas semanas para que las graficas tengan datos desde
 * la primera ejecucion: partidos internos y de competencia con estadisticas,
 * entrenamientos con asistencia, partidos de practica (que mueven el ranking),
 * ventas de tienda y cafeteria y pagos de mensualidades.
 *
 * Se ejecuta despues de DatosIniciales.cargar(club), porque usa sus socios,
 * equipos, instalaciones y productos. Las fechas se calculan hacia atras desde
 * hoy, asi las graficas siempre muestran informacion reciente. Se usa una
 * semilla fija para que los datos salgan iguales cada vez.
 */
public class DatosHistoricos {
	private static final int SEMANAS = 8;
	private static final String[] RIVALES = {"Uniandes B", "Javeriana", "Rosario", "Externado", "Sabana", "Nacional", "Central", "Tadeo"};

	private ClubDeportivoSeneca club;
	private Random azar;
	private LocalDate hoy;
	private LocalDate primerLunes;

	private DatosHistoricos(ClubDeportivoSeneca club) {
		this.club = club;
		this.azar = new Random(2026);
		this.hoy = LocalDate.now();
		this.primerLunes = this.hoy.with(DayOfWeek.MONDAY).minusWeeks(SEMANAS - 1);
	}

	public static void cargar(ClubDeportivoSeneca club) {
		DatosHistoricos datos = new DatosHistoricos(club);
		try {
			datos.cargarAcademiasYEquipos();
			datos.cargarPartidosInternos();
			datos.cargarPartidosCompetencia();
			datos.cargarEntrenamientos();
			datos.cargarPartidosPractica();
			datos.cargarVentas();
			datos.cargarMensualidades();
			datos.cargarInscripcionesTorneos();
		} catch (Exception e) {
			System.out.println("No se pudieron cargar todos los datos historicos: " + e.getMessage());
		}
	}

	// ------------------------------------------------------------------

	private void cargarAcademiasYEquipos() throws Exception {
		this.club.inscribirAcademia("S5", "Tenis", "Intermedio");
		this.club.inscribirAcademia("S8", "TenisMesa", "Intermedio");
		this.club.inscribirAcademia("S9", "TenisMesa", "Intermedio");
		this.club.inscribirAcademia("S10", "TenisMesa", "Avanzado");

		this.club.crearEquipo("Celtics Sub17", 10, new Baloncesto(), "Sub17");
		this.club.inscribirJugadorEquipo("S1", "Celtics Sub17", "Base", 4);
		this.club.inscribirJugadorEquipo("S3", "Celtics Sub17", "Escolta", 7);
		this.club.inscribirJugadorEquipo("S5", "Celtics Sub17", "Alero", 9);
		this.club.inscribirJugadorEquipo("S8", "Celtics Sub17", "Ala-pivot", 19);
		this.club.inscribirJugadorEquipo("S10", "Celtics Sub17", "Pivot", 6);
		this.club.inscribirJugadorEquipo("S12", "Celtics Sub17", "Alero", 11);

		this.club.crearCompetencia("Copa ASCUN Futbol", "ASCUN", "2026-2", this.club.getEquipo("Real Madrid Sub17").getDeporte(), "Sub17", "Liga");
		this.club.inscribirEquipoCompetencia("Copa ASCUN Futbol", "Real Madrid Sub17", this.jugadores("Real Madrid Sub17"));
		this.club.inscribirEquipoCompetencia("Copa ASCUN Futbol", "Barcelona Sub17", this.jugadores("Barcelona Sub17"));

		this.club.crearCompetencia("Liga Bogota Baloncesto", "Liga de Bogota", "2026-2", this.club.getEquipo("Celtics Sub17").getDeporte(), "Sub17", "Liga");
		this.club.inscribirEquipoCompetencia("Liga Bogota Baloncesto", "Celtics Sub17", this.jugadores("Celtics Sub17"));
	}

	/**
	 * Un clasico Real Madrid - Barcelona cada sabado.
	 */
	private void cargarPartidosInternos() throws Exception {
		for(int semana = 0; semana < SEMANAS; semana++) {
			LocalDate sabado = this.primerLunes.plusWeeks(semana).plusDays(5);
			if(sabado.isAfter(this.hoy)) {
				continue;
			}
			boolean local = semana % 2 == 0;
			String equipoLocal = local ? "Real Madrid Sub17" : "Barcelona Sub17";
			String equipoVisitante = local ? "Barcelona Sub17" : "Real Madrid Sub17";
			PartidoInterno partido = this.club.programarPartidoInterno(Date.valueOf(sabado), equipoLocal, equipoVisitante);

			int golesLocal = this.registrarGolesFutbol(partido, this.club.getEquipo(equipoLocal), 4);
			int golesVisitante = this.registrarGolesFutbol(partido, this.club.getEquipo(equipoVisitante), 3);
			this.club.registrarResultadoInterno(partido, golesLocal + "-" + golesVisitante);
		}
	}

	/**
	 * Partidos de liga de futbol (miercoles) y de baloncesto (jueves) contra
	 * otras universidades.
	 */
	private void cargarPartidosCompetencia() throws Exception {
		for(int semana = 0; semana < SEMANAS; semana++) {
			LocalDate lunes = this.primerLunes.plusWeeks(semana);
			LocalDate miercoles = lunes.plusDays(2);
			LocalDate jueves = lunes.plusDays(3);

			if(!miercoles.isAfter(this.hoy)) {
				String equipo = semana % 2 == 0 ? "Real Madrid Sub17" : "Barcelona Sub17";
				PartidoCompetencia partido = this.club.programarPartidoCompetencia(Date.valueOf(miercoles), equipo,
						"Copa ASCUN Futbol", RIVALES[semana], "Santiago Bernabeu");
				int goles = this.registrarGolesFutbol(partido, this.club.getEquipo(equipo), 4);
				int golesRival = this.azar.nextInt(4);
				this.club.registrarResultadoCompetencia(partido, goles + "-" + golesRival);
			}

			if(!jueves.isAfter(this.hoy)) {
				PartidoCompetencia partido = this.club.programarPartidoCompetencia(Date.valueOf(jueves), "Celtics Sub17",
						"Liga Bogota Baloncesto", RIVALES[(semana + 3) % RIVALES.length], "Santiago Bernabeu");
				int puntos = 0;
				for(Socio socio : this.jugadores("Celtics Sub17")) {
					int puntosJugador = 2 + this.azar.nextInt(14) + (socio.getIdSocio().equals("S5") ? 6 : 0);
					puntos += puntosJugador;
					this.club.registrarEstadisticaBaloncesto(partido, socio, puntosJugador, 1 + this.azar.nextInt(9));
				}
				int puntosRival = puntos - 12 + this.azar.nextInt(25);
				if(puntosRival == puntos) {
					puntosRival++;
				}
				this.club.registrarResultadoCompetencia(partido, puntos + "-" + puntosRival);
			}
		}
	}

	/**
	 * Reparte goles al azar entre los jugadores (los delanteros tienen mas
	 * opciones) y registra una estadistica por jugador. Devuelve los goles.
	 */
	private int registrarGolesFutbol(Partido partido, Equipo equipo, int maximo) throws Exception {
		ArrayList<Socio> jugadores = this.jugadores(equipo.getNombre());
		int goles = this.azar.nextInt(maximo + 1);
		int[] golesJugador = new int[jugadores.size()];
		for(int i = 0; i < goles; i++) {
			int elegido = this.azar.nextInt(jugadores.size() + 3);
			if(elegido >= jugadores.size()) {
				elegido = 1 + (elegido % 3);
			}
			golesJugador[elegido]++;
		}
		for(int i = 0; i < jugadores.size(); i++) {
			int asistencias = this.azar.nextInt(10) < 3 ? 1 : 0;
			int amarillas = this.azar.nextInt(10) == 0 ? 1 : 0;
			this.club.registrarEstadisticaFutbol(partido, jugadores.get(i), golesJugador[i], asistencias, amarillas, 0);
		}
		return goles;
	}

	/**
	 * Martes y viernes entrena cada equipo de futbol. La asistencia va
	 * mejorando con las semanas para que la grafica de lineas muestre una
	 * tendencia.
	 */
	private void cargarEntrenamientos() throws Exception {
		String[][] equipos = {{"Real Madrid Sub17", "E1", "08:00:00"}, {"Barcelona Sub17", "E2", "10:00:00"}, {"Celtics Sub17", "E1", "14:00:00"}};
		for(int semana = 0; semana < SEMANAS; semana++) {
			LocalDate lunes = this.primerLunes.plusWeeks(semana);
			LocalDate[] dias = {lunes.plusDays(1), lunes.plusDays(4)};
			for(LocalDate dia : dias) {
				if(dia.isAfter(this.hoy)) {
					continue;
				}
				for(String[] datosEquipo : equipos) {
					Equipo equipo = this.club.getEquipo(datosEquipo[0]);
					SesionEntrenamiento sesion = this.club.crearSesion(Date.valueOf(dia), Time.valueOf(datosEquipo[2]), 90,
							datosEquipo[1], "Santiago Bernabeu", equipo, null);
					this.club.convocarEquipo(sesion, equipo);
					int probabilidadFalta = 30 - semana * 3;
					for(Socio socio : this.jugadores(equipo.getNombre())) {
						int numero = this.azar.nextInt(100);
						String estado = numero < probabilidadFalta ? "Falto" : (numero < probabilidadFalta + 10 ? "Tarde" : "Asistio");
						this.club.registrarAsistencia(sesion, socio.getIdSocio(), estado);
					}
				}
			}
		}
	}

	/**
	 * Partidos de practica de tenis y tenis de mesa. Cada resultado mueve el
	 * ranking de los dos jugadores en la fecha del partido.
	 */
	private void cargarPartidosPractica() throws Exception {
		String[] tenistas = {"S1", "S2", "S3", "S5"};
		int[] nivelTenis = {45, 80, 30, 55};
		String[] mesistas = {"S8", "S9", "S10"};
		int[] nivelMesa = {50, 25, 75};
		String[] canchas = {"Cancha Rafa Nadal", "Cancha Federer"};

		for(int semana = 0; semana < SEMANAS; semana++) {
			LocalDate lunes = this.primerLunes.plusWeeks(semana);
			for(int dia = 0; dia < 7; dia++) {
				LocalDate fecha = lunes.plusDays(dia);
				if(fecha.isAfter(this.hoy)) {
					continue;
				}
				if(this.azar.nextInt(10) < 6) {
					this.jugarPractica(fecha, "Tenis", canchas[this.azar.nextInt(canchas.length)], "16:00:00", "17:30:00", tenistas, nivelTenis);
				}
				if(this.azar.nextInt(10) < 4) {
					this.jugarPractica(fecha, "TenisMesa", "Mesa 1", "18:00:00", "19:00:00", mesistas, nivelMesa);
				}
			}
		}
	}

	private void jugarPractica(LocalDate fecha, String disciplina, String instalacion, String inicio, String fin, String[] jugadores, int[] niveles) throws Exception {
		int primero = this.azar.nextInt(jugadores.length);
		int segundo = (primero + 1 + this.azar.nextInt(jugadores.length - 1)) % jugadores.length;
		Socio jugadorUno = this.club.getSocio(jugadores[primero]);
		Socio jugadorDos = this.club.getSocio(jugadores[segundo]);

		Reserva reserva = this.club.reservarInstalacion(jugadorUno.getIdSocio(), disciplina, instalacion, Date.valueOf(fecha),
				Time.valueOf(inicio), Time.valueOf(fin), 2, "Sencillos");
		ArrayList<Socio> participantes = new ArrayList<Socio>();
		participantes.add(jugadorUno);
		participantes.add(jugadorDos);
		PartidoPractica partido = this.club.programarPartidoPractica(reserva, participantes);

		boolean ganaPrimero = this.azar.nextInt(niveles[primero] + niveles[segundo]) < niveles[primero];
		Socio ganador = ganaPrimero ? jugadorUno : jugadorDos;
		Socio perdedor = ganaPrimero ? jugadorDos : jugadorUno;
		String marcador = disciplina.equals("Tenis") ? "6-" + this.azar.nextInt(5) : "3-" + this.azar.nextInt(3);
		this.club.registrarResultadoPractica(partido, marcador, ganador, perdedor);
	}

	/**
	 * Ventas de las ultimas tres semanas: varias de cafeteria cada dia y
	 * algunas de tienda.
	 */
	private void cargarVentas() throws Exception {
		this.club.reabastecer("Camiseta Real Madrid", "Tienda Principal", 40, "A1");
		this.club.reabastecer("Balon Adidas", "Tienda Principal", 30, "A1");
		this.club.reabastecer("Raqueta Wilson", "Tienda Principal", 20, "A1");

		String[] articulos = {"Camiseta Real Madrid", "Balon Adidas", "Raqueta Wilson"};
		String[] productosCafeteria = {"Cafe Colombiano", "Gatorade", "Galletas Oreo"};
		ArrayList<String> compradores = new ArrayList<String>(this.club.getSocios().keySet());

		for(int dias = 20; dias >= 0; dias--) {
			Date fecha = Date.valueOf(this.hoy.minusDays(dias));
			boolean finDeSemana = this.hoy.minusDays(dias).getDayOfWeek().getValue() >= 6;

			int ventasCafeteria = 3 + this.azar.nextInt(4) + (finDeSemana ? 3 : 0);
			for(int i = 0; i < ventasCafeteria; i++) {
				HashMap<String, Integer> cantidades = new HashMap<String, Integer>();
				cantidades.put(productosCafeteria[this.azar.nextInt(productosCafeteria.length)], 1 + this.azar.nextInt(3));
				double propina = this.azar.nextBoolean() ? 0.10 : 0;
				this.club.registrarVentaCafeteriaEnFecha(fecha, this.comprador(compradores), cantidades, propina, 0);
			}

			int ventasTienda = this.azar.nextInt(finDeSemana ? 3 : 2);
			for(int i = 0; i < ventasTienda; i++) {
				HashMap<String, Integer> cantidades = new HashMap<String, Integer>();
				cantidades.put(articulos[this.azar.nextInt(articulos.length)], 1);
				this.club.registrarVentaTiendaEnFecha(fecha, this.comprador(compradores), "Tienda Principal", cantidades, null, 0);
			}
		}
	}

	/**
	 * Cada socio paga la mensualidad en los primeros dias de cada mes.
	 */
	private void cargarMensualidades() throws Exception {
		String[] meses = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
		for(int atras = 2; atras >= 0; atras--) {
			LocalDate inicioMes = this.hoy.withDayOfMonth(1).minusMonths(atras);
			for(Socio socio : this.club.getSocios().values()) {
				LocalDate pago = inicioMes.plusDays(this.azar.nextInt(5));
				if(!pago.isAfter(this.hoy)) {
					this.club.registrarMensualidad(socio.getIdSocio(), meses[inicioMes.getMonthValue() - 1], 150000, Date.valueOf(pago));
				}
			}
		}
	}

	/**
	 * Algunos inscritos en la copa recreativa de tenis (T1 de DatosIniciales),
	 * para que la grafica de inscritos por torneo no arranque vacia.
	 */
	private void cargarInscripcionesTorneos() throws Exception {
		if(!this.club.getTorneos().containsKey("T1")) {
			return;
		}
		String[] socios = {"S1", "S3", "S5"};
		for(String idSocio : socios) {
			Socio socio = this.club.getSocio(idSocio);
			this.club.registrarNivelTorneo("T1", socio, "Intermedio");
			this.club.inscribirParticipanteTorneo("T1", socio, false);
		}
		ParticipanteExterno externo = new ParticipanteExterno("EXT1", "Juan Perez", 1100);
		this.club.registrarNivelTorneo("T1", externo, "Intermedio");
		this.club.inscribirParticipanteTorneo("T1", externo, false);
	}

	// ------------------------------------------------------------------

	private ArrayList<Socio> jugadores(String nombreEquipo) throws Exception {
		ArrayList<Socio> jugadores = new ArrayList<Socio>();
		for(InscripcionEquipo inscripcion : this.club.getEquipo(nombreEquipo).getInscripciones()) {
			if(inscripcion.getEstado().equals("Activa")) {
				jugadores.add(inscripcion.getSocio());
			}
		}
		return jugadores;
	}

	private String comprador(ArrayList<String> compradores) {
		return compradores.get(this.azar.nextInt(compradores.size()));
	}
}
