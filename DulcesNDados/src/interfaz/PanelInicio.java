package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class PanelInicio extends JPanel {

    private static final long serialVersionUID = 1L;

    public PanelInicio() {
        setLayout(new BorderLayout(25, 25));
        setBackground(EstiloInterfaz.COLOR_FONDO);
        EstiloInterfaz.aplicarMargen(this);

        JLabel titulo = new JLabel("Dulces N Dados", SwingConstants.CENTER);
        titulo.setFont(EstiloInterfaz.FUENTE_TITULO);
        titulo.setForeground(EstiloInterfaz.COLOR_PRINCIPAL);

        JPanel centro = new JPanel(new GridLayout(5, 1, 25, 25));
        centro.setBackground(EstiloInterfaz.COLOR_FONDO);

        JLabel texto1 = new JLabel("Los mejores juegos de mesa del país", SwingConstants.CENTER);
        JLabel texto2 = new JLabel("Ven, juega, comparte y diviértete en grande", SwingConstants.CENTER);
        JLabel texto3 = new JLabel("Aquí encontrarás un espacio para jugar, competir y pasarla increíble", SwingConstants.CENTER);
        JLabel texto4 = new JLabel("Explora juegos, descubre torneos y disfruta cada partida", SwingConstants.CENTER);
        JLabel texto5 = new JLabel("Tu próxima aventura empieza con un dado y una buena mesa", SwingConstants.CENTER);

        texto1.setFont(EstiloInterfaz.FUENTE_SUBTITULO);
        texto2.setFont(EstiloInterfaz.FUENTE_SUBTITULO);
        texto3.setFont(EstiloInterfaz.FUENTE_NORMAL);
        texto4.setFont(EstiloInterfaz.FUENTE_NORMAL);
        texto5.setFont(EstiloInterfaz.FUENTE_NORMAL);

        texto1.setForeground(EstiloInterfaz.COLOR_TEXTO);
        texto2.setForeground(EstiloInterfaz.COLOR_TEXTO);
        texto3.setForeground(EstiloInterfaz.COLOR_TEXTO);
        texto4.setForeground(EstiloInterfaz.COLOR_TEXTO);
        texto5.setForeground(EstiloInterfaz.COLOR_TEXTO);

        centro.add(texto1);
        centro.add(texto2);
        centro.add(texto3);
        centro.add(texto4);
        centro.add(texto5);

        add(titulo, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }
}
