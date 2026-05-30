package modelo;

// Torneo amistoso: no cobra entrada.
public class TorneoAmistoso extends Torneo {

    private double porcentajeBono;

    public TorneoAmistoso(int id, JuegoMesa juego, String dia, int cuposTotales, double porcentajeBono) {
        super(id, juego, dia, cuposTotales);
        this.porcentajeBono = porcentajeBono;
    }

    public String getTipo() { return "AMISTOSO"; }
// bono
    public String otorgarPremio(Usuario ganador) {
        ganador.setBonoDescuento(porcentajeBono);
        return "Bono de descuento del " + (int) (porcentajeBono * 100) + "% para " + ganador.getNombre();
    }

    public double getPorcentajeBono() { return porcentajeBono; }
}
