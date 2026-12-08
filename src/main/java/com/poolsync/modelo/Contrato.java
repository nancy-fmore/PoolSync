package com.poolsync.modelo;

import java.time.LocalDate;

public class Contrato {
    private int idContrato;
    private int idCliente;
    private int idTecnico;
    private int idServicio;
    private LocalDate fechaVisita;
    private String estado;

    public Contrato() {
    }

    public Contrato(int idContrato, int idCliente, int idTecnico, int idServicio, LocalDate fechaVisita, String estado) {
        this.idContrato = idContrato;
        this.idCliente = idCliente;
        this.idTecnico = idTecnico;
        this.idServicio = idServicio;
        this.fechaVisita = fechaVisita;
        this.estado = estado;
    }

    public int getIdContrato() {
        return idContrato;
    }

    public void setIdContrato(int idContrato) {
        this.idContrato = idContrato;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdTecnico() {
        return idTecnico;
    }

    public void setIdTecnico(int idTecnico) {
        this.idTecnico = idTecnico;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public LocalDate getFechaVisita() {
        return fechaVisita;
    }

    public void setFechaVisita(LocalDate fechaVisita) {
        this.fechaVisita = fechaVisita;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
