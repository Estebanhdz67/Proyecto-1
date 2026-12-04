package logica;

import java.io.Serializable;

import java.sql.Date;

public class VentaTienda extends Venta implements Serializable {
	private static final long serialVersionUID = 1L;

	private double iva;

	public VentaTienda(Date fecha, Comprador comprador) {
		super(fecha, comprador);
		this.iva = 0.19;
	}

	public double getIva() {
		return iva;
	}

	/**
	 * El total de la tienda es base + IVA, entonces la base es total / (1 + IVA).
	 */
	@Override
	public double calcularIngresoNeto() {
		return this.getTotal() / (1 + this.iva);
	}

	@Override
	public double calcularImpuestos() {
		return this.getTotal() - this.calcularIngresoNeto();
	}
}
