package mpc.gestionbiblioteca.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mpc.gestionbiblioteca.dao.MaterialBibliograficoDaoImpl;
import mpc.gestionbiblioteca.dao.PersistenciaException;
import mpc.gestionbiblioteca.model.IDisponible;
import mpc.gestionbiblioteca.model.Libro;
import mpc.gestionbiblioteca.model.MaterialBibliografico;
import mpc.gestionbiblioteca.model.Revista;
import mpc.gestionbiblioteca.repository.MaterialBibliograficoRepository;

import java.util.List;

public class MainController {

    private static final String TIPO_TODOS = "Todos";
    private static final String TIPO_LIBRO = "Libro";
    private static final String TIPO_REVISTA = "Revista";

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<MaterialBibliografico> tblMateriales;
    @FXML private TableColumn<MaterialBibliografico, String> colCodigo;
    @FXML private TableColumn<MaterialBibliografico, String> colTitulo;
    @FXML private TableColumn<MaterialBibliografico, String> colTipo;
    @FXML private TableColumn<MaterialBibliografico, String> colResultado;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private VBox boxLibro;
    @FXML private TextField txtPaginas;
    @FXML private VBox boxRevista;
    @FXML private TextField txtNumeroEdicion;

    @FXML private Button btnNuevo;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEliminar;

    @FXML private Label lblMensaje;
    @FXML private HBox boxConfirmacion;
    @FXML private Label lblConfirmacion;
    @FXML private Button btnConfirmarEliminar;
    @FXML private Button btnCancelarEliminar;

    private final MaterialBibliograficoRepository repository;
    private final ObservableList<MaterialBibliografico> itemsTabla;
    private MaterialBibliografico materialSeleccionado;

    public MainController() {
        this.repository = new MaterialBibliograficoRepository(new MaterialBibliograficoDaoImpl());
        this.itemsTabla = FXCollections.observableArrayList();
    }

    @FXML
    public void initialize() {
        configurarTabla();
        configurarCombos();
        configurarEventosDinamicos();
        limpiarFormulario();
        cargarDatosIniciales();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTitulo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitulo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(obtenerTipoVisible(cell.getValue())));
        colResultado.setCellValueFactory(cell -> new SimpleStringProperty(obtenerResultadoVisible(cell.getValue())));
        tblMateriales.setItems(itemsTabla);
    }

    private void configurarCombos() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_LIBRO, TIPO_REVISTA));
        cmbTipo.setValue(TIPO_LIBRO);

        cmbFiltroTipo.setItems(FXCollections.observableArrayList(TIPO_TODOS, TIPO_LIBRO, TIPO_REVISTA));
        cmbFiltroTipo.setValue(TIPO_TODOS);

        actualizarCamposPorTipo(TIPO_LIBRO);
    }

    private void configurarEventosDinamicos() {
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo(nuevo));

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        tblMateriales.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarEnFormulario(seleccionado);
            }
        });
    }

    private void cargarDatosIniciales() {
        try {
            itemsTabla.setAll(repository.listar());
            mostrarMensaje("Catálogo cargado correctamente (" + itemsTabla.size() + " registros).", false);
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al conectar con Oracle: " + e.getMessage(), true);
        }
    }

    private void aplicarFiltro() {
        try {
            String criterio = txtBuscar.getText();
            String tipoFiltro = cmbFiltroTipo.getValue();

            List<MaterialBibliografico> filtrados;
            if (tipoFiltro == null || TIPO_TODOS.equals(tipoFiltro)) {
                filtrados = repository.buscar(criterio);
            } else {
                filtrados = repository.buscar(criterio, tipoFiltro);
            }
            itemsTabla.setAll(filtrados);
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al filtrar catálogo: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        txtCodigo.requestFocus();
        mostrarMensaje("Ingresa los datos del nuevo material y presiona Guardar.", false);
    }

    @FXML
    private void onGuardar() {
        ocultarConfirmacion();

        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        String titulo = txtTitulo.getText() == null ? "" : txtTitulo.getText().trim();
        String tipo = cmbTipo.getValue();

        if (codigo.isBlank()) {
            mostrarMensaje("Debes ingresar un código.", true);
            return;
        }
        if (titulo.isBlank()) {
            mostrarMensaje("Debes ingresar un título descriptivo.", true);
            return;
        }
        if (tipo == null) {
            mostrarMensaje("Debes seleccionar un tipo de material.", true);
            return;
        }

        try {
            long id = (materialSeleccionado != null) ? materialSeleccionado.getId() : 0;
            MaterialBibliografico material;

            if (TIPO_LIBRO.equals(tipo)) {
                int paginas = Integer.parseInt(txtPaginas.getText().trim());
                material = (id > 0)
                        ? new Libro(id, codigo, titulo, paginas)
                        : new Libro(codigo, titulo, paginas);
            } else {
                int numeroEdicion = Integer.parseInt(txtNumeroEdicion.getText().trim());
                material = (id > 0)
                        ? new Revista(id, codigo, titulo, numeroEdicion)
                        : new Revista(codigo, titulo, numeroEdicion);
            }

            if (id > 0) {
                repository.actualizar(material);
                mostrarMensaje("Material actualizado correctamente.", false);
            } else {
                repository.agregar(material);
                mostrarMensaje("Material registrado correctamente.", false);
            }

            limpiarFormulario();
            aplicarFiltro();
        } catch (NumberFormatException e) {
            mostrarMensaje("El campo numérico debe contener un número entero válido.", true);
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), true);
        } catch (PersistenciaException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Operación cancelada.", false);
    }

    @FXML
    private void onEliminar() {
        if (materialSeleccionado == null) {
            mostrarMensaje("Selecciona un registro de la tabla para eliminar.", true);
            return;
        }
        lblConfirmacion.setText("¿Eliminar " + materialSeleccionado.getCodigo()
                + " - " + materialSeleccionado.getTitulo() + "?");
        boxConfirmacion.setVisible(true);
        boxConfirmacion.setManaged(true);
    }

    @FXML
    private void onConfirmarEliminar() {
        if (materialSeleccionado == null) {
            ocultarConfirmacion();
            return;
        }
        try {
            repository.eliminar(materialSeleccionado.getId());
            limpiarFormulario();
            aplicarFiltro();
            mostrarMensaje("Material eliminado correctamente.", false);
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al eliminar: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onCancelarEliminar() {
        ocultarConfirmacion();
        mostrarMensaje("Eliminación cancelada.", false);
    }

    private void cargarEnFormulario(MaterialBibliografico material) {
        ocultarConfirmacion();
        materialSeleccionado = material;
        txtCodigo.setText(material.getCodigo());
        txtTitulo.setText(material.getTitulo());

        if (material instanceof Libro libro) {
            cmbTipo.setValue(TIPO_LIBRO);
            txtPaginas.setText(String.valueOf(libro.getPaginas()));
            txtNumeroEdicion.clear();
        } else if (material instanceof Revista revista) {
            cmbTipo.setValue(TIPO_REVISTA);
            txtNumeroEdicion.setText(String.valueOf(revista.getNumeroEdicion()));
            txtPaginas.clear();
        }
        btnEliminar.setDisable(false);
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esLibro = TIPO_LIBRO.equals(tipo);
        boxLibro.setVisible(esLibro);
        boxLibro.setManaged(esLibro);
        boxRevista.setVisible(!esLibro);
        boxRevista.setManaged(!esLibro);
    }

    private void limpiarFormulario() {
        materialSeleccionado = null;
        tblMateriales.getSelectionModel().clearSelection();
        txtCodigo.clear();
        txtTitulo.clear();
        txtPaginas.clear();
        txtNumeroEdicion.clear();
        cmbTipo.setValue(TIPO_LIBRO);
        actualizarCamposPorTipo(TIPO_LIBRO);
        btnEliminar.setDisable(true);
        ocultarConfirmacion();
    }

    private void ocultarConfirmacion() {
        boxConfirmacion.setVisible(false);
        boxConfirmacion.setManaged(false);
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError
                ? "-fx-text-fill: #c62828; -fx-font-size: 12px;"
                : "-fx-text-fill: #2e7d32; -fx-font-size: 12px;");
    }

    private String obtenerTipoVisible(MaterialBibliografico material) {
        return (material instanceof IDisponible disponible) ? disponible.obtenerTipo() : "";
    }

    private String obtenerResultadoVisible(MaterialBibliografico material) {
        return (material instanceof IDisponible disponible) ? disponible.obtenerResultado() : "";
    }
}