package logica;

import java.io.Serializable;
import java.sql.Date;

/**
 * Guarda un cambio en el puntaje de ranking de un socio: cuando paso,
 * cuantos puntos gano o perdio y por que. Con estos registros se puede
 * reconstruir el puntaje en cualquier fecha (grafica de evolucion).
 */
public class RegistroRanking implements Serializable {
	private static final long serialVersionUID = 1L;

	private Date fecha;
	private double variacion;
	private String motivo;

	public RegistroRanking(Date fecha, double variacion, String motivo) {
		this.fecha = fecha;
		this.variacion = variacion;
		this.motivo = motivo;
	}

	public Date getFecha() {
		return fecha;
	}

	public double getVariacion() {
		return variacion;
	}

	public String getMotivo() {
		return motivo;
	}

	@Override
	public String toString() {
		return this.fecha + "\t" + this.variacion + "\t" + this.motivo;
	}
}
