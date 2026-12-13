package modelo;

public enum Dominio {
    KERNEL("Kernel"),
    ADMINISTRADOR("Administrador"),
    USUARIO("Usuario"),
    INVITADO("Invitado");

    private final String nombre;

    Dominio(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }


    @Override
    public String toString() {
        return nombre;
    }
}
