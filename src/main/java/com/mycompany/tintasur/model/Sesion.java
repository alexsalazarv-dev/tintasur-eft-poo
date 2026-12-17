package com.mycompany.tintasur.model;

public abstract class Sesion implements ProtocoloSanitario {
    private static int contador = 0;
    private String codigo;
    private String descripcion;
    private int duracion;
    private String estado;
    private Cliente cliente;

    public Sesion(String descripcion, int duracion, String estado) {
        contador++;
        this.codigo = String.format("SES-%04d", contador);
        this.descripcion = descripcion;
        this.duracion = duracion;
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public static void setContador(int valor){
        contador = valor;
    }
   
    

    public abstract double calcularCosto();
}
