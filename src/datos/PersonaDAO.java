package datos;

import modelo.Persona;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CAPA DE DATOS — Data Access Object para la tabla PERSONAS.
 * Todas las operaciones SQL viven aquí, nunca en la Vista ni en el Controlador.
 */
public class PersonaDAO {

    // ─── INSERT ───────────────────────────────────────────────────────────────
    public boolean insertar(Persona p) {
        final String SQL =
            "INSERT INTO PERSONAS (NOMBRE, APELLIDOS, EDAD, CEDULA, " +
            " FECHA_NAC, EMAIL, TELEFONO, DIRECCION) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidos());
            ps.setInt   (3, p.getEdad());
            ps.setString(4, p.getCedula());
            ps.setDate  (5, toSqlDate(p.getFechaNacimiento()));
            ps.setString(6, p.getEmail());
            ps.setString(7, p.getTelefono());
            ps.setString(8, p.getDireccion());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[PersonaDAO.insertar] " + e.getMessage());
            return false;
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────
    public boolean actualizar(Persona p) {
        final String SQL =
            "UPDATE PERSONAS SET " +
            "  NOMBRE=?, APELLIDOS=?, EDAD=?, CEDULA=?, " +
            "  FECHA_NAC=?, EMAIL=?, TELEFONO=?, DIRECCION=? " +
            "WHERE ID_PERSONA=?";

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getApellidos());
            ps.setInt   (3, p.getEdad());
            ps.setString(4, p.getCedula());
            ps.setDate  (5, toSqlDate(p.getFechaNacimiento()));
            ps.setString(6, p.getEmail());
            ps.setString(7, p.getTelefono());
            ps.setString(8, p.getDireccion());
            ps.setInt   (9, p.getIdPersona());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[PersonaDAO.actualizar] " + e.getMessage());
            return false;
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────
    public boolean eliminar(int idPersona) {
        final String SQL = "DELETE FROM PERSONAS WHERE ID_PERSONA = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setInt(1, idPersona);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[PersonaDAO.eliminar] " + e.getMessage());
            return false;
        }
    }

    // ─── SELECT ALL ───────────────────────────────────────────────────────────
    public List<Persona> listarTodos() {
        List<Persona> lista = new ArrayList<>();
        final String SQL = "SELECT * FROM PERSONAS ORDER BY APELLIDOS, NOMBRE";

        try (Connection con = ConexionDB.getConexion();
             Statement   st  = con.createStatement();
             ResultSet   rs  = st.executeQuery(SQL)) {

            while (rs.next()) lista.add(mapear(rs));

        } catch (SQLException e) {
            System.err.println("[PersonaDAO.listarTodos] " + e.getMessage());
        }
        return lista;
    }

    // ─── SELECT por cédula ────────────────────────────────────────────────────
    public Persona buscarPorCedula(String cedula) {
        final String SQL = "SELECT * FROM PERSONAS WHERE CEDULA = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            System.err.println("[PersonaDAO.buscarPorCedula] " + e.getMessage());
        }
        return null;
    }

    // ─── REPORTE desde la VISTA SQL ───────────────────────────────────────────
    /**
     * Consulta la VIEW VW_REPORTE_PERSONAS y retorna filas como String[].
     * La GUI Tab-Reporte la usa directamente para poblar la JTable.
     */
    public List<String[]> obtenerReporte() {
        List<String[]> reporte = new ArrayList<>();
        final String SQL = "SELECT * FROM VW_REPORTE_PERSONAS";

        try (Connection con = ConexionDB.getConexion();
             Statement   st  = con.createStatement();
             ResultSet   rs  = st.executeQuery(SQL)) {

            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                String[] fila = new String[cols];
                for (int i = 0; i < cols; i++) {
                    String val = rs.getString(i + 1);
                    fila[i] = (val != null) ? val : "";
                }
                reporte.add(fila);
            }
        } catch (SQLException e) {
            System.err.println("[PersonaDAO.obtenerReporte] " + e.getMessage());
        }
        return reporte;
    }

    // ─── Mapper ResultSet → Persona ───────────────────────────────────────────
    private Persona mapear(ResultSet rs) throws SQLException {
        Persona p = new Persona();
        p.setIdPersona      (rs.getInt   ("ID_PERSONA"));
        p.setNombre         (rs.getString("NOMBRE"));
        p.setApellidos      (rs.getString("APELLIDOS"));
        p.setEdad           (rs.getInt   ("EDAD"));
        p.setCedula         (rs.getString("CEDULA"));
        p.setFechaNacimiento(rs.getDate  ("FECHA_NAC"));
        p.setEmail          (rs.getString("EMAIL"));
        p.setTelefono       (rs.getString("TELEFONO"));
        p.setDireccion      (rs.getString("DIRECCION"));
        p.setFechaRegistro  (rs.getDate  ("FECHA_REGISTRO"));
        return p;
    }

    // ─── Helper: java.util.Date → java.sql.Date ───────────────────────────────
    private java.sql.Date toSqlDate(java.util.Date d) {
        return (d != null) ? new java.sql.Date(d.getTime()) : null;
    }
}