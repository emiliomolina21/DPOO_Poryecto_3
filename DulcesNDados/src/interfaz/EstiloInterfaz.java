package interfaz;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;

public class EstiloInterfaz {


    public static final Color COLOR_FONDO = new Color(245, 237, 220);          // beige claro
    public static final Color COLOR_PRINCIPAL = new Color(18, 42, 73);        // azul oscuro
    public static final Color COLOR_SECUNDARIO = new Color(225, 211, 185);    // beige medio
    public static final Color COLOR_ACENTO = new Color(179, 132, 72);         // dorado/café suave
    public static final Color COLOR_TEXTO = new Color(35, 31, 28);            // café oscuro
    public static final Color COLOR_BLANCO_CALIDO = new Color(255, 250, 242); // blanco cálido

    public static final Font FUENTE_TITULO = new Font("Times New Roman", Font.BOLD, 30);
    public static final Font FUENTE_SUBTITULO = new Font("Times New Roman", Font.BOLD, 21);
    public static final Font FUENTE_NORMAL = new Font("Times New Roman", Font.PLAIN, 18);
    public static final Font FUENTE_BOTON = new Font("Times New Roman", Font.BOLD, 18);
    public static final Font FUENTE_TABLA = new Font("Times New Roman", Font.PLAIN, 17);

    public static final Border BORDE_PANEL = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_SECUNDARIO, 1),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
    );

    public static void aplicarEstiloBoton(JButton boton) {
        boton.setBackground(COLOR_PRINCIPAL);
        boton.setForeground(COLOR_BLANCO_CALIDO);
        boton.setFont(FUENTE_BOTON);
        boton.setFocusPainted(false);
        boton.setMargin(new Insets(12, 18, 12, 18));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ACENTO, 1),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
    }

    public static void aplicarEstiloBotonSecundario(JButton boton) {
        boton.setBackground(COLOR_ACENTO);
        boton.setForeground(COLOR_BLANCO_CALIDO);
        boton.setFont(FUENTE_BOTON);
        boton.setFocusPainted(false);
        boton.setMargin(new Insets(12, 18, 12, 18));
        boton.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
    }

    public static void aplicarEstiloLabel(JLabel label) {
        label.setFont(FUENTE_NORMAL);
        label.setForeground(COLOR_TEXTO);
    }

    public static void aplicarEstiloTitulo(JLabel label) {
        label.setFont(FUENTE_TITULO);
        label.setForeground(COLOR_PRINCIPAL);
    }

    public static void aplicarEstiloSubtitulo(JLabel label) {
        label.setFont(FUENTE_SUBTITULO);
        label.setForeground(COLOR_TEXTO);
    }

    public static void aplicarEstiloCampo(JTextField campo) {
        campo.setFont(FUENTE_NORMAL);
        campo.setForeground(COLOR_TEXTO);
        campo.setBackground(COLOR_BLANCO_CALIDO);
        campo.setMargin(new Insets(8, 8, 8, 8));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_SECUNDARIO, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }

    public static void aplicarMargen(JComponent componente) {
        componente.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    public static void aplicarPanelConMargen(JPanel panel) {
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(BORDE_PANEL);
    }
}