package tobal.cl.cineestrellaex.model;

public class Cliente {
    private final String rut;
    private final String nombreCompleto;
    private final String correo;

    public Cliente(String rut, String nombreCompleto, String correo) {
        this.rut = validarTexto(rut, "El RUT");
        this.nombreCompleto = validarTexto(nombreCompleto, "El nombre completo");
        this.correo = validarTexto(correo, "El correo electrónico");
    }

    private String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío.");
        }
        return valor.trim();
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getCorreo() {
        return correo;
    }
}