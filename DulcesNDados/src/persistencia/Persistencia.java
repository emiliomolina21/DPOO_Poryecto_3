package persistencia;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import logica.SistemaDulcesNDados;
import modelo.Administrador;
import modelo.Bebidas;
import modelo.Cliente;
import modelo.Cocinero;
import modelo.DetalleVenta;
import modelo.Empleado;
import modelo.InscripcionTorneo;
import modelo.JuegoMesa;
import modelo.JuegoPrestamo;
import modelo.JuegoVenta;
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

// Guarda y carga el sistema en un archivo de texto JSON (datos/sistema.json).

public class Persistencia {

    public static final String ARCHIVO = "datos" + File.separator + "sistema.json";

    // ==================================================================
    //  GUARDAR
    // ==================================================================

    public static boolean guardar(SistemaDulcesNDados sistema) {
        return guardar(sistema, ARCHIVO);
    }

    public static boolean guardar(SistemaDulcesNDados sistema, String ruta) {
        try {
            Map<String, Object> raiz = construirMapa(sistema);
            String json = Json.escribir(raiz);
            File archivo = new File(ruta);
            File carpeta = archivo.getParentFile();
            if (carpeta != null && !carpeta.exists()) {
                carpeta.mkdirs();
            }
            Writer w = new OutputStreamWriter(new FileOutputStream(archivo), "UTF-8");
            w.write(json);
            w.close();
            return true;
        } catch (Exception e) {
            System.out.println("No se pudo guardar: " + e.getMessage());
            return false;
        }
    }

    private static Map<String, Object> construirMapa(SistemaDulcesNDados s) {
        Map<String, Object> raiz = new LinkedHashMap<String, Object>();
        raiz.put("capacidadCafe", s.getCapacidadCafe());

        // Usuarios
        List<Object> usuarios = new ArrayList<Object>();
        for (int i = 0; i < s.getUsuarios().size(); i++) {
            Usuario u = s.getUsuarios().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("tipo", u.getRol().equals("Cliente") ? "CLIENTE"
                    : (u instanceof Administrador ? "ADMINISTRADOR"
                    : (u instanceof Cocinero ? "COCINERO" : "MESERO")));
            m.put("id", u.getId());
            m.put("nombre", u.getNombre());
            m.put("login", u.getLogin());
            m.put("password", u.getPassword());
            m.put("bonoDescuento", u.getBonoDescuento());
            m.put("favoritos", idsDeJuegos(u.getFavoritos()));
            if (u instanceof Cliente) {
                m.put("puntosFidelidad", ((Cliente) u).getPuntosFidelidad());
            } else if (u instanceof Cocinero) {
                m.put("especialidad", ((Cocinero) u).getEspecialidad());
            } else if (u instanceof Mesero) {
                m.put("juegosQueConoce", idsDeJuegos(((Mesero) u).getJuegosQueConoce()));
            } else if (u instanceof Administrador) {
                m.put("nivelAcceso", ((Administrador) u).getNivelAcceso());
            }
            usuarios.add(m);
        }
        raiz.put("usuarios", usuarios);

        // Catalogo
        List<Object> catalogo = new ArrayList<Object>();
        for (int i = 0; i < s.getCatalogo().size(); i++) {
            JuegoMesa j = s.getCatalogo().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("id", j.getId());
            m.put("nombre", j.getNombre());
            m.put("anio", j.getAnioPublicacion());
            m.put("empresa", j.getEmpresa());
            m.put("minJugadores", j.getMinJugadores());
            m.put("maxJugadores", j.getMaxJugadores());
            m.put("edadMinima", j.getEdadMinima());
            m.put("categoria", j.getCategoria());
            m.put("dificil", j.isEsDificil());
            catalogo.add(m);
        }
        raiz.put("catalogo", catalogo);

        // Inventario de prestamo
        List<Object> invP = new ArrayList<Object>();
        for (int i = 0; i < s.getInventarioPrestamo().getJuegos().size(); i++) {
            JuegoPrestamo jp = s.getInventarioPrestamo().getJuegos().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("juegoId", jp.getJuego().getId());
            m.put("estado", jp.getEstado());
            m.put("copiasTotales", jp.getCopiasTotales());
            m.put("copiasDisponibles", jp.getCopiasDisponibles());
            m.put("vecesPrestado", jp.getVecesPrestado());
            invP.add(m);
        }
        raiz.put("inventarioPrestamo", invP);

        // Inventario de venta
        List<Object> invV = new ArrayList<Object>();
        for (int i = 0; i < s.getInventarioVenta().getJuegos().size(); i++) {
            JuegoVenta jv = s.getInventarioVenta().getJuegos().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("juegoId", jv.getJuego().getId());
            m.put("precio", jv.getPrecio());
            m.put("stock", jv.getStock());
            invV.add(m);
        }
        raiz.put("inventarioVenta", invV);

        // Mesas
        List<Object> mesas = new ArrayList<Object>();
        for (int i = 0; i < s.getMesas().size(); i++) {
            Mesa me = s.getMesas().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("id", me.getId());
            m.put("numeroPersonas", me.getNumeroPersonas());
            m.put("tieneNinos", me.isTieneNinos());
            m.put("tieneMenoresEdad", me.isTieneMenoresEdad());
            m.put("ocupada", me.isOcupada());
            m.put("bebidaCalienteActiva", me.isBebidaCalienteActiva());
            List<Object> enUso = new ArrayList<Object>();
            for (int k = 0; k < me.getJuegosEnUso().size(); k++) {
                enUso.add(me.getJuegosEnUso().get(k).getJuego().getId());
            }
            m.put("juegosEnUso", enUso);
            mesas.add(m);
        }
        raiz.put("mesas", mesas);

        // Prestamos
        List<Object> prestamos = new ArrayList<Object>();
        for (int i = 0; i < s.getPrestamos().size(); i++) {
            Prestamo p = s.getPrestamos().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("id", p.getId());
            m.put("usuarioId", p.getUsuario().getId());
            m.put("mesaId", p.getMesa() != null ? p.getMesa().getId() : -1);
            m.put("juegoId", p.getJuego().getJuego().getId());
            m.put("advertencia", p.isAdvertenciaDificultad());
            m.put("activo", p.isActivo());
            prestamos.add(m);
        }
        raiz.put("prestamos", prestamos);

        // Menu
        List<Object> menu = new ArrayList<Object>();
        for (int i = 0; i < s.getMenu().getPlatillos().size(); i++) {
            Platillo pl = s.getMenu().getPlatillos().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("tipo", pl.getTipo());
            m.put("id", pl.getId());
            m.put("nombre", pl.getNombre());
            m.put("precio", pl.getPrecio());
            m.put("aprobado", pl.isAprobado());
            m.put("sugeridoPorId", pl.getSugeridoPor() != null ? pl.getSugeridoPor().getId() : -1);
            if (pl instanceof Bebidas) {
                m.put("alcoholica", ((Bebidas) pl).esAlcoholica());
                m.put("caliente", ((Bebidas) pl).esCaliente());
            } else if (pl instanceof Pasteleria) {
                List<Object> al = new ArrayList<Object>();
                al.addAll(((Pasteleria) pl).getAlergenos());
                m.put("alergenos", al);
            }
            menu.add(m);
        }
        raiz.put("menu", menu);

        // Ventas
        List<Object> ventas = new ArrayList<Object>();
        for (int i = 0; i < s.getHistorial().getVentas().size(); i++) {
            Venta v = s.getHistorial().getVentas().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("id", v.getId());
            m.put("tipo", v.getTipo());
            m.put("compradorId", v.getComprador().getId());
            m.put("descuento", v.getDescuento());
            m.put("impuesto", v.getImpuesto());
            m.put("propina", v.getPropina());
            List<Object> detalles = new ArrayList<Object>();
            for (int k = 0; k < v.getDetalles().size(); k++) {
                DetalleVenta d = v.getDetalles().get(k);
                Map<String, Object> md = new LinkedHashMap<String, Object>();
                md.put("descripcion", d.getDescripcion());
                md.put("cantidad", d.getCantidad());
                md.put("precioUnitario", d.getPrecioUnitario());
                detalles.add(md);
            }
            m.put("detalles", detalles);
            ventas.add(m);
        }
        raiz.put("ventas", ventas);

        // Turnos
        List<Object> turnos = new ArrayList<Object>();
        for (int i = 0; i < s.getTurnos().size(); i++) {
            Turno t = s.getTurnos().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("dia", t.getDia());
            m.put("empleadoId", t.getEmpleado().getId());
            turnos.add(m);
        }
        raiz.put("turnos", turnos);

        // Solicitudes
        List<Object> solicitudes = new ArrayList<Object>();
        for (int i = 0; i < s.getSolicitudes().size(); i++) {
            SolicitudCambioTurno sc = s.getSolicitudes().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("id", sc.getId());
            m.put("solicitanteId", sc.getSolicitante().getId());
            m.put("turnoOriginal", sc.getTurnoOriginal());
            m.put("turnoNuevo", sc.getTurnoNuevo());
            m.put("estado", sc.getEstado());
            solicitudes.add(m);
        }
        raiz.put("solicitudes", solicitudes);

        // Torneos
        List<Object> torneos = new ArrayList<Object>();
        for (int i = 0; i < s.getTorneos().size(); i++) {
            Torneo t = s.getTorneos().get(i);
            Map<String, Object> m = new LinkedHashMap<String, Object>();
            m.put("tipo", t.getTipo());
            m.put("id", t.getId());
            m.put("juegoId", t.getJuego().getId());
            m.put("dia", t.getDia());
            m.put("cuposTotales", t.getCuposTotales());
            m.put("ganadorId", t.getGanador() != null ? t.getGanador().getId() : -1);
            if (t instanceof TorneoAmistoso) {
                m.put("porcentajeBono", ((TorneoAmistoso) t).getPorcentajeBono());
            } else if (t instanceof TorneoCompetitivo) {
                m.put("tarifaEntrada", ((TorneoCompetitivo) t).getTarifaEntrada());
                m.put("porcentajePremio", ((TorneoCompetitivo) t).getPorcentajePremio());
            }
            List<Object> inscripciones = new ArrayList<Object>();
            for (int k = 0; k < t.getInscripciones().size(); k++) {
                InscripcionTorneo ins = t.getInscripciones().get(k);
                Map<String, Object> mi = new LinkedHashMap<String, Object>();
                mi.put("usuarioId", ins.getUsuario().getId());
                mi.put("cuposFanatico", ins.getCuposFanatico());
                mi.put("cuposRegular", ins.getCuposRegular());
                inscripciones.add(mi);
            }
            m.put("inscripciones", inscripciones);
            torneos.add(m);
        }
        raiz.put("torneos", torneos);

        return raiz;
    }

    private static List<Object> idsDeJuegos(List<JuegoMesa> juegos) {
        List<Object> ids = new ArrayList<Object>();
        for (int i = 0; i < juegos.size(); i++) {
            ids.add(juegos.get(i).getId());
        }
        return ids;
    }

    //  CARGAR

    public static SistemaDulcesNDados cargar() {
        return cargar(ARCHIVO);
    }

    @SuppressWarnings("unchecked")
    public static SistemaDulcesNDados cargar(String ruta) {
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            return new SistemaDulcesNDados();
        }
        try {
            String texto = leerArchivo(archivo);
            Map<String, Object> raiz = (Map<String, Object>) Json.leer(texto);
            return reconstruir(raiz);
        } catch (Exception e) {
            System.out.println("No se pudo cargar (" + e.getMessage() + "). Se inicia vacio.");
            return new SistemaDulcesNDados();
        }
    }

    @SuppressWarnings("unchecked")
    private static SistemaDulcesNDados reconstruir(Map<String, Object> raiz) {
        SistemaDulcesNDados s = new SistemaDulcesNDados();
        s.setCapacidadCafe(entero(raiz.get("capacidadCafe")));

        HashMap<Integer, JuegoMesa> juegosPorId = new HashMap<Integer, JuegoMesa>();
        HashMap<Integer, Usuario> usuariosPorId = new HashMap<Integer, Usuario>();
        HashMap<Integer, JuegoPrestamo> prestamoPorJuego = new HashMap<Integer, JuegoPrestamo>();
        HashMap<Integer, Mesa> mesasPorId = new HashMap<Integer, Mesa>();

        // 1. Catalogo
        List<Object> catalogo = (List<Object>) raiz.get("catalogo");
        for (int i = 0; i < catalogo.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) catalogo.get(i);
            JuegoMesa j = new JuegoMesa(entero(m.get("id")), texto(m.get("nombre")), entero(m.get("anio")),
                    texto(m.get("empresa")), entero(m.get("minJugadores")), entero(m.get("maxJugadores")),
                    entero(m.get("edadMinima")), texto(m.get("categoria")), booleano(m.get("dificil")));
            juegosPorId.put(j.getId(), j);
            s.getCatalogo().add(j);
        }

        // 2. Usuarios
        List<Object> usuarios = (List<Object>) raiz.get("usuarios");
        for (int i = 0; i < usuarios.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) usuarios.get(i);
            String tipo = texto(m.get("tipo"));
            int id = entero(m.get("id"));
            String nombre = texto(m.get("nombre"));
            String login = texto(m.get("login"));
            String pass = texto(m.get("password"));
            Usuario u;
            if (tipo.equals("CLIENTE")) {
                Cliente c = new Cliente(id, nombre, login, pass);
                c.acumularPuntos(entero(m.get("puntosFidelidad")));
                u = c;
            } else if (tipo.equals("ADMINISTRADOR")) {
                Administrador a = new Administrador(id, nombre, login, pass);
                a.setNivelAcceso(entero(m.get("nivelAcceso")));
                u = a;
            } else if (tipo.equals("COCINERO")) {
                Cocinero co = new Cocinero(id, nombre, login, pass);
                co.setEspecialidad(texto(m.get("especialidad")));
                u = co;
            } else {
                Mesero me = new Mesero(id, nombre, login, pass);
                List<Object> conoce = (List<Object>) m.get("juegosQueConoce");
                for (int k = 0; k < conoce.size(); k++) {
                    me.aprenderJuego(juegosPorId.get(entero(conoce.get(k))));
                }
                u = me;
            }
            u.setBonoDescuento(decimal(m.get("bonoDescuento")));
            List<Object> favoritos = (List<Object>) m.get("favoritos");
            for (int k = 0; k < favoritos.size(); k++) {
                u.agregarFavorito(juegosPorId.get(entero(favoritos.get(k))));
            }
            usuariosPorId.put(id, u);
            s.getUsuarios().add(u);
        }

        // 3. Inventario de prestamo
        List<Object> invP = (List<Object>) raiz.get("inventarioPrestamo");
        for (int i = 0; i < invP.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) invP.get(i);
            JuegoMesa juego = juegosPorId.get(entero(m.get("juegoId")));
            JuegoPrestamo jp = new JuegoPrestamo(juego, 0, texto(m.get("estado")));
            jp.restaurar(entero(m.get("copiasTotales")), entero(m.get("copiasDisponibles")),
                    entero(m.get("vecesPrestado")), texto(m.get("estado")));
            prestamoPorJuego.put(juego.getId(), jp);
            s.getInventarioPrestamo().agregarJuego(jp);
        }

        // 4. Inventario de venta
        List<Object> invV = (List<Object>) raiz.get("inventarioVenta");
        for (int i = 0; i < invV.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) invV.get(i);
            JuegoMesa juego = juegosPorId.get(entero(m.get("juegoId")));
            JuegoVenta jv = new JuegoVenta(juego, decimal(m.get("precio")), entero(m.get("stock")));
            s.getInventarioVenta().agregarJuego(jv);
        }

        // 5. Mesas
        List<Object> mesas = (List<Object>) raiz.get("mesas");
        for (int i = 0; i < mesas.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) mesas.get(i);
            Mesa me = new Mesa(entero(m.get("id")));
            if (booleano(m.get("ocupada"))) {
                me.ocupar(entero(m.get("numeroPersonas")), booleano(m.get("tieneNinos")),
                        booleano(m.get("tieneMenoresEdad")));
            }
            me.setBebidaCalienteActiva(booleano(m.get("bebidaCalienteActiva")));
            List<Object> enUso = (List<Object>) m.get("juegosEnUso");
            for (int k = 0; k < enUso.size(); k++) {
                me.agregarJuego(prestamoPorJuego.get(entero(enUso.get(k))));
            }
            mesasPorId.put(me.getId(), me);
            s.getMesas().add(me);
        }

        // 6. Prestamos
        List<Object> prestamos = (List<Object>) raiz.get("prestamos");
        for (int i = 0; i < prestamos.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) prestamos.get(i);
            Usuario usuario = usuariosPorId.get(entero(m.get("usuarioId")));
            int mesaId = entero(m.get("mesaId"));
            Mesa mesa = mesaId == -1 ? null : mesasPorId.get(mesaId);
            JuegoPrestamo juego = prestamoPorJuego.get(entero(m.get("juegoId")));
            Prestamo p = new Prestamo(entero(m.get("id")), usuario, mesa, juego);
            p.setAdvertenciaDificultad(booleano(m.get("advertencia")));
            if (!booleano(m.get("activo"))) {
                p.cerrar();
            }
            s.getPrestamos().add(p);
        }

        // 7. Menu
        List<Object> menu = (List<Object>) raiz.get("menu");
        for (int i = 0; i < menu.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) menu.get(i);
            Platillo pl;
            if (texto(m.get("tipo")).equals("BEBIDA")) {
                pl = new Bebidas(entero(m.get("id")), texto(m.get("nombre")), decimal(m.get("precio")),
                        booleano(m.get("alcoholica")), booleano(m.get("caliente")));
            } else {
                Pasteleria pa = new Pasteleria(entero(m.get("id")), texto(m.get("nombre")), decimal(m.get("precio")));
                List<Object> al = (List<Object>) m.get("alergenos");
                for (int k = 0; k < al.size(); k++) {
                    pa.agregarAlergeno(texto(al.get(k)));
                }
                pl = pa;
            }
            pl.setAprobado(booleano(m.get("aprobado")));
            int sugId = entero(m.get("sugeridoPorId"));
            if (sugId != -1) {
                pl.setSugeridoPor((Empleado) usuariosPorId.get(sugId));
            }
            s.getMenu().agregarPlatillo(pl);
        }

        // 8. Ventas
        List<Object> ventas = (List<Object>) raiz.get("ventas");
        for (int i = 0; i < ventas.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) ventas.get(i);
            Usuario comprador = usuariosPorId.get(entero(m.get("compradorId")));
            Venta v = new Venta(entero(m.get("id")), texto(m.get("tipo")), comprador);
            List<Object> detalles = (List<Object>) m.get("detalles");
            for (int k = 0; k < detalles.size(); k++) {
                Map<String, Object> md = (Map<String, Object>) detalles.get(k);
                v.agregarDetalle(new DetalleVenta(texto(md.get("descripcion")), entero(md.get("cantidad")),
                        decimal(md.get("precioUnitario"))));
            }
            v.liquidar(decimal(m.get("descuento")), decimal(m.get("impuesto")), decimal(m.get("propina")));
            s.getHistorial().agregarVenta(v);
            if (comprador instanceof Cliente) {
                ((Cliente) comprador).registrarCompra(v);
            }
        }

        // 9. Turnos 
        List<Object> turnos = (List<Object>) raiz.get("turnos");
        for (int i = 0; i < turnos.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) turnos.get(i);
            Empleado e = (Empleado) usuariosPorId.get(entero(m.get("empleadoId")));
            String dia = texto(m.get("dia"));
            s.getTurnos().add(new Turno(dia, e));
            e.agregarTurno(dia);
        }

        // 10. Solicitudes
        List<Object> solicitudes = (List<Object>) raiz.get("solicitudes");
        for (int i = 0; i < solicitudes.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) solicitudes.get(i);
            Empleado e = (Empleado) usuariosPorId.get(entero(m.get("solicitanteId")));
            SolicitudCambioTurno sc = new SolicitudCambioTurno(entero(m.get("id")), e,
                    texto(m.get("turnoOriginal")), texto(m.get("turnoNuevo")));
            sc.setEstado(texto(m.get("estado")));
            s.getSolicitudes().add(sc);
        }

        // 11. Torneos
        List<Object> torneos = (List<Object>) raiz.get("torneos");
        for (int i = 0; i < torneos.size(); i++) {
            Map<String, Object> m = (Map<String, Object>) torneos.get(i);
            JuegoMesa juego = juegosPorId.get(entero(m.get("juegoId")));
            Torneo t;
            if (texto(m.get("tipo")).equals("AMISTOSO")) {
                t = new TorneoAmistoso(entero(m.get("id")), juego, texto(m.get("dia")),
                        entero(m.get("cuposTotales")), decimal(m.get("porcentajeBono")));
            } else {
                t = new TorneoCompetitivo(entero(m.get("id")), juego, texto(m.get("dia")),
                        entero(m.get("cuposTotales")), decimal(m.get("tarifaEntrada")),
                        decimal(m.get("porcentajePremio")));
            }
            List<Object> inscripciones = (List<Object>) m.get("inscripciones");
            for (int k = 0; k < inscripciones.size(); k++) {
                Map<String, Object> mi = (Map<String, Object>) inscripciones.get(k);
                Usuario usuario = usuariosPorId.get(entero(mi.get("usuarioId")));
                InscripcionTorneo ins = new InscripcionTorneo(usuario);
                ins.agregarFanatico(entero(mi.get("cuposFanatico")));
                ins.agregarRegular(entero(mi.get("cuposRegular")));
                t.agregarInscripcion(ins);
            }
            int ganadorId = entero(m.get("ganadorId"));
            if (ganadorId != -1) {
                t.setGanador(usuariosPorId.get(ganadorId));
            }
            s.getTorneos().add(t);
        }

        s.recalcularContadores();
        return s;
    }


    //  Ayudas de lectura

    private static String leerArchivo(File archivo) throws Exception {
        BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(archivo), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String linea;
        while ((linea = r.readLine()) != null) {
            sb.append(linea).append('\n');
        }
        r.close();
        return sb.toString();
    }

    private static int entero(Object o) {
        return (int) Math.round(((Number) o).doubleValue());
    }

    private static double decimal(Object o) {
        return ((Number) o).doubleValue();
    }

    private static boolean booleano(Object o) {
        return ((Boolean) o).booleanValue();
    }

    private static String texto(Object o) {
        return (String) o;
    }

    public static boolean existeArchivo() {
        return new File(ARCHIVO).exists();
    }
}