
package com.mycompany.tintasur.controller;
import com.mycompany.tintasur.model.Cliente;
import com.mycompany.tintasur.model.Perforacion;
import com.mycompany.tintasur.model.Sesion;
import com.mycompany.tintasur.model.Tatuaje;
import com.mycompany.tintasur.repository.TintaSurRepository;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioSesionController implements Initializable{
     @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtFono;
    @FXML
    private TextField txtDuracion;
    @FXML
    private TextField txtTamanio;
    @FXML
    private TextArea txtDescripcion;
    @FXML
    private ComboBox<String> ComboEstado;
    @FXML
    private ComboBox<String> comboZonaTatuaje;
    @FXML
    private ComboBox<String> comboZonaPerforacion;
    @FXML
    private ComboBox<String> comboMaterial;
    @FXML
    private CheckBox chackPerforacion;
    @FXML
    private Label lblError;

    private TintaSurRepository repository;
    private List<Sesion> listaSesiones;
    private Sesion sesionEditando = null;
    private TintaSurViewFxmlController principal;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        ComboEstado.getItems().addAll("Agendada", "En proceso", "Finalizada", "Cancelada");
        ComboEstado.setValue("Agendada");
        ComboEstado.setDisable(true);
        comboZonaTatuaje.getItems().addAll("Brazo", "Antebrazo", "Espalda", "Pecho", "Pierna", "Cuello");
        comboZonaPerforacion.getItems().addAll("Oreja", "Nariz", "Ceja", "Labio", "Ombligo");
        comboMaterial.getItems().addAll("Acero quirurgico", "Titanio", "Oro 14k");

        txtRut.setPromptText("Ej: 12345678-9");
        txtFono.setPromptText("Ej: 987654321");
        txtDuracion.setPromptText("15 a 480 min");
        txtTamanio.setPromptText("1 a 100 cm");

        txtRut.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal && sesionEditando == null) {
                buscarCliente();
            }
        });

        perforacionOnAction(null);
    }

    // La ventana principal llama a este metodo para entregarle los datos
    public void setDatos(TintaSurRepository repository, List<Sesion> listaSesiones,
            Sesion editar, TintaSurViewFxmlController principal) {
        this.repository = repository;
        this.listaSesiones = listaSesiones;
        this.principal = principal;
        this.sesionEditando = editar;

        if (editar != null) {
            cargarParaEditar(editar);
        }
    }

    private void buscarCliente() {
        String rutBuscado = txtRut.getText().trim();
        if (rutBuscado.isEmpty()) {
            return;
        }
        if (!txtNombre.isEditable()) {
            txtNombre.clear();
            txtFono.clear();
        }
        txtNombre.setEditable(true);
        txtFono.setEditable(true);

        for (Sesion s : listaSesiones) {
            if (s.getCliente() != null && s.getCliente().getRut().equalsIgnoreCase(rutBuscado)) {
                txtNombre.setText(s.getCliente().getNombre());
                txtFono.setText(String.valueOf(s.getCliente().getTelefono()));
                txtNombre.setEditable(false);
                txtFono.setEditable(false);
                lblError.setText("Cliente ya registrado: se usan sus datos");
                return;
            }
        }
    }

    private void cargarParaEditar(Sesion s) {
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

    private int contarActivas(boolean esTatuaje) {
        int total = 0;
        for (Sesion s : listaSesiones) {
            boolean mismoTipo = (s instanceof Tatuaje) == esTatuaje;
            boolean activa = s.getEstado().equals("Agendada") || s.getEstado().equals("En proceso");
            if (mismoTipo && activa) {
                total++;
            }
        }
        return total;
    }

    private int contarActivas() {
        return contarActivas(true) + contarActivas(false);
    }

    private boolean rutValido(String rut) {
        int guion = rut.indexOf("-");

        if (guion < 7 || guion > 8) {
            return false;
        }
        if (guion != rut.length() - 2) {
            return false;
        }
        String numero = rut.substring(0, guion);
        String digito = rut.substring(guion + 1).toUpperCase();

        try {
            Integer.parseInt(numero);
        } catch (NumberFormatException e) {
            return false;
        }
        return "0123456789K".contains(digito);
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

            if (txtFono.getText().length() != 9) {
                lblError.setText("El teléfono debe tener 9 dígitos");
                return;
            }
            try {
                Integer.parseInt(txtFono.getText().trim());
            } catch (NumberFormatException e) {
                lblError.setText("El teléfono debe tener solo numeros");
                return;
            }
            if (txtFono.getText().contains("-") || txtFono.getText().contains("+")) {
                lblError.setText("El teléfono debe tener solo numeros");
                return;
            }

            if (txtNombre.getText().trim().length() > 100) {
                lblError.setText("El nombre no puede superar los 100 caracteres");
                return;
            }
            if (txtDescripcion.getText().length() > 200) {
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

                boolean eraActiva = sesionEditando.getEstado().equals("Agendada") || sesionEditando.getEstado().equals("En proceso");

                if (estadoActivo && !eraActiva) {
                    if (esTatuaje && contarActivas(true) >= 8) {
                        lblError.setText("No se puede activar: ya hay 8 tatuajes activos (maximo permitido)");
                        return;
                    }
                    if (!esTatuaje && contarActivas(false) >= 12) {
                        lblError.setText("No se puede activar: ya hay 12 perforaciones activas (maximo permitido)");
                        return;
                    }
                }
                if (repository.actualizar(sesion)) {
                    principal.cargarTabla();
                    principal.mostrarMensaje("Actualizado: " + sesion.getCodigo());
                    cerrar();
                } else {
                    lblError.setText("No se pudo actualizar la sesion");
                }
                return;
            }

            sesion.setCodigo(generarSiguienteCodigo());

            if (estadoActivo) {
                if (esTatuaje && contarActivas(true) >= 8) {
                    lblError.setText("No se puede guardar: ya hay 8 tatuajes activos (maximo permitido)");
                    return;
                }
                if (!esTatuaje && contarActivas(false) >= 12) {
                    lblError.setText("No se puede guardar: ya hay 12 perforaciones activas (maximo permitido)");
                    return;
                }
            }

            if (repository.guardar(sesion)) {
                principal.cargarTabla();
                double costo = sesion.calcularCosto();
                if (sesion instanceof Tatuaje t) {
                    costo = t.calcularCosto(true);
                }
                principal.mostrarMensaje("Guardado: " + sesion.getCodigo() + " ($" + (int) costo + ") | Activas: " + contarActivas());
                cerrar();
            } else {
                lblError.setText("No se pudo guardar (revise MySQL o límite de cupos activos).");
            }

        } catch (NumberFormatException e) {
            lblError.setText("Teléfono, duración y tamaño deben ser números");
        }
    }

    @FXML
    private void cancelarOnAction(ActionEvent event) {
        cerrar();
    }

    private void cerrar() {
        Stage ventana = (Stage) lblError.getScene().getWindow();
        ventana.close();
    }
}
