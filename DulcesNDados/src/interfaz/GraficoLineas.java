package interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class GraficoLineas extends JPanel {

    private static final long serialVersionUID = 1L;

    private ControladorInterfaz controlador;

    public GraficoLineas(ControladorInterfaz controlador) {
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

        int[] reservas = controlador.getReservasSemana();
        String[] dias = { "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom" };

        g2.setFont(EstiloInterfaz.FUENTE_SUBTITULO);
        g2.setColor(azulOscuro);
        g2.drawString("Reservas durante una semana", 40, 45);

        int baseX = 75;
        int baseY = getHeight() - 85;
        int ancho = 620;
        int altoMaximo = getHeight() - 170;

        int maximo = 1;

        for (int i = 0; i < reservas.length; i++) {
            if (reservas[i] > maximo) {
                maximo = reservas[i];
            }
        }

        g2.setColor(beige);
        g2.drawLine(baseX, baseY, baseX + ancho, baseY);
        g2.drawLine(baseX, baseY, baseX, 80);

        int[] xs = new int[7];
        int[] ys = new int[7];

        for (int i = 0; i < 7; i++) {
            xs[i] = baseX + i * (ancho / 6);
            ys[i] = baseY - (int) (reservas[i] / (double) maximo * altoMaximo);

            g2.setFont(EstiloInterfaz.FUENTE_NORMAL);
            g2.setColor(texto);
            g2.drawString(dias[i], xs[i] - 15, baseY + 28);
            g2.drawString(String.valueOf(reservas[i]), xs[i] - 8, ys[i] - 12);
        }

        g2.setColor(azulOscuro);
        g2.setStroke(new BasicStroke(3));

        for (int i = 0; i < 6; i++) {
            g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
        }

        g2.setColor(dorado);

        for (int i = 0; i < 7; i++) {
            g2.fillOval(xs[i] - 6, ys[i] - 6, 12, 12);
        }
    }
}
