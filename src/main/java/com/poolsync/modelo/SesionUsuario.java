package com.poolsync.modelo;

public class SesionUsuario {
    private final int idUsuario;
    private final String usuario;
    private final String rol;
    private final Integer idTecnico;

    public SesionUsuario(int idUsuario, String usuario, String rol, Integer idTecnico) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.rol = rol;
        this.idTecnico = idTecnico;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getRol() {
        return rol;
    }

    public Integer getIdTecnico() {
        return idTecnico;
    }

    public boolean esAdministrador() {
        return "ADMINISTRADOR".equalsIgnoreCase(rol);
    }
}
