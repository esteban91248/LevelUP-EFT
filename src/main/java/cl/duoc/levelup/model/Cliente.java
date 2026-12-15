package cl.duoc.levelup.model;

public class Cliente {

    private final String rut;
    private final String nombre;
    private final String telefono;

    public Cliente(String rut, String nombre, String telefono){
        this.rut = validarRut(rut);
        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacio.");
        }
        if (nombre.trim().split("\\s+").length < 2) {
            throw new IllegalArgumentException("Ingresa el nombre completo del cliente (nombre y apellido).");
        }
        this.nombre = nombre.trim();
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }
    private static String validarRut(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }
        // acepta con o sin puntos y con o sin guion: 22.612.691-0, 22612691-0 o 226126910
        String rut = texto.trim().replace(".", "").replace(" ", "").toUpperCase();
        if (rut.matches("\\d{7,8}[0-9K]")) {
            rut = rut.substring(0, rut.length() - 1) + "-" + rut.charAt(rut.length() - 1);
        }
        if (!rut.matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("El RUT no tiene un formato válido. Ejemplo: 22612691-0.");
        }
        String cuerpo = rut.substring(0, rut.length() - 2);
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        char dv = (resto == 11) ? '0' : (resto == 10) ? 'K' : (char) ('0' + resto);
        if (rut.charAt(rut.length() - 1) != dv) {
            throw new IllegalArgumentException("El RUT no es válido: el dígito verificador no coincide.");
        }
        return rut;
    }

    public String getRut(){return rut;}

    public String getNombre(){return nombre;}

    public String getTelefono(){return telefono;}

    @Override
    public boolean equals(Object o){return  o instanceof Cliente otro && rut.equals(otro.rut);}

    @Override
    public  int hashCode(){return  rut.hashCode();}

    @Override
    public String toString(){return nombre + "(" + rut + ")";}

}
