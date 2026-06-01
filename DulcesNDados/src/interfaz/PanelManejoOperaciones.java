package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PanelManejoOperaciones extends JPanel {

    private static final long serialVersionUID = 1L;

    public PanelManejoOperaciones() {
        setLayout(new BorderLayout(25, 25));
        setBackground(EstiloInterfaz.COLOR_FONDO);
        EstiloInterfaz.aplicarMargen(this);

        JLabel titulo = new JLabel("¿En qué te puedo ayudar?", SwingConstants.CENTER);
        titulo.setFont(EstiloInterfaz.FUENTE_TITULO);
        titulo.setForeground(EstiloInterfaz.COLOR_PRINCIPAL);

        JPanel contenido = new JPanel(new GridLayout(6, 1, 22, 22));
        contenido.setBackground(EstiloInterfaz.COLOR_FONDO);

        JLabel texto1 = new JLabel("Puedo ayudarte a consultar los juegos disponibles y conocer mejor cada opción.", SwingConstants.CENTER);
        JLabel texto2 = new JLabel("Puedo apoyarte para registrar juegos y organizar mejor lo que hay en el café.", SwingConstants.CENTER);
        JLabel texto3 = new JLabel("Puedo ayudarte a llevar el control de préstamos y revisar qué juegos están en uso.", SwingConstants.CENTER);
        JLabel texto4 = new JLabel("Puedo mostrarte información útil sobre ventas y reservas de forma clara.", SwingConstants.CENTER);
        JLabel texto5 = new JLabel("Puedo ayudarte a seguir la actividad del café y entender mejor lo que sucede cada día.", SwingConstants.CENTER);
        JLabel texto6 = new JLabel("Y claro, también puedo acompañarte a preparar una gran experiencia para cada jugador.", SwingConstants.CENTER);

        aplicarEstilo(texto1);
        aplicarEstilo(texto2);
        aplicarEstilo(texto3);
        aplicarEstilo(texto4);
        aplicarEstilo(texto5);
        aplicarEstilo(texto6);

        contenido.add(texto1);
        contenido.add(texto2);
        contenido.add(texto3);
        contenido.add(texto4);
        contenido.add(texto5);
        contenido.add(texto6);

        add(titulo, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);
    }

    private void aplicarEstilo(JLabel label) {
        label.setFont(EstiloInterfaz.FUENTE_NORMAL);
        label.setForeground(EstiloInterfaz.COLOR_TEXTO);
    }
}