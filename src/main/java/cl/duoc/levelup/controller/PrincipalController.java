package cl.duoc.levelup.controller;

import cl.duoc.levelup.App;
import cl.duoc.levelup.dao.ArticuloDAO;
import cl.duoc.levelup.dao.ArticuloDAOImpl;
import cl.duoc.levelup.dao.PersistenciaException;
import cl.duoc.levelup.model.Articulo;
import cl.duoc.levelup.model.Garantizable;
import cl.duoc.levelup.model.JuegoMesa;
import cl.duoc.levelup.model.Reglas;
import cl.duoc.levelup.model.Videojuego;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Locale;


public class PrincipalController {

    private static final String TODOS = "Todos";
    private static final String[] CLASES_ESTADO = {"fila-reservado", "fila-retirado", "fila-devuelto"};
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final ArticuloDAO dao = new ArticuloDAOImpl();
    private final ObservableList<Articulo> articulos = FXCollections.observableArrayList();
    private FilteredList<Articulo> filtrados;

    @FXML private Label lblCantidad;
    @FXML private Label lblTotal;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private TableView<Articulo> tabla;
    @FXML private TableColumn<Articulo, String> colCodigo;
    @FXML private TableColumn<Articulo, String> colTipo;
    @FXML private TableColumn<Articulo, String> colTitulo;
    @FXML private TableColumn<Articulo, String> colCliente;
    @FXML private TableColumn<Articulo, String> colEstado;
    @FXML private TableColumn<Articulo, String> colCosto;
    @FXML private TableColumn<Articulo, String> colGarantia;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatearCosto(c.getValue())));
        colGarantia.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Garantizable g ? formatearPesos(g.calcularGarantia()) : "—"));
        tabla.setPlaceholder(new Label("No hay artículos para mostrar."));

        // cada estado tiene su propio estilo de fila
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Articulo a, boolean vacio) {
                super.updateItem(a, vacio);
                getStyleClass().removeAll(CLASES_ESTADO);
                if (!vacio && a != null) {
                    getStyleClass().add(CLASES_ESTADO[a.getEstado().ordinal()]);
                }
            }
        });

        cbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, Videojuego.TIPO, JuegoMesa.TIPO));
        cbFiltroTipo.setValue(TODOS);

        // búsqueda en tiempo real combinada con el filtro por tipo
        filtrados = new FilteredList<>(articulos, a -> true);
        tabla.setItems(filtrados);
        txtBuscar.textProperty().addListener((obs, antes, ahora) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, antes, ahora) -> aplicarFiltros());

        cargarTabla();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Articulo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un artículo de la tabla para editar.");
            return;
        }
        try {
            Reglas.validarModificable(seleccionado);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Articulo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un artículo de la tabla para eliminar.");
            return;
        }
        try {
            Reglas.validarModificable(seleccionado);
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres eliminar " + seleccionado.getCodigo() + " - " + seleccionado.getTitulo() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText("Confirmar eliminación");
        confirmacion.getDialogPane().getStylesheets().add(App.CSS);
        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            dao.eliminar(seleccionado.getCodigo());
            cargarTabla();
            mostrarExito(seleccionado.getCodigo() + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            List<Articulo> lista = dao.obtenerTodos();
            Reglas.aplicarDescuentos(lista);
            articulos.setAll(lista);
            lblCantidad.setText(String.valueOf(lista.size()));
            lblTotal.setText(formatearPesos(lista.stream().mapToInt(Articulo::getCostoFinal).sum()));
        } catch (PersistenciaException e) {
            articulos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();
        filtrados.setPredicate(a -> {
            boolean coincideTipo = tipo == null || TODOS.equals(tipo) || a.getTipo().equals(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || a.getCodigo().toLowerCase().contains(texto)
                    || a.getCliente().getRut().toLowerCase().contains(texto)
                    || a.getCliente().getNombre().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    private void abrirFormulario(Articulo articulo) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario.fxml"));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.configurar(articulo);

            Stage ventana = new Stage();
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(articulo == null ? "Nuevo arriendo" : "Editar " + articulo.getCodigo());
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(App.CSS);
            ventana.setScene(escena);
            ventana.showAndWait();

            if(formulario.isGuardado()) {
                cargarTabla();
                mostrarExito(articulo == null ? "Articulo registrado correctamente"
                        : "Articulo actualizado correctamente");
            }
        } catch (IOException e){
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private String formatearCosto(Articulo a) {
        String texto = formatearPesos(a.getCostoFinal());
        return a.getDescuento() > 0 ? texto + " (-" + a.getDescuento() + "%)" : texto;
    }

    private String formatearPesos(int monto) {return String.format(LOCALE_CL, "$%,d", monto);}

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "msg-exito");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "msg-error");
    }

    private void mostrarMensaje(String mensaje, String clase) {
        lblMensaje.getStyleClass().removeAll("msg-exito", "msg-info", "msg-error");
        lblMensaje.getStyleClass().add(clase);
        lblMensaje.setText(mensaje);
    }

}