package interfaz;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

public class GraficoPastel extends JPanel {

    private static final long serialVersionUID = 1L;

    private ControladorInterfaz controlador;
    private String juegoSeleccionado;

    public GraficoPastel(ControladorInterfaz controlador) {
        this.controlador = controlador;
        setBackground(EstiloInterfaz.COLOR_BLANCO_CALIDO);
    }

    public void setJuegoSeleccionado(String juegoSeleccionado) {
        this.juegoSeleccionado = juegoSeleccionado;
        repaint();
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

        g2.setFont(EstiloInterfaz.FUENTE_SUBTITULO);
        g2.setColor(azulOscuro);
        g2.drawString("Copias para vender vs copias para prestar", 40, 45);

        if (juegoSeleccionado == null) {
            g2.setFont(EstiloInterfaz.FUENTE_NORMAL);
            g2.setColor(texto);
            g2.drawString("Seleccione un juego para generar la gráfica.", 40, 90);
            return;
        }

        int[] datos = controlador.getCopiasVentaPrestamo(juegoSeleccionado);
        int venta = datos[0];
        int prestamo = datos[1];
        int total = venta + prestamo;

        if (total == 0) {
            g2.setFont(EstiloInterfaz.FUENTE_NORMAL);
            g2.setColor(texto);
            g2.drawString("No hay copias registradas para este juego.", 40, 90);
            return;
        }

        int x = 120;
        int y = 105;
        int tamano = 260;

        int anguloVenta = (int) Math.round(360.0 * venta / total);
        int anguloPrestamo = 360 - anguloVenta;

        g2.setColor(azulOscuro);
        g2.fillArc(x, y, tamano, tamano, 0, anguloVenta);

        g2.setColor(dorado);
        g2.fillArc(x, y, tamano, tamano, anguloVenta, anguloPrestamo);

        g2.setColor(beige);
        g2.drawOval(x, y, tamano, tamano);

        g2.setFont(EstiloInterfaz.FUENTE_NORMAL);

        g2.setColor(azulOscuro);
        g2.fillRect(440, 145, 25, 25);
        g2.setColor(texto);
        g2.drawString("Copias para vender: " + venta, 480, 165);

        g2.setColor(dorado);
        g2.fillRect(440, 195, 25, 25);
        g2.setColor(texto);
        g2.drawString("Copias para prestar: " + prestamo, 480, 215);

        g2.setColor(azulOscuro);
        g2.drawString("Juego: " + juegoSeleccionado, 440, 270);
    }
}