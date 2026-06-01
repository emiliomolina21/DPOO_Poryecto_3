package interfaz;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class GraficoBarras extends JPanel {

    private static final long serialVersionUID = 1L;

    private ControladorInterfaz controlador;

    public GraficoBarras(ControladorInterfaz controlador) {
        this.controlador = controlador;
        setBackground(EstiloInterfaz.COLOR_BLANCO_CALIDO);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color azulOscuro = EstiloInterfaz.COLOR_PRINCIPAL;
        Color beige = EstiloInterfaz.COLOR_SECUNDARIO;
        Color dorado = EstiloInterfaz.COLOR_ACENTO;
        Color texto = EstiloInterfaz.COLOR_TEXTO;

        g2.setColor(EstiloInterfaz.COLOR_BLANCO_CALIDO);
        g2.fillRect(0, 0, getWidth(), getHeight());

        double[] cafe = controlador.getVentasCafeCincoDias();
        double[] juegos = controlador.getVentasJuegosCincoDias();

        g2.setFont(EstiloInterfaz.FUENTE_SUBTITULO);
        g2.setColor(azulOscuro);
        g2.drawString("Ventas netas en 5 días", 40, 45);

        int baseX = 75;
        int baseY = getHeight() - 85;
        int altoMaximo = getHeight() - 170;
        int anchoBarra = 32;
        int espacioDias = 95;

        double maximo = 1;

        for (int i = 0; i < 5; i++) {
            if (cafe[i] > maximo) {
                maximo = cafe[i];
            }
            if (juegos[i] > maximo) {
                maximo = juegos[i];
            }
        }

        g2.setColor(beige);
        g2.drawLine(baseX, baseY, baseX + 620, baseY);
        g2.drawLine(baseX, baseY, baseX, 80);

        for (int i = 0; i < 5; i++) {
            int xCafe = baseX + 40 + i * espacioDias;
            int xJuegos = xCafe + anchoBarra + 8;

            int altoCafe = (int) (cafe[i] / maximo * altoMaximo);
            int altoJuegos = (int) (juegos[i] / maximo * altoMaximo);

            g2.setColor(dorado);
            g2.fillRect(xCafe, baseY - altoCafe, anchoBarra, altoCafe);

            g2.setColor(azulOscuro);
            g2.fillRect(xJuegos, baseY - altoJuegos, anchoBarra, altoJuegos);

            g2.setColor(texto);
            g2.setFont(EstiloInterfaz.FUENTE_NORMAL);
            g2.drawString("Día " + (i + 1), xCafe, baseY + 28);
        }

        g2.setColor(dorado);
        g2.fillRect(75, 58, 20, 20);
        g2.setColor(texto);
        g2.drawString("Cafetería", 105, 75);

        g2.setColor(azulOscuro);
        g2.fillRect(220, 58, 20, 20);
        g2.setColor(texto);
        g2.drawString("Juegos", 250, 75);
    }
}
