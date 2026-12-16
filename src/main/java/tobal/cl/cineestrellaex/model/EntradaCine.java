package tobal.cl.cineestrellaex.model;

import java.util.Arrays;
import java.util.List;

public abstract class EntradaCine {
    public static final List<String> PELICULAS = Arrays.asList(
            "Estreno Acción", "Comedia Familiar", "Ciencia Ficción");
    public static final List<String> SALAS = Arrays.asList("Sala 1", "Sala 2", "Sala 3");
    public static final List<String> HORARIOS = Arrays.asList("Diurno", "Vespertino", "Nocturno");
    public static final String ESTADO_RESERVADA = "Reservada";
    public static final String ESTADO_PAGADA = "Pagada";
    public static final String ESTADO_UTILIZADA = "Utilizada";
    private static final List<String> ESTADOS = Arrays.asList(
            ESTADO_RESERVADA, ESTADO_PAGADA, ESTADO_UTILIZADA);

    private final String codigo;
    private final String pelicula;
    private final String sala;
    private final String horario;
    private final Cliente cliente;
    private String estado;

    protected EntradaCine(String codigo, String pelicula, String sala, String horario, Cliente cliente) {
        if (codigo == null || !codigo.matches("S[1-3]-[A-J](0[1-9]|1[0-9]|20)")) {
            throw new IllegalArgumentException("El código de butaca debe tener el formato S1-A01 a S3-J20.");
        }
        if (!SALAS.contains(sala)) {
            throw new IllegalArgumentException("Selecciona Sala 1, Sala 2 o Sala 3.");
        }
        if (!("Sala " + codigo.charAt(1)).equals(sala)) {
            throw new IllegalArgumentException("La sala debe coincidir con la indicada en el código de butaca.");
        }
        if (!PELICULAS.contains(pelicula)) {
            throw new IllegalArgumentException("Selecciona una película de la lista.");
        }
        if (!HORARIOS.contains(horario)) {
            throw new IllegalArgumentException("Selecciona un horario de la lista.");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("Ingresa los datos del cliente.");
        }
        this.codigo = codigo;
        this.pelicula = pelicula;
        this.sala = sala;
        this.horario = horario;
        this.cliente = cliente;
        this.estado = ESTADO_RESERVADA;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getPelicula() {
        return pelicula;
    }

    public String getSala() {
        return sala;
    }

    public String getHorario() {
        return horario;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("El estado debe ser Reservada, Pagada o Utilizada.");
        }
        this.estado = estado;
    }

    public static String siguienteEstado(String estadoActual) {
        if (ESTADO_RESERVADA.equals(estadoActual)) {
            return ESTADO_PAGADA;
        }
        if (ESTADO_PAGADA.equals(estadoActual)) {
            return ESTADO_UTILIZADA;
        }
        if (ESTADO_UTILIZADA.equals(estadoActual)) {
            return ESTADO_UTILIZADA;
        }
        throw new IllegalArgumentException("Estado de entrada no reconocido: " + estadoActual);
    }

    public abstract int calcularPuntos();

    public abstract String getTipo();

    public abstract String getDetalleTipo();

    public abstract long calcularTotal();
}