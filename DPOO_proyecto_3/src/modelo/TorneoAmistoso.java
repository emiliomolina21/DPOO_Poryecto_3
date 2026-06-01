package modelo;

public class TorneoAmistoso extends Torneo {

    private double bono = 0.1;

    public TorneoAmistoso(String id, JuegoMesa juego, int cupos, java.time.LocalDate fecha) {
        super(id, juego, cupos, fecha);
    }

    @Override
    public void otorgarPremio(Usuario ganador) {
        ganador.setBonoDescuento(bono);
    }
}