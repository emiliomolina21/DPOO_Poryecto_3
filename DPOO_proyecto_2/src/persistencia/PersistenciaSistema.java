package persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import logica.SistemaDulcesNDados;
import modelo.Cliente;
import modelo.JuegoMesa;
import modelo.Torneo;
import modelo.InscripcionTorneo;
import modelo.Usuario;

public class PersistenciaSistema {

    private static final String RUTA_CLIENTES = "datos/clientes.txt";
    private static final String RUTA_JUEGOS = "datos/juegos.txt";
    private static final String RUTA_TORNEOS = "datos/torneos.txt";
    private static final String RUTA_INSCRIPCIONES = "datos/inscripciones.txt";

    public void guardarDatos(SistemaDulcesNDados sistema) {
        try {
            // CLIENTES
            BufferedWriter bw = new BufferedWriter(new FileWriter(RUTA_CLIENTES));
            for (Cliente c : sistema.getClientes()) {
                bw.write(c.getId() + "," + c.getNombre() + "," + c.getLogin() + "," + c.getPassword());
                bw.newLine();
            }
            bw.close();

            // JUEGOS
            bw = new BufferedWriter(new FileWriter(RUTA_JUEGOS));
            for (JuegoMesa j : sistema.getInventarioPrestamosJuego().getJuegos()) {
                bw.write(j.getNombre() + "," + j.getCantidadMinima() + "," + j.getCantidadMaxima() + "," + j.getEdadMinima());
                bw.newLine();
            }
            bw.close();

            // TORNEOS
            bw = new BufferedWriter(new FileWriter(RUTA_TORNEOS));
            for (Torneo t : sistema.getTorneos()) {
                bw.write(t.getId() + "," + t.getJuego().getNombre() + "," + t.getCuposMaximos());
                bw.newLine();
            }
            bw.close();

        } catch (IOException e) {
            System.out.println("Error guardando datos");
        }
    }

    public SistemaDulcesNDados cargarDatos() {

        SistemaDulcesNDados sistema = new SistemaDulcesNDados();

        try {
            // CLIENTES
            BufferedReader br = new BufferedReader(new FileReader(RUTA_CLIENTES));
            String linea;

            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(",");

                Cliente c = new Cliente(
                        Integer.parseInt(partes[0]),
                        partes[1],
                        partes[2],
                        partes[3]
                );

                sistema.agregarCliente(c);
            }
            br.close();

            // JUEGOS
            br = new BufferedReader(new FileReader(RUTA_JUEGOS));

            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");

                JuegoMesa j = new JuegoMesa(
                        p[0],
                        Integer.parseInt(p[1]),
                        Integer.parseInt(p[2]),
                        Integer.parseInt(p[3])
                );

                sistema.agregarJuegoPrestamo(j);
            }
            br.close();

            // TORNEOS
            br = new BufferedReader(new FileReader(RUTA_TORNEOS));

            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");

                sistema.crearTorneo(
                        p[0],
                        p[1],
                        Integer.parseInt(p[2]),
                        "amistoso"
                );
            }
            br.close();
            
         // INSCRIPCIONES
            BufferedReader brIns = new BufferedReader(new FileReader(RUTA_INSCRIPCIONES));
            String lineaIns;

            while ((lineaIns = brIns.readLine()) != null) {

                String[] p = lineaIns.split(",");

                String torneoId = p[0];
                int usuarioId = Integer.parseInt(p[1]);
                int cantidad = Integer.parseInt(p[2]);

                // buscar torneo
                Torneo torneo = null;
                for (Torneo t : sistema.getTorneos()) {
                    if (t.getId().equals(torneoId)) {
                        torneo = t;
                    }
                }

                // buscar usuario
                Usuario usuario = null;
                for (Cliente c : sistema.getClientes()) {
                    if (c.getId() == usuarioId) {
                        usuario = c;
                    }
                }

                if (torneo != null && usuario != null) {

                    torneo.getInscripciones().add(
                        new InscripcionTorneo(usuario, cantidad)
                    );

                    // actualizar cupos
                    torneo.setCuposOcupados(
                        torneo.getCuposOcupados() + cantidad
                    );
                }
            }

            brIns.close();
            
            
         

        } catch (Exception e) {
            System.out.println("No habia datos previos");
        }

        return sistema;
    }
}