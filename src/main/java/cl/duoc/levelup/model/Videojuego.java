package cl.duoc.levelup.model;

import java.util.List;

public class Videojuego extends Articulo {

    public static final String TIPO = "Videojuego";
    public static final String PREFIJO = "VJ";
    public static final List<String> PLATAFORMAS = List.of("PC", "PlayStation", "Xbox", "Nintendo Switch");
    public static final List<String> CLASIFICACIONES = List.of("Todo público", "+12", "+18");
    private static final int TARIFA_PC = 1500;
    private static final int TARIFA_CONSOLA = 2000;

    private String plataforma;
    private String clasificacion;

    public Videojuego(String codigo, String titulo, int anio, int dias, Estado estado, Cliente cliente, String plataforma, String clasificacion){
        super(codigo, PREFIJO, titulo, anio, dias, estado, cliente);
        setPlataforma(plataforma);
        setClasificacion(clasificacion);
    }
    public String getPlataforma() {
        return plataforma;
    }

    public void setPlataforma(String plataforma) {
        if (!PLATAFORMAS.contains(plataforma)) {
            throw new IllegalArgumentException("Selecciona una plataforma de la lista.");
        }
        this.plataforma = plataforma;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        if (!CLASIFICACIONES.contains(clasificacion)) {
            throw new IllegalArgumentException("Selecciona una clasificación de la lista.");
        }
        this.clasificacion = clasificacion;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public int calcularCosto() {
        int tarifa = plataforma.equals("PC") ? TARIFA_PC : TARIFA_CONSOLA;
        return tarifa * getDias();
    }
}
