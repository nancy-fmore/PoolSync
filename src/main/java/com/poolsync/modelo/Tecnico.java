package com.poolsync.modelo;

public class Tecnico extends Persona{
    private int idTecnico;
    private String especialidad;
    private int idUnidad;
    private int idRuta;

    public Tecnico(String nombre, String apellido, String telefono, String estado) {
        super(nombre, apellido, telefono, estado);
    }

    public Tecnico(String nombre, String apellido, String telefono, String estado, int idTecnico, String especialidad, int idUnidad, int idRuta) {
        super(nombre, apellido, telefono, estado);
        this.idTecnico = idTecnico;
        this.especialidad = especialidad;
        this.idUnidad = idUnidad;
        this.idRuta = idRuta;
    }

    public int getIdTecnico() {
        return idTecnico;
    }

    public void setIdTecnico(int idTecnico) {
        this.idTecnico = idTecnico;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public int getIdUnidad() {
        return idUnidad;
    }

    public void setIdUnidad(int idUnidad) {
        this.idUnidad = idUnidad;
    }

    public int getIdRuta() {
        return idRuta;
    }

    public void setIdRuta(int idRuta) {
        this.idRuta = idRuta;
    }
    @Override
    public String obtenerRol(){
        return "Tecnico";
    }
}
