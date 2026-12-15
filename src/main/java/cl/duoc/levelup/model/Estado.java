package cl.duoc.levelup.model;

public enum Estado {
    RESERVADO("Reservado"),
    RETIRADO("Retirado"),
    DEVUELTO("Devuelto");

    private final String etiqueta;

    Estado(String etiqueta){this.etiqueta = etiqueta;}

    public boolean esUltimo(){return ordinal() == values().length -1;}

    public Estado siguiente(){return esUltimo() ? null : values()[ordinal() + 1];}

    @Override
    public String toString(){return etiqueta;}
}
