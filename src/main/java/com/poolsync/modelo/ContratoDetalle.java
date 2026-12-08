package com.poolsync.modelo;

import java.time.LocalDate;

public class ContratoDetalle {
    private final int idContrato;
    private final String cliente;
    private final String tecnico;
    private final String servicio;
    private final LocalDate fechaVisita;
    private final String estado;
    private final String ruta;
    private final String unidad;

    public ContratoDetalle(int idContrato, String cliente, String tecnico, String servicio,
                           LocalDate fechaVisita, String estado, String ruta, String unidad) {
        this.idContrato = idContrato;
        this.cliente = cliente;
        this.tecnico = tecnico;
        this.servicio = servicio;
        this.fechaVisita = fechaVisita;
        this.estado = estado;
        this.ruta = ruta;
        this.unidad = unidad;
    }

    public int getIdContrato() {
        return idContrato;
    }

    public String getCliente() {
        return cliente;
    }

    public String getTecnico() {
        return tecnico;
    }

    public String getServicio() {
        return servicio;
    }

    public LocalDate getFechaVisita() {
        return fechaVisita;
    }

    public String getEstado() {
        return estado;
    }

    public String getRuta() {
        return ruta;
    }

    public String getUnidad() {
        return unidad;
    }
}
