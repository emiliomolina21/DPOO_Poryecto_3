package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private ControladorInterfaz controlador;
    private JPanel panelContenido;
    private CardLayout cardLayout;

    public VentanaPrincipal() {
        controlador = new ControladorInterfaz();

        setTitle("Dulces N Dados");
        setSize(1100, 720);
        setMinimumSize(new Dimension(950, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        crearEncabezado();
        crearMenu();
        crearContenido();

        setVisible(true);
    }

    private void crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(new Color(18, 42, 73));
        encabezado.setPreferredSize(new Dimension(0, 85));

        JLabel titulo = new JLabel("Dulces N Dados", SwingConstants.CENTER);
        titulo.setFont(new Font("Times New Roman", Font.BOLD, 32));
        titulo.setForeground(new Color(255, 250, 242));

        JLabel subtitulo = new JLabel("Sistema de gestión y reportes gráficos", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        subtitulo.setForeground(new Color(226, 211, 185));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setBackground(new Color(18, 42, 73));
        textos.add(titulo);
        textos.add(subtitulo);

        encabezado.add(textos, BorderLayout.CENTER);
        add(encabezado, BorderLayout.NORTH);
    }

    private void crearMenu() {
        JPanel menu = new JPanel(new GridLayout(5, 1, 12, 12));
        menu.setPreferredSize(new Dimension(220, 0));
        menu.setBackground(new Color(225, 211, 185));
        EstiloInterfaz.aplicarMargen(menu);

        JButton btnInicio = crearBotonMenu("Inicio");
        JButton btnJuegos = crearBotonMenu("Juegos");
        JButton btnOperaciones = crearBotonMenu("Operaciones");
        JButton btnGraficos = crearBotonMenu("Gráficos");
        JButton btnSalir = crearBotonMenu("Salir");

        btnInicio.addActionListener(e -> mostrarPanel("inicio"));
        btnJuegos.addActionListener(e -> mostrarPanel("juegos"));
        btnOperaciones.addActionListener(e -> mostrarPanel("operaciones"));
        btnGraficos.addActionListener(e -> mostrarPanel("graficos"));
        btnSalir.addActionListener(e -> dispose());

        menu.add(btnInicio);
        menu.add(btnJuegos);
        menu.add(btnOperaciones);
        menu.add(btnGraficos);
        menu.add(btnSalir);

        add(menu, BorderLayout.WEST);
    }

    private JButton crearBotonMenu(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Times New Roman", Font.BOLD, 18));
        boton.setBackground(new Color(18, 42, 73));
        boton.setForeground(new Color(255, 250, 242));
        boton.setFocusPainted(false);
        boton.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return boton;
    }

    private void crearContenido() {
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(new Color(245, 237, 220));

        panelContenido.add(new PanelInicio(), "inicio");
        panelContenido.add(new PanelManejoJuegos(controlador), "juegos");
        panelContenido.add(new PanelManejoOperaciones(), "operaciones");
        panelContenido.add(new PanelGraficos(controlador), "graficos");

        add(panelContenido, BorderLayout.CENTER);
        mostrarPanel("inicio");
    }

    private void mostrarPanel(String nombre) {
        cardLayout.show(panelContenido, nombre);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal());
    }
}
