package com.poolsync.vista;

import com.poolsync.dao.AdministracionDAO;
import com.poolsync.dao.IServicioDAO;
import com.poolsync.dao.ServicioDAO;
import com.poolsync.dao.UsuarioDAO;
import com.poolsync.modelo.Cliente;
import com.poolsync.modelo.Contrato;
import com.poolsync.modelo.ContratoDetalle;
import com.poolsync.modelo.Persona;
import com.poolsync.modelo.Ruta;
import com.poolsync.modelo.Servicio;
import com.poolsync.modelo.SesionUsuario;
import com.poolsync.modelo.Tecnico;
import com.poolsync.modelo.Unidad;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class MenuPrincipal {
    private final Scanner scanner;
    private final IServicioDAO servicioDAO;
    private final AdministracionDAO administracionDAO;
    private final UsuarioDAO usuarioDAO;

    public MenuPrincipal() {
        scanner = new Scanner(System.in);
        servicioDAO = new ServicioDAO();
        administracionDAO = new AdministracionDAO();
        usuarioDAO = new UsuarioDAO();
    }

    public void iniciar() {
        System.out.println("================================");
        System.out.println("        POOLSYNC");
        System.out.println("================================");

        if (!usuarioDAO.conexionDisponible()) {
            System.out.println("No fue posible conectar con PostgreSQL. Verifique que el servidor este activo.");
            return;
        }

        while (true) {
            SesionUsuario sesion = iniciarSesion();
            if (sesion == null) {
                System.out.println("Aplicacion finalizada.");
                return;
            }

            if (sesion.esAdministrador()) {
                menuAdministrador(sesion);
            } else if (sesion.getIdTecnico() != null) {
                menuTecnicoSesion(sesion);
            } else {
                System.out.println("La cuenta no esta relacionada con un tecnico.");
            }
        }
    }

    private void menuAdministrador(SesionUsuario sesion) {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opcion: ");
            switch (opcion) {
                case 1 -> menuServicios();
                case 2 -> menuClientes();
                case 3 -> menuUnidades();
                case 4 -> menuRutas();
                case 5 -> menuTecnicos();
                case 6 -> menuContratos();
                case 7 -> demostrarPilaresPOO();
                case 8 -> menuCuentasTecnicos();
                case 9 -> cambiarPassword(sesion);
                case 0 -> System.out.println("Sesion cerrada correctamente. Volviendo al acceso...");
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private SesionUsuario iniciarSesion() {
        if (!usuarioDAO.existenUsuarios()) {
            System.out.println("No existen usuarios. Registre al administrador inicial.");
            String usuario = leerTexto("Usuario (0 para salir): ");
            if (usuario.equals("0")) return null;
            String password = leerTexto("Contrasena: ");
            if (!usuarioDAO.registrarUsuario(usuario, password)) {
                return null;
            }
        }

        for (int intento = 1; intento <= 3; intento++) {
            String usuario = leerTexto("Usuario: ");
            String password = leerTexto("Contrasena: ");
            SesionUsuario sesion = usuarioDAO.autenticar(usuario, password);
            if (sesion != null) {
                System.out.println("Sesion iniciada como: " + sesion.getUsuario());
                System.out.println("Rol: " + sesion.getRol() + "\n");
                return sesion;
            }
            System.out.println("Credenciales incorrectas. Intento " + intento + " de 3.");
        }
        return null;
    }

    private void mostrarMenu() {
        System.out.println("\n--- MENU PRINCIPAL ---");
        System.out.println("1. Servicios");
        System.out.println("2. Clientes");
        System.out.println("3. Unidades");
        System.out.println("4. Rutas");
        System.out.println("5. Tecnicos");
        System.out.println("6. Contratos");
        System.out.println("7. Demostracion de POO");
        System.out.println("8. Cuentas de tecnicos");
        System.out.println("9. Cambiar mi contrasena");
        System.out.println("0. Cerrar sesion");
    }

    private void menuTecnicoSesion(SesionUsuario sesion) {
        int opcion;
        do {
            System.out.println("\n--- MENU TECNICO ---");
            System.out.println("Usuario: " + sesion.getUsuario());
            System.out.println("1. Ver mi asignacion");
            System.out.println("2. Ver mis contratos");
            System.out.println("3. Cambiar mi contrasena");
            System.out.println("0. Cerrar sesion");
            opcion = leerEntero("Opcion: ");
            if (opcion == 1) {
                administracionDAO.mostrarTecnico(sesion.getIdTecnico());
            } else if (opcion == 2) {
                administracionDAO.mostrarListaContratos(
                        administracionDAO.obtenerContratosPorTecnico(sesion.getIdTecnico()));
            } else if (opcion == 3) {
                cambiarPassword(sesion);
            } else if (opcion != 0) {
                System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
        System.out.println("Sesion cerrada correctamente. Volviendo al acceso...");
    }

    private void menuCuentasTecnicos() {
        System.out.println("\n--- CUENTAS DE TECNICOS ---");
        List<Tecnico> tecnicos = usuarioDAO.obtenerTecnicosSinCuenta();
        if (tecnicos.isEmpty()) {
            System.out.println("Todos los tecnicos activos ya tienen una cuenta.");
            return;
        }
        for (int i = 0; i < tecnicos.size(); i++) {
            Tecnico tecnico = tecnicos.get(i);
            System.out.printf("%d. %s %s - %s%n", i + 1, tecnico.getNombre(),
                    tecnico.getApellido(), tecnico.getEspecialidad());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(tecnicos.size());
        if (opcion == 0) return;
        Tecnico tecnico = tecnicos.get(opcion - 1);
        String usuario = leerTexto("Nombre de usuario: ");
        String password = leerTexto("Contrasena temporal: ");
        usuarioDAO.registrarUsuarioTecnico(usuario, password, tecnico.getIdTecnico());
    }

    private void cambiarPassword(SesionUsuario sesion) {
        String nuevaPassword = leerTexto("Nueva contrasena: ");
        String confirmacion = leerTexto("Confirme la nueva contrasena: ");
        if (!nuevaPassword.equals(confirmacion)) {
            System.out.println("Las contrasenas no coinciden.");
            return;
        }
        if (nuevaPassword.length() < 8) {
            System.out.println("La contrasena debe tener al menos 8 caracteres.");
            return;
        }
        usuarioDAO.cambiarPassword(sesion.getIdUsuario(), nuevaPassword);
    }

    private void menuServicios() {
        int opcion;
        do {
            System.out.println("\n--- SERVICIOS ---");
            System.out.println("1. Registrar servicio");
            System.out.println("2. Mostrar servicios");
            System.out.println("3. Actualizar servicio");
            System.out.println("4. Eliminar servicio");
            System.out.println("0. Regresar al menu principal");
            opcion = leerEntero("Opcion: ");

            switch (opcion) {
                case 1 -> servicioDAO.registrarServicio(leerServicioNuevo());
                case 2 -> servicioDAO.mostrarServicios();
                case 3 -> {
                    Servicio servicio = seleccionarServicioCompleto();
                    if (servicio != null) {
                        servicioDAO.actualizarServicio(leerServicioActualizado(servicio));
                    }
                }
                case 4 -> {
                    Integer id = seleccionarServicio();
                    if (id != null) servicioDAO.eliminarServicio(id);
                }
                case 0 -> { }
                default -> System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private Servicio leerServicioNuevo() {
        return new Servicio(
                0,
                leerTexto("Nombre: "),
                leerTexto("Descripcion: "),
                leerPrecio("Precio: "),
                "Activo"
        );
    }

    private Servicio leerServicioActualizado(Servicio servicio) {
        System.out.println("Presione Enter para conservar el valor actual.");
        return new Servicio(
                servicio.getIdServicio(),
                leerTextoOpcional("Nombre [" + servicio.getNombre() + "]: ", servicio.getNombre()),
                leerTextoOpcional("Descripcion [" + servicio.getDescripcion() + "]: ",
                        servicio.getDescripcion()),
                leerPrecioOpcional("Precio [" + servicio.getPrecio() + "]: ", servicio.getPrecio()),
                leerEstadoServicio(servicio.getEstado())
        );
    }

    private String leerEstadoServicio(String estadoActual) {
        while (true) {
            System.out.println("Estado actual: " + estadoActual);
            System.out.println("1. Activo");
            System.out.println("2. Inactivo");
            System.out.println("0. Conservar estado actual");
            int opcion = leerEntero("Opcion: ");
            switch (opcion) {
                case 1 -> { return "Activo"; }
                case 2 -> { return "Inactivo"; }
                case 0 -> { return estadoActual; }
                default -> System.out.println("Seleccione una opcion entre 0 y 2.");
            }
        }
    }

    private void menuClientes() {
        int opcion;
        do {
            System.out.println("\n--- CLIENTES ---");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Mostrar clientes");
            System.out.println("0. Regresar al menu principal");
            opcion = leerEntero("Opcion: ");
            if (opcion == 1) {
                Cliente cliente = new Cliente(
                        leerTexto("Nombre: "), leerTexto("Apellido: "), leerTexto("Telefono: "),
                        "Activo", 0, leerTexto("Domicilio: "), leerTexto("Correo: "));
                administracionDAO.registrarCliente(cliente);
            } else if (opcion == 2) {
                administracionDAO.mostrarClientes();
            } else if (opcion != 0) {
                System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private void menuUnidades() {
        int opcion;
        do {
            System.out.println("\n--- UNIDADES ---");
            System.out.println("1. Registrar unidad");
            System.out.println("2. Mostrar unidades");
            System.out.println("0. Regresar al menu principal");
            opcion = leerEntero("Opcion: ");
            if (opcion == 1) {
                Unidad unidad = new Unidad(0, leerTexto("Numero de unidad: "),
                        leerTexto("Placas: "), "Disponible");
                administracionDAO.registrarUnidad(unidad);
            } else if (opcion == 2) {
                administracionDAO.mostrarUnidades();
            } else if (opcion != 0) {
                System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private void menuRutas() {
        int opcion;
        do {
            System.out.println("\n--- RUTAS ---");
            System.out.println("1. Registrar ruta");
            System.out.println("2. Mostrar rutas");
            System.out.println("0. Regresar al menu principal");
            opcion = leerEntero("Opcion: ");
            if (opcion == 1) {
                Ruta ruta = new Ruta(0, leerTexto("Nombre de la ruta: "),
                        leerTexto("Zona: "), "Activa");
                administracionDAO.registrarRuta(ruta);
            } else if (opcion == 2) {
                administracionDAO.mostrarRutas();
            } else if (opcion != 0) {
                System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private void menuTecnicos() {
        int opcion;
        do {
            System.out.println("\n--- TECNICOS ---");
            System.out.println("1. Registrar tecnico");
            System.out.println("2. Mostrar tecnicos y asignaciones");
            System.out.println("3. Asignar unidad y ruta");
            System.out.println("4. Cambiar unidad o ruta");
            System.out.println("0. Regresar al menu principal");
            opcion = leerEntero("Opcion: ");
            if (opcion == 1) {
                Tecnico tecnico = new Tecnico(
                        leerTexto("Nombre: "), leerTexto("Apellido: "), leerTexto("Telefono: "),
                        "Activo", 0, leerTexto("Especialidad: "), 0, 0);
                administracionDAO.registrarTecnico(tecnico);
            } else if (opcion == 2) {
                administracionDAO.mostrarTecnicos();
            } else if (opcion == 3) {
                asignarTecnicoPendiente();
            } else if (opcion == 4) {
                cambiarAsignacionTecnico();
            } else if (opcion != 0) {
                System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private void asignarTecnicoPendiente() {
        Integer idTecnico = seleccionarTecnicoSinAsignacion();
        if (idTecnico == null) return;
        Integer idUnidad = seleccionarUnidad();
        if (idUnidad == null) return;
        Integer idRuta = seleccionarRuta();
        if (idRuta == null) return;
        administracionDAO.asignarTecnico(idTecnico, idUnidad, idRuta);
        administracionDAO.mostrarTecnicos();
    }

    private void cambiarAsignacionTecnico() {
        Integer idTecnico = seleccionarTecnicoAsignado();
        if (idTecnico == null) return;
        Integer idUnidad = seleccionarUnidadParaReasignacion(idTecnico);
        if (idUnidad == null) return;
        Integer idRuta = seleccionarRuta();
        if (idRuta == null) return;
        administracionDAO.reasignarTecnico(idTecnico, idUnidad, idRuta);
        administracionDAO.mostrarTecnicos();
    }

    private void menuContratos() {
        int opcion;
        do {
            System.out.println("\n--- CONTRATOS ---");
            System.out.println("1. Registrar contrato");
            System.out.println("2. Mostrar todos los contratos");
            System.out.println("3. Consultar contratos por cliente");
            System.out.println("4. Consultar contratos por tecnico");
            System.out.println("5. Cambiar estado o fecha");
            System.out.println("0. Regresar al menu principal");
            opcion = leerEntero("Opcion: ");
            if (opcion == 1) {
                Integer idCliente = seleccionarCliente();
                Integer idTecnico = seleccionarTecnicoAsignado();
                Integer idServicio = seleccionarServicio();
                if (idCliente != null && idTecnico != null && idServicio != null) {
                    Contrato contrato = new Contrato(0, idCliente, idTecnico, idServicio,
                            leerFechaProgramacion("Fecha de visita (AAAA-MM-DD): "), "Pendiente");
                    administracionDAO.registrarContrato(contrato);
                }
            } else if (opcion == 2) {
                administracionDAO.mostrarContratos();
            } else if (opcion == 3) {
                Integer idCliente = seleccionarCliente();
                if (idCliente != null) {
                    administracionDAO.mostrarListaContratos(
                            administracionDAO.obtenerContratosPorCliente(idCliente));
                }
            } else if (opcion == 4) {
                Integer idTecnico = seleccionarTecnico();
                if (idTecnico != null) {
                    administracionDAO.mostrarListaContratos(
                            administracionDAO.obtenerContratosPorTecnico(idTecnico));
                }
            } else if (opcion == 5) {
                cambiarContrato();
            } else if (opcion != 0) {
                System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);
    }

    private void cambiarContrato() {
        ContratoDetalle contrato = seleccionarContrato();
        if (contrato == null) return;
        if (contrato.getEstado().equalsIgnoreCase("Cancelado") ||
                contrato.getEstado().equalsIgnoreCase("Completado")) {
            System.out.println("El contrato ya esta " + contrato.getEstado() + " y no puede modificarse.");
            return;
        }

        System.out.println("1. Confirmar");
        System.out.println("2. Completar");
        System.out.println("3. Cancelar");
        System.out.println("4. Posponer");
        System.out.println("0. Regresar");
        int opcion = leerEntero("Opcion: ");
        switch (opcion) {
            case 1 -> administracionDAO.actualizarContrato(contrato.getIdContrato(), "Confirmado", null);
            case 2 -> administracionDAO.actualizarContrato(contrato.getIdContrato(), "Completado", null);
            case 3 -> administracionDAO.actualizarContrato(contrato.getIdContrato(), "Cancelado", null);
            case 4 -> administracionDAO.actualizarContrato(contrato.getIdContrato(), "Pospuesto",
                    leerFechaPosterior("Nueva fecha (AAAA-MM-DD): ", contrato.getFechaVisita()));
            case 0 -> { }
            default -> System.out.println("Opcion no valida.");
        }
    }

    private ContratoDetalle seleccionarContrato() {
        List<ContratoDetalle> contratos = administracionDAO.obtenerContratos();
        if (contratos.isEmpty()) {
            System.out.println("No hay contratos registrados.");
            return null;
        }
        System.out.println("Contratos:");
        for (int i = 0; i < contratos.size(); i++) {
            ContratoDetalle contrato = contratos.get(i);
            System.out.printf("%d. %s | %s | %s | %s | %s%n", i + 1,
                    contrato.getCliente(), contrato.getTecnico(), contrato.getServicio(),
                    contrato.getFechaVisita(), contrato.getEstado());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(contratos.size());
        return opcion == 0 ? null : contratos.get(opcion - 1);
    }

    private void demostrarPilaresPOO() {
        Persona cliente = new Cliente("Carlos", "Torres", "7751928130", "Activo");
        Persona tecnico = new Tecnico("Sofia", "Santos", "7751672345", "Activo");
        System.out.println("\n--- DEMOSTRACION DE POO ---");
        mostrarRol(cliente);
        mostrarRol(tecnico);
        System.out.println("Abstraccion: Persona es una clase abstracta.");
        System.out.println("Encapsulamiento: los atributos se consultan mediante getters.");
        System.out.println("Herencia: Cliente y Tecnico heredan de Persona.");
        System.out.println("Polimorfismo: obtenerRol() responde segun el objeto real.");
    }

    private void mostrarRol(Persona persona) {
        System.out.println(persona.getNombre() + " - " + persona.obtenerRol());
    }

    private Integer seleccionarUnidad() {
        List<Unidad> unidades = administracionDAO.obtenerUnidadesDisponibles();
        if (unidades.isEmpty()) {
            System.out.println("No hay unidades disponibles. Registre una unidad primero.");
            return null;
        }
        System.out.println("Unidades disponibles:");
        for (int i = 0; i < unidades.size(); i++) {
            Unidad unidad = unidades.get(i);
            System.out.printf("%d. %s - %s%n", i + 1, unidad.getNumeroUnidad(), unidad.getPlacas());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(unidades.size());
        return opcion == 0 ? null : unidades.get(opcion - 1).getIdUnidad();
    }

    private Integer seleccionarRuta() {
        List<Ruta> rutas = administracionDAO.obtenerRutasActivas();
        if (rutas.isEmpty()) {
            System.out.println("No hay rutas activas. Registre una ruta primero.");
            return null;
        }
        System.out.println("Rutas disponibles:");
        for (int i = 0; i < rutas.size(); i++) {
            Ruta ruta = rutas.get(i);
            System.out.printf("%d. %s - %s%n", i + 1, ruta.getNombre(), ruta.getZona());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(rutas.size());
        return opcion == 0 ? null : rutas.get(opcion - 1).getIdRuta();
    }

    private Integer seleccionarCliente() {
        List<Cliente> clientes = administracionDAO.obtenerClientesActivos();
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes activos. Registre un cliente primero.");
            return null;
        }
        System.out.println("Clientes disponibles:");
        for (int i = 0; i < clientes.size(); i++) {
            Cliente cliente = clientes.get(i);
            System.out.printf("%d. %s %s%n", i + 1, cliente.getNombre(), cliente.getApellido());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(clientes.size());
        return opcion == 0 ? null : clientes.get(opcion - 1).getIdCliente();
    }

    private Integer seleccionarTecnico() {
        List<Tecnico> tecnicos = administracionDAO.obtenerTecnicosActivos();
        if (tecnicos.isEmpty()) {
            System.out.println("No hay tecnicos activos. Registre un tecnico primero.");
            return null;
        }
        System.out.println("Tecnicos disponibles:");
        for (int i = 0; i < tecnicos.size(); i++) {
            Tecnico tecnico = tecnicos.get(i);
            System.out.printf("%d. %s %s - %s%n", i + 1, tecnico.getNombre(),
                    tecnico.getApellido(), tecnico.getEspecialidad());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(tecnicos.size());
        return opcion == 0 ? null : tecnicos.get(opcion - 1).getIdTecnico();
    }

    private Integer seleccionarTecnicoSinAsignacion() {
        List<Tecnico> tecnicos = administracionDAO.obtenerTecnicosSinAsignacion();
        if (tecnicos.isEmpty()) {
            System.out.println("No hay tecnicos pendientes de asignacion.");
            return null;
        }
        System.out.println("Tecnicos pendientes de asignacion:");
        for (int i = 0; i < tecnicos.size(); i++) {
            Tecnico tecnico = tecnicos.get(i);
            System.out.printf("%d. %s %s - %s%n", i + 1, tecnico.getNombre(),
                    tecnico.getApellido(), tecnico.getEspecialidad());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(tecnicos.size());
        return opcion == 0 ? null : tecnicos.get(opcion - 1).getIdTecnico();
    }

    private Integer seleccionarTecnicoAsignado() {
        List<Tecnico> tecnicos = administracionDAO.obtenerTecnicosActivos();
        tecnicos.removeIf(tecnico -> tecnico.getIdUnidad() == 0 || tecnico.getIdRuta() == 0);
        if (tecnicos.isEmpty()) {
            System.out.println("No hay tecnicos con asignacion.");
            return null;
        }
        System.out.println("Tecnicos con asignacion:");
        for (int i = 0; i < tecnicos.size(); i++) {
            Tecnico tecnico = tecnicos.get(i);
            System.out.printf("%d. %s %s - %s%n", i + 1, tecnico.getNombre(),
                    tecnico.getApellido(), tecnico.getEspecialidad());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(tecnicos.size());
        return opcion == 0 ? null : tecnicos.get(opcion - 1).getIdTecnico();
    }

    private Integer seleccionarUnidadParaReasignacion(int idTecnico) {
        List<Unidad> unidades = administracionDAO.obtenerUnidadesParaReasignacion(idTecnico);
        if (unidades.isEmpty()) {
            System.out.println("No hay unidades para seleccionar.");
            return null;
        }
        System.out.println("Unidad actual y unidades disponibles:");
        for (int i = 0; i < unidades.size(); i++) {
            Unidad unidad = unidades.get(i);
            System.out.printf("%d. %s - %s (%s)%n", i + 1, unidad.getNumeroUnidad(),
                    unidad.getPlacas(), unidad.getEstado());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(unidades.size());
        return opcion == 0 ? null : unidades.get(opcion - 1).getIdUnidad();
    }

    private Integer seleccionarServicio() {
        List<Servicio> servicios = servicioDAO.obtenerServiciosActivos();
        if (servicios.isEmpty()) {
            System.out.println("No hay servicios activos. Registre un servicio primero.");
            return null;
        }
        System.out.println("Servicios disponibles:");
        for (int i = 0; i < servicios.size(); i++) {
            Servicio servicio = servicios.get(i);
            System.out.printf("%d. %s - $%.2f%n", i + 1, servicio.getNombre(), servicio.getPrecio());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(servicios.size());
        return opcion == 0 ? null : servicios.get(opcion - 1).getIdServicio();
    }

    private Servicio seleccionarServicioCompleto() {
        List<Servicio> servicios = servicioDAO.obtenerServicios();
        if (servicios.isEmpty()) {
            System.out.println("No hay servicios registrados.");
            return null;
        }
        System.out.println("Servicios registrados:");
        for (int i = 0; i < servicios.size(); i++) {
            Servicio servicio = servicios.get(i);
            System.out.printf("%d. %s - $%.2f - %s%n", i + 1, servicio.getNombre(),
                    servicio.getPrecio(), servicio.getEstado());
        }
        System.out.println("0. Cancelar");
        int opcion = leerOpcionLista(servicios.size());
        return opcion == 0 ? null : servicios.get(opcion - 1);
    }

    private int leerOpcionLista(int totalOpciones) {
        while (true) {
            int opcion = leerEntero("Seleccione una opcion: ");
            if (opcion >= 0 && opcion <= totalOpciones) return opcion;
            System.out.println("Seleccione una opcion entre 0 y " + totalOpciones + ".");
        }
    }

    private String leerTexto(String mensaje) {
        String valor;
        do {
            System.out.print(mensaje);
            valor = scanner.nextLine().trim();
            if (valor.isEmpty()) {
                System.out.println("El valor no puede estar vacio.");
            }
        } while (valor.isEmpty());
        return valor;
    }

    private String leerTextoOpcional(String mensaje, String valorActual) {
        System.out.print(mensaje);
        String valor = scanner.nextLine().trim();
        return valor.isEmpty() ? valorActual : valor;
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero entero valido.");
            }
        }
    }

    private double leerDouble(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    private double leerPrecio(String mensaje) {
        while (true) {
            double precio = leerDouble(mensaje);
            if (precio > 0) return precio;
            System.out.println("El precio debe ser mayor que cero.");
        }
    }

    private double leerPrecioOpcional(String mensaje, double valorActual) {
        while (true) {
            System.out.print(mensaje);
            String valor = scanner.nextLine().trim();
            if (valor.isEmpty()) return valorActual;
            try {
                double precio = Double.parseDouble(valor);
                if (precio > 0) return precio;
                System.out.println("El precio debe ser mayor que cero.");
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un numero valido o presione Enter para conservar el actual.");
            }
        }
    }

    private LocalDate leerFechaProgramacion(String mensaje) {
        while (true) {
            try {
                LocalDate fecha = LocalDate.parse(leerTexto(mensaje));
                if (fecha.isBefore(LocalDate.now())) {
                    System.out.println("La fecha no puede estar en el pasado.");
                    continue;
                }
                return fecha;
            } catch (DateTimeParseException e) {
                System.out.println("Use el formato AAAA-MM-DD.");
            }
        }
    }

    private LocalDate leerFechaPosterior(String mensaje, LocalDate fechaActual) {
        while (true) {
            LocalDate fecha = leerFechaProgramacion(mensaje);
            if (!fecha.isAfter(fechaActual)) {
                System.out.println("La nueva fecha debe ser posterior a " + fechaActual + ".");
                continue;
            }
            return fecha;
        }
    }
}
