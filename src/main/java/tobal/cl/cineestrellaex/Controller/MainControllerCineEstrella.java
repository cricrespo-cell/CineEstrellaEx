package tobal.cl.cineestrellaex.Controller;

import tobal.cl.cineestrellaex.model.Cliente;
import tobal.cl.cineestrellaex.model.EntradaCine;
import tobal.cl.cineestrellaex.model.EntradaTradicional;
import tobal.cl.cineestrellaex.model.EntradaVIP;
import tobal.cl.cineestrellaex.repository.EntradaCineRepository;
import tobal.cl.cineestrellaex.repository.RepositoryException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.Locale;

public class MainControllerCineEstrella {
    private final EntradaCineRepository repository = new EntradaCineRepository();
    private final NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    @FXML private VBox vistaPrincipal;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbPelicula;
    @FXML private ComboBox<String> cbSala;
    @FXML private ComboBox<String> cbHorario;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private ComboBox<String> cbFormato;
    @FXML private ComboBox<String> cbIdioma;
    @FXML private ComboBox<String> cbButaca;
    @FXML private ComboBox<String> cbCombo;
    @FXML private Label lblTipoDetalle;
    @FXML private Label lblResumen;
    @FXML private Label lblMensaje;

    @FXML private TableView<EntradaCine> tabla;
    @FXML private TableColumn<EntradaCine, String> colCodigo;
    @FXML private TableColumn<EntradaCine, String> colCliente;
    @FXML private TableColumn<EntradaCine, String> colPelicula;
    @FXML private TableColumn<EntradaCine, String> colSala;
    @FXML private TableColumn<EntradaCine, String> colHorario;
    @FXML private TableColumn<EntradaCine, String> colTipo;
    @FXML private TableColumn<EntradaCine, String> colTotal;
    @FXML private TableColumn<EntradaCine, Integer> colPuntos;
    @FXML private TableColumn<EntradaCine, String> colEstado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(EntradaTradicional.TIPO, EntradaVIP.TIPO));
        cbPelicula.setItems(FXCollections.observableArrayList(EntradaCine.PELICULAS));
        cbSala.setItems(FXCollections.observableArrayList(EntradaCine.SALAS));
        cbHorario.setItems(FXCollections.observableArrayList(EntradaCine.HORARIOS));
        cbFormato.setItems(FXCollections.observableArrayList(EntradaTradicional.FORMATOS));
        cbIdioma.setItems(FXCollections.observableArrayList(EntradaTradicional.IDIOMAS));
        cbButaca.setItems(FXCollections.observableArrayList(EntradaVIP.BUTACAS));
        cbCombo.setItems(FXCollections.observableArrayList(EntradaVIP.COMBOS));

        cbTipo.setValue(EntradaTradicional.TIPO);
        cbSala.setValue("Sala 1");
        cbHorario.setValue("Diurno");
        cbFormato.setValue("2D");
        cbIdioma.setValue("Doblada");
        cbButaca.setValue("Reclinable");
        cbCombo.setValue("Sin combo");
        cbPelicula.setValue(EntradaCine.PELICULAS.get(0));
        cbTipo.valueProperty().addListener((observable, anterior, actual) -> actualizarCamposTipo());
        cbFormato.valueProperty().addListener((observable, anterior, actual) -> actualizarResumen());
        cbCombo.valueProperty().addListener((observable, anterior, actual) -> actualizarResumen());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colPelicula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPelicula()));
        colSala.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSala()));
        colHorario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHorario()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()
                + " · " + c.getValue().getDetalleTipo()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().calcularTotal())));
        colPuntos.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().calcularPuntos()).asObject());
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        tabla.setPlaceholder(new Label("Todavía no hay entradas registradas."));
        tabla.setRowFactory(table -> new TableRow<EntradaCine>() {
            @Override
            protected void updateItem(EntradaCine entrada, boolean vacia) {
                super.updateItem(entrada, vacia);
                getStyleClass().removeAll("fila-reservada", "fila-pagada", "fila-utilizada");
                if (vacia || entrada == null) {
                    return;
                }
                if (EntradaCine.ESTADO_RESERVADA.equals(entrada.getEstado())) {
                    getStyleClass().add("fila-reservada");
                } else if (EntradaCine.ESTADO_PAGADA.equals(entrada.getEstado())) {
                    getStyleClass().add("fila-pagada");
                } else if (EntradaCine.ESTADO_UTILIZADA.equals(entrada.getEstado())) {
                    getStyleClass().add("fila-utilizada");
                }
            }
        });

        actualizarCamposTipo();
        actualizarResumen();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        try {
            EntradaCine entrada = crearEntrada();
            repository.registrar(entrada);
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Entrada " + entrada.getCodigo() + " registrada por "
                    + formatearPesos(entrada.calcularTotal()) + ". Estado: Reservada.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        EntradaCine seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una entrada de la tabla.");
            return;
        }
        try {
            String siguiente = repository.avanzarEstado(seleccionada.getCodigo());
            cargarTabla();
            mostrarExito("Entrada " + seleccionada.getCodigo() + " actualizada a " + siguiente + ".");
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        EntradaCine seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una entrada de la tabla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar entrada");
        confirmacion.setHeaderText("¿Eliminar la entrada " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Se quitará esta entrada de la base de datos.");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            repository.eliminar(seleccionada.getCodigo());
            cargarTabla();
            mostrarExito("Entrada " + seleccionada.getCodigo() + " eliminada.");
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        cargarTabla();
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
        mostrarMensaje("Formulario limpio.");
    }

    private EntradaCine crearEntrada() {
        Cliente cliente = new Cliente(txtRut.getText(), txtNombre.getText(), txtCorreo.getText());
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        if (EntradaTradicional.TIPO.equals(cbTipo.getValue())) {
            return new EntradaTradicional(codigo, cbPelicula.getValue(), cbSala.getValue(),
                    cbHorario.getValue(), cliente, cbFormato.getValue(), cbIdioma.getValue());
        }
        if (EntradaVIP.TIPO.equals(cbTipo.getValue())) {
            return new EntradaVIP(codigo, cbPelicula.getValue(), cbSala.getValue(),
                    cbHorario.getValue(), cliente, cbButaca.getValue(), cbCombo.getValue());
        }
        throw new IllegalArgumentException("Selecciona Tradicional o VIP.");
    }

    private void actualizarCamposTipo() {
        boolean tradicional = EntradaTradicional.TIPO.equals(cbTipo.getValue());
        cbFormato.setDisable(!tradicional);
        cbIdioma.setDisable(!tradicional);
        cbButaca.setDisable(tradicional);
        cbCombo.setDisable(tradicional);
        lblTipoDetalle.setText(tradicional ? "Opciones Tradicionales" : "Opciones VIP");
        if (tradicional) {
            vistaPrincipal.getStyleClass().remove("modo-vip");
        } else if (!vistaPrincipal.getStyleClass().contains("modo-vip")) {
            vistaPrincipal.getStyleClass().add("modo-vip");
        }
        actualizarResumen();
    }

    private void actualizarResumen() {
        if (lblResumen == null || cbTipo == null) {
            return;
        }
        boolean tradicional = EntradaTradicional.TIPO.equals(cbTipo.getValue());
        long total = tradicional ? ("3D".equals(cbFormato.getValue()) ? 6000 : 4500)
                : ("Sin combo".equals(cbCombo.getValue()) ? 9000 : 13000);
        int puntos = tradicional ? 100 : 200;
        lblResumen.setText("Total " + formatearPesos(total) + "   ·   " + puntos + " puntos");
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(repository.consultarEntradas()));
        } catch (RepositoryException e) {
            tabla.getItems().clear();
            mostrarError(e.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtCodigo.clear();
        cbPelicula.setValue(EntradaCine.PELICULAS.get(0));
        cbSala.setValue("Sala 1");
        cbHorario.setValue("Diurno");
        txtRut.clear();
        txtNombre.clear();
        txtCorreo.clear();
        cbTipo.setValue(EntradaTradicional.TIPO);
        cbFormato.setValue("2D");
        cbIdioma.setValue("Doblada");
        cbButaca.setValue("Reclinable");
        cbCombo.setValue("Sin combo");
        tabla.getSelectionModel().clearSelection();
        actualizarResumen();
    }

    private String formatearPesos(long total) {
        return "$" + formatoPesos.format(total) + " CLP";
    }

    private void mostrarExito(String texto) {
        mostrarMensaje(texto, "mensaje-exito");
    }

    private void mostrarError(String texto) {
        mostrarMensaje(texto, "mensaje-error");
    }

    private void mostrarMensaje(String texto) {
        mostrarMensaje(texto, "mensaje-info");
    }

    private void mostrarMensaje(String texto, String clase) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(clase);
        lblMensaje.setText(texto);
    }
}
