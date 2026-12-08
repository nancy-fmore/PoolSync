package com.poolsync.modelo;

public abstract class Persona {

    private  int idPersona;
    private String nombre;
    private String apellido;
    private String telefono;
    private String estado;

    public Persona (String nombre, String apellido, String telefono, String estado){
        setNombre(nombre);
        setApellido(apellido);
        this.telefono=telefono;
        this.estado=estado;
    }

    public int getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()){
            System.out.println("Error: Es necesario ingresar datos.");
        }else {
            this.nombre = nombre;
        }
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        if (apellido == null || apellido.trim().isEmpty()){
            System.out.println("Error: Es necesario ingresar datos.");
        }else {
            this.apellido = apellido;
        }
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public abstract String obtenerRol();
}
