package com.poolsync.modelo;

public class Ruta {
    private int idRuta;
    private String nombre;
    private String zona;
    private String estado;

    public Ruta(int idRuta, String nombre, String zona, String estado) {
        this.idRuta = idRuta;
        this.nombre = nombre;
        this.zona = zona;
        this.estado = estado;
    }

    public int getIdRuta() {
        return idRuta;
    }

    public void setIdRuta(int idRuta) {
        this.idRuta = idRuta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
