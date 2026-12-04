package logica;

import java.io.Serializable;

import java.sql.Date;

public class VentaCafeteria extends Venta implements Serializable {
	private static final long serialVersionUID = 1L;

	private double impuestoConsumo;
	private double propina;

	public VentaCafeteria(Date fecha, Comprador comprador, double propina) {
		super(fecha, comprador);
		this.impuestoConsumo = 0.08;
		this.propina = propina;
	}

	public double getImpuestoConsumo() {
		return impuestoConsumo;
	}

	public double getPropina() {
		return propina;
	}

	/**
	 * La propina guardada es un porcentaje sobre el subtotal.
	 */
	public double calcularValorPropina() {
		return this.getSubtotal() * this.propina;
	}

	/**
	 * El total de la cafeteria es base + impoconsumo + propina. La propina no
	 * es ingreso del club, asi que se quita junto con el impuesto.
	 */
	@Override
	public double calcularIngresoNeto() {
		return (this.getTotal() - this.calcularValorPropina()) / (1 + this.impuestoConsumo);
	}

	@Override
	public double calcularImpuestos() {
		return this.calcularIngresoNeto() * this.impuestoConsumo;
	}
}
