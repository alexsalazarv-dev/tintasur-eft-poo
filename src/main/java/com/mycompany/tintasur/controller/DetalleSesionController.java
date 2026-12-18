
package com.mycompany.tintasur.controller;

import com.mycompany.tintasur.model.Perforacion;
import com.mycompany.tintasur.model.Sesion;
import com.mycompany.tintasur.model.Tatuaje;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;


public class DetalleSesionController {
        @FXML
    private Label lblCodigo;
    @FXML
    private Label lblCliente;
    @FXML
    private Label lblTipo;
    @FXML
    private Label lblEstado;
    @FXML
    private Label lblDuracion;
    @FXML
    private Label lblCosto;
    @FXML
    private Label lblCuidado;
    @FXML
    private Label lblConsentimiento;
    @FXML
    private Button btnCerrar;

    public void setSesion(Sesion s) {
        lblCodigo.setText("Código: " + s.getCodigo());
        lblCliente.setText("Cliente: " + s.getCliente().getNombre() + " (" + s.getCliente().getRut() + ")");

        if (s instanceof Tatuaje t) {
            lblTipo.setText("Tipo: Tatuaje - " + t.getZonaCuerpo() + ", " + t.getTamanio() + " cm");
        } else if (s instanceof Perforacion p) {
            lblTipo.setText("Tipo: Perforación - " + p.getZonaPerforacion() + ", " + p.getMaterialJoya());
        }

        lblEstado.setText("Estado: " + s.getEstado());
        lblDuracion.setText("Duración: " + s.getDuracion() + " min");
        double costo = s.calcularCosto();
        if (s instanceof Tatuaje tat) {
            costo = tat.calcularCosto(true);
        }
        lblCosto.setText("Costo: $" + (int) costo);
        lblCuidado.setText("Cuidados: " + s.obtenerIndicacionesCuidado());

        if (s.requiereConsentimientoFirmado()) {
            lblConsentimiento.setText("Consentimiento firmado: Sí");
        } else {
            lblConsentimiento.setText("Consentimiento firmado: No");
        }
    }

    @FXML
    private void cerrarOnAction(ActionEvent event) {
        Stage ventana = (Stage) btnCerrar.getScene().getWindow();
        ventana.close();
    }
}
