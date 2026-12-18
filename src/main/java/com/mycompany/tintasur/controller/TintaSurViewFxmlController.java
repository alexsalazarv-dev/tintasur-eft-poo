package com.mycompany.tintasur.controller;

import com.mycompany.tintasur.model.Cliente;
import com.mycompany.tintasur.model.Perforacion;
import com.mycompany.tintasur.model.Sesion;
import com.mycompany.tintasur.model.Tatuaje;
import com.mycompany.tintasur.repository.TintaSurRepository;
import com.mycompany.tintasur.dao.TintaSurDaoMySQL;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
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
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtFono;
    @FXML
    private TextField txtSesiones;
    @FXML
    private TextField txtDuracion;
    @FXML
    private ComboBox<String> ComboEstado;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private TextField txtTamanio;
    @FXML
    private CheckBox chackPerforacion;
    @FXML
    private ComboBox<String> comboZonaTatuaje;
    @FXML
    private ComboBox<String> comboZonaPerforacion;
    @FXML
    private ComboBox<String> comboMaterial;    
    @FXML
    private ComboBox<String> comboFiltroTipo;
    @FXML
    private Button buttonGuardar;
    @FXML
    private Label lblError;
    @FXML
    private TextField txtFiltro;

    private TintaSurRepository repository = new TintaSurRepository(new TintaSurDaoMySQL());
    private final ObservableList<Sesion> listaSesiones = FXCollections.observableArrayList();
    private final ObservableList<Sesion> listaFiltrada = FXCollections.observableArrayList();
    private Sesion sesionEditando = null;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        ComboEstado.getItems().addAll("Agendada", "En proceso", "Finalizada", "Cancelada");
        ComboEstado.setValue("Agendada");
        ComboEstado.setDisable(true);
        comboZonaTatuaje.getItems().addAll("Brazo", "Antebrazo", "Espalda", "Pecho", "Pierna", "Cuello");
        comboZonaPerforacion.getItems().addAll("Oreja", "Nariz", "Ceja", "Labio", "Ombligo");
        comboMaterial.getItems().addAll("Acero quirurgico", "Titanio", "Oro 14k");
        comboFiltroTipo.getItems().addAll("Todos", "Tatuaje", "Perforación");
        comboFiltroTipo.setValue("Todos");
        

        txtSesiones.setEditable(false);
        txtRut.setPromptText("Ej: 12345678-9");
        txtFono.setPromptText("Ej: 987654321");
        txtDuracion.setPromptText("15 a 480 min");
        txtTamanio.setPromptText("1 a 100 cm");

        txtRut.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal && sesionEditando == null) { 
                String rutBuscado = txtRut.getText().trim();
                if (rutBuscado.isEmpty()) {
                    txtNombre.setEditable(true);
                    txtFono.setEditable(true);
                    txtSesiones.setText("0 (Cliente nuevo - sesión #1)");
                    lblError.setText("");
                    return;
                }

                long sesionesCliente = listaSesiones.stream()
                        .filter(s -> s.getCliente() != null && s.getCliente().getRut().equalsIgnoreCase(rutBuscado))
                        .count();

                if (sesionesCliente > 0) {
                    listaSesiones.stream()
                            .filter(s -> s.getCliente() != null && s.getCliente().getRut().equalsIgnoreCase(rutBuscado))
                            .reduce((primera, ultima) -> ultima) // Toma la última sesión registrada
                            .ifPresent(s -> {
                                txtNombre.setText(s.getCliente().getNombre());
                                txtFono.setText(String.valueOf(s.getCliente().getTelefono()));
                                txtDescripcion.setText(s.getDescripcion());
                                txtDuracion.setText(String.valueOf(s.getDuracion()));

                                if (s instanceof Tatuaje t) {
                                    chackPerforacion.setSelected(false);
                                    comboZonaTatuaje.setValue(t.getZonaCuerpo());
                                    txtTamanio.setText(String.valueOf(t.getTamanio()));
                                    comboZonaPerforacion.setValue(null);
                                    comboMaterial.setValue(null);
                                } else if (s instanceof Perforacion p) {
                                    chackPerforacion.setSelected(true);
                                    comboZonaPerforacion.setValue(p.getZonaPerforacion());
                                    comboMaterial.setValue(p.getMaterialJoya());
                                    comboZonaTatuaje.setValue(null);
                                    txtTamanio.clear();
                                }
                                perforacionOnAction(null);

                               
                                ComboEstado.setValue("Agendada");
                            });

                    txtNombre.setEditable(false);
                    txtFono.setEditable(false);
                    txtSesiones.setText(sesionesCliente + " (registrando sesión #" + (sesionesCliente + 1) + ")");
                    lblError.setText("Cliente encontrado: seleccione el estado y guarde para registrar sesión #" + (sesionesCliente + 1));
                } else {
                    txtNombre.setEditable(true);
                    txtFono.setEditable(true);
                    txtSesiones.setText("0 (Cliente nuevo - sesión #1)");
                    lblError.setText("");
                }
            }
        });

        configurarColumnas();
        cargarTabla();
        txtSesiones.setText("0 (Cliente nuevo - sesión #1)");
        perforacionOnAction(null);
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

    private void cargarTabla() {
        listaSesiones.setAll(repository.listar());
        aplicarFiltro();
    }

    private String generarSiguienteCodigo() {
        int max = 0;
        for (Sesion s : listaSesiones) {
            if (s.getCodigo() != null && s.getCodigo().startsWith("SES-")) {
                try {
                    int num = Integer.parseInt(s.getCodigo().substring(4));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("SES-%04d", max + 1);
    }

    @FXML
    private void perforacionOnAction(ActionEvent event) {
        boolean esPerforacion = chackPerforacion.isSelected();

        comboZonaPerforacion.setDisable(!esPerforacion);
        comboMaterial.setDisable(!esPerforacion);
        comboZonaTatuaje.setDisable(esPerforacion);
        txtTamanio.setDisable(esPerforacion);
    }
    private int contarActivas(boolean esTatuaje){
        int total = 0;
        for (Sesion s : listaSesiones){
            boolean mismoTipo = (s instanceof Tatuaje)== esTatuaje;
            boolean activa = s.getEstado().equals("Agendada") || s.getEstado().equals("En proceso");
            if (mismoTipo && activa ){
                total ++;
            }
        }
        return total;
    }
    private int contarActivas(){
        return contarActivas(true) + contarActivas(false);
    }
    private boolean rutValido(String rut){
        int guion = rut.indexOf("-");
        
        if(guion < 7 || guion > 8){
            return false;
        }
        if (guion != rut.length()-2){
            return false;
        }
        String numero = rut.substring(0, guion);
        String digito = rut.substring(guion + 1).toUpperCase();
        
        try {
            Integer.parseInt(numero);
        }catch(NumberFormatException e){
            return false;
        }
        return"0123456789K".contains(digito);
    }
    @FXML
    private void guardarOnAction(ActionEvent event) {
        try {
            if (txtRut.getText().trim().isEmpty() || txtNombre.getText().trim().isEmpty()
                    || txtFono.getText().trim().isEmpty() || txtDescripcion.getText().trim().isEmpty()
                    || txtDuracion.getText().trim().isEmpty() || ComboEstado.getValue() == null) {
                lblError.setText("Complete todos los campos");
                return;
            }

            if (!rutValido(txtRut.getText().trim())) {
                lblError.setText("RUT inválido. Ejemplo: 12345678-9");
                return;
            }

            if (txtFono.getText().length() != 9){
                lblError.setText("El teléfono debe tener 9 dígitos");
                return;
            }
               try{
                   Integer.parseInt(txtFono.getText().trim());
                }catch(NumberFormatException e){
                   lblError.setText("El teléfono debe tener solo numero");
                   return; 
                }
            if (txtFono.getText().contains("-")||txtFono.getText().contains ("+")){
                lblError.setText("El teléfono debe tener solo numeros");
                return;
            }
            
            if(txtNombre.getText().trim().length() > 100){
                lblError.setText("El nombre no puede superar los 100 caracteres");
                return;
            }
            if(txtDescripcion.getText().length() > 200){
                lblError.setText("La descripcion no puede superar los 200 caracteres");
                return;
            }

            int duracion = Integer.parseInt(txtDuracion.getText().trim());
            if (duracion < 15 || duracion > 480) {
                lblError.setText("La duración debe ser entre 15 y 480");
                return;
            }

            Cliente cliente = new Cliente(txtRut.getText().trim(), txtNombre.getText().trim(),
                    Integer.parseInt(txtFono.getText().trim()));
            Sesion sesion;

            if (chackPerforacion.isSelected()) {
                if (comboZonaPerforacion.getValue() == null || comboMaterial.getValue() == null) {
                    lblError.setText("Seleccione zona y material");
                    return;
                }
                sesion = new Perforacion(comboZonaPerforacion.getValue(), comboMaterial.getValue(),
                        txtDescripcion.getText(), duracion, ComboEstado.getValue());
            } else {
                if (comboZonaTatuaje.getValue() == null || txtTamanio.getText().isEmpty()) {
                    lblError.setText("Complete zona y tamaño");
                    return;
                }
                double cm = Double.parseDouble(txtTamanio.getText().trim());
                if (cm < 1 || cm > 100) {
                    lblError.setText("El tamaño debe ser entre 1 y 100 cm");
                    return;
                }
                sesion = new Tatuaje(comboZonaTatuaje.getValue(), cm,
                        txtDescripcion.getText(), duracion, ComboEstado.getValue());
            }

            sesion.setCliente(cliente);
            boolean esTatuaje = !chackPerforacion.isSelected();
            boolean estadoActivo = ComboEstado.getValue().equals("Agendada") || ComboEstado.getValue().equals("En proceso");
            
            if (sesionEditando != null) {
                
                sesion.setCodigo(sesionEditando.getCodigo());
                
                boolean eraActiva = sesionEditando.getEstado().equals("Agendada")|| sesionEditando.getEstado().equals("En proceso");
                
                if(estadoActivo && !eraActiva){
                
                    if (esTatuaje && contarActivas(true)>= 8 ){
                        lblError.setText("No se puede activar: ya hay 8 tatuajes activos (maximo permitido)");
                        return;
                    }
                    if (!esTatuaje && contarActivas(false)>= 12){
                        lblError.setText("No se puede activar: ya hay 12 perforaciones activas (maximo permitido)");
                        return;
                    }
                }
                if (repository.actualizar(sesion)) {
                    lblError.setText("Actualizado: " + sesion.getCodigo());
                    cargarTabla();
                    limpiarFormulario();
                    salirModoEdicion();
                } else {
                    lblError.setText("No se pudo actualizar la sesion");
                }
                return;
            }

            sesion.setCodigo(generarSiguienteCodigo());
           
            
            if(estadoActivo){
                if (esTatuaje && contarActivas(true) >= 8){
                    lblError.setText("No se puede guardar: ya hay 8 tatuajes activos (maximo permitido)");
                    return;
                }
                if (!esTatuaje && contarActivas(false) >= 12 ){
                    lblError.setText("No se puede guardar: ya hay 12 perforaciones activas (maximo permitido)");
                    return;
                }
            }

            if (repository.guardar(sesion)) {
                cargarTabla();
                double costo = sesion.calcularCosto();
                if(sesion instanceof Tatuaje t){
                    costo = t.calcularCosto(true);
                }
                lblError.setText("Guardado: " + sesion.getCodigo() + " ($" + (int) costo + ") | Activas: " + contarActivas());
                limpiarFormulario();
            } else {
                lblError.setText("No se pudo guardar (revise MySQL o límite de cupos activos).");
            }

        } catch (NumberFormatException e) {
            lblError.setText("Teléfono, duración y tamaño deben ser números");
        }
    }

    private void limpiarFormulario() {
        txtRut.clear();
        txtNombre.clear();
        txtFono.clear();
        txtDuracion.clear();
        txtDescripcion.clear();
        txtTamanio.clear();
        ComboEstado.setValue("Agendada");
        comboZonaTatuaje.setValue(null);
        comboZonaPerforacion.setValue(null);
        comboMaterial.setValue(null);
        chackPerforacion.setSelected(false);
        perforacionOnAction(null);

        txtNombre.setEditable(true);
        txtFono.setEditable(true);
        txtSesiones.setText("0 (Cliente nuevo - sesión #1)");
    }

    @FXML
    private void editarOnAction(ActionEvent event) {
        Sesion s = tablaSesiones.getSelectionModel().getSelectedItem();

        if (s == null) {
            lblError.setText("Seleccione una sesion de la tabla");
            return;
        }
        sesionEditando = s;

        txtRut.setText(s.getCliente().getRut());
        txtNombre.setText(s.getCliente().getNombre());
        txtFono.setText(String.valueOf(s.getCliente().getTelefono()));
        txtDescripcion.setText(s.getDescripcion());
        txtDuracion.setText(String.valueOf(s.getDuracion()));
        ComboEstado.setValue(s.getEstado());
        ComboEstado.setDisable(false);

        if (s instanceof Tatuaje t) {
            chackPerforacion.setSelected(false);
            comboZonaTatuaje.setValue(t.getZonaCuerpo());
            txtTamanio.setText(String.valueOf(t.getTamanio()));
        } else if (s instanceof Perforacion p) {
            chackPerforacion.setSelected(true);
            comboZonaPerforacion.setValue(p.getZonaPerforacion());
            comboMaterial.setValue(p.getMaterialJoya());
        }
        perforacionOnAction(null);

        txtRut.setDisable(true);
        txtNombre.setDisable(true);
        txtFono.setDisable(true);
        chackPerforacion.setDisable(true);
        lblError.setText("Editando " + s.getCodigo());
    }

    @FXML
    private void cancelarOnAction(ActionEvent event) {
        limpiarFormulario();
        salirModoEdicion();
        lblError.setText("");
    }

    private void salirModoEdicion() {
        sesionEditando = null;
        txtRut.setDisable(false);
        txtNombre.setDisable(false);
        txtFono.setDisable(false);
        chackPerforacion.setDisable(false);
        ComboEstado.setDisable(true);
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
    private void detalleOnAction(ActionEvent event){
        Sesion s = tablaSesiones.getSelectionModel().getSelectedItem();
        
        if(s == null){
            lblError.setText("Seleccione una sesion de la tabla");
            return;
        }
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/tintasur/DetalleSesion-view.fxml"));
        Parent root = loader.load();

        DetalleSesionController detalle = loader.getController();
        detalle.setSesion(s);

        Stage ventana = new Stage();
        ventana.setTitle("Detalle de sesión " + s.getCodigo());
        ventana.setScene(new Scene(root));
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.show();
        }catch (IOException e){
            lblError.setText("No se pudo abrir la ventana de detalle");
        }
    }

    @FXML
    private void filtrarOnKeyReleased(KeyEvent event) {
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
            
            if (tipo.equals("Todos")){
                coincideTipo = true;
            }else if (tipo.equals("Tatuaje")&& s instanceof Tatuaje){
                coincideTipo = true;
            }else if(tipo.equals("Perforación")&& s instanceof Perforacion){
                coincideTipo = true;
            }
            if ((codigo.contains(texto) || cliente.contains(texto))&& coincideTipo) {
                listaFiltrada.add(s);
            }
        }
    }
    @FXML
    private void filtrarOnAction(ActionEvent event){
        aplicarFiltro();
        
        
    }
    
    
    
}