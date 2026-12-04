package logica.graficas;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;

import logica.ClubDeportivoSeneca;
import logica.DisciplinaIndividual;
import logica.EncuentroTorneo;
import logica.Equipo;
import logica.EstadisticaConjunto;
import logica.InscripcionEquipo;
import logica.Instalacion;
import logica.Mensualidad;
import logica.Partido;
import logica.PartidoCompetencia;
import logica.PartidoInterno;
import logica.PartidoPractica;
import logica.ParticipanteTorneo;
import logica.Ranking;
import logica.Reserva;
import logica.SesionEntrenamiento;
import logica.Socio;
import logica.Torneo;
import logica.Venta;
import logica.VentaCafeteria;
import logica.VentaTienda;

/**
 * Arma los datos de todas las graficas a partir de la informacion actual del
 * club. No tiene nada de Swing: devuelve objetos DatosGrafica que la interfaz
 * solo tiene que dibujar. Asi la logica y la interfaz quedan separadas y estos
 * calculos se pueden probar con JUnit.
 */
public class GeneradorDatosGraficas {
	public static final String VICTORIA = "Victoria";
	public static final String DERROTA = "Derrota";
	public static final String EMPATE = "Empate";

	public static final String TIENDA = "Tienda";
	public static final String CAFETERIA = "Cafetería";
	public static final String MENSUALIDADES = "Mensualidades";

	public static final int DIAS_REPORTE_INGRESOS = 5;

	private static final String[] DIAS_SEMANA = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
	private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM");

	private ClubDeportivoSeneca club;

	public GeneradorDatosGraficas(ClubDeportivoSeneca club) {
		this.club = club;
	}

	// ------------------------------------------------------------------
	// Grafica 1 (pastel): victorias, derrotas y empates
	// ------------------------------------------------------------------

	/**
	 * Distribucion de resultados de un equipo. Usa partidos internos,
	 * partidos de competencia y encuentros de torneos, segun el filtro.
	 */
	public DatosGrafica generarResultadosEquipo(FiltroGrafica filtro) throws Exception {
		filtro.validarRango();
		Equipo equipo = this.club.getEquipo(filtro.getNombreEquipo());
		TipoCompetencia tipo = filtro.getTipoCompetencia();

		DatosGrafica datos = this.crearDatosResultados("Resultados de " + equipo.getNombre());
		SerieDatos serie = datos.getSeries().get(0);

		if(TipoCompetencia.INTERNO.coincideCon(tipo)) {
			for(PartidoInterno partido : this.club.getPartidosInternos()) {
				this.contarResultadoPartido(serie, partido, equipo, filtro);
			}
		}
		if(TipoCompetencia.COMPETENCIA.coincideCon(tipo)) {
			for(PartidoCompetencia partido : this.club.getPartidosCompetencia()) {
				this.contarResultadoPartido(serie, partido, equipo, filtro);
			}
		}
		if(TipoCompetencia.TORNEO.coincideCon(tipo)) {
			this.contarResultadosTorneos(serie, equipo, filtro);
		}

		datos.setResumen(this.resumenResultados(serie));
		return datos;
	}

	/**
	 * Distribucion de resultados de un jugador de disciplina individual.
	 * Usa partidos de practica y encuentros de torneos, segun el filtro.
	 */
	public DatosGrafica generarResultadosJugador(FiltroGrafica filtro) throws Exception {
		filtro.validarRango();
		Socio socio = this.club.getSocio(filtro.getIdSocio());
		TipoCompetencia tipo = filtro.getTipoCompetencia();

		DatosGrafica datos = this.crearDatosResultados("Resultados de " + socio.getNombre());
		SerieDatos serie = datos.getSeries().get(0);

		if(TipoCompetencia.PRACTICA.coincideCon(tipo)) {
			for(PartidoPractica partido : this.club.getPartidosPractica()) {
				boolean disciplinaValida = filtro.getDisciplina() == null || partido.getDisciplina().getNombre().equals(filtro.getDisciplina());
				if(disciplinaValida && filtro.incluye(partido.getFecha()) && partido.participa(socio)) {
					this.sumarResultado(serie, partido.resultadoPara(socio));
				}
			}
		}
		if(TipoCompetencia.TORNEO.coincideCon(tipo)) {
			this.contarResultadosTorneos(serie, socio, filtro);
		}

		datos.setResumen(this.resumenResultados(serie));
		return datos;
	}

	private DatosGrafica crearDatosResultados(String titulo) {
		DatosGrafica datos = new DatosGrafica(titulo, "Resultado", "Partidos", TipoValor.CANTIDAD);
		datos.agregarCategoria(VICTORIA);
		datos.agregarCategoria(DERROTA);
		datos.agregarCategoria(EMPATE);
		datos.agregarSerie("Partidos", 0);
		return datos;
	}

	private void contarResultadoPartido(SerieDatos serie, Partido partido, Equipo equipo, FiltroGrafica filtro) {
		if(filtro.incluye(partido.getFecha()) && partido.participa(equipo)) {
			this.sumarResultado(serie, partido.resultadoPara(equipo));
		}
	}

	private void contarResultadosTorneos(SerieDatos serie, Object participanteBuscado, FiltroGrafica filtro) {
		for(Torneo torneo : this.club.getTorneos().values()) {
			boolean disciplinaValida = filtro.getDisciplina() == null
					|| (torneo.getDisciplina() != null && torneo.getDisciplina().getNombre().equals(filtro.getDisciplina()));
			if(!disciplinaValida) {
				continue;
			}
			for(EncuentroTorneo encuentro : torneo.getEncuentros()) {
				if(filtro.incluye(encuentro.getFecha())) {
					ParticipanteTorneo participante = this.buscarParticipante(encuentro, participanteBuscado);
					if(participante != null) {
						this.sumarResultado(serie, encuentro.resultadoPara(participante));
					}
				}
			}
		}
	}

	/**
	 * En los torneos los participantes pueden ser socios o equipos. Se comparan
	 * por identificador para no depender de que sea el mismo objeto en memoria.
	 */
	private ParticipanteTorneo buscarParticipante(EncuentroTorneo encuentro, Object buscado) {
		ParticipanteTorneo[] participantes = {encuentro.getParticipante1(), encuentro.getParticipante2()};
		for(ParticipanteTorneo participante : participantes) {
			if(buscado instanceof Socio && participante instanceof Socio
					&& ((Socio) participante).getIdSocio().equals(((Socio) buscado).getIdSocio())) {
				return participante;
			}
			if(buscado instanceof Equipo && participante instanceof Equipo
					&& ((Equipo) participante).getNombre().equals(((Equipo) buscado).getNombre())) {
				return participante;
			}
		}
		return null;
	}

	private void sumarResultado(SerieDatos serie, String resultado) {
		if(VICTORIA.equals(resultado)) {
			serie.sumarValor(0, 1);
		}else if(DERROTA.equals(resultado)) {
			serie.sumarValor(1, 1);
		}else if(EMPATE.equals(resultado)) {
			serie.sumarValor(2, 1);
		}
	}

	private String plural(int cantidad, String palabra) {
		return cantidad + " " + palabra + (cantidad == 1 ? "" : "s");
	}

	private String resumenResultados(SerieDatos serie) {
		int victorias = (int) serie.getValor(0);
		int derrotas = (int) serie.getValor(1);
		int empates = (int) serie.getValor(2);
		int total = victorias + derrotas + empates;
		if(total == 0) {
			return "No hay partidos con resultado para los filtros escogidos.";
		}
		long porcentaje = Math.round(victorias * 100.0 / total);
		return this.plural(total, "partido") + ": " + this.plural(victorias, "victoria") + ", " + this.plural(derrotas, "derrota")
				+ " y " + this.plural(empates, "empate") + " (" + porcentaje + "% de victorias).";
	}

	// ------------------------------------------------------------------
	// Grafica 2 (barras): estadistica por jugador o ingresos por dia
	// ------------------------------------------------------------------

	/**
	 * Compara una estadistica (goles, puntos, aces...) entre los jugadores
	 * activos de un equipo. Suma lo registrado en los partidos del rango.
	 */
	public DatosGrafica generarEstadisticaJugadores(FiltroGrafica filtro) throws Exception {
		filtro.validarRango();
		Equipo equipo = this.club.getEquipo(filtro.getNombreEquipo());
		String estadistica = filtro.getEstadistica();
		if(estadistica == null || !this.esEstadisticaDelDeporte(equipo, estadistica)) {
			throw new Exception("Debe escoger una estadística de " + equipo.getDeporte().getNombre());
		}

		DatosGrafica datos = new DatosGrafica(estadistica + " por jugador - " + equipo.getNombre(), "Jugador", estadistica, TipoValor.CANTIDAD);
		ArrayList<Socio> jugadores = this.jugadoresActivos(equipo);
		for(Socio jugador : jugadores) {
			datos.agregarCategoria(jugador.getNombre());
		}
		SerieDatos serie = datos.agregarSerie(estadistica, 0);

		ArrayList<Partido> partidos = new ArrayList<Partido>();
		if(TipoCompetencia.INTERNO.coincideCon(filtro.getTipoCompetencia())) {
			partidos.addAll(this.club.getPartidosInternos());
		}
		if(TipoCompetencia.COMPETENCIA.coincideCon(filtro.getTipoCompetencia())) {
			partidos.addAll(this.club.getPartidosCompetencia());
		}

		int partidosContados = 0;
		for(Partido partido : partidos) {
			if(filtro.incluye(partido.getFecha()) && partido.participa(equipo)) {
				partidosContados++;
				for(EstadisticaConjunto registro : partido.getEstadisticas()) {
					int posicion = this.posicionJugador(jugadores, registro.getSocio());
					if(posicion >= 0) {
						serie.sumarValor(posicion, registro.getValor(estadistica));
					}
				}
			}
		}

		int mejor = this.posicionMayor(serie);
		if(partidosContados == 0 || mejor < 0) {
			datos.setResumen("No hay " + estadistica.toLowerCase() + " registrados en " + partidosContados + " partidos del rango.");
		}else {
			datos.setResumen(this.plural(partidosContados, "partido") + " revisados. Total del equipo: " + datos.formatear(serie.calcularTotal())
					+ ". Líder: " + datos.getCategorias().get(mejor) + " con " + datos.formatear(serie.getValor(mejor)) + ".");
		}
		return datos;
	}

	public String[] getEstadisticasDisponibles(String nombreEquipo) throws Exception {
		return this.club.getEquipo(nombreEquipo).getDeporte().getEstadisticasDisponibles();
	}

	private boolean esEstadisticaDelDeporte(Equipo equipo, String estadistica) {
		for(String nombre : equipo.getDeporte().getEstadisticasDisponibles()) {
			if(nombre.equals(estadistica)) {
				return true;
			}
		}
		return false;
	}

	private ArrayList<Socio> jugadoresActivos(Equipo equipo) {
		ArrayList<Socio> jugadores = new ArrayList<Socio>();
		for(InscripcionEquipo inscripcion : equipo.getInscripciones()) {
			if(inscripcion.getEstado().equals("Activa")) {
				jugadores.add(inscripcion.getSocio());
			}
		}
		return jugadores;
	}

	private int posicionJugador(ArrayList<Socio> jugadores, Socio socio) {
		for(int i = 0; i < jugadores.size(); i++) {
			if(jugadores.get(i).getIdSocio().equals(socio.getIdSocio())) {
				return i;
			}
		}
		return -1;
	}

	private int posicionMayor(SerieDatos serie) {
		int posicion = -1;
		double mayor = 0;
		for(int i = 0; i < serie.getValores().size(); i++) {
			if(serie.getValor(i) > mayor) {
				mayor = serie.getValor(i);
				posicion = i;
			}
		}
		return posicion;
	}

	/**
	 * Ingresos netos (sin impuestos ni propinas) de tienda, cafeteria y
	 * mensualidades durante 5 dias seguidos que empiezan en fechaInicio.
	 */
	public DatosGrafica generarIngresosNetos(LocalDate fechaInicio) throws Exception {
		if(fechaInicio == null) {
			throw new Exception("Debe escoger la fecha inicial");
		}
		LocalDate fechaFin = fechaInicio.plusDays(DIAS_REPORTE_INGRESOS - 1);
		DatosGrafica datos = new DatosGrafica("Ingresos netos del " + fechaInicio.format(FORMATO_DIA) + " al " + fechaFin.format(FORMATO_DIA),
				"Día", "Ingresos sin impuestos", TipoValor.DINERO);
		for(int i = 0; i < DIAS_REPORTE_INGRESOS; i++) {
			LocalDate dia = fechaInicio.plusDays(i);
			datos.agregarCategoria(DIAS_SEMANA[dia.getDayOfWeek().getValue() - 1].substring(0, 3) + " " + dia.format(FORMATO_DIA));
		}
		SerieDatos tienda = datos.agregarSerie(TIENDA, 0);
		SerieDatos cafeteria = datos.agregarSerie(CAFETERIA, 0);
		SerieDatos mensualidades = datos.agregarSerie(MENSUALIDADES, 0);

		double impuestos = 0;
		for(Venta venta : this.club.getVentas()) {
			int posicion = this.posicionDia(fechaInicio, venta.getFecha().toLocalDate());
			if(posicion >= 0) {
				if(venta instanceof VentaTienda) {
					tienda.sumarValor(posicion, venta.calcularIngresoNeto());
				}else if(venta instanceof VentaCafeteria) {
					cafeteria.sumarValor(posicion, venta.calcularIngresoNeto());
				}
				impuestos += venta.calcularImpuestos();
			}
		}
		for(Socio socio : this.club.getSocios().values()) {
			for(Mensualidad mensualidad : socio.getMensualidades()) {
				int posicion = this.posicionDia(fechaInicio, mensualidad.getFechaPago().toLocalDate());
				if(posicion >= 0) {
					mensualidades.sumarValor(posicion, mensualidad.getValor());
				}
			}
		}

		double total = tienda.calcularTotal() + cafeteria.calcularTotal() + mensualidades.calcularTotal();
		datos.setResumen("Total neto: " + datos.formatear(total) + " (tienda " + datos.formatear(tienda.calcularTotal())
				+ ", cafetería " + datos.formatear(cafeteria.calcularTotal()) + ", mensualidades " + datos.formatear(mensualidades.calcularTotal())
				+ "). Impuestos descontados: " + datos.formatear(impuestos) + ".");
		return datos;
	}

	private int posicionDia(LocalDate fechaInicio, LocalDate dia) {
		if(dia.isBefore(fechaInicio) || dia.isAfter(fechaInicio.plusDays(DIAS_REPORTE_INGRESOS - 1))) {
			return -1;
		}
		return (int) (dia.toEpochDay() - fechaInicio.toEpochDay());
	}

	// ------------------------------------------------------------------
	// Grafica 3 (lineas): evolucion semanal
	// ------------------------------------------------------------------

	/**
	 * Puntaje de ranking de un jugador al final de cada semana del rango.
	 * Si no se escoge disciplina, se dibuja una linea por cada disciplina.
	 */
	public DatosGrafica generarEvolucionRanking(FiltroGrafica filtro) throws Exception {
		filtro.validarRango();
		Socio socio = this.club.getSocio(filtro.getIdSocio());

		ArrayList<Ranking> rankings = new ArrayList<Ranking>();
		for(Ranking ranking : socio.getRankings()) {
			if(filtro.getDisciplina() == null || ranking.getDisciplina().getNombre().equals(filtro.getDisciplina())) {
				rankings.add(ranking);
			}
		}
		if(rankings.isEmpty()) {
			throw new Exception(socio.getNombre() + " no tiene ranking en la disciplina escogida");
		}

		DatosGrafica datos = new DatosGrafica("Evolución del ranking de " + socio.getNombre(), "Semana", "Puntaje ELO", TipoValor.PUNTAJE);
		ArrayList<LocalDate> cortes = this.agregarSemanas(datos, filtro);

		String resumen = "";
		for(Ranking ranking : rankings) {
			SerieDatos serie = datos.agregarSerie(ranking.getDisciplina().getNombre(), Double.NaN);
			for(int i = 0; i < cortes.size(); i++) {
				serie.getValores().set(i, ranking.calcularPuntajeEn(cortes.get(i)));
			}
			double inicio = ranking.calcularPuntajeEn(filtro.getFechaInicio().minusDays(1));
			double fin = ranking.calcularPuntajeEn(filtro.getFechaFin());
			double cambio = fin - inicio;
			resumen += ranking.getDisciplina().getNombre() + ": " + datos.formatear(fin) + " (" + (cambio >= 0 ? "+" : "") + datos.formatear(cambio)
					+ " en el periodo). ";
		}
		datos.setResumen(resumen.trim());
		return datos;
	}

	/**
	 * Porcentaje de asistencia (asistio + tarde sobre registradas) de un
	 * equipo a sus sesiones de entrenamiento, semana por semana.
	 */
	public DatosGrafica generarAsistenciaEquipo(FiltroGrafica filtro) throws Exception {
		filtro.validarRango();
		Equipo equipo = this.club.getEquipo(filtro.getNombreEquipo());

		DatosGrafica datos = new DatosGrafica("Asistencia a entrenamientos - " + equipo.getNombre(), "Semana", "Asistencia", TipoValor.PORCENTAJE);
		ArrayList<LocalDate> cortes = this.agregarSemanas(datos, filtro);
		int semanas = cortes.size();
		int[] presentes = new int[semanas];
		int[] registradas = new int[semanas];
		int sesiones = 0;

		for(SesionEntrenamiento sesion : this.club.getSesiones()) {
			if(sesion.getEquipo() != null && sesion.getEquipo().getNombre().equals(equipo.getNombre()) && filtro.incluye(sesion.getFecha())) {
				int semana = this.posicionSemana(filtro.getFechaInicio(), sesion.getFecha().toLocalDate());
				presentes[semana] += sesion.contarPresentes();
				registradas[semana] += sesion.contarAsistenciasRegistradas();
				sesiones++;
			}
		}

		SerieDatos serie = datos.agregarSerie("% de asistencia", Double.NaN);
		int totalPresentes = 0;
		int totalRegistradas = 0;
		for(int i = 0; i < semanas; i++) {
			if(registradas[i] > 0) {
				serie.getValores().set(i, presentes[i] * 100.0 / registradas[i]);
			}
			totalPresentes += presentes[i];
			totalRegistradas += registradas[i];
		}

		if(totalRegistradas == 0) {
			datos.setResumen("No hay asistencias registradas para el equipo en el rango escogido.");
		}else {
			datos.setResumen((sesiones == 1 ? "1 sesión" : sesiones + " sesiones") + ". Asistencia promedio: " + datos.formatear(totalPresentes * 100.0 / totalRegistradas)
					+ " (" + totalPresentes + " de " + totalRegistradas + " convocatorias).");
		}
		return datos;
	}

	/**
	 * Agrega una categoria por cada semana (de lunes a domingo) que toca el
	 * rango y devuelve el ultimo dia de cada semana que esta dentro del rango.
	 */
	private ArrayList<LocalDate> agregarSemanas(DatosGrafica datos, FiltroGrafica filtro) {
		ArrayList<LocalDate> cortes = new ArrayList<LocalDate>();
		LocalDate lunes = filtro.getFechaInicio().with(DayOfWeek.MONDAY);
		while(!lunes.isAfter(filtro.getFechaFin())) {
			LocalDate domingo = lunes.plusDays(6);
			LocalDate corte = domingo.isAfter(filtro.getFechaFin()) ? filtro.getFechaFin() : domingo;
			datos.agregarCategoria("Sem " + lunes.format(FORMATO_DIA));
			cortes.add(corte);
			lunes = lunes.plusWeeks(1);
		}
		return cortes;
	}

	private int posicionSemana(LocalDate fechaInicio, LocalDate dia) {
		LocalDate primerLunes = fechaInicio.with(DayOfWeek.MONDAY);
		return (int) ((dia.with(DayOfWeek.MONDAY).toEpochDay() - primerLunes.toEpochDay()) / 7);
	}

	// ------------------------------------------------------------------
	// Grafica complementaria (barras): ocupacion de instalaciones
	// ------------------------------------------------------------------

	/**
	 * Horas de uso de cada instalacion por dia de la semana, sumando
	 * reservas de socios y sesiones de entrenamiento. Sirve para ver que
	 * instalaciones y que dias estan subutilizados o saturados.
	 */
	public DatosGrafica generarOcupacionInstalaciones(FiltroGrafica filtro) throws Exception {
		filtro.validarRango();
		DatosGrafica datos = new DatosGrafica("Ocupación de instalaciones por día de la semana", "Día", "Horas de uso", TipoValor.HORAS);
		for(String dia : DIAS_SEMANA) {
			datos.agregarCategoria(dia);
		}

		ArrayList<String> nombres = new ArrayList<String>();
		for(Instalacion instalacion : this.club.getInstalaciones().values()) {
			if(filtro.getTipoInstalacion() == null || instalacion.getTipo().equals(filtro.getTipoInstalacion())) {
				nombres.add(instalacion.getIdInstalacion());
			}
		}
		Collections.sort(nombres);
		for(String nombre : nombres) {
			datos.agregarSerie(nombre, 0);
		}

		for(Reserva reserva : this.club.getReservas()) {
			SerieDatos serie = datos.buscarSerie(reserva.getInstalacion().getIdInstalacion());
			if(serie != null && filtro.incluye(reserva.getFecha())) {
				serie.sumarValor(reserva.getFecha().toLocalDate().getDayOfWeek().getValue() - 1, reserva.calcularHoras());
			}
		}
		for(SesionEntrenamiento sesion : this.club.getSesiones()) {
			if(sesion.getInstalacion() == null) {
				continue;
			}
			SerieDatos serie = datos.buscarSerie(sesion.getInstalacion().getIdInstalacion());
			if(serie != null && filtro.incluye(sesion.getFecha())) {
				serie.sumarValor(sesion.getFecha().toLocalDate().getDayOfWeek().getValue() - 1, sesion.getDuracion() / 60.0);
			}
		}

		datos.setResumen(this.resumenOcupacion(datos));
		return datos;
	}

	private String resumenOcupacion(DatosGrafica datos) {
		if(datos.estaVacia()) {
			return "No hay reservas ni entrenamientos en el rango escogido.";
		}
		SerieDatos masUsada = null;
		SerieDatos menosUsada = null;
		for(SerieDatos serie : datos.getSeries()) {
			if(masUsada == null || serie.calcularTotal() > masUsada.calcularTotal()) {
				masUsada = serie;
			}
			if(menosUsada == null || serie.calcularTotal() < menosUsada.calcularTotal()) {
				menosUsada = serie;
			}
		}
		int diaPico = 0;
		double horasPico = -1;
		for(int dia = 0; dia < datos.getCategorias().size(); dia++) {
			double horasDia = 0;
			for(SerieDatos serie : datos.getSeries()) {
				horasDia += serie.getValor(dia);
			}
			if(horasDia > horasPico) {
				horasPico = horasDia;
				diaPico = dia;
			}
		}
		return "Más usada: " + masUsada.getNombre() + " (" + datos.formatear(masUsada.calcularTotal()) + "). Menos usada: "
				+ menosUsada.getNombre() + " (" + datos.formatear(menosUsada.calcularTotal()) + "). Día con más uso: "
				+ datos.getCategorias().get(diaPico) + ".";
	}

	// ------------------------------------------------------------------
	// Grafica complementaria (barras): inscritos en torneos
	// ------------------------------------------------------------------

	/**
	 * Inscritos y cupos libres de cada torneo cuya fecha esta en el rango.
	 * Sirve para ver que torneos se estan llenando y cuales necesitan mas
	 * difusion. Al inscribir un participante la barra de inscritos sube.
	 */
	public DatosGrafica generarInscritosTorneos(FiltroGrafica filtro) throws Exception {
		filtro.validarRango();
		DatosGrafica datos = new DatosGrafica("Inscritos por torneo", "Torneo", "Participantes", TipoValor.CANTIDAD);

		ArrayList<Torneo> torneos = new ArrayList<Torneo>();
		for(Torneo torneo : this.club.getTorneos().values()) {
			boolean tipoValido = filtro.getTipoTorneo() == null || torneo.getTipoTorneo().equals(filtro.getTipoTorneo());
			if(tipoValido && filtro.incluye(torneo.getFecha())) {
				torneos.add(torneo);
			}
		}
		for(int i = 0; i < torneos.size(); i++) {
			for(int j = i + 1; j < torneos.size(); j++) {
				if(torneos.get(j).getFecha().before(torneos.get(i).getFecha())) {
					Torneo temporal = torneos.get(i);
					torneos.set(i, torneos.get(j));
					torneos.set(j, temporal);
				}
			}
		}
		for(Torneo torneo : torneos) {
			datos.agregarCategoria(torneo.getNombre());
		}
		SerieDatos inscritos = datos.agregarSerie("Inscritos", 0);
		SerieDatos libres = datos.agregarSerie("Cupos libres", 0);

		int totalInscritos = 0;
		int totalCupos = 0;
		for(int i = 0; i < torneos.size(); i++) {
			Torneo torneo = torneos.get(i);
			inscritos.getValores().set(i, (double) torneo.getInscripciones().size());
			libres.getValores().set(i, (double) Math.max(0, torneo.cuposDisponibles()));
			totalInscritos += torneo.getInscripciones().size();
			totalCupos += torneo.getCuposTotales();
		}

		if(torneos.isEmpty()) {
			datos.setResumen("No hay torneos con fecha en el rango escogido.");
		}else {
			datos.setResumen(this.plural(torneos.size(), "torneo") + ". " + totalInscritos + " inscritos de " + totalCupos
					+ " cupos (" + Math.round(totalInscritos * 100.0 / Math.max(1, totalCupos)) + "% de ocupación).");
		}
		return datos;
	}

	// ------------------------------------------------------------------
	// Opciones para los filtros de la interfaz
	// ------------------------------------------------------------------

	/**
	 * Equipos del club: nombre -> texto para mostrar.
	 */
	public LinkedHashMap<String, String> getOpcionesEquipos() {
		ArrayList<String> nombres = new ArrayList<String>(this.club.getEquipos().keySet());
		Collections.sort(nombres);
		LinkedHashMap<String, String> opciones = new LinkedHashMap<String, String>();
		for(String nombre : nombres) {
			Equipo equipo = this.club.getEquipos().get(nombre);
			opciones.put(nombre, nombre + " (" + equipo.getDeporte().getNombre() + ", " + equipo.getCategoria() + ")");
		}
		return opciones;
	}

	/**
	 * Socios que tienen ranking en alguna disciplina individual: id -> texto.
	 */
	public LinkedHashMap<String, String> getOpcionesJugadoresIndividuales() {
		ArrayList<Socio> socios = new ArrayList<Socio>();
		for(Socio socio : this.club.getSocios().values()) {
			if(!socio.getRankings().isEmpty()) {
				socios.add(socio);
			}
		}
		this.ordenarPorNombre(socios);
		LinkedHashMap<String, String> opciones = new LinkedHashMap<String, String>();
		for(Socio socio : socios) {
			opciones.put(socio.getIdSocio(), socio.getNombre() + " (" + socio.getIdSocio() + ")");
		}
		return opciones;
	}

	/**
	 * Nombres de las disciplinas en las que el socio tiene ranking.
	 */
	public ArrayList<String> getDisciplinasDeSocio(String idSocio) throws Exception {
		ArrayList<String> disciplinas = new ArrayList<String>();
		for(Ranking ranking : this.club.getSocio(idSocio).getRankings()) {
			disciplinas.add(ranking.getDisciplina().getNombre());
		}
		Collections.sort(disciplinas);
		return disciplinas;
	}

	public ArrayList<String> getDisciplinas() {
		ArrayList<String> disciplinas = new ArrayList<String>();
		for(DisciplinaIndividual disciplina : this.club.getDisciplinas().values()) {
			disciplinas.add(disciplina.getNombre());
		}
		Collections.sort(disciplinas);
		return disciplinas;
	}

	public ArrayList<String> getTiposInstalacion() {
		ArrayList<String> tipos = new ArrayList<String>();
		for(Instalacion instalacion : this.club.getInstalaciones().values()) {
			if(!tipos.contains(instalacion.getTipo())) {
				tipos.add(instalacion.getTipo());
			}
		}
		Collections.sort(tipos);
		return tipos;
	}

	private void ordenarPorNombre(ArrayList<Socio> socios) {
		for(int i = 0; i < socios.size(); i++) {
			for(int j = i + 1; j < socios.size(); j++) {
				if(socios.get(j).getNombre().compareToIgnoreCase(socios.get(i).getNombre()) < 0) {
					Socio temporal = socios.get(i);
					socios.set(i, socios.get(j));
					socios.set(j, temporal);
				}
			}
		}
	}
}
