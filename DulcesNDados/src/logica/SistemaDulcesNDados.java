package logica;

import java.io.Serializable;
import java.util.ArrayList;

import modelo.Administrador;
import modelo.Bebidas;
import modelo.Cliente;
import modelo.Cocinero;
import modelo.DetalleVenta;
import modelo.Empleado;
import modelo.HistorialVentas;
import modelo.InventarioJuegosPrestamo;
import modelo.InventarioJuegosVenta;
import modelo.JuegoMesa;
import modelo.JuegoPrestamo;
import modelo.JuegoVenta;
import modelo.Menu;
import modelo.Mesa;
import modelo.Mesero;
import modelo.Pasteleria;
import modelo.Platillo;
import modelo.Prestamo;
import modelo.SolicitudCambioTurno;
import modelo.Torneo;
import modelo.TorneoAmistoso;
import modelo.TorneoCompetitivo;
import modelo.Turno;
import modelo.Usuario;
import modelo.Venta;

// Clase central del sistema dulcesNdados (Board Game Cafe). Guarda las listas e
//  inventarios y contiene la logica del negocio. 
public class SistemaDulcesNDados implements Serializable {

    public static final double IVA = 0.19;
    public static final double IMPUESTO_CONSUMO = 0.08;
    public static final double PROPINA_SUGERIDA = 0.10;
    public static final double DESCUENTO_EMPLEADO = 0.20;
    public static final double DESCUENTO_CODIGO = 0.10;
    public static final int MAX_JUEGOS_POR_PERSONA = 2;
    public static final int MIN_COCINEROS = 1;
    public static final int MIN_MESEROS = 2;

    private ArrayList<Usuario> usuarios;
    private ArrayList<JuegoMesa> catalogo;          // definiciones de juegos
    private InventarioJuegosPrestamo inventarioPrestamo;
    private InventarioJuegosVenta inventarioVenta;
    private HistorialVentas historial;
    private ArrayList<Mesa> mesas;
    private ArrayList<Prestamo> prestamos;
    private Menu menu;
    private ArrayList<Turno> turnos;
    private ArrayList<SolicitudCambioTurno> solicitudes;
    private ArrayList<Torneo> torneos;

    private int capacidadCafe;

    private int seqUsuario;
    private int seqJuego;
    private int seqMesa;
    private int seqPrestamo;
    private int seqVenta;
    private int seqPlatillo;
    private int seqTorneo;
    private int seqSolicitud;

    private String ultimoMensaje = "";

    public SistemaDulcesNDados() {
        usuarios = new ArrayList<Usuario>();
        catalogo = new ArrayList<JuegoMesa>();
        inventarioPrestamo = new InventarioJuegosPrestamo();
        inventarioVenta = new InventarioJuegosVenta();
        historial = new HistorialVentas();
        mesas = new ArrayList<Mesa>();
        prestamos = new ArrayList<Prestamo>();
        menu = new Menu();
        turnos = new ArrayList<Turno>();
        solicitudes = new ArrayList<SolicitudCambioTurno>();
        torneos = new ArrayList<Torneo>();
        capacidadCafe = 40;
        seqUsuario = 1;
        seqJuego = 1;
        seqMesa = 1;
        seqPrestamo = 1;
        seqVenta = 1;
        seqPlatillo = 1;
        seqTorneo = 1;
        seqSolicitud = 1;
    }

    //  AUTENTICACION Y REGISTRO

    public Usuario autenticar(String login, String password) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).autenticar(login, password)) {
                return usuarios.get(i);
            }
        }
        return null;
    }

    public boolean loginExiste(String login) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getLogin().equalsIgnoreCase(login)) {
                return true;
            }
        }
        return false;
    }

    // un cliente se registra por su cuenta. 
    public Cliente registrarCliente(String nombre, String login, String password) {
        if (nombre == null || nombre.trim().isEmpty()) { return null; }
        if (login == null || login.trim().isEmpty()) { return null; }
        if (password == null || password.length() < 4) { return null; }
        if (loginExiste(login)) { return null; }
        Cliente cliente = new Cliente(seqUsuario, nombre, login, password);
        seqUsuario = seqUsuario + 1;
        usuarios.add(cliente);
        return cliente;
    }

    // el administrador registra un empleado (cocinero o mesero)
    public Empleado registrarEmpleado(Administrador admin, String nombre, String login,
                                      String password, String tipo) {
        if (admin == null) { return null; }
        if (password == null || password.length() < 4 || loginExiste(login)) { return null; }
        Empleado empleado;
        if (tipo.equals("COCINERO")) {
            empleado = new Cocinero(seqUsuario, nombre, login, password);
        } else if (tipo.equals("MESERO")) {
            empleado = new Mesero(seqUsuario, nombre, login, password);
        } else {
            return null;
        }
        seqUsuario = seqUsuario + 1;
        usuarios.add(empleado);
        return empleado;
    }

    public Administrador crearAdministrador(String nombre, String login, String password) {
        if (loginExiste(login)) { return null; }
        Administrador admin = new Administrador(seqUsuario, nombre, login, password);
        seqUsuario = seqUsuario + 1;
        usuarios.add(admin);
        return admin;
    }

    public Usuario buscarUsuario(int id) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getId() == id) {
                return usuarios.get(i);
            }
        }
        return null;
    }

    public boolean marcarFavorito(Usuario usuario, JuegoMesa juego) {
        if (usuario == null || juego == null) { return false; }
        usuario.agregarFavorito(juego);
        return true;
    }

    //  JUEGOS E INVENTARIO  (solo el administrador)


    // Crea la definicion del juego (JuegoMesa) en el catalogo. 
    public JuegoMesa crearJuego(Administrador admin, String nombre, int anio, String empresa,
                                int minJugadores, int maxJugadores, int edadMinima,
                                String categoria, boolean dificil) {
        if (admin == null) { return null; }
        JuegoMesa juego = new JuegoMesa(seqJuego, nombre, anio, empresa, minJugadores,
                maxJugadores, edadMinima, categoria, dificil);
        seqJuego = seqJuego + 1;
        catalogo.add(juego);
        return juego;
    }

    public JuegoMesa buscarJuego(String nombre) {
        for (int i = 0; i < catalogo.size(); i++) {
            if (catalogo.get(i).getNombre().equalsIgnoreCase(nombre)) {
                return catalogo.get(i);
            }
        }
        return null;
    }

    public JuegoPrestamo buscarJuegoPrestamo(String nombre) {
        return inventarioPrestamo.buscarJuego(nombre);
    }

    public JuegoVenta buscarJuegoVenta(String nombre) {
        return inventarioVenta.buscarJuego(nombre);
    }

    // Anade copias al inventario de prestamo (crea el JuegoPrestamo si no existe).
    public JuegoPrestamo agregarCopiasPrestamo(Administrador admin, JuegoMesa juego, int copias, String estado) {
        if (admin == null || juego == null) { return null; }
        JuegoPrestamo jp = inventarioPrestamo.buscarJuego(juego.getNombre());
        if (jp == null) {
            jp = new JuegoPrestamo(juego, copias, estado);
            inventarioPrestamo.agregarJuego(jp);
        } else {
            jp.agregarCopias(copias);
            jp.setEstado(estado);
        }
        return jp;
    }

    // Configura el inventario de venta (crea el JuegoVenta si no existe).
    public JuegoVenta configurarVenta(Administrador admin, JuegoMesa juego, double precio, int stock) {
        if (admin == null || juego == null) { return null; }
        JuegoVenta jv = inventarioVenta.buscarJuego(juego.getNombre());
        if (jv == null) {
            jv = new JuegoVenta(juego, precio, stock);
            inventarioVenta.agregarJuego(jv);
        } else {
            jv.setPrecio(precio);
            jv.reabastecer(stock);
        }
        return jv;
    }

    // Reparar: usa una copia de venta para dejar el juego de prestamo en BUENO.
    public boolean repararJuego(Administrador admin, JuegoMesa juego) {
        if (admin == null || juego == null) { return false; }
        JuegoVenta jv = inventarioVenta.buscarJuego(juego.getNombre());
        JuegoPrestamo jp = inventarioPrestamo.buscarJuego(juego.getNombre());
        if (jv == null || jp == null || !jv.hayStock(1)) { return false; }
        jv.vender(1);
        jp.setEstado("BUENO");
        return true;
    }

    // Mueve una copia del inventario de venta al de prestamo.
    public boolean moverVentaAPrestamo(Administrador admin, JuegoMesa juego) {
        if (admin == null || juego == null) { return false; }
        JuegoVenta jv = inventarioVenta.buscarJuego(juego.getNombre());
        JuegoPrestamo jp = inventarioPrestamo.buscarJuego(juego.getNombre());
        if (jv == null || !jv.hayStock(1)) { return false; }
        jv.vender(1);
        if (jp == null) {
            jp = new JuegoPrestamo(juego, 1, "BUENO");
            inventarioPrestamo.agregarJuego(jp);
        } else {
            jp.agregarCopias(1);
        }
        return true;
    }

    public boolean marcarRobado(Administrador admin, JuegoMesa juego) {
        if (admin == null || juego == null) { return false; }
        JuegoPrestamo jp = inventarioPrestamo.buscarJuego(juego.getNombre());
        if (jp == null) { return false; }
        jp.setEstado("DESAPARECIDO");
        return true;
    }

    //  MESAS Y PRESTAMOS


    public Mesa crearMesa(Administrador admin) {
        if (admin == null) { return null; }
        Mesa mesa = new Mesa(seqMesa);
        seqMesa = seqMesa + 1;
        mesas.add(mesa);
        return mesa;
    }

    public Mesa buscarMesa(int id) {
        for (int i = 0; i < mesas.size(); i++) {
            if (mesas.get(i).getId() == id) {
                return mesas.get(i);
            }
        }
        return null;
    }

    public int personasEnCafe() {
        int total = 0;
        for (int i = 0; i < mesas.size(); i++) {
            if (mesas.get(i).isOcupada()) {
                total = total + mesas.get(i).getNumeroPersonas();
            }
        }
        return total;
    }

    public boolean ocuparMesa(Mesa mesa, int personas, boolean tieneNinos, boolean tieneMenores) {
        if (mesa == null || mesa.isOcupada()) { return false; }
        if (personasEnCafe() + personas > capacidadCafe) { return false; }
        mesa.ocupar(personas, tieneNinos, tieneMenores);
        return true;
    }

    public int contarPrestamosActivos(Usuario usuario) {
        int cantidad = 0;
        for (int i = 0; i < prestamos.size(); i++) {
            Prestamo p = prestamos.get(i);
            if (p.isActivo() && p.getUsuario().getId() == usuario.getId()) {
                cantidad = cantidad + 1;
            }
        }
        return cantidad;
    }

    public boolean hayMeseroQueConoce(JuegoMesa juego) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i) instanceof Mesero) {
                Mesero m = (Mesero) usuarios.get(i);
                if (m.conoce(juego)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Presta un juego a un cliente en una mesa. Devuelve el prestamo o null. 
    public Prestamo prestarJuegoACliente(Cliente cliente, Mesa mesa, JuegoPrestamo juego) {
        ultimoMensaje = "";
        if (cliente == null || mesa == null || juego == null) {
            ultimoMensaje = "Datos invalidos.";
            return null;
        }
        if (!mesa.isOcupada()) {
            ultimoMensaje = "La mesa debe estar ocupada.";
            return null;
        }
        if (!juego.estaDisponible()) {
            ultimoMensaje = "El juego no esta disponible.";
            return null;
        }
        if (!juego.esAdecuadoParaMesa(mesa)) {
            ultimoMensaje = "El juego no es apto para esta mesa (jugadores o edad).";
            return null;
        }
        if (juego.esDeAccion() && mesa.isBebidaCalienteActiva()) {
            ultimoMensaje = "No se puede prestar un juego de accion con bebida caliente en la mesa.";
            return null;
        }
        if (contarPrestamosActivos(cliente) >= MAX_JUEGOS_POR_PERSONA) {
            ultimoMensaje = "El cliente ya tiene el maximo de " + MAX_JUEGOS_POR_PERSONA + " juegos.";
            return null;
        }
        Prestamo prestamo = new Prestamo(seqPrestamo, cliente, mesa, juego);
        seqPrestamo = seqPrestamo + 1;
        if (juego.esDificil() && !hayMeseroQueConoce(juego.getJuego())) {
            prestamo.setAdvertenciaDificultad(true);
        }
        juego.registrarPrestamo();
        mesa.agregarJuego(juego);
        prestamos.add(prestamo);
        return prestamo;
    }

    // Un empleado presta un juego para si mismo, solo si no tiene turno ese dia. 
    public Prestamo prestarJuegoAEmpleado(Empleado empleado, JuegoPrestamo juego, String diaActual) {
        ultimoMensaje = "";
        if (empleado == null || juego == null) {
            ultimoMensaje = "Datos invalidos.";
            return null;
        }
        if (empleado.tieneTurnoEnDia(diaActual)) {
            ultimoMensaje = "El empleado no puede prestar juegos mientras esta en turno.";
            return null;
        }
        if (!juego.estaDisponible()) {
            ultimoMensaje = "El juego no esta disponible.";
            return null;
        }
        if (contarPrestamosActivos(empleado) >= MAX_JUEGOS_POR_PERSONA) {
            ultimoMensaje = "Ya tiene el maximo de juegos.";
            return null;
        }
        Prestamo prestamo = new Prestamo(seqPrestamo, empleado, null, juego);
        seqPrestamo = seqPrestamo + 1;
        juego.registrarPrestamo();
        prestamos.add(prestamo);
        return prestamo;
    }

    public Prestamo buscarPrestamoActivoPorJuego(String nombreJuego) {
        for (int i = 0; i < prestamos.size(); i++) {
            Prestamo p = prestamos.get(i);
            if (p.isActivo() && p.getJuego().getNombre().equalsIgnoreCase(nombreJuego)) {
                return p;
            }
        }
        return null;
    }

    public boolean devolverPrestamo(Prestamo prestamo) {
        if (prestamo == null || !prestamo.isActivo()) { return false; }
        prestamo.getJuego().registrarDevolucion();
        if (prestamo.getMesa() != null) {
            prestamo.getMesa().quitarJuego(prestamo.getJuego());
        }
        prestamo.cerrar();
        return true;
    }

    //  VENTAS

    private double calcularDescuento(Usuario comprador, String codigo, boolean usarBono, double subtotal) {
        if (comprador instanceof Empleado) {
            Empleado e = (Empleado) comprador;
            if (codigo != null && codigo.equals(e.getCodigoDescuento())) {
                return subtotal * DESCUENTO_EMPLEADO;
            }
        }
        if (codigo != null && codigoDeAlgunEmpleado(codigo)) {
            return subtotal * DESCUENTO_CODIGO;
        }
        if (usarBono && comprador.tieneBono()) {
            double desc = subtotal * comprador.getBonoDescuento();
            comprador.setBonoDescuento(0);
            return desc;
        }
        return 0;
    }

    private boolean codigoDeAlgunEmpleado(String codigo) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i) instanceof Empleado) {
                if (((Empleado) usuarios.get(i)).getCodigoDescuento().equals(codigo)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Venta de un juego (IVA 19%). El administrador no puede comprar.
    public Venta venderJuego(Usuario comprador, JuegoVenta juego, int cantidad, String codigo,
                             boolean usarBono, int puntosARedimir) {
        ultimoMensaje = "";
        if (comprador instanceof Administrador) {
            ultimoMensaje = "El administrador no puede comprar.";
            return null;
        }
        if (juego == null || cantidad <= 0) {
            ultimoMensaje = "Datos invalidos.";
            return null;
        }
        if (!juego.hayStock(cantidad)) {
            ultimoMensaje = "Stock insuficiente.";
            return null;
        }
        juego.vender(cantidad);
        Venta venta = new Venta(seqVenta, "JUEGOS", comprador);
        seqVenta = seqVenta + 1;
        venta.agregarDetalle(new DetalleVenta(juego.getNombre(), cantidad, juego.getPrecio()));
        liquidar(venta, comprador, codigo, usarBono, puntosARedimir, IVA, 0);
        registrarVenta(comprador, venta);
        return venta;
    }

    // Venta de un platillo del cafe (impuesto al consumo 8% + propina).

    public Venta venderCafe(Usuario comprador, Platillo platillo, int cantidad, Mesa mesa,
                            double propinaPorcentaje, String codigo, boolean usarBono, int puntosARedimir) {
        ultimoMensaje = "";
        if (comprador instanceof Administrador) {
            ultimoMensaje = "El administrador no puede comprar.";
            return null;
        }
        if (platillo == null || cantidad <= 0) {
            ultimoMensaje = "Datos invalidos.";
            return null;
        }
        if (!platillo.isAprobado()) {
            ultimoMensaje = "El platillo no esta aprobado.";
            return null;
        }
        if (!platillo.sePuedeDespacharA(mesa)) {
            if (platillo.esAlcoholica()) {
                ultimoMensaje = "No se puede despachar alcohol a una mesa con menores.";
            } else {
                ultimoMensaje = "No se puede despachar bebida caliente con un juego de accion en la mesa.";
            }
            return null;
        }
        if (mesa != null && platillo.esCaliente()) {
            mesa.setBebidaCalienteActiva(true);
        }
        Venta venta = new Venta(seqVenta, "CAFE", comprador);
        seqVenta = seqVenta + 1;
        venta.agregarDetalle(new DetalleVenta(platillo.getNombre(), cantidad, platillo.getPrecio()));
        double propina = propinaPorcentaje < 0 ? PROPINA_SUGERIDA : propinaPorcentaje;
        liquidar(venta, comprador, codigo, usarBono, puntosARedimir, IMPUESTO_CONSUMO, propina);
        registrarVenta(comprador, venta);
        return venta;
    }

    private void liquidar(Venta venta, Usuario comprador, String codigo, boolean usarBono,
                          int puntosARedimir, double tasaImpuesto, double tasaPropina) {
        double subtotal = venta.getSubtotal();
        double descuento = calcularDescuento(comprador, codigo, usarBono, subtotal);
        if (puntosARedimir > 0 && comprador instanceof Cliente) {
            Cliente c = (Cliente) comprador;
            int puntos = Math.min(puntosARedimir, c.getPuntosFidelidad());
            double maximo = subtotal - descuento;
            if (puntos > maximo) {
                puntos = (int) maximo;
            }
            if (puntos > 0) {
                c.redimirPuntos(puntos);
                descuento = descuento + puntos;
            }
        }
        double base = subtotal - descuento;
        if (base < 0) { base = 0; }
        double impuesto = base * tasaImpuesto;
        double propina = subtotal * tasaPropina;
        venta.liquidar(descuento, impuesto, propina);
    }

    private void registrarVenta(Usuario comprador, Venta venta) {
        historial.agregarVenta(venta);
        if (comprador instanceof Cliente) {
            Cliente c = (Cliente) comprador;
            c.registrarCompra(venta);
            c.acumularPuntos(venta.calcularPuntosFidelidad());
        }
    }

    //  TURNOS

    public Turno asignarTurno(Administrador admin, Empleado empleado, String dia) {
        if (admin == null || empleado == null) { return null; }
        if (empleado.tieneTurnoEnDia(dia)) { return null; }
        Turno turno = new Turno(dia, empleado);
        turnos.add(turno);
        empleado.agregarTurno(dia);
        return turno;
    }

    public int contarTipoEnDia(String dia, String tipo, Empleado excluir) {
        int n = 0;
        for (int i = 0; i < turnos.size(); i++) {
            Turno t = turnos.get(i);
            if (t.getDia().equals(dia) && t.getEmpleado().getTipo().equals(tipo)) {
                if (excluir == null || t.getEmpleado().getId() != excluir.getId()) {
                    n = n + 1;
                }
            }
        }
        return n;
    }

    public boolean diaCumpleMinimos(String dia, Empleado quitando) {
        int cocineros = contarTipoEnDia(dia, "COCINERO", quitando);
        int meseros = contarTipoEnDia(dia, "MESERO", quitando);
        return cocineros >= MIN_COCINEROS && meseros >= MIN_MESEROS;
    }

    public SolicitudCambioTurno solicitarCambioTurno(Empleado empleado, String diaOriginal, String diaNuevo) {
        if (empleado == null || !empleado.tieneTurnoEnDia(diaOriginal)) { return null; }
        SolicitudCambioTurno s = new SolicitudCambioTurno(seqSolicitud, empleado, diaOriginal, diaNuevo);
        seqSolicitud = seqSolicitud + 1;
        solicitudes.add(s);
        return s;
    }

    // El admin aprueba la solicitud si liberar el dia original no rompe los minimos.
    public boolean aprobarSolicitud(Administrador admin, SolicitudCambioTurno s) {
        if (admin == null || s == null || !s.getEstado().equals("PENDIENTE")) { return false; }
        Empleado emp = s.getSolicitante();
        if (!diaCumpleMinimos(s.getTurnoOriginal(), emp)) {
            return false;
        }
        emp.quitarTurno(s.getTurnoOriginal());
        for (int i = turnos.size() - 1; i >= 0; i--) {
            Turno t = turnos.get(i);
            if (t.getDia().equals(s.getTurnoOriginal()) && t.getEmpleado().getId() == emp.getId()) {
                turnos.remove(i);
            }
        }
        if (!emp.tieneTurnoEnDia(s.getTurnoNuevo())) {
            turnos.add(new Turno(s.getTurnoNuevo(), emp));
            emp.agregarTurno(s.getTurnoNuevo());
        }
        s.setEstado("APROBADA");
        return true;
    }

    public boolean rechazarSolicitud(Administrador admin, SolicitudCambioTurno s) {
        if (admin == null || s == null) { return false; }
        s.setEstado("RECHAZADA");
        return true;
    }

    //  MENU

    public Bebidas agregarBebida(Administrador admin, String nombre, double precio,
                                 boolean alcoholica, boolean caliente) {
        if (admin == null) { return null; }
        Bebidas b = new Bebidas(seqPlatillo, nombre, precio, alcoholica, caliente);
        seqPlatillo = seqPlatillo + 1;
        b.setAprobado(true);
        menu.agregarPlatillo(b);
        return b;
    }

    public Pasteleria agregarPasteleria(Administrador admin, String nombre, double precio, String alergenos) {
        if (admin == null) { return null; }
        Pasteleria p = new Pasteleria(seqPlatillo, nombre, precio);
        seqPlatillo = seqPlatillo + 1;
        agregarAlergenos(p, alergenos);
        p.setAprobado(true);
        menu.agregarPlatillo(p);
        return p;
    }

    // Un empleado sugiere una bebida (queda pendiente de aprobacion).
    public Bebidas sugerirBebida(Empleado empleado, String nombre, double precio,
                                 boolean alcoholica, boolean caliente) {
        if (empleado == null) { return null; }
        Bebidas b = new Bebidas(seqPlatillo, nombre, precio, alcoholica, caliente);
        seqPlatillo = seqPlatillo + 1;
        b.setAprobado(false);
        b.setSugeridoPor(empleado);
        menu.agregarPlatillo(b);
        return b;
    }

    public Pasteleria sugerirPasteleria(Empleado empleado, String nombre, double precio, String alergenos) {
        if (empleado == null) { return null; }
        Pasteleria p = new Pasteleria(seqPlatillo, nombre, precio);
        seqPlatillo = seqPlatillo + 1;
        agregarAlergenos(p, alergenos);
        p.setAprobado(false);
        p.setSugeridoPor(empleado);
        menu.agregarPlatillo(p);
        return p;
    }

    private void agregarAlergenos(Pasteleria p, String alergenos) {
        if (alergenos != null && !alergenos.trim().isEmpty()) {
            String[] partes = alergenos.split(",");
            for (int i = 0; i < partes.length; i++) {
                p.agregarAlergeno(partes[i].trim());
            }
        }
    }

    public Platillo buscarPlatillo(int id) {
        return menu.buscarPlatillo(id);
    }

    public boolean aprobarPlatillo(Administrador admin, int idPlatillo) {
        if (admin == null) { return false; }
        Platillo p = menu.buscarPlatillo(idPlatillo);
        if (p == null) { return false; }
        p.setAprobado(true);
        return true;
    }

    public ArrayList<Platillo> getPlatillosAprobados() { return menu.getAprobados(); }
    public ArrayList<Platillo> getSugerencias() { return menu.getSugerencias(); }

    //  TORNEOS

    // el administrador crea un torneo amistoso.
    public TorneoAmistoso crearTorneoAmistoso(Administrador admin, JuegoMesa juego, String dia,
                                              int cupos, double porcentajeBono) {
        if (admin == null || juego == null || cupos <= 0) { return null; }
        TorneoAmistoso t = new TorneoAmistoso(seqTorneo, juego, dia, cupos, porcentajeBono);
        seqTorneo = seqTorneo + 1;
        torneos.add(t);
        return t;
    }

    // el administrador crea un torneo competitivo.
    public TorneoCompetitivo crearTorneoCompetitivo(Administrador admin, JuegoMesa juego, String dia,
                                                    int cupos, double tarifa, double porcentajePremio) {
        if (admin == null || juego == null || cupos <= 0) { return null; }
        TorneoCompetitivo t = new TorneoCompetitivo(seqTorneo, juego, dia, cupos, tarifa, porcentajePremio);
        seqTorneo = seqTorneo + 1;
        torneos.add(t);
        return t;
    }

    public Torneo buscarTorneo(int id) {
        for (int i = 0; i < torneos.size(); i++) {
            if (torneos.get(i).getId() == id) {
                return torneos.get(i);
            }
        }
        return null;
    }

    // inscribe a un cliente o empleado. El admin no participa.
    public boolean inscribirEnTorneo(Usuario usuario, Torneo torneo, int cupos) {
        ultimoMensaje = "";
        if (usuario == null || torneo == null) {
            ultimoMensaje = "Datos invalidos.";
            return false;
        }
        if (usuario instanceof Administrador) {
            ultimoMensaje = "El administrador no participa en torneos.";
            return false;
        }
        if (usuario instanceof Empleado) {
            if (((Empleado) usuario).tieneTurnoEnDia(torneo.getDia())) {
                ultimoMensaje = "El empleado tiene turno ese dia y no puede inscribirse.";
                return false;
            }
        }
        boolean esFanatico = usuario.esFanaticoDe(torneo.getJuego());
        boolean ok = torneo.inscribir(usuario, cupos, esFanatico);
        if (!ok) {
            ultimoMensaje = "No se pudo inscribir (cupos llenos o supera el maximo de "
                    + Torneo.MAX_CUPOS_POR_USUARIO + ").";
        }
        return ok;
    }

    // desinscribe a un usuario (libera todos sus cupos).
    public boolean desinscribirDeTorneo(Usuario usuario, Torneo torneo) {
        if (usuario == null || torneo == null) { return false; }
        return torneo.desinscribir(usuario);
    }

    // El administrador declara el ganador; el premio depende del tipo de torneo.
    public String declararGanador(Administrador admin, Torneo torneo, Usuario ganador) {
        if (admin == null || torneo == null || ganador == null) {
            return "Datos invalidos.";
        }
        if (torneo.buscarInscripcion(ganador) == null) {
            return "El ganador debe estar inscrito en el torneo.";
        }
        torneo.setGanador(ganador);
        return torneo.otorgarPremio(ganador);
    }

    // consulta de torneos con filtros opcionales (null = sin filtro).
    public ArrayList<Torneo> consultarTorneos(String diaFiltro, String tipoFiltro) {
        ArrayList<Torneo> resultado = new ArrayList<Torneo>();
        for (int i = 0; i < torneos.size(); i++) {
            Torneo t = torneos.get(i);
            boolean coincide = true;
            if (diaFiltro != null && !t.getDia().equalsIgnoreCase(diaFiltro)) {
                coincide = false;
            }
            if (tipoFiltro != null && !t.getTipo().equalsIgnoreCase(tipoFiltro)) {
                coincide = false;
            }
            if (coincide) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    //  REPORTES

    public double totalVentas(String tipo) { return historial.totalPorTipo(tipo); }
    public double totalImpuestos(String tipo) { return historial.totalImpuestosPorTipo(tipo); }
    public double totalPropinas() { return historial.totalPropinas(); }

    //  GETTERS

    public String getUltimoMensaje() { return ultimoMensaje; }

    public ArrayList<Usuario> getUsuarios() { return usuarios; }
    public ArrayList<JuegoMesa> getCatalogo() { return catalogo; }
    public InventarioJuegosPrestamo getInventarioPrestamo() { return inventarioPrestamo; }
    public InventarioJuegosVenta getInventarioVenta() { return inventarioVenta; }
    public HistorialVentas getHistorial() { return historial; }
    public ArrayList<Mesa> getMesas() { return mesas; }
    public ArrayList<Prestamo> getPrestamos() { return prestamos; }
    public Menu getMenu() { return menu; }
    public ArrayList<Turno> getTurnos() { return turnos; }
    public ArrayList<SolicitudCambioTurno> getSolicitudes() { return solicitudes; }
    public ArrayList<Torneo> getTorneos() { return torneos; }
    public int getCapacidadCafe() { return capacidadCafe; }
    public void setCapacidadCafe(int c) { this.capacidadCafe = c; }

    // Recalcula los contadores de id a partir de los datos cargados, para que los
    // proximos objetos creados no repitan un id existente. Lo usa la persistencia.
    
    public void recalcularContadores() {
        seqUsuario = maxIdUsuarios() + 1;
        seqJuego = maxIdCatalogo() + 1;
        seqMesa = maxIdMesas() + 1;
        seqPrestamo = maxIdPrestamos() + 1;
        seqVenta = maxIdVentas() + 1;
        seqPlatillo = maxIdPlatillos() + 1;
        seqTorneo = maxIdTorneos() + 1;
        seqSolicitud = maxIdSolicitudes() + 1;
    }

    private int maxIdUsuarios() {
        int m = 0;
        for (int i = 0; i < usuarios.size(); i++) { if (usuarios.get(i).getId() > m) { m = usuarios.get(i).getId(); } }
        return m;
    }
    private int maxIdCatalogo() {
        int m = 0;
        for (int i = 0; i < catalogo.size(); i++) { if (catalogo.get(i).getId() > m) { m = catalogo.get(i).getId(); } }
        return m;
    }
    private int maxIdMesas() {
        int m = 0;
        for (int i = 0; i < mesas.size(); i++) { if (mesas.get(i).getId() > m) { m = mesas.get(i).getId(); } }
        return m;
    }
    private int maxIdPrestamos() {
        int m = 0;
        for (int i = 0; i < prestamos.size(); i++) { if (prestamos.get(i).getId() > m) { m = prestamos.get(i).getId(); } }
        return m;
    }
    private int maxIdVentas() {
        int m = 0;
        for (int i = 0; i < historial.getVentas().size(); i++) { if (historial.getVentas().get(i).getId() > m) { m = historial.getVentas().get(i).getId(); } }
        return m;
    }
    private int maxIdPlatillos() {
        int m = 0;
        for (int i = 0; i < menu.getPlatillos().size(); i++) { if (menu.getPlatillos().get(i).getId() > m) { m = menu.getPlatillos().get(i).getId(); } }
        return m;
    }
    private int maxIdTorneos() {
        int m = 0;
        for (int i = 0; i < torneos.size(); i++) { if (torneos.get(i).getId() > m) { m = torneos.get(i).getId(); } }
        return m;
    }
    private int maxIdSolicitudes() {
        int m = 0;
        for (int i = 0; i < solicitudes.size(); i++) { if (solicitudes.get(i).getId() > m) { m = solicitudes.get(i).getId(); } }
        return m;
    }
}
