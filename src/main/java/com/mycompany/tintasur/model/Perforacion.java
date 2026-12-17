package com.mycompany.tintasur.model;

public class Perforacion extends Sesion {
    private String zonaPerforacion;
    private String materialJoya;

    public Perforacion(String zonaPerforacion, String materialJoya, String descripcion, int duracion, String estado) {
        super(descripcion, duracion, estado);
        this.zonaPerforacion = zonaPerforacion;
        this.materialJoya = materialJoya;
    }

    public String getZonaPerforacion() {
        return zonaPerforacion;
    }

    public void setZonaPerforacion(String zonaPerforacion) {
        this.zonaPerforacion = zonaPerforacion;
    }

    public String getMaterialJoya() {
        return materialJoya;
    }

    public void setMaterialJoya(String materialJoya) {
        this.materialJoya = materialJoya;
    }

    @Override
    public double calcularCosto() {
        double costo = 15000;
        if (materialJoya.equals("Titanio")) {
            costo = costo + 10000;
        } else if (materialJoya.equals("Oro 14k")) {
            costo = costo + 25000;
        }
        return costo;
    }

    @Override
    public String obtenerIndicacionesCuidado() {
        return "Limpiar con suero fisiologico y no cambiar la joya antes de tiempo";
    }

    @Override
    public boolean requiereConsentimientoFirmado() {
        return true;
    }
}
