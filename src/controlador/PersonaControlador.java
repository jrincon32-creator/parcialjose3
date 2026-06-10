package controlador;

import datos.PersonaDAO;
import modelo.Persona;
import javax.swing.JOptionPane;
import java.util.Date;
import java.util.List;

/**
 * CONTROLADOR — Capa C del patrón MVC.
 *
 * Responsabilidades:
 *  - Recibir eventos de la Vista (VentanaPrincipal).
 *  - Validar datos de negocio.
 *  - Delegar operaciones CRUD al PersonaDAO.
 *  - Nunca toca directamente la BD ni construye componentes Swing.
 */
public class PersonaControlador {

    private final PersonaDAO dao;

    public PersonaControlador() {
        this.dao = new PersonaDAO();
    }

    // ─── Registrar (INSERT) ───────────────────────────────────────────────────
    public boolean registrarPersona(String nombre, String apellidos, String edadTxt,
                                    String cedula, Date fechaNac, String email,
                                    String telefono, String direccion) {

        if (!validarObligatorios(nombre, apellidos, cedula)) return false;

        int edad = parsearEdad(edadTxt);
        if (edad < 0) return false;

        // Cédula duplicada
        if (dao.buscarPorCedula(cedula.trim()) != null) {
            JOptionPane.showMessageDialog(null,
                "Ya existe un registro con la cédula «" + cedula.trim() + "».",
                "Cédula duplicada", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        Persona p = new Persona(nombre.trim(), apellidos.trim(), edad,
                                cedula.trim(), fechaNac,
                                email.trim(), telefono.trim(), direccion.trim());

        boolean ok = dao.insertar(p);
        JOptionPane.showMessageDialog(null,
            ok ? "✔ Persona registrada exitosamente."
               : "✖ Error al registrar. Revise la consola.",
            ok ? "Registro exitoso" : "Error",
            ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        return ok;
    }

    // ─── Actualizar (UPDATE) ──────────────────────────────────────────────────
    public boolean actualizarPersona(int id, String nombre, String apellidos, String edadTxt,
                                     String cedula, Date fechaNac, String email,
                                     String telefono, String direccion) {

        if (!validarObligatorios(nombre, apellidos, cedula)) return false;

        int edad = parsearEdad(edadTxt);
        if (edad < 0) return false;

        Persona p = new Persona(nombre.trim(), apellidos.trim(), edad,
                                cedula.trim(), fechaNac,
                                email.trim(), telefono.trim(), direccion.trim());
        p.setIdPersona(id);

        boolean ok = dao.actualizar(p);
        JOptionPane.showMessageDialog(null,
            ok ? "✔ Registro actualizado correctamente."
               : "✖ Error al actualizar. Revise la consola.",
            ok ? "Actualización exitosa" : "Error",
            ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        return ok;
    }

    // ─── Eliminar (DELETE) ────────────────────────────────────────────────────
    public boolean eliminarPersona(int idPersona) {
        int conf = JOptionPane.showConfirmDialog(null,
            "¿Está seguro de eliminar este registro?\nEsta acción no se puede deshacer.",
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (conf != JOptionPane.YES_OPTION) return false;

        boolean ok = dao.eliminar(idPersona);
        JOptionPane.showMessageDialog(null,
            ok ? "✔ Registro eliminado." : "✖ Error al eliminar.",
            ok ? "Eliminado" : "Error",
            ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        return ok;
    }

    // ─── Consultas ────────────────────────────────────────────────────────────
    public List<Persona>   obtenerTodasLasPersonas()  { return dao.listarTodos(); }
    public Persona         buscarPorCedula(String c)   { return dao.buscarPorCedula(c); }
    public List<String[]>  obtenerReporte()            { return dao.obtenerReporte(); }

    // ─── Helpers de validación ────────────────────────────────────────────────
    private boolean validarObligatorios(String nombre, String apellidos, String cedula) {
        if (nombre.trim().isEmpty() || apellidos.trim().isEmpty() || cedula.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Los campos Nombre, Apellidos y Cédula son obligatorios (*)",
                "Campos requeridos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private int parsearEdad(String edadTxt) {
        try {
            int edad = Integer.parseInt(edadTxt.trim());
            if (edad < 0 || edad > 120) throw new NumberFormatException();
            return edad;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null,
                "Edad inválida. Ingrese un número entre 0 y 120.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
    }
}