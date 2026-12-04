package logica.graficas;

/**
 * Tipos de partido o competencia por los que se pueden filtrar las graficas.
 */
public enum TipoCompetencia {
	TODAS("Todas"),
	INTERNO("Partido interno"),
	COMPETENCIA("Competencia oficial"),
	PRACTICA("Partido de práctica"),
	TORNEO("Torneo interno");

	private String etiqueta;

	private TipoCompetencia(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}

	/**
	 * Indica si un partido de este tipo entra cuando el filtro es "filtro".
	 */
	public boolean coincideCon(TipoCompetencia filtro) {
		return filtro == null || filtro == TODAS || filtro == this;
	}

	/**
	 * Opciones que tienen sentido para un equipo (los equipos no juegan practica).
	 */
	public static TipoCompetencia[] opcionesEquipo() {
		return new TipoCompetencia[] {TODAS, INTERNO, COMPETENCIA, TORNEO};
	}

	/**
	 * Opciones que tienen sentido para un jugador de disciplina individual.
	 */
	public static TipoCompetencia[] opcionesJugador() {
		return new TipoCompetencia[] {TODAS, PRACTICA, TORNEO};
	}

	@Override
	public String toString() {
		return this.etiqueta;
	}
}
