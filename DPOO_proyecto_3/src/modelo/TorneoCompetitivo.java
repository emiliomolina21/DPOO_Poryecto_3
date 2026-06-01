package modelo;

public class TorneoCompetitivo extends Torneo {

    private double tarifaEntrada;
    private double premio;

    public TorneoCompetitivo(String id, JuegoMesa juego, int cupos,
                             java.time.LocalDate fecha, double tarifaEntrada) {
        super(id, juego, cupos, fecha);
        this.tarifaEntrada = tarifaEntrada;
    }

    public void calcularPremio() {
        premio = cuposOcupados * tarifaEntrada;
    }

    @Override
    public void otorgarPremio(Usuario ganador) {
        if (!(ganador instanceof Empleado)) {
            System.out.println("Premio entregado: " + premio);
        }
    }
}