package cl.duoc.levelup.controller;

import cl.duoc.levelup.dao.ArticuloDAO;
import cl.duoc.levelup.dao.ArticuloDAOImpl;
import cl.duoc.levelup.dao.ClienteDAO;
import cl.duoc.levelup.dao.ClienteDAOImpl;
import cl.duoc.levelup.dao.PersistenciaException;
import cl.duoc.levelup.model.Articulo;
import cl.duoc.levelup.model.Cliente;
import cl.duoc.levelup.model.Estado;
import cl.duoc.levelup.model.JuegoMesa;
import cl.duoc.levelup.model.Reglas;
import cl.duoc.levelup.model.Videojuego;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.List;

public class FormularioController {

    private final ArticuloDAO articuloDao = new ArticuloDAOImpl();
    private final ClienteDAO clienteDao = new ClienteDAOImpl();

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtDias;
    @FXML private ComboBox<Estado> cbEstado;
    @FXML private ComboBox<String> cbPlataforma;
    @FXML private ComboBox<String> cbClasificacion;
    @FXML private TextField txtJugadores;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblMensaje;

    private Articulo original;
    private boolean guardado;

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Videojuego.TIPO, JuegoMesa.TIPO));
        cbTipo.valueProperty().addListener((obs, antes, ahora) -> actualizarCamposPorTipo());
        cbPlataforma.setItems(FXCollections.observableArrayList(Videojuego.PLATAFORMAS));
        cbClasificacion.setItems(FXCollections.observableArrayList(Videojuego.CLASIFICACIONES));

        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteDao.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }

        cbCliente.valueProperty().addListener((obs, antes, ahora) -> {
            if (ahora != null) {
                txtRut.setText(ahora.getRut());
                txtNombre.setText(ahora.getNombre());
                txtTelefono.setText(ahora.getTelefono());
            }
            boolean bloquear = ahora != null;
            txtRut.setDisable(bloquear);
            txtNombre.setDisable(bloquear);
            txtTelefono.setDisable(bloquear);
        });
        actualizarCamposPorTipo();
    }

    public void configurar(Articulo articulo) {
        original = articulo;
        if (articulo == null) {
            cbEstado.setItems(FXCollections.observableArrayList(Estado.RESERVADO));
            cbEstado.setValue(Estado.RESERVADO);
            cbEstado.setDisable(true);
            return;
        }

        lblTitulo.setText("Editar " + articulo.getCodigo());
        cbTipo.setValue(articulo.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(articulo.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(articulo.getTitulo());
        txtAnio.setText(String.valueOf(articulo.getAnio()));
        txtDias.setText(String.valueOf(articulo.getDias()));

        Estado actual = articulo.getEstado();
        if (Reglas.R1_AVANCE_DE_ESTADO) {
            cbEstado.setItems(FXCollections.observableArrayList(
                    actual.esUltimo() ? List.of(actual) : List.of(actual, actual.siguiente())));
        } else {
            cbEstado.setItems(FXCollections.observableArrayList(Estado.values()));
        }
        cbEstado.setValue(actual);

        if (articulo instanceof Videojuego v) {
            cbPlataforma.setValue(v.getPlataforma());
            cbClasificacion.setValue(v.getClasificacion());
        } else if (articulo instanceof JuegoMesa j) {
            txtJugadores.setText(String.valueOf(j.getJugadores()));
            txtDuracion.setText(String.valueOf(j.getDuracion()));
        }
        for (Cliente c : cbCliente.getItems()) {
            if (c.equals(articulo.getCliente())) {
                cbCliente.setValue(c);
                break;
            }
        }
    }

    @FXML
    private void onGuardar() {
        ocultarMensaje();
        try {
            Articulo articulo = crearArticuloDesdeFormulario();
            List<Articulo> todos = articuloDao.obtenerTodos();

            if (original == null) {
                Reglas.validarRegistro(articulo, todos);
            } else {
                Reglas.validarEdicion(original, articulo, todos);
            }

            if (clienteDao.buscarPorRut(articulo.getCliente().getRut()) == null) {
                clienteDao.insertar(articulo.getCliente());
            }
            if (original == null) {
                articuloDao.insertar(articulo);
            } else {
                articuloDao.actualizar(articulo);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onClienteNuevo() {
        cbCliente.setValue(null);
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtRut.setDisable(false);
        txtNombre.setDisable(false);
        txtTelefono.setDisable(false);
        txtRut.requestFocus();
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Articulo crearArticuloDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de artículo.");
        }
        String codigo = txtCodigo.getText();
        String titulo = txtTitulo.getText();
        int anio = leerEntero(txtAnio.getText(), "El año de lanzamiento debe ser un número entero.");
        int dias = leerEntero(txtDias.getText(), "Los días de arriendo deben ser un número entero.");
        Estado estado = cbEstado.getValue();
        Cliente cliente = obtenerCliente();

        if (Videojuego.TIPO.equals(tipo)) {
            return new Videojuego(codigo, titulo, anio, dias, estado, cliente,
                    cbPlataforma.getValue(), cbClasificacion.getValue());
        }
        return new JuegoMesa(codigo, titulo, anio, dias, estado, cliente,
                leerEntero(txtJugadores.getText(), "Los jugadores deben ser un número entero."),
                leerEntero(txtDuracion.getText(), "La duración debe ser un número entero de minutos."));
    }

    private Cliente obtenerCliente() {
        if (cbCliente.getValue() != null) {
            return cbCliente.getValue();
        }
        return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
        throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo(){
        boolean esVideojuego = Videojuego.TIPO.equals(cbTipo.getValue());
        boolean esJuegoMesa = JuegoMesa.TIPO.equals(cbTipo.getValue());
        cbPlataforma.setDisable(!esVideojuego);
        cbClasificacion.setDisable(!esVideojuego);
        txtJugadores.setDisable(!esJuegoMesa);
        txtDuracion.setDisable(!esJuegoMesa);
        if (!esVideojuego) {
            cbPlataforma.setValue(null);
            cbClasificacion.setValue(null);
        }
        if (!esJuegoMesa) {
            txtJugadores.setText(null);
            txtDuracion.setText(null);
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().removeAll("msg-error");
        lblMensaje.getStyleClass().add("msg-error");
        lblMensaje.setText(mensaje);
        lblMensaje.setManaged(true);
        lblMensaje.setVisible(true);
    }

    private void ocultarMensaje() {
        lblMensaje.setVisible(false);
        lblMensaje.setManaged(false);
    }

    private void cerrar() {
        ((Stage) txtTitulo.getScene().getWindow()).close();
    }
}