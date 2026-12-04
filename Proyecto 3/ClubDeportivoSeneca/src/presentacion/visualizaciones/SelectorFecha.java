package presentacion.visualizaciones;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.event.ChangeListener;

/**
 * Campo para escoger una fecha con flechas o escribiendola como dd/MM/yyyy.
 * Como es un JSpinner, no deja escribir fechas invalidas.
 */
public class SelectorFecha extends JSpinner {

	public SelectorFecha(LocalDate fechaInicial) {
		super(new SpinnerDateModel());
		this.setEditor(new JSpinner.DateEditor(this, "dd/MM/yyyy"));
		this.setFecha(fechaInicial);
	}

	public LocalDate getFecha() {
		Date fecha = (Date) this.getValue();
		return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	}

	public void setFecha(LocalDate fecha) {
		this.setValue(Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant()));
	}

	public void alCambiar(ChangeListener escucha) {
		this.addChangeListener(escucha);
	}
}
