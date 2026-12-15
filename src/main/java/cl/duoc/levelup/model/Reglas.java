package cl.duoc.levelup.model;

import java.util.List;

public class Reglas {

    public static final boolean R1_AVANCE_DE_ESTADO = false;

    public static final boolean R2_LIMITE_POR_CLIENTE = false;
    public static final int LIMITE_POR_CLIENTE = 3;

    public static final boolean R3_CAPACIDAD_POR_TIPO = true;
    public static final int CAPACIDAD_VIDEOJUEGO = 8;
    public static final int CAPACIDAD_JUEGO_MESA = 6;

    public static final boolean R4_DESCUENTO = false;
    public static final int DESCUENTO = 10;
    public static final int MINIMO_PARA_DESCUENTO = 3;

    private Reglas(){
    }

    public static void validarRegistro(Articulo nuevo, List<Articulo> todos) {
        for (Articulo a : todos) {
            if (a.getCodigo().equals(nuevo.getCodigo())) {
                throw new IllegalArgumentException("Ya existe un artículo con el código " + nuevo.getCodigo() + ".");
            }
        }
        if (nuevo.getEstado() != Estado.RESERVADO) {
            throw new IllegalArgumentException("Un artículo nuevo debe registrarse en estado Reservado.");
        }
        validarLimiteCliente(nuevo.getCliente(), todos);

        if (R3_CAPACIDAD_POR_TIPO) {
            int capacidad = nuevo.getTipo().equals(Videojuego.TIPO) ? CAPACIDAD_VIDEOJUEGO : CAPACIDAD_JUEGO_MESA;
            long activos = todos.stream()
                    .filter(a -> a.getTipo().equals(nuevo.getTipo()) && !a.getEstado().esUltimo())
                    .count();
            if (activos >= capacidad) {
                throw new IllegalArgumentException("No hay capacidad para más artículos de tipo " + nuevo.getTipo()
                        + ": el máximo es " + capacidad + " sin contar los devueltos.");
            }
        }
    }

    public static void validarEdicion(Articulo original, Articulo editado, List<Articulo> todos) {
        validarModificable(original);
        if (R1_AVANCE_DE_ESTADO && editado.getEstado() != original.getEstado()
                && editado.getEstado() != original.getEstado().siguiente()) {
            throw new IllegalArgumentException("El estado solo puede avanzar al siguiente: de "
                    + original.getEstado() + " a " + original.getEstado().siguiente() + ".");
        }
        if (!original.getCliente().equals(editado.getCliente())) {
            validarLimiteCliente(editado.getCliente(), todos);
        }
    }

    public static void validarModificable(Articulo a) {
        if (R1_AVANCE_DE_ESTADO && a.getEstado().esUltimo()) {
            throw new IllegalArgumentException("El artículo " + a.getCodigo() + " está " + a.getEstado()
                    + " y ya no puede editarse ni eliminarse.");
        }
    }

    public static void aplicarDescuentos(List<Articulo> todos) {
        for (Articulo a : todos) {
            long cantidad = todos.stream().filter(o -> o.getCliente().equals(a.getCliente())).count();
            a.setDescuento(R4_DESCUENTO && cantidad >= MINIMO_PARA_DESCUENTO ? DESCUENTO : 0);
        }
    }

    private static void validarLimiteCliente(Cliente cliente, List<Articulo> todos) {
        if (!R2_LIMITE_POR_CLIENTE) {
            return;
        }
        long cantidad = todos.stream().filter(a -> a.getCliente().equals(cliente)).count();
        if (cantidad >= LIMITE_POR_CLIENTE) {
            throw new IllegalArgumentException("El cliente " + cliente.getNombre() + " ya tiene " + cantidad
                    + " artículos; el máximo permitido es " + LIMITE_POR_CLIENTE + ".");
        }
    }

}
