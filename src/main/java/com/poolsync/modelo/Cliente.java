package com.poolsync.modelo;

public class Cliente  extends Persona{
    private int idCliente;
    private String domicilio;
    private String correo;

    public Cliente(String nombre, String apellido, String telefono, String estado) {
        super(nombre, apellido, telefono, estado);
    }

    public Cliente(String nombre, String apellido, String telefono, String estado, int idCliente, String domicilio, String correo) {
        super(nombre, apellido, telefono, estado);
        this.idCliente = idCliente;
        this.domicilio = domicilio;
        this.correo = correo;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String obtenerRol(){
        return "Cliente";
    }
}
