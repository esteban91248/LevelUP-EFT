package cl.duoc.levelup.model;

import  java.time.Year;

public abstract class Articulo {

    public static final int ANIO_MINIMO = 1980;
    public static final int DIAS_MINIMO = 1;
    public static final int DIAS_MAXIMO = 14;

    private final String codigo;
    private String titulo;
    private int anio;
    private int dias;
    private  Estado estado;
    private Cliente cliente;
    private int descuento;

    protected Articulo(String codigo, String prefijo, String titulo, int anio, int dias,
                       Estado estado, Cliente cliente) {
        String limpio = codigo == null ? "" : codigo.trim().toUpperCase();
        if (!limpio.matches(prefijo + "-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato " + prefijo
                    + "-0000 (por ejemplo " + prefijo + "-0012).");
        }
        this.codigo = limpio;
        setTitulo(titulo);
        setAnio(anio);
        setDias(dias);
        setEstado(estado);
        setCliente(cliente);
    }

    public String getCodigo(){return  codigo;}

    public String getTitulo(){return  titulo;}

    public void setTitulo(String titulo){
        if(titulo == null || titulo.isBlank()){
            throw new IllegalArgumentException("El titulo no puede estar vacio.");
        }
        this.titulo = titulo.trim();
    }

    public  int getAnio(){return anio;}

    public void setAnio(int anio) {
        int actual = Year.now().getValue();
        if (anio < ANIO_MINIMO || anio > actual) {
            throw new IllegalArgumentException("El año de lanzamiento debe estar entre " + ANIO_MINIMO + " y " + actual + ".");
        }
        this.anio = anio;
    }

    public  int getDias(){return dias;}

    public void setDias(int dias) {
        if (dias < DIAS_MINIMO || dias > DIAS_MAXIMO) {
            throw new IllegalArgumentException("Los días de arriendo deben estar entre " + DIAS_MINIMO + " y " + DIAS_MAXIMO + ".");
        }
        this.dias = dias;
    }

    public Estado getEstado(){return estado;}

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona el estado.");
        }
        this.estado = estado;
    }

    public Cliente getCliente(){return cliente;}

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona o registra un cliente.");
        }
        this.cliente = cliente;
    }

    public int getDescuento() {
        return descuento;
    }

    public void setDescuento(int descuento) {
        this.descuento = descuento;
    }

    public int getCostoFinal() {
        return calcularCosto() * (100 - descuento) / 100;
    }

    public abstract String getTipo();

    public abstract int calcularCosto();
}
