package tobal.cl.cineestrellaex.model;

import java.util.Arrays;
import java.util.List;

public class EntradaVIP extends EntradaCine implements Fidelizable {
    public static final String TIPO = "VIP";
    public static final List<String> BUTACAS = Arrays.asList("Reclinable", "Sofá doble");
    public static final List<String> COMBOS = Arrays.asList(
            "Sin combo", "Cabritas + Bebida", "Nachos + Bebida");

    private final String tipoButaca;
    private final String combo;

    public EntradaVIP(String codigo, String pelicula, String sala, String horario, Cliente cliente,
                      String tipoButaca, String combo) {
        super(codigo, pelicula, sala, horario, cliente);
        if (!BUTACAS.contains(tipoButaca)) {
            throw new IllegalArgumentException("Selecciona Reclinable o Sofá doble.");
        }
        if (!COMBOS.contains(combo)) {
            throw new IllegalArgumentException("Selecciona una opción de combo.");
        }
        this.tipoButaca = tipoButaca;
        this.combo = combo;
    }

    public String getTipoButaca() {
        return tipoButaca;
    }

    public String getCombo() {
        return combo;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalleTipo() {
        return tipoButaca + " · " + combo;
    }

    @Override
    public long calcularTotal() {
        return "Sin combo".equals(combo) ? 9000 : 13000;
    }

    @Override
    public int calcularPuntos() {
        return 200;
    }
}