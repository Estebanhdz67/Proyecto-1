package logica;

import java.io.Serializable;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Collections;
import java.util.Comparator;

public abstract class Torneo implements Serializable {
	private static final long serialVersionUID = -1364090411247610983L;
	protected String idTorneo;
	protected String nombre;
	protected String categoriaNivel;
	protected int cuposTotales;
	protected int cuposPreferenciales;
	protected boolean cuposPreferencialesLiberados;
	protected Date fecha;
	protected String estado;
	protected ArrayList<InscripcionTorneo> inscripciones;
	protected ArrayList<EncuentroTorneo> encuentros;
	protected FormatoCompetencia formato;
	protected DeporteConjunto deporte;
	protected DisciplinaIndividual disciplina;
	private HashMap<ParticipanteTorneo, String> nivelesVerificados;
	private ArrayList<ParticipanteTorneo> clasificacionPreferencial;

	public Torneo(String idTorneo, String nombre, String categoriaNivel, int cuposTotales, Date fecha, FormatoCompetencia formato, DeporteConjunto deporte, DisciplinaIndividual disciplina) throws Exception {
		if(cuposTotales <= 0) {
			throw new Exception("Los cupos deben ser mayores a cero");
		}

		if(deporte == null && disciplina == null) {
			throw new Exception("El torneo debe tener un deporte o una disciplina");
		}

		if(deporte != null && disciplina != null) {
			throw new Exception("El torneo no puede tener deporte y disciplina al mismo tiempo");
		}

		this.idTorneo = idTorneo;
		this.nombre = nombre;
		this.categoriaNivel = categoriaNivel;
		this.cuposTotales = cuposTotales;
		this.fecha = fecha;
		this.formato = formato;
		this.deporte = deporte;
		this.disciplina = disciplina;
		this.estado = "Disponible";
		this.inscripciones = new ArrayList<InscripcionTorneo>();
		this.encuentros = new ArrayList<EncuentroTorneo>();
		this.cuposPreferenciales = this.calcularCuposPreferenciales();
		this.cuposPreferencialesLiberados = false;
		this.nivelesVerificados = new HashMap<ParticipanteTorneo, String>();
		this.clasificacionPreferencial = new ArrayList<ParticipanteTorneo>();
	}

	public String getIdTorneo() {
		return idTorneo;
	}

	public String getNombre() {
		return nombre;
	}

	public String getCategoriaNivel() {
		return categoriaNivel;
	}

	public int getCuposTotales() {
		return cuposTotales;
	}

	public int getCuposPreferenciales() {
		return cuposPreferenciales;
	}

	public Date getFecha() {
		return fecha;
	}

	public String getEstado() {
		return estado;
	}

	public ArrayList<InscripcionTorneo> getInscripciones() {
		return inscripciones;
	}

	public ArrayList<EncuentroTorneo> getEncuentros() {
		return encuentros;
	}

	public FormatoCompetencia getFormato() {
		return formato;
	}

	public DeporteConjunto getDeporte() {
		return deporte;
	}

	public DisciplinaIndividual getDisciplina() {
		return disciplina;
	}

	public int calcularCuposPreferenciales() {
		return (int) Math.ceil(this.cuposTotales * 0.20);
	}

	public int cuposDisponibles() {
		return this.cuposTotales - this.inscripciones.size();
	}

	// El coordinador registra el nivel verificado para los participantes sin nivel propio.
	public void registrarNivelParticipante(ParticipanteTorneo participante, String nivel) throws Exception {
		if(participante == null || nivel == null || nivel.trim().equals("")) throw new Exception("Nivel invalido");
		if(this.nivelesVerificados == null) this.nivelesVerificados = new HashMap<ParticipanteTorneo, String>();
		this.nivelesVerificados.put(participante, nivel.trim());
	}

	// Lista validada de aspirantes de la misma categoria, de mayor a menor ranking.
	public void configurarClasificacionPreferencial(ArrayList<ParticipanteTorneo> candidatos) throws Exception {
		if(candidatos == null || candidatos.isEmpty()) throw new Exception("La clasificacion preferencial no puede estar vacia");
		ArrayList<ParticipanteTorneo> copia = new ArrayList<ParticipanteTorneo>();
		for(ParticipanteTorneo candidato : candidatos) {
			if(candidato == null || copia.contains(candidato)) throw new Exception("Clasificacion preferencial invalida");
			String nivel = this.obtenerNivel(candidato);
			if(nivel == null || !nivel.equalsIgnoreCase(this.categoriaNivel)) throw new Exception("Candidato fuera de la categoria");
			copia.add(candidato);
		}
		Collections.sort(copia, new Comparator<ParticipanteTorneo>() {
			public int compare(ParticipanteTorneo a, ParticipanteTorneo b) {
				return Double.compare(b.getRankingTorneo(), a.getRankingTorneo());
			}
		});
		this.clasificacionPreferencial = copia;
	}

	private String obtenerNivel(ParticipanteTorneo participante) {
		if(participante instanceof Equipo) return ((Equipo) participante).getCategoria();
		if(participante instanceof Socio && this.disciplina != null) {
			String nivel = ((Socio) participante).consultarNivel(this.disciplina);
			if(nivel != null) return nivel;
		}
		if(this.nivelesVerificados == null) return null;
		return this.nivelesVerificados.get(participante);
	}

	public InscripcionTorneo inscribir(ParticipanteTorneo participante, boolean preferencial) throws Exception {
		if(!this.estado.equals("Disponible")) {
			throw new Exception("El torneo ya inicio");
		}

		if(participante == null) {
			throw new Exception("Participante invalido");
		}

		if(this.deporte != null && !participante.getTipoParticipante().equals("Equipo")) {
			throw new Exception("En el torneo de equipo solo se pueden inscribir equipos");
		}

		if(this.disciplina != null && participante.getTipoParticipante().equals("Equipo")) {
			throw new Exception("En el torneo individual no se pueden inscribir equipos");
		}

		String nivel = this.obtenerNivel(participante);
		if(nivel == null || !nivel.equalsIgnoreCase(this.categoriaNivel)) {
			throw new Exception("El nivel del participante no corresponde al torneo");
		}

		if(this.cuposDisponibles() <= 0) {
			throw new Exception("No hay cupos disponibles");
		}

		for(InscripcionTorneo inscripcionTorneo : this.inscripciones) {
			if(inscripcionTorneo.getParticipante() == participante) {
				throw new Exception("El participante ya esta inscrito");
			}
		}

		if(preferencial) {
			if(this.clasificacionPreferencial == null) this.clasificacionPreferencial = new ArrayList<ParticipanteTorneo>();
			int cantidadMejores = (int) Math.ceil(this.clasificacionPreferencial.size() * 0.20);
			boolean esMejor = false;
			for(int i = 0; i < cantidadMejores; i++) {
				if(this.clasificacionPreferencial.get(i) == participante) esMejor = true;
			}
			if(!esMejor || participante.getRankingTorneo() <= 0 || this.cuposPreferenciales <= 0) {
				throw new Exception("El participante no cumple el criterio preferencial");
			}
		}

		if(!preferencial && this.cuposDisponibles() <= this.cuposPreferenciales) {
			throw new Exception("Los cupos disponibles son preferenciales");
		}

		InscripcionTorneo inscripcionTorneo = new InscripcionTorneo(new Date(System.currentTimeMillis()), preferencial, participante, this);
		this.inscripciones.add(inscripcionTorneo);

		if(preferencial && this.cuposPreferenciales > 0) {
			this.cuposPreferenciales--;
		}

		return inscripcionTorneo;
	}

	public void desinscribir(ParticipanteTorneo participante) throws Exception {
		if(!this.estado.equals("Disponible")) {
			throw new Exception("El torneo ya inicio");
		}

		InscripcionTorneo inscripcionEncontrada = null;

		for(InscripcionTorneo inscripcionTorneo : this.inscripciones) {
			if(inscripcionTorneo.getParticipante() == participante) {
				inscripcionEncontrada = inscripcionTorneo;
			}
		}

		if(inscripcionEncontrada == null) {
			throw new Exception("El participante no esta inscrito");
		}

		this.inscripciones.remove(inscripcionEncontrada);
		if(inscripcionEncontrada.esPreferencial() && !this.cuposPreferencialesLiberados) {
			this.cuposPreferenciales++;
		}
	}

	public void liberarCuposPreferenciales() {
		this.cuposPreferenciales = 0;
		this.cuposPreferencialesLiberados = true;
	}

	public void iniciarTorneo() throws Exception {
		if(!this.estado.equals("Disponible")) {
			throw new Exception("El torneo no esta disponible");
		}

		this.estado = "En curso";
	}

	public void finalizarTorneo() throws Exception {
		if(!this.estado.equals("En curso")) {
			throw new Exception("El torneo no esta en curso");
		}

		this.estado = "Finalizado";
	}

	public void agregarEncuentro(EncuentroTorneo encuentroTorneo) {
		this.encuentros.add(encuentroTorneo);
	}

	public abstract String getTipoTorneo();

	// Los marcadores se registran como '2-1' o '2:1'. Otros formatos no asignan puntos.
	public ParticipanteTorneo ganadorEncuentro(EncuentroTorneo encuentro) {
		if(encuentro.getResultado() == null) return null;
		String[] valores = encuentro.getResultado().trim().split("[-:]");
		if(valores.length != 2) return null;
		try {
			int a = Integer.parseInt(valores[0].trim());
			int b = Integer.parseInt(valores[1].trim());
			if(a < 0 || b < 0 || a == b) return null;
			return a > b ? encuentro.getParticipante1() : encuentro.getParticipante2();
		}catch(NumberFormatException e) {
			return null;
		}
	}

	public int puntosParticipante(ParticipanteTorneo participante) {
		int puntos = 0;
		for(EncuentroTorneo encuentro : this.encuentros) {
			ParticipanteTorneo ganador = this.ganadorEncuentro(encuentro);
			if(ganador == participante) puntos += 3;
			if(ganador == null && encuentro.getResultado() != null && encuentro.getResultado().matches("\\s*\\d+\\s*[-:]\\s*\\d+\\s*")) {
				String[] valores = encuentro.getResultado().split("[-:]");
				if(Integer.parseInt(valores[0].trim()) == Integer.parseInt(valores[1].trim()) &&
						(encuentro.getParticipante1() == participante || encuentro.getParticipante2() == participante)) puntos++;
			}
		}
		return puntos;
	}

	public String consultarHistorial() {
		String texto = "Participantes\n";
		for(InscripcionTorneo inscripcion : this.inscripciones) {
			texto += inscripcion.getParticipante().getNombreParticipante() + "\n";
		}
		texto += "Encuentros\n";
		for(EncuentroTorneo encuentro : this.encuentros) {
			texto += encuentro.getParticipante1().getNombreParticipante() + " - ";
			texto += encuentro.getParticipante2().getNombreParticipante() + " - ";
			texto += encuentro.getResultado() == null ? "Sin resultado\n" : encuentro.getResultado() + "\n";
		}
		ArrayList<ParticipanteTorneo> participantes = new ArrayList<ParticipanteTorneo>();
		for(InscripcionTorneo inscripcion : this.inscripciones) participantes.add(inscripcion.getParticipante());
		Collections.sort(participantes, new Comparator<ParticipanteTorneo>() {
			public int compare(ParticipanteTorneo a, ParticipanteTorneo b) {
				int diferencia = Integer.compare(puntosParticipante(b), puntosParticipante(a));
				if(diferencia != 0) return diferencia;
				return a.getNombreParticipante().compareToIgnoreCase(b.getNombreParticipante());
			}
		});
		texto += "Posiciones (3 puntos por victoria, 1 por empate)\n";
		int posicion = 1;
		for(ParticipanteTorneo participante : participantes) {
			texto += posicion + ". " + participante.getNombreParticipante() + " - " + this.puntosParticipante(participante) + " puntos\n";
			posicion++;
		}
		return texto;
	}
}
