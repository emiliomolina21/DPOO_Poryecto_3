package modelo;

// Torneo competitivo: cobra una tarifa de entrada y el premio es un porcentaje de lo recaudado.

public class TorneoCompetitivo extends Torneo {

    private double tarifaEntrada;
    private double porcentajePremio;

    public TorneoCompetitivo(int id, JuegoMesa juego, String dia, int cuposTotales,
                             double tarifaEntrada, double porcentajePremio) {
        super(id, juego, dia, cuposTotales);
        this.tarifaEntrada = tarifaEntrada;
        this.porcentajePremio = porcentajePremio;
    }

    public String getTipo() { return "COMPETITIVO"; }

    public String otorgarPremio(Usuario ganador) {
        if (ganador instanceof Empleado) {
            return "El ganador es empleado: no recibe premio en metalico.";
        }
        double recaudado = cuposTomados() * tarifaEntrada;
        double premio = recaudado * porcentajePremio;
        return "Premio en metalico de $" + (int) premio + " para " + ganador.getNombre();
    }

    public double getTarifaEntrada() { return tarifaEntrada; }
    public double getPorcentajePremio() { return porcentajePremio; }
}
