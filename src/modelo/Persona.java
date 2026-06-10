package modelo;

import java.util.Date;

/**
 * MODELO — Capa M del patrón MVC.
 * Representa una fila de la tabla PERSONAS en Oracle.
 */
public class Persona {

    private int    idPersona;
    private String nombre;
    private String apellidos;
    private int    edad;
    private String cedula;
    private Date   fechaNacimiento;
    private String email;
    private String telefono;
    private String direccion;
    private Date   fechaRegistro;

    // ─── Constructores ────────────────────────────────────────────────────────
    public Persona() {}

    /** Constructor para INSERT (sin id ni fechaRegistro, los genera Oracle). */
    public Persona(String nombre, String apellidos, int edad, String cedula,
                   Date fechaNacimiento, String email, String telefono, String direccion) {
        this.nombre          = nombre;
        this.apellidos       = apellidos;
        this.edad            = edad;
        this.cedula          = cedula;
        this.fechaNacimiento = fechaNacimiento;
        this.email           = email;
        this.telefono        = telefono;
        this.direccion       = direccion;
    }

    // ─── Getters y Setters ────────────────────────────────────────────────────
    public int    getIdPersona()        { return idPersona; }
    public void   setIdPersona(int v)   { this.idPersona = v; }

    public String getNombre()           { return nombre; }
    public void   setNombre(String v)   { this.nombre = v; }

    public String getApellidos()        { return apellidos; }
    public void   setApellidos(String v){ this.apellidos = v; }

    public int    getEdad()             { return edad; }
    public void   setEdad(int v)        { this.edad = v; }

    public String getCedula()           { return cedula; }
    public void   setCedula(String v)   { this.cedula = v; }

    public Date   getFechaNacimiento()      { return fechaNacimiento; }
    public void   setFechaNacimiento(Date v){ this.fechaNacimiento = v; }

    public String getEmail()            { return email; }
    public void   setEmail(String v)    { this.email = v; }

    public String getTelefono()         { return telefono; }
    public void   setTelefono(String v) { this.telefono = v; }

    public String getDireccion()        { return direccion; }
    public void   setDireccion(String v){ this.direccion = v; }

    public Date   getFechaRegistro()       { return fechaRegistro; }
    public void   setFechaRegistro(Date v) { this.fechaRegistro = v; }

    @Override
    public String toString() {
        return nombre + " " + apellidos + "  —  CC: " + cedula;
    }
}