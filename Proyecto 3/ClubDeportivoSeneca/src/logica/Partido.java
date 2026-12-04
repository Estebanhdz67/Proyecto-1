package logica;

import java.io.Serializable;

import java.sql.Date;
import java.util.ArrayList;

public abstract class Partido implements Serializable {
	private static final long serialVersionUID = 7526170460690104586L;
	private Date fecha;
	private String marcador;
	private ArrayList<EstadisticaConjunto> estadisticas;

	public Partido(Date fecha) {
		this.fecha = fecha;
		this.estadisticas = new ArrayList<EstadisticaConjunto>();
	}

	public Date getFecha() {
		return fecha;
	}

	public String getMarcador() {
		return marcador;
	}

	public void setMarcador(String marcador) {
		this.marcador = marcador;
	}

	public ArrayList<EstadisticaConjunto> getEstadisticas() {
		return estadisticas;
	}

	public void agregarEstadistica(EstadisticaConjunto estadisticaConjunto) throws Exception {
		if(estadisticaConjunto == null || estadisticaConjunto.getSocio() == null || estadisticaConjunto.getPartido() != this) {
			throw new Exception("Estadistica invalida para este partido");
		}
		Socio socio = estadisticaConjunto.getSocio();
		boolean pertenece = false;
		if(this instanceof PartidoInterno) {
			PartidoInterno partido = (PartidoInterno) this;
			pertenece = partido.getLocal().contieneSocio(socio) || partido.getVisitante().contieneSocio(socio);
		}else if(this instanceof PartidoCompetencia) {
			pertenece = ((PartidoCompetencia) this).getEquipo().contieneSocio(socio);
		}
		if(!pertenece) {
			throw new Exception("El socio no participa en este partido");
		}
		for(EstadisticaConjunto existente : this.estadisticas) {
			if(existente.getSocio().getIdSocio().equals(socio.getIdSocio())) {
				throw new Exception("Ya existe una estadistica para este socio en el partido");
			}
		}
		this.estadisticas.add(estadisticaConjunto);
	}

	/**
	 * Indica si el equipo jugo este partido.
	 */
	public abstract boolean participa(Equipo equipo);

	/**
	 * Resultado del partido visto desde un equipo: "Victoria", "Derrota",
	 * "Empate" o null si todavia no hay marcador o el equipo no jugo.
	 */
	public abstract String resultadoPara(Equipo equipo);

	/**
	 * Convierte un marcador como "2-1" o "2:1" en {2, 1}.
	 * Devuelve null si no hay marcador o no tiene ese formato.
	 */
	protected int[] leerMarcador() {
		if(this.marcador == null) {
			return null;
		}
		String[] valores = this.marcador.trim().split("[-:]");
		if(valores.length != 2) {
			return null;
		}
		try {
			int primero = Integer.parseInt(valores[0].trim());
			int segundo = Integer.parseInt(valores[1].trim());
			if(primero < 0 || segundo < 0) {
				return null;
			}
			return new int[] {primero, segundo};
		}catch(NumberFormatException e) {
			return null;
		}
	}

	protected String compararMarcador(int propios, int rival) {
		if(propios > rival) {
			return "Victoria";
		}
		if(propios < rival) {
			return "Derrota";
		}
		return "Empate";
	}
}
