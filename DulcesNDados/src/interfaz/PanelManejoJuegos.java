package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class PanelManejoJuegos extends JPanel {

    private static final long serialVersionUID = 1L;

    private ControladorInterfaz controlador;
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private JTextField txtNombre;
    private JTextField txtMinJugadores;
    private JTextField txtMaxJugadores;
    private JTextField txtEdad;
    private JTextField txtCopiasVenta;
    private JTextField txtCopiasPrestamo;

    public PanelManejoJuegos(ControladorInterfaz controlador) {
        this.controlador = controlador;

        setLayout(new BorderLayout(18, 18));
        setBackground(EstiloInterfaz.COLOR_FONDO);
        EstiloInterfaz.aplicarMargen(this);

        JLabel titulo = new JLabel("Gestión de juegos", SwingConstants.CENTER);
        titulo.setFont(EstiloInterfaz.FUENTE_TITULO);
        titulo.setForeground(EstiloInterfaz.COLOR_PRINCIPAL);

        add(titulo, BorderLayout.NORTH);
        add(crearPanelCentral(), BorderLayout.CENTER);

        refrescarTabla();
    }

    private JPanel crearPanelCentral() {
        JPanel panel = new JPanel(new BorderLayout(18, 18));
        panel.setBackground(EstiloInterfaz.COLOR_FONDO);

        panel.add(crearFormulario(), BorderLayout.NORTH);
        panel.add(crearTabla(), BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearFormulario() {
        JPanel formulario = new JPanel(new GridLayout(4, 4, 12, 12));
        formulario.setBackground(EstiloInterfaz.COLOR_FONDO);

        txtNombre = new JTextField();
        txtMinJugadores = new JTextField();
        txtMaxJugadores = new JTextField();
        txtEdad = new JTextField();
        txtCopiasVenta = new JTextField();
        txtCopiasPrestamo = new JTextField();

        EstiloInterfaz.aplicarEstiloCampo(txtNombre);
        EstiloInterfaz.aplicarEstiloCampo(txtMinJugadores);
        EstiloInterfaz.aplicarEstiloCampo(txtMaxJugadores);
        EstiloInterfaz.aplicarEstiloCampo(txtEdad);
        EstiloInterfaz.aplicarEstiloCampo(txtCopiasVenta);
        EstiloInterfaz.aplicarEstiloCampo(txtCopiasPrestamo);

        JButton btnAgregar = new JButton("Agregar juego");
        EstiloInterfaz.aplicarEstiloBoton(btnAgregar);
        btnAgregar.addActionListener(e -> agregarJuego());

        formulario.add(crearLabel("Nombre:"));
        formulario.add(txtNombre);
        formulario.add(crearLabel("Edad mínima:"));
        formulario.add(txtEdad);

        formulario.add(crearLabel("Mínimo jugadores:"));
        formulario.add(txtMinJugadores);
        formulario.add(crearLabel("Máximo jugadores:"));
        formulario.add(txtMaxJugadores);

        formulario.add(crearLabel("Copias para vender:"));
        formulario.add(txtCopiasVenta);
        formulario.add(crearLabel("Copias para prestar:"));
        formulario.add(txtCopiasPrestamo);

        formulario.add(new JLabel(""));
        formulario.add(new JLabel(""));
        formulario.add(new JLabel(""));
        formulario.add(btnAgregar);

        return formulario;
    }

    private JScrollPane crearTabla() {
        String[] columnas = {
                "ID",
                "Nombre",
                "Mín. jugadores",
                "Máx. jugadores",
                "Edad mínima",
                "Estado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0);
        tabla = new JTable(modeloTabla);
        tabla.setFont(EstiloInterfaz.FUENTE_TABLA);
        tabla.setRowHeight(28);
        tabla.getTableHeader().setFont(EstiloInterfaz.FUENTE_NORMAL);
        tabla.getTableHeader().setBackground(EstiloInterfaz.COLOR_PRINCIPAL);
        tabla.getTableHeader().setForeground(EstiloInterfaz.COLOR_BLANCO_CALIDO);

        return new JScrollPane(tabla);
    }

    private JLabel crearLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(EstiloInterfaz.FUENTE_NORMAL);
        label.setForeground(EstiloInterfaz.COLOR_TEXTO);
        return label;
    }

    private void agregarJuego() {
        try {
            String nombre = txtNombre.getText().trim();
            int minJugadores = Integer.parseInt(txtMinJugadores.getText().trim());
            int maxJugadores = Integer.parseInt(txtMaxJugadores.getText().trim());
            int edadMinima = Integer.parseInt(txtEdad.getText().trim());
            int copiasVenta = Integer.parseInt(txtCopiasVenta.getText().trim());
            int copiasPrestamo = Integer.parseInt(txtCopiasPrestamo.getText().trim());

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el nombre del juego.");
                return;
            }

            if (minJugadores <= 0 || maxJugadores <= 0 || edadMinima < 0 || copiasVenta < 0 || copiasPrestamo < 0) {
                JOptionPane.showMessageDialog(this, "Los valores numéricos deben ser válidos.");
                return;
            }

            if (minJugadores > maxJugadores) {
                JOptionPane.showMessageDialog(this, "El mínimo de jugadores no puede ser mayor al máximo.");
                return;
            }

            controlador.registrarJuego(nombre, minJugadores, maxJugadores, edadMinima, copiasVenta, copiasPrestamo);

            limpiarCampos();
            refrescarTabla();

            JOptionPane.showMessageDialog(this, "Juego agregado correctamente.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Revisa los datos ingresados.");
        }
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);

        Object[][] datos = controlador.getDatosTablaJuegos();

        for (int i = 0; i < datos.length; i++) {
            modeloTabla.addRow(datos[i]);
        }
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtMinJugadores.setText("");
        txtMaxJugadores.setText("");
        txtEdad.setText("");
        txtCopiasVenta.setText("");
        txtCopiasPrestamo.setText("");
    }
}