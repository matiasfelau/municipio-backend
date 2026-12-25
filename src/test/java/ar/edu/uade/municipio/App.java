package ar.edu.uade.municipio;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Los modelos de la app, con sus mismos campos, tipos y constructores, para armar y leer los cuerpos con Gson como lo
 * hace ella.
 */
final class App {

    private App() {
    }

    static class Autenticacion {
        String tipo;
        String token;

        Autenticacion(String token, String tipo) {
            this.token = token;
            this.tipo = tipo;
        }
    }

    static class CredencialVecino {
        String documento;
        String password;
        String email;

        CredencialVecino(String documento, String password, String email) {
            this.documento = documento;
            this.password = password;
            this.email = email;
        }
    }

    static class Token {
        String token;
    }

    static class Vecino {
        String nombre;
        String apellido;
        String documento;
        String email;
        String password;
    }

    static class Empleado {
        int legajo;
        String nombre;
        String apellido;
        String documento;
        String password;
        String sector;

        Empleado(int legajo, String password) {
            this.legajo = legajo;
            this.password = password;
        }
    }

    static class Filtro {
        String tipo;
        String dato;

        Filtro(String tipo, String dato) {
            this.tipo = tipo;
            this.dato = dato;
        }
    }

    static class AutenticacionFiltro {
        Autenticacion autenticacion;
        Filtro filtro;

        AutenticacionFiltro(Autenticacion autenticacion, Filtro filtro) {
            this.autenticacion = autenticacion;
            this.filtro = filtro;
        }
    }

    static class Reclamo {
        Integer idReclamo;
        String descripcion;
        String estado;
        String documento;
        Integer idSitio;
        int idDesperfecto;
        String idPreliminar;

        Reclamo() {
        }

        Reclamo(String descripcion, String estado, String documento, int idSitio, int idDesperfecto) {
            this.descripcion = descripcion;
            this.estado = estado;
            this.documento = documento;
            this.idSitio = idSitio;
            this.idDesperfecto = idDesperfecto;
        }
    }

    static class AutenticacionReclamo {
        Autenticacion autenticacion;
        Reclamo reclamo;

        AutenticacionReclamo(Autenticacion autenticacion, Reclamo reclamo) {
            this.autenticacion = autenticacion;
            this.reclamo = reclamo;
        }
    }

    static class Sitio {
        Integer idSitio;
        BigDecimal latitud;
        BigDecimal longitud;
        String calle;
        Integer numero;
        String entreCalleA;
        String entreCalleB;
        String descripcion;
        String aCargoDe;
        LocalTime apertura;
        LocalTime cierre;
        String comentarios;
        String idPreliminar;

        Sitio() {
        }

        Sitio(BigDecimal latitud, BigDecimal longitud, String descripcion) {
            this.latitud = latitud;
            this.longitud = longitud;
            this.descripcion = descripcion;
        }
    }

    static class AutenticacionSitio {
        Autenticacion autenticacion;
        Sitio sitio;

        AutenticacionSitio(Autenticacion autenticacion, Sitio sitio) {
            this.autenticacion = autenticacion;
            this.sitio = sitio;
        }
    }

    static class Sector {
        int idRubro;
        String descripcion;
    }

    static class Desperfecto {
        int idDesperfecto;
        String descripcion;
        int idRubro;
    }

    static class MovimientoReclamo {
        int idMovimiento;
        String responsable;
        String causa;
        String fecha;
        int idReclamo;
    }

    static class MovimientoDenuncia {
        int idMovimiento;
        String responsable;
        String causa;
        String fecha;
        int idDenuncia;
    }

    static class Denuncia {
        Integer idDenuncia;
        String descripcion;
        String estado;
        Boolean aceptarResponsabilidad;
        String documento;
        List<String> fileStrings;

        Denuncia(String descripcion, String documento, List<String> fileStrings) {
            this.descripcion = descripcion;
            this.estado = "Nuevo";
            this.aceptarResponsabilidad = true;
            this.documento = documento;
            this.fileStrings = fileStrings;
        }
    }

    static class VecinoDenunciado {
        Integer idDenuncia;
        String documento;
        String direccion;
        String nombre;
        String apellido;

        VecinoDenunciado(String direccion, String nombre, String apellido) {
            this.direccion = direccion;
            this.nombre = nombre;
            this.apellido = apellido;
        }
    }

    static class ComercioDenunciado {
        Integer idDenuncia;
        Integer idComercio;
        String nombre;
        String direccion;

        ComercioDenunciado(String nombre, String direccion) {
            this.nombre = nombre;
            this.direccion = direccion;
        }
    }

    static class ContainerDenunciaVecino {
        Denuncia denuncia;
        VecinoDenunciado vecinoDenunciado;

        ContainerDenunciaVecino(Denuncia denuncia, VecinoDenunciado vecinoDenunciado) {
            this.denuncia = denuncia;
            this.vecinoDenunciado = vecinoDenunciado;
        }
    }

    static class ContainerDenunciaComercio {
        Denuncia denuncia;
        ComercioDenunciado comercioDenunciado;

        ContainerDenunciaComercio(Denuncia denuncia, ComercioDenunciado comercioDenunciado) {
            this.denuncia = denuncia;
            this.comercioDenunciado = comercioDenunciado;
        }
    }

    static class AutenticacionDenunciaVecino {
        Autenticacion autenticacion;
        ContainerDenunciaVecino denuncia;

        AutenticacionDenunciaVecino(Autenticacion autenticacion, ContainerDenunciaVecino denuncia) {
            this.autenticacion = autenticacion;
            this.denuncia = denuncia;
        }
    }

    static class AutenticacionDenunciaComercio {
        Autenticacion autenticacion;
        ContainerDenunciaComercio containerDenunciaComercio;

        AutenticacionDenunciaComercio(Autenticacion autenticacion, ContainerDenunciaComercio container) {
            this.autenticacion = autenticacion;
            this.containerDenunciaComercio = container;
        }
    }

    static class AutenticacionDenuncia {
        Autenticacion autenticacion;
        String documento;

        AutenticacionDenuncia(Autenticacion autenticacion, String documento) {
            this.autenticacion = autenticacion;
            this.documento = documento;
        }
    }

    static class Denunciado {
        String denunciado;
    }

    static class Comercio {
        Integer idComercio;
        String nombre;
        String documento;
        String direccion;
        String descripcion;
        Integer telefono;
        String apertura;
        String cierre;
        BigDecimal latitud;
        BigDecimal longitud;
        List<String> images = new ArrayList<>();

        Comercio() {
        }
    }

    static class AutenticacionComercio {
        Autenticacion autenticacion;
        Comercio comercio;

        AutenticacionComercio(Autenticacion autenticacion, Comercio comercio) {
            this.autenticacion = autenticacion;
            this.comercio = comercio;
        }
    }

    /** Sin constructor vacío, como en la app: lo que no venga queda nulo. */
    static class Profesional {
        String nombre;
        String rubro;
        String descripcion;
        String direccion;
        int telefono;
        String email;
        BigDecimal latitud;
        BigDecimal longitud;
        String inicioJornada;
        String finJornada;
        String documento;
        List<String> images = new ArrayList<>();

        Profesional(String nombre, String rubro, String documento, List<String> images) {
            this.nombre = nombre;
            this.rubro = rubro;
            this.descripcion = "Descripción";
            this.direccion = "Calle 1";
            this.telefono = 971000000;
            this.email = "profesional@example.com";
            this.latitud = new BigDecimal("39.5714");
            this.longitud = new BigDecimal("2.6505");
            this.inicioJornada = "08:00";
            this.finJornada = "17:30";
            this.documento = documento;
            this.images = images;
        }
    }

    static class AutenticacionProfesional {
        Autenticacion autenticacion;
        Profesional profesional;

        AutenticacionProfesional(Autenticacion autenticacion, Profesional profesional) {
            this.autenticacion = autenticacion;
            this.profesional = profesional;
        }
    }

    static class Publicacion {
        Integer id;
        String titulo;
        String descripcion;
        String autor;
        String fecha;
        List<String> imageUris;

        Publicacion(String titulo, String autor, List<String> imageUris) {
            this.titulo = titulo;
            this.descripcion = "Descripción";
            this.autor = autor;
            this.fecha = "2024-07-01 10:00:00";
            this.imageUris = imageUris;
        }
    }

    static class AutenticacionPublicacion {
        Publicacion publicacion;
        Autenticacion autenticacion;

        AutenticacionPublicacion(Publicacion publicacion, Autenticacion autenticacion) {
            this.publicacion = publicacion;
            this.autenticacion = autenticacion;
        }
    }

    static class DocumentoToken {
        String documento;
        String token;

        DocumentoToken(String documento, String token) {
            this.documento = documento;
            this.token = token;
        }
    }
}
