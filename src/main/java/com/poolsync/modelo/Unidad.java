package com.poolsync.modelo;

public class Unidad {
    private int idUnidad;
    private String numeroUnidad;
    private String placas;
    private String estado;

    public Unidad(int idUnidad, String numeroUnidad, String placas, String estado) {
        this.idUnidad = idUnidad;
        this.numeroUnidad = numeroUnidad;
        this.placas = placas;
        this.estado = estado;
    }

    public int getIdUnidad() {
        return idUnidad;
    }

    public void setIdUnidad(int idUnidad) {
        this.idUnidad = idUnidad;
    }

    public String getNumeroUnidad() {
        return numeroUnidad;
    }

    public void setNumeroUnidad(String numeroUnidad) {
        this.numeroUnidad = numeroUnidad;
    }

    public String getPlacas() {
        return placas;
    }

    public void setPlacas(String placas) {
        this.placas = placas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
