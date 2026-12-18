package com.mycompany.tintasur.model;

public class Tatuaje extends Sesion {
    private String zonaCuerpo;
    private double tamanio;

    public Tatuaje(String zonaCuerpo, double tamanio, String descripcion, int duracion, String estado) {
        super(descripcion, duracion, estado);
        this.zonaCuerpo = zonaCuerpo;
        this.tamanio = tamanio;
    }

    public String getZonaCuerpo() {
        return zonaCuerpo;
    }

    public void setZonaCuerpo(String zonaCuerpo) {
        this.zonaCuerpo = zonaCuerpo;
    }

    public double getTamanio() {
        return tamanio;
    }

    public void setTamanio(double tamanio) {
        this.tamanio = tamanio;
    }

    @Override
    public double calcularCosto() {
        return 25000 + 1500 * tamanio;
    }

    @Override
    public String obtenerIndicacionesCuidado() {
        return "Lavar con jabon neutro, aplicar crema y evitar el sol.";
    }

    @Override
    public boolean requiereConsentimientoFirmado() {
        return true;
    }
    public double calcularCosto(boolean aplicarDescuento){
        double costo = calcularCosto();
        if (aplicarDescuento && getDuracion() < 20){
            costo = costo - 2000;
        }
        return costo;
    }
}
