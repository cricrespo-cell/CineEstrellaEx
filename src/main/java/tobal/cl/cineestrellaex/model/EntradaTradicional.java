package tobal.cl.cineestrellaex.model;

import java.util.Arrays;
import java.util.List;

public class EntradaTradicional extends EntradaCine implements Fidelizable {
    public static final String TIPO = "Tradicional";
    public static final List<String> FORMATOS = Arrays.asList("2D", "3D");
    public static final List<String> IDIOMAS = Arrays.asList("Doblada", "Subtitulada");

    private final String formato;
    private final String idioma;

    public EntradaTradicional(String codigo, String pelicula, String sala, String horario, Cliente cliente,
                              String formato, String idioma) {
        super(codigo, pelicula, sala, horario, cliente);
        if (!FORMATOS.contains(formato)) {
            throw new IllegalArgumentException("Selecciona 2D o 3D.");
        }
        if (!IDIOMAS.contains(idioma)) {
            throw new IllegalArgumentException("Selecciona Doblada o Subtitulada.");
        }
        this.formato = formato;
        this.idioma = idioma;
    }

    public String getFormato() {
        return formato;
    }

    public String getIdioma() {
        return idioma;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalleTipo() {
        return formato + " · " + idioma;
    }

    @Override
    public long calcularTotal() {
        return "3D".equals(formato) ? 6000 : 4500;
    }

    @Override
    public int calcularPuntos() {
        return 100;
    }
}