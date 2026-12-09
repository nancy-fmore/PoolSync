package com.poolsync.dao;

import com.poolsync.modelo.Servicio;

import java.util.List;

public interface IServicioDAO {
    public void registrarServicio(Servicio servicio);

    public void mostrarServicios();

    public void actualizarServicio(Servicio servicio);

    public void eliminarServicio(int idServicio);

    List<Servicio> obtenerServicios();

    List<Servicio> obtenerServiciosActivos();

}
