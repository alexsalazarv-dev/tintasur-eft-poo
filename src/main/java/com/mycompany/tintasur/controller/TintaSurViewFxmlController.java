package com.mycompany.tintasur.controller;

import com.mycompany.tintasur.dao.TintaSurDaoMySQL;
import com.mycompany.tintasur.model.Cliente;
import com.mycompany.tintasur.model.Perforacion;
import com.mycompany.tintasur.model.Sesion;
import com.mycompany.tintasur.model.Tatuaje;
import com.mycompany.tintasur.repository.TintaSurRepository;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class TintaSurViewFxmlController implements Initializable {

    @FXML
    private TableView<Sesion> tablaSesiones;
    @FXML
    private TableColumn<Sesion, String> colCodigo;
    @FXML
    private TableColumn<Sesion, String> colSesiones;
    @FXML
    private TableColumn<Sesion, String> colEstado;
    @FXML
    private TableColumn<Sesion, String> colTamanio;
    @FXML
    private TableColumn<Sesion, String> colZona;
    @FXML
    private TableColumn<Sesion, String> colMaterial;
    @FXML
    private TableColumn<Sesion, String> colDuracion;
    @FXML
    private TableColumn<Sesion, String> colTipo;
    @FXML
    private TableColumn<Sesion, String> colCosto;
    @FXML
    private ComboBox<String> comboFiltroTipo;
    @FXML
    private Label lblError;
    @FXML
    private TextField txtFiltro;

    private TintaSurRepository repository = new TintaSurRepository(new TintaSurDaoMySQL());
    private final ObservableList<Sesion> listaSesiones = FXCollections.observableArrayList();
    private final ObservableList<Sesion> listaFiltrada = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        comboFiltroTipo.getItems().addAll("Todos", "Tatuaje", "Perforación");
        comboFiltroTipo.setValue("Todos");

        configurarColumnas();
        cargarTabla();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));

        colSesiones.setCellValueFactory(data -> {
            Cliente c = data.getValue().getCliente();
            return new SimpleStringProperty(c != null ? c.getNombre() + " (" + c.getRut() + ")" : "-");
        });

        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));

        colDuracion.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDuracion() + " min"));

        colTamanio.setCellValueFactory(data -> {
            Sesion s = data.getValue();
            if (s instanceof Tatuaje t) {
                return new SimpleStringProperty(t.getTamanio() + " cm");
            }
            return new SimpleStringProperty("N/A");
        });

        colZona.setCellValueFactory(data -> {
            Sesion s = data.getValue();
            if (s instanceof Tatuaje t) {
                return new SimpleStringProperty(t.getZonaCuerpo());
            } else if (s instanceof Perforacion p) {
                return new SimpleStringProperty(p.getZonaPerforacion());
            }
            return new SimpleStringProperty("-");
        });

        colMaterial.setCellValueFactory(data -> {
            Sesion s = data.getValue();
            if (s instanceof Perforacion p) {
                return new SimpleStringProperty(p.getMaterialJoya());
            }
            return new SimpleStringProperty("N/A");
        });

        colTipo.setCellValueFactory(data -> {
            if (data.getValue() instanceof Tatuaje) {
                return new SimpleStringProperty("Tatuaje");
            } else {
                return new SimpleStringProperty("Perforación");
            }
        });

        colCosto.setCellValueFactory(data -> {
            double costo = data.getValue().calcularCosto();
            if (data.getValue() instanceof Tatuaje t) {
                costo = t.calcularCosto(true);
            }
            return new SimpleStringProperty("$" + (int) costo);
        });

        tablaSesiones.setItems(listaFiltrada);
    }

    public void cargarTabla() {
        listaSesiones.setAll(repository.listar());
        aplicarFiltro();
    }

    public void mostrarMensaje(String texto) {
        lblError.setText(texto);
    }

    @FXML
    private void nuevoOnAction(ActionEvent event) {
        abrirFormulario(null);
    }

    @FXML
    private void editarOnAction(ActionEvent event) {
        Sesion s = tablaSesiones.getSelectionModel().getSelectedItem();

        if (s == null) {
            lblError.setText("Seleccione una sesion de la tabla");
            return;
        }
        abrirFormulario(s);
    }

    private void abrirFormulario(Sesion sesion) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/tintasur/FormularioSesion-view.fxml"));
            Parent root = loader.load();

            FormularioSesionController formulario = loader.getController();
            formulario.setDatos(repository, listaSesiones, sesion, this);

            Stage ventana = new Stage();
            if (sesion == null) {
                ventana.setTitle("Nueva sesión");
            } else {
                ventana.setTitle("Editar sesión " + sesion.getCodigo());
            }
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.show();
        } catch (IOException e) {
            lblError.setText("No se pudo abrir el formulario");
        }
    }

    @FXML
    private void eliminarOnAction(ActionEvent event) {
        Sesion seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            lblError.setText("Seleccione una sesion de la tabla");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Eliminar la sesión " + seleccionada.getCodigo() + "?");

        ButtonType respuesta = alerta.showAndWait().get();
        if (respuesta != ButtonType.OK) {
            lblError.setText("Eliminación cancelada");
            return;
        }

        if (repository.eliminar(seleccionada.getCodigo())) {
            lblError.setText("Sesion " + seleccionada.getCodigo() + " eliminada");
            cargarTabla();
        } else {
            lblError.setText("No se puede eliminar la sesion");
        }
    }

    @FXML
    private void detalleOnAction(ActionEvent event) {
        Sesion s = tablaSesiones.getSelectionModel().getSelectedItem();

        if (s == null) {
            lblError.setText("Seleccione una sesion de la tabla");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/tintasur/DetalleSesion-view.fxml"));
            Parent root = loader.load();

            DetalleSesionController detalle = loader.getController();
            detalle.setSesion(s);

            Stage ventana = new Stage();
            ventana.setTitle("Detalle de sesión " + s.getCodigo());
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.show();
        } catch (IOException e) {
            lblError.setText("No se pudo abrir la ventana de detalle");
        }
    }

    @FXML
    private void filtrarOnKeyReleased(KeyEvent event) {
        aplicarFiltro();
    }

    @FXML
    private void filtrarOnAction(ActionEvent event) {
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        String texto = txtFiltro.getText().toLowerCase();
        String tipo = comboFiltroTipo.getValue();
        listaFiltrada.clear();

        for (Sesion s : listaSesiones) {
            String codigo = s.getCodigo().toLowerCase();
            String cliente = s.getCliente().getNombre().toLowerCase() + " " + s.getCliente().getRut().toLowerCase();

            boolean coincideTipo = false;

            if (tipo.equals("Todos")) {
                coincideTipo = true;
            } else if (tipo.equals("Tatuaje") && s instanceof Tatuaje) {
                coincideTipo = true;
            } else if (tipo.equals("Perforación") && s instanceof Perforacion) {
                coincideTipo = true;
            }
            if ((codigo.contains(texto) || cliente.contains(texto)) && coincideTipo){
                listaFiltrada.add(s);
      
            }
            
      } 
    }   
} 