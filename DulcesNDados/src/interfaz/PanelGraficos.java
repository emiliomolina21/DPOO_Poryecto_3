package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class PanelGraficos extends JPanel {

    private static final long serialVersionUID = 1L;

    private ControladorInterfaz controlador;

    private JComboBox<String> comboJuegos;
    private GraficoPastel graficoPastel;
    private GraficoBarras graficoBarras;
    private GraficoLineas graficoLineas;

    private JComboBox<String> comboDiaVenta;
    private JComboBox<String> comboTipoVenta;
    private JTextField txtTotalPagado;

    private JComboBox<String> comboDiaReserva;
    private JTextField txtCantidadReservas;

    public PanelGraficos(ControladorInterfaz controlador) {
        this.controlador = controlador;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 237, 220));
        EstiloInterfaz.aplicarMargen(this);

        JLabel titulo = new JLabel("Reportes gráficos", SwingConstants.CENTER);
        titulo.setFont(new Font("Times New Roman", Font.BOLD, 28));
        titulo.setForeground(new Color(18, 42, 73));

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        pestanas.setBackground(new Color(225, 211, 185));
        pestanas.setForeground(new Color(35, 31, 28));

        pestanas.addTab("Copias por juego", crearPanelPastel());
        pestanas.addTab("Ventas por día", crearPanelBarras());
        pestanas.addTab("Reservas semanales", crearPanelLineas());

        add(titulo, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel crearPanelPastel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 237, 220));

        JPanel controles = new JPanel(new GridLayout(1, 3, 12, 12));
        controles.setBackground(new Color(245, 237, 220));

        JLabel labelJuego = crearLabel("Selecciona un juego:");
        comboJuegos = new JComboBox<String>(controlador.getNombresJuegos());
        comboJuegos.setFont(new Font("Times New Roman", Font.PLAIN, 16));

        JButton btnActualizar = crearBoton("Ver distribución");

        graficoPastel = new GraficoPastel(controlador);

        btnActualizar.addActionListener(e -> actualizarPastel());

        controles.add(labelJuego);
        controles.add(comboJuegos);
        controles.add(btnActualizar);

        panel.add(controles, BorderLayout.NORTH);
        panel.add(graficoPastel, BorderLayout.CENTER);

        actualizarPastel();

        return panel;
    }

    private JPanel crearPanelBarras() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 237, 220));

        JPanel controles = new JPanel(new GridLayout(2, 4, 12, 12));
        controles.setBackground(new Color(245, 237, 220));

        String[] dias = { "Día 1", "Día 2", "Día 3", "Día 4", "Día 5" };
        String[] tipos = { "Cafetería", "Juegos" };

        comboDiaVenta = new JComboBox<String>(dias);
        comboTipoVenta = new JComboBox<String>(tipos);
        txtTotalPagado = new JTextField();

        comboDiaVenta.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        comboTipoVenta.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        txtTotalPagado.setFont(new Font("Times New Roman", Font.PLAIN, 16));

        JButton btnRegistrar = crearBoton("Agregar al reporte");

        graficoBarras = new GraficoBarras(controlador);

        btnRegistrar.addActionListener(e -> registrarDatoVenta());

        controles.add(crearLabel("Día del reporte:"));
        controles.add(comboDiaVenta);
        controles.add(crearLabel("Tipo de ingreso:"));
        controles.add(comboTipoVenta);
        controles.add(crearLabel("Total pagado por cliente:"));
        controles.add(txtTotalPagado);
        controles.add(new JLabel(""));
        controles.add(btnRegistrar);

        panel.add(controles, BorderLayout.NORTH);
        panel.add(graficoBarras, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelLineas() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 237, 220));

        JPanel controles = new JPanel(new GridLayout(1, 5, 12, 12));
        controles.setBackground(new Color(245, 237, 220));

        String[] dias = { "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo" };

        comboDiaReserva = new JComboBox<String>(dias);
        txtCantidadReservas = new JTextField();

        comboDiaReserva.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        txtCantidadReservas.setFont(new Font("Times New Roman", Font.PLAIN, 16));

        JButton btnRegistrar = crearBoton("Agregar reservas");

        graficoLineas = new GraficoLineas(controlador);

        btnRegistrar.addActionListener(e -> registrarDatoReserva());

        controles.add(crearLabel("Día:"));
        controles.add(comboDiaReserva);
        controles.add(crearLabel("Cantidad de reservas:"));
        controles.add(txtCantidadReservas);
        controles.add(btnRegistrar);

        panel.add(controles, BorderLayout.NORTH);
        panel.add(graficoLineas, BorderLayout.CENTER);

        return panel;
    }

    private JLabel crearLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        label.setForeground(new Color(35, 31, 28));
        return label;
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Times New Roman", Font.BOLD, 16));
        boton.setBackground(new Color(18, 42, 73));
        boton.setForeground(new Color(255, 250, 242));
        boton.setFocusPainted(false);
        return boton;
    }

    private void actualizarPastel() {
        if (comboJuegos != null && comboJuegos.getItemCount() > 0) {
            String juego = (String) comboJuegos.getSelectedItem();
            graficoPastel.setJuegoSeleccionado(juego);
        }
    }

    private void registrarDatoVenta() {
        try {
            int dia = comboDiaVenta.getSelectedIndex();
            String tipoSeleccionado = (String) comboTipoVenta.getSelectedItem();
            double totalPagado = Double.parseDouble(txtTotalPagado.getText().trim());

            if (totalPagado < 0) {
                JOptionPane.showMessageDialog(this, "El total pagado no puede ser negativo.");
                return;
            }

            String tipo;

            if (tipoSeleccionado.equals("Cafetería")) {
                tipo = "CAFE";
            } else {
                tipo = "JUEGOS";
            }

            controlador.registrarVentaReporte(dia, tipo, totalPagado);
            txtTotalPagado.setText("");
            graficoBarras.repaint();

            JOptionPane.showMessageDialog(this, "Dato agregado al reporte de ventas.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ingresa un total pagado válido.");
        }
    }

    private void registrarDatoReserva() {
        try {
            int dia = comboDiaReserva.getSelectedIndex();
            int cantidad = Integer.parseInt(txtCantidadReservas.getText().trim());

            if (cantidad < 0) {
                JOptionPane.showMessageDialog(this, "La cantidad de reservas no puede ser negativa.");
                return;
            }

            controlador.registrarReserva(dia, cantidad);
            txtCantidadReservas.setText("");
            graficoLineas.repaint();

            JOptionPane.showMessageDialog(this, "Dato agregado al reporte de reservas.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ingresa una cantidad de reservas válida.");
        }
    }
}
