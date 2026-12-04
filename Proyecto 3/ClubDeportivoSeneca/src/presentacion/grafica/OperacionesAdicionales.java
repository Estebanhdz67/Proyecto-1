package presentacion.grafica;

import java.awt.GridLayout;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import logica.*;

/** Formularios adicionales de práctica conectados a la lógica existente. */
public class OperacionesAdicionales {
    private VentanaClub ventana;
    private ClubDeportivoSeneca club;

    public OperacionesAdicionales(VentanaClub ventana) {
        this.ventana = ventana;
        this.club = ventana.getClub();
    }

    public static boolean esAdicional(String nombre) {
        String[] opciones = {"Inscribir academia", "Reservar instalación", "Ver reservas",
            "Ver instalaciones", "Crear instalación", "Ver productos", "Crear producto",
            "Crear ubicación", "Cargar inventario", "Mover inventario", "Reabastecer inventario",
            "Comprar tienda", "Comprar cafetería", "Solicitar cambio de turno", "Mis solicitudes",
            "Revisar cambio de turno", "Revisar sugerencia", "Configurar cupos preferenciales",
            "Crear encuentro torneo", "Resultado encuentro torneo", "Consultar premio torneo",
            "Generar bono torneo", "Retirarme de torneo", "Retirar participante torneo",
            "Inscribir equipo competencia", "Programar partido competencia", "Resultado partido competencia"};
        for (String opcion : opciones) {
            if (opcion.equals(nombre)) return true;
        }
        return false;
    }

    private String[] pedir(String titulo, String... nombres) {
        JPanel panel = new JPanel(new GridLayout(nombres.length, 2, 8, 8));
        JTextField[] textos = new JTextField[nombres.length];
        for (int i = 0; i < nombres.length; i++) {
            panel.add(new JLabel(nombres[i]));
            textos[i] = new JTextField(18);
            panel.add(textos[i]);
        }
        int respuesta = JOptionPane.showConfirmDialog(this.ventana, panel, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (respuesta != JOptionPane.OK_OPTION) return null;
        String[] valores = new String[nombres.length];
        for (int i = 0; i < nombres.length; i++) valores[i] = textos[i].getText().trim();
        return valores;
    }

    private String idSocio() throws Exception {
        if (!(this.club.getUsuarioActual() instanceof Socio)) throw new Exception("Inicia sesión como socio");
        return ((Socio) this.club.getUsuarioActual()).getIdSocio();
    }

    private String idEmpleado() throws Exception {
        if (!(this.club.getUsuarioActual() instanceof Empleado)) throw new Exception("Inicia sesión como empleado");
        return ((Empleado) this.club.getUsuarioActual()).getIdEmpleado();
    }

    private String idAdministrador() throws Exception {
        if (!(this.club.getUsuarioActual() instanceof Administrador)) throw new Exception("Inicia sesión como administrador");
        return ((Administrador) this.club.getUsuarioActual()).getIdAdministrador();
    }

    private ParticipanteTorneo participante(String tipo, String id) throws Exception {
        if (tipo.equalsIgnoreCase("Socio")) return this.club.getSocio(id);
        if (tipo.equalsIgnoreCase("Equipo")) return this.club.getEquipo(id);
        if (tipo.equalsIgnoreCase("Empleado")) return this.club.getEmpleado(id);
        throw new Exception("Tipo permitido: Socio, Equipo o Empleado");
    }

    private HashMap<String, Integer> cantidades(String nombres, String numeros) throws Exception {
        String[] productos = nombres.split(",");
        String[] valores = numeros.split(",");
        if (productos.length != valores.length) throw new Exception("Cada producto requiere una cantidad");
        HashMap<String, Integer> pedido = new HashMap<String, Integer>();
        for (int i = 0; i < productos.length; i++) {
            String nombre = productos[i].trim();
            int cantidad = Integer.parseInt(valores[i].trim());
            if (nombre.isEmpty() || cantidad <= 0 || pedido.containsKey(nombre))
                throw new Exception("Producto vacío, repetido o cantidad inválida");
            pedido.put(nombre, cantidad);
        }
        return pedido;
    }

    public String ejecutar(String op) throws Exception {
        String[] v;
        if (op.equals("Ver instalaciones")) {
            String texto = "INSTALACIONES\n";
            for (Instalacion instalacion : this.club.getInstalaciones().values())
                texto += instalacion.getIdInstalacion() + " | Cupo: " + instalacion.getCapacidad() + "\n";
            return texto;
        } else if (op.equals("Ver productos")) {
            String texto = "PRODUCTOS\n";
            for (ProductoVenta producto : this.club.getProductos().values())
                texto += producto.getNombre() + " | Precio: " + producto.getPrecio() + "\n";
            return texto;
        } else if (op.equals("Ver reservas")) {
            String texto = "RESERVAS\n";
            for (Reserva r : this.club.getReservas()) {
                texto += r.getFecha() + " | " + r.getInstalacion().getIdInstalacion() + " | "
                        + r.getHoraInicio() + " - " + r.getHoraFin() + "\n";
            }
            return texto;
        } else if (op.equals("Inscribir academia")) {
            v = pedir(op, "ID socio", "Disciplina existente", "Nivel");
            if (v == null) return null;
            if (this.club.getUsuarioActual() instanceof Socio) v[0] = idSocio();
            this.club.inscribirAcademia(v[0], v[1], v[2]);
            return "Inscripción a academia realizada.";
        } else if (op.equals("Crear instalación")) {
            idAdministrador();
            v = pedir(op, "Tipo (Tenis/Padel/Conjunto/Mesa)", "ID", "Capacidad", "Techada (si/no)");
            if (v == null) return null;
            boolean techada = v[3].equalsIgnoreCase("si");
            int capacidad = Integer.parseInt(v[2]);
            Instalacion instalacion;
            if (v[0].equalsIgnoreCase("Tenis")) instalacion = new CanchaTenis(v[1], capacidad, techada);
            else if (v[0].equalsIgnoreCase("Padel")) instalacion = new CanchaPadel(v[1], capacidad, techada);
            else if (v[0].equalsIgnoreCase("Conjunto")) instalacion = new CanchaConjunto(v[1], capacidad, techada);
            else if (v[0].equalsIgnoreCase("Mesa")) instalacion = new MesaTenisMesa(v[1], capacidad, techada);
            else throw new Exception("Tipo de instalación inválido");
            this.club.agregarInstalacion(instalacion);
            return "Instalación agregada.";
        } else if (op.equals("Reservar instalación")) {
            v = pedir(op, "ID socio", "Disciplina", "ID instalación", "Fecha AAAA-MM-DD",
                    "Inicio HH:MM:SS", "Fin HH:MM:SS", "Número de jugadores", "Modalidad");
            if (v == null) return null;
            if (this.club.getUsuarioActual() instanceof Socio) v[0] = idSocio();
            this.club.reservarInstalacion(v[0], v[1], v[2], Date.valueOf(v[3]),
                    Time.valueOf(v[4]), Time.valueOf(v[5]), Integer.parseInt(v[6]), v[7]);
            return "Reserva registrada.";
        } else if (op.equals("Crear producto")) {
            idAdministrador();
            v = pedir(op, "Tipo (Articulo/Bebida/Snack)", "Nombre", "Precio", "Categoría/Temperatura/Alérgenos");
            if (v == null) return null;
            double precio = Double.parseDouble(v[2]);
            if (precio < 0) throw new Exception("Precio inválido");
            ProductoVenta producto;
            if (v[0].equalsIgnoreCase("Articulo")) producto = new ArticuloTienda(v[1], precio, v[3]);
            else if (v[0].equalsIgnoreCase("Bebida")) producto = new Bebida(v[1], precio, v[3]);
            else if (v[0].equalsIgnoreCase("Snack")) producto = new Snack(v[1], precio, v[3]);
            else throw new Exception("Tipo de producto inválido");
            this.club.agregarProducto(producto);
            return "Producto creado.";
        } else if (op.equals("Crear ubicación")) {
            idAdministrador();
            v = pedir(op, "Nombre de la ubicación");
            if (v == null) return null;
            this.club.agregarUbicacion(new UbicacionInventario(v[0]));
            return "Ubicación creada.";
        } else if (op.equals("Cargar inventario")) {
            idAdministrador();
            v = pedir(op, "Artículo", "Ubicación", "Cantidad inicial");
            if (v == null) return null;
            this.club.crearExistencia(v[0], v[1], Integer.parseInt(v[2]));
            return "Existencia registrada.";
        } else if (op.equals("Mover inventario")) {
            idAdministrador();
            v = pedir(op, "Artículo", "Origen", "Destino", "Cantidad");
            if (v == null) return null;
            this.club.moverInventario(v[0], v[1], v[2], Integer.parseInt(v[3]), idAdministrador());
            return "Inventario trasladado.";
        } else if (op.equals("Reabastecer inventario")) {
            idAdministrador();
            v = pedir(op, "Artículo", "Ubicación", "Cantidad");
            if (v == null) return null;
            this.club.reabastecer(v[0], v[1], Integer.parseInt(v[2]), idAdministrador());
            return "Inventario reabastecido.";
        } else if (op.equals("Comprar tienda")) {
            v = pedir(op, "ID comprador", "Ubicación", "Artículos (separados por coma)",
                    "Cantidades (separadas por coma)", "Código descuento (puede estar vacío)", "Puntos a redimir");
            if (v == null) return null;
            VentaTienda venta = this.club.registrarVentaTienda(v[0], v[1], cantidades(v[2], v[3]), v[4], Integer.parseInt(v[5]));
            return "Venta de tienda registrada. Total: " + venta.getTotal();
        } else if (op.equals("Comprar cafetería")) {
            v = pedir(op, "ID comprador", "Productos (separados por coma)", "Cantidades (separadas por coma)",
                    "Propina decimal (ej. 0.1)", "Puntos a redimir");
            if (v == null) return null;
            VentaCafeteria venta = this.club.registrarVentaCafeteria(v[0], cantidades(v[1], v[2]),
                    Double.parseDouble(v[3]), Integer.parseInt(v[4]));
            return "Venta de cafetería registrada. Total: " + venta.getTotal();
        } else if (op.equals("Mis solicitudes")) {
            String texto = "CAMBIOS DE TURNO\n";
            for (SolicitudCambioTurno solicitud : this.club.getEmpleado(idEmpleado()).getSolicitudes())
                texto += solicitud.getEstado() + " | " + solicitud.getTurnoActual().getDiaSemana() + "\n";
            return texto;
        } else if (op.equals("Solicitar cambio de turno")) {
            v = pedir(op, "ID empleado", "Número del turno actual (desde 1)", "Día nuevo", "Inicio HH:MM:SS", "Fin HH:MM:SS");
            if (v == null) return null;
            if (this.club.getUsuarioActual() instanceof Empleado) v[0] = idEmpleado();
            Empleado empleado = this.club.getEmpleado(v[0]);
            int indice = Integer.parseInt(v[1]) - 1;
            if (indice < 0 || indice >= empleado.getTurnos().size()) throw new Exception("Turno inexistente");
            Turno nuevo = new Turno(v[2], Time.valueOf(v[3]), Time.valueOf(v[4]));
            this.club.solicitarCambio(v[0], empleado.getTurnos().get(indice), nuevo);
            return "Solicitud de cambio registrada.";
        } else if (op.equals("Revisar cambio de turno")) {
            idAdministrador();
            String texto = "Solicitudes:\n";
            ArrayList<SolicitudCambioTurno> lista = this.club.getSolicitudesCambio();
            for (int i = 0; i < lista.size(); i++)
                texto += (i + 1) + ". " + lista.get(i).getEmpleado().getIdEmpleado() + " - " + lista.get(i).getEstado() + "\n";
            JOptionPane.showMessageDialog(this.ventana, texto);
            v = pedir(op, "Número solicitud", "Aprobar (si/no)");
            if (v == null) return null;
            int indice = Integer.parseInt(v[0]) - 1;
            if (indice < 0 || indice >= lista.size()) throw new Exception("Solicitud inexistente");
            this.club.revisarCambio(lista.get(indice), idAdministrador(), v[1].equalsIgnoreCase("si"));
            return "Solicitud revisada: " + lista.get(indice).getEstado();
        } else if (op.equals("Revisar sugerencia")) {
            idAdministrador();
            String texto = "Sugerencias:\n";
            ArrayList<SugerenciaProducto> lista = this.club.getSugerenciasProducto();
            for (int i = 0; i < lista.size(); i++)
                texto += (i + 1) + ". " + lista.get(i).getDescripcion() + " - " + lista.get(i).getEstado() + "\n";
            JOptionPane.showMessageDialog(this.ventana, texto);
            v = pedir(op, "Número sugerencia", "Aprobar (si/no)");
            if (v == null) return null;
            int indice = Integer.parseInt(v[0]) - 1;
            if (indice < 0 || indice >= lista.size()) throw new Exception("Sugerencia inexistente");
            this.club.revisarSugerencia(lista.get(indice), idAdministrador(), v[1].equalsIgnoreCase("si"), null);
            return "Sugerencia revisada.";
        } else if (op.equals("Configurar cupos preferenciales")) {
            idAdministrador();
            v = pedir(op, "ID torneo", "Tipo participantes (Socio/Equipo/Empleado)", "IDs separados por coma");
            if (v == null) return null;
            ArrayList<ParticipanteTorneo> candidatos = new ArrayList<ParticipanteTorneo>();
            String[] ids = v[2].split(",");
            for (String id : ids) candidatos.add(participante(v[1], id.trim()));
            this.club.configurarClasificacionPreferencialTorneo(v[0], candidatos);
            return "Clasificación preferencial configurada.";
        } else if (op.equals("Crear encuentro torneo")) {
            idAdministrador();
            v = pedir(op, "ID torneo", "Fecha AAAA-MM-DD", "Tipo (Socio/Equipo/Empleado)", "Participante 1", "Participante 2");
            if (v == null) return null;
            this.club.crearEncuentroTorneo(v[0], Date.valueOf(v[1]), participante(v[2], v[3]), participante(v[2], v[4]));
            return "Encuentro de torneo creado.";
        } else if (op.equals("Resultado encuentro torneo")) {
            idAdministrador();
            v = pedir(op, "ID torneo", "Número del encuentro (desde 1)", "Marcador (ej. 2-1)");
            if (v == null) return null;
            ArrayList<EncuentroTorneo> encuentros = this.club.getTorneo(v[0]).getEncuentros();
            int indice = Integer.parseInt(v[1]) - 1;
            if (indice < 0 || indice >= encuentros.size()) throw new Exception("Encuentro inexistente");
            this.club.registrarResultadoTorneo(encuentros.get(indice), v[2]);
            return "Resultado registrado.";
        } else if (op.equals("Consultar premio torneo")) {
            v = pedir(op, "ID torneo", "Tipo (Socio/Equipo/Empleado)", "ID participante");
            if (v == null) return null;
            return "Premio: " + this.club.consultarPremioTorneo(v[0], participante(v[1], v[2]));
        } else if (op.equals("Retirarme de torneo")) {
            v = pedir(op, "ID del torneo");
            if (v == null) return null;
            this.club.desinscribirParticipanteTorneo(v[0], this.club.getSocio(idSocio()));
            return "Retiro del torneo procesado.";
        } else if (op.equals("Retirar participante torneo")) {
            idAdministrador();
            v = pedir(op, "ID del torneo", "Tipo (Socio/Equipo/Empleado)", "ID participante");
            if (v == null) return null;
            this.club.desinscribirParticipanteTorneo(v[0], participante(v[1], v[2]));
            return "Participante retirado.";
        } else if (op.equals("Inscribir equipo competencia")) {
            idAdministrador();
            v = pedir(op, "Nombre competencia", "Nombre equipo", "IDs de socios separados por coma");
            if (v == null) return null;
            ArrayList<Socio> nomina = new ArrayList<Socio>();
            for (String id : v[2].split(",")) {
                if (id.trim().isEmpty()) throw new Exception("Ingresa al menos un socio");
                nomina.add(this.club.getSocio(id.trim()));
            }
            this.club.inscribirEquipoCompetencia(v[0], v[1], nomina);
            return "Equipo inscrito en competencia.";
        } else if (op.equals("Programar partido competencia")) {
            idAdministrador();
            v = pedir(op, "Fecha AAAA-MM-DD", "Nombre equipo", "Nombre competencia", "Rival", "Escenario");
            if (v == null) return null;
            this.club.programarPartidoCompetencia(Date.valueOf(v[0]), v[1], v[2], v[3], v[4]);
            return "Partido de competencia programado.";
        } else if (op.equals("Resultado partido competencia")) {
            idAdministrador();
            String texto = "PARTIDOS DE COMPETENCIA\n";
            ArrayList<PartidoCompetencia> lista = this.club.getPartidosCompetencia();
            for (int i = 0; i < lista.size(); i++) texto += (i + 1) + ". " + lista.get(i).getEquipo().getNombre() + "\n";
            JOptionPane.showMessageDialog(this.ventana, texto);
            v = pedir(op, "Número del partido (desde 1)", "Marcador (ej. 2-1)");
            if (v == null) return null;
            int indice = Integer.parseInt(v[0]) - 1;
            if (indice < 0 || indice >= lista.size()) throw new Exception("Partido no existe");
            this.club.registrarResultadoCompetencia(lista.get(indice), v[1]);
            return "Resultado de competencia registrado.";
        } else if (op.equals("Generar bono torneo")) {
            idAdministrador();
            v = pedir(op, "ID torneo", "Tipo (Socio/Equipo/Empleado)", "ID ganador");
            if (v == null) return null;
            BonoDescuento bono = this.club.generarBonoTorneo(v[0], participante(v[1], v[2]));
            return "Bono generado: " + bono.toString();
        }
        throw new Exception("Operación no reconocida: " + op);
    }
}
