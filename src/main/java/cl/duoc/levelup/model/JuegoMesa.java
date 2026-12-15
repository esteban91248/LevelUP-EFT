package cl.duoc.levelup.model;

public class JuegoMesa extends Articulo implements Garantizable {

    public static final String TIPO = "Juego de mesa";
    public static final String PREFIJO = "JM";
    private static final int TARIFA_DIA = 1200;
    private static final int RECARGO_PARTIDA_LARGA = 3000;
    private static final int GARANTIA = 10000;

    private int jugadores;
    private int duracion;

    public JuegoMesa(String codigo, String titulo, int anio, int dias, Estado estado, Cliente cliente,
                     int jugadores, int duracion) {
        super(codigo, PREFIJO, titulo, anio, dias, estado, cliente);
        setJugadores(jugadores);
        setDuracion(duracion);
    }

    public int getJugadores(){return jugadores;}

    public void setJugadores(int jugadores) {
        if (jugadores < 1 || jugadores > 12) {
            throw new IllegalArgumentException("Los jugadores deben estar entre 1 y 12.");
        }
        this.jugadores = jugadores;
    }

    public int getDuracion(){return duracion;}

    public void setDuracion(int duracion) {
        if (duracion < 10 || duracion > 300) {
            throw new IllegalArgumentException("La duración de la partida debe estar entre 10 y 300 minutos.");
        }
        this.duracion = duracion;
    }

    @Override
    public String getTipo(){return TIPO;}

    @Override
    public int calcularCosto(){
        int costo = TARIFA_DIA * getDias();
        if(duracion > 120){
            costo += RECARGO_PARTIDA_LARGA;
        }
        return costo;
    }

    @Override
    public int calcularGarantia(){return GARANTIA;}

}
