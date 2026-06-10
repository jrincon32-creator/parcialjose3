package vista;

import controlador.PersonaControlador;
import modelo.Persona;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * VISTA — Capa V del patrón MVC.
 *
 * JFrame principal con dos pestañas:
 *   • Gestión de Personas  — CRUD completo + búsqueda por cédula.
 *   • Reporte / Vista SQL  — Consulta VW_REPORTE_PERSONAS de Oracle.
 *
 * La Vista solo habla con el Controlador; nunca llama al DAO directamente.
 */
public class VentanaPrincipal extends JFrame {

    // ── Colores corporativos ──────────────────────────────────────────────────
    private static final Color AZUL_OSCURO  = new Color(0,   70, 127);
    private static final Color AZUL_CLARO   = new Color(230, 240, 255);
    private static final Color VERDE        = new Color(0,  140,  60);
    private static final Color ROJO         = new Color(180,  30,  30);
    private static final Color GRIS         = new Color(100, 100, 100);
    private static final Color AZUL_BTN     = new Color(0,  100, 180);
    private static final Color VIOLETA      = new Color(80,  60, 160);
    private static final Color VERDE_RPT    = new Color(0,  120,  80);

    // ── Controlador ──────────────────────────────────────────────────────────
    private final PersonaControlador ctrl = new PersonaControlador();
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy");

    // ── Componentes — Tab Gestión ─────────────────────────────────────────────
    private JTextField txtNombre, txtApellidos, txtEdad, txtCedula,
                       txtFechaNac, txtEmail, txtTelefono, txtDireccion, txtBuscar;
    private JButton    btnGuardar, btnActualizar, btnEliminar, btnLimpiar, btnBuscar;
    private JTable     tblPersonas;
    private DefaultTableModel mdlPersonas;
    private int idSeleccionado = -1;

    // ── Componentes — Tab Reporte ─────────────────────────────────────────────
    private JTable tblReporte;
    private DefaultTableModel mdlReporte;
    private JButton btnRefReporte;

    // ─────────────────────────────────────────────────────────────────────────
    public VentanaPrincipal() {
        initUI();
    }

    // ── Construcción UI ───────────────────────────────────────────────────────
    private void initUI() {
        setTitle("Sistema de Gestión de Datos Personales  ·  Oracle 10g  ·  MVC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(970, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        // Cabecera azul
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AZUL_OSCURO);
        header.setPreferredSize(new Dimension(970, 55));

        JLabel lblTitulo = new JLabel("  GESTIÓN DE DATOS PERSONALES", SwingConstants.LEFT);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("UDI · Ingeniería de Sistemas · Oracle 10g + Java Swing  ", SwingConstants.RIGHT);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(new Color(180, 210, 255));

        header.add(lblTitulo, BorderLayout.CENTER);
        header.add(lblSub,    BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("👤  Gestión de Personas",  buildTabGestion());
        tabs.addTab("📊  Reporte / Vista SQL",   buildTabReporte());

        add(header, BorderLayout.NORTH);
        add(tabs,   BorderLayout.CENTER);

        cargarTabla();  // carga inicial
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TAB 1 — GESTIÓN
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildTabGestion() {
        JPanel pan = new JPanel(new BorderLayout(8, 8));
        pan.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));

        // ── Formulario ────────────────────────────────────────────────────────
        JPanel frmPanel = new JPanel(new GridBagLayout());
        frmPanel.setBackground(new Color(248, 250, 255));
        frmPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AZUL_OSCURO, 1),
            "Datos de la Persona  (* campos obligatorios)",
            0, 0, new Font("Segoe UI", Font.BOLD, 12), AZUL_OSCURO));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;

        txtNombre    = campo(16);
        txtApellidos = campo(22);
        txtEdad      = campo(5);
        txtCedula    = campo(13);
        txtFechaNac  = campo(11);
        txtEmail     = campo(20);
        txtTelefono  = campo(13);
        txtDireccion = campo(35);

        // Fila 0
        g.gridx=0; g.gridy=0; frmPanel.add(lbl("Nombre: *"),    g);
        g.gridx=1;             frmPanel.add(txtNombre,           g);
        g.gridx=2;             frmPanel.add(lbl("Apellidos: *"), g);
        g.gridx=3; g.gridwidth=2; frmPanel.add(txtApellidos, g); g.gridwidth=1;

        // Fila 1
        g.gridx=0; g.gridy=1; frmPanel.add(lbl("Edad: *"),     g);
        g.gridx=1;             frmPanel.add(txtEdad,            g);
        g.gridx=2;             frmPanel.add(lbl("Cédula: *"),   g);
        g.gridx=3;             frmPanel.add(txtCedula,          g);

        // Fila 2
        g.gridx=0; g.gridy=2; frmPanel.add(lbl("Fecha Nac. (dd/mm/aaaa):"), g);
        g.gridx=1;             frmPanel.add(txtFechaNac, g);
        g.gridx=2;             frmPanel.add(lbl("Email:"), g);
        g.gridx=3; g.gridwidth=2; frmPanel.add(txtEmail, g); g.gridwidth=1;

        // Fila 3
        g.gridx=0; g.gridy=3; frmPanel.add(lbl("Teléfono:"),   g);
        g.gridx=1;             frmPanel.add(txtTelefono,        g);
        g.gridx=2;             frmPanel.add(lbl("Dirección:"),  g);
        g.gridx=3; g.gridwidth=2; frmPanel.add(txtDireccion, g); g.gridwidth=1;

        // ── Botones CRUD ──────────────────────────────────────────────────────
        JPanel pBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        pBtns.setBackground(new Color(248, 250, 255));

        btnGuardar    = btn("💾 Guardar",     VERDE);
        btnActualizar = btn("✏ Actualizar",  AZUL_BTN);
        btnEliminar   = btn("🗑 Eliminar",    ROJO);
        btnLimpiar    = btn("✖ Limpiar",     GRIS);

        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);

        pBtns.add(btnGuardar);
        pBtns.add(btnActualizar);
        pBtns.add(btnEliminar);
        pBtns.add(btnLimpiar);

        // ── Buscador ──────────────────────────────────────────────────────────
        txtBuscar = campo(14);
        btnBuscar = btn("🔍 Buscar por Cédula", VIOLETA);

        JPanel pBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pBuscar.setBackground(AZUL_CLARO);
        pBuscar.setBorder(BorderFactory.createEtchedBorder());
        pBuscar.add(new JLabel("  Buscar cédula:"));
        pBuscar.add(txtBuscar);
        pBuscar.add(btnBuscar);
        pBuscar.add(new JLabel("  (vacío = mostrar todos)"));

        JPanel pTop = new JPanel(new BorderLayout());
        JPanel pForm2 = new JPanel(new BorderLayout());
        pForm2.add(frmPanel, BorderLayout.CENTER);
        pForm2.add(pBtns,    BorderLayout.SOUTH);
        pTop.add(pForm2,  BorderLayout.CENTER);
        pTop.add(pBuscar, BorderLayout.SOUTH);

        // ── Tabla ─────────────────────────────────────────────────────────────
        String[] cols = {"ID", "Nombre", "Apellidos", "Edad", "Cédula", "Email", "Teléfono"};
        mdlPersonas = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPersonas = tabla(mdlPersonas);

        // Ocultar columna ID (col 0)
        ocultarColumna(tblPersonas, 0);

        JScrollPane scroll = new JScrollPane(tblPersonas);
        scroll.setPreferredSize(new Dimension(900, 215));

        pan.add(pTop,   BorderLayout.NORTH);
        pan.add(scroll, BorderLayout.CENTER);

        // ── Listeners ─────────────────────────────────────────────────────────
        btnGuardar   .addActionListener(e -> accionGuardar());
        btnActualizar.addActionListener(e -> accionActualizar());
        btnEliminar  .addActionListener(e -> accionEliminar());
        btnLimpiar   .addActionListener(e -> limpiar());
        btnBuscar    .addActionListener(e -> accionBuscar());
        tblPersonas  .addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { seleccionarFila(); }
        });

        return pan;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  TAB 2 — REPORTE (desde VW_REPORTE_PERSONAS)
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel buildTabReporte() {
        JPanel pan = new JPanel(new BorderLayout(8, 8));
        pan.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        btnRefReporte = btn("🔄 Actualizar Reporte", VERDE_RPT);

        JLabel lblInfo = new JLabel("  Vista SQL: VW_REPORTE_PERSONAS  —  Oracle 10g");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInfo.setForeground(AZUL_OSCURO);

        JPanel pHead = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pHead.setBackground(AZUL_CLARO);
        pHead.setBorder(BorderFactory.createEtchedBorder());
        pHead.add(lblInfo);
        pHead.add(Box.createHorizontalStrut(20));
        pHead.add(btnRefReporte);

        String[] cols = {"ID", "Nombre Completo", "Edad", "Cédula",
                         "Fecha Nacimiento", "Email", "Teléfono", "Dirección", "Fecha Registro"};
        mdlReporte = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblReporte = tabla(mdlReporte);
        tblReporte.setSelectionBackground(new Color(200, 235, 200));

        pan.add(pHead,                        BorderLayout.NORTH);
        pan.add(new JScrollPane(tblReporte),  BorderLayout.CENTER);

        btnRefReporte.addActionListener(e -> cargarReporte());
        cargarReporte();
        return pan;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ACCIONES
    // ══════════════════════════════════════════════════════════════════════════
    private void accionGuardar() {
        boolean ok = ctrl.registrarPersona(
            txtNombre.getText(), txtApellidos.getText(), txtEdad.getText(),
            txtCedula.getText(), parseFecha(txtFechaNac.getText()),
            txtEmail.getText(),  txtTelefono.getText(),  txtDireccion.getText());
        if (ok) limpiar();
    }

    private void accionActualizar() {
        if (idSeleccionado < 0) return;
        boolean ok = ctrl.actualizarPersona(
            idSeleccionado,
            txtNombre.getText(), txtApellidos.getText(), txtEdad.getText(),
            txtCedula.getText(), parseFecha(txtFechaNac.getText()),
            txtEmail.getText(),  txtTelefono.getText(),  txtDireccion.getText());
        if (ok) limpiar();
    }

    private void accionEliminar() {
        if (idSeleccionado < 0) return;
        boolean ok = ctrl.eliminarPersona(idSeleccionado);
        if (ok) limpiar();
    }

    private void accionBuscar() {
        String ced = txtBuscar.getText().trim();
        if (ced.isEmpty()) { cargarTabla(); return; }

        Persona p = ctrl.buscarPorCedula(ced);
        if (p != null) {
            mdlPersonas.setRowCount(0);
            mdlPersonas.addRow(filaPersona(p));
        } else {
            JOptionPane.showMessageDialog(this,
                "No se encontró persona con cédula «" + ced + "».",
                "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void seleccionarFila() {
        int fila = tblPersonas.getSelectedRow();
        if (fila < 0) return;

        idSeleccionado = (int) mdlPersonas.getValueAt(fila, 0);

        // Buscar en la lista completa para rellenar el formulario
        for (Persona p : ctrl.obtenerTodasLasPersonas()) {
            if (p.getIdPersona() == idSeleccionado) {
                txtNombre   .setText(p.getNombre());
                txtApellidos.setText(p.getApellidos());
                txtEdad     .setText(String.valueOf(p.getEdad()));
                txtCedula   .setText(p.getCedula());
                txtFechaNac .setText(p.getFechaNacimiento() != null ? SDF.format(p.getFechaNacimiento()) : "");
                txtEmail    .setText(safe(p.getEmail()));
                txtTelefono .setText(safe(p.getTelefono()));
                txtDireccion.setText(safe(p.getDireccion()));
                break;
            }
        }
        btnGuardar   .setEnabled(false);
        btnActualizar.setEnabled(true);
        btnEliminar  .setEnabled(true);
    }

    private void limpiar() {
        for (JTextField tf : new JTextField[]{
            txtNombre, txtApellidos, txtEdad, txtCedula,
            txtFechaNac, txtEmail, txtTelefono, txtDireccion, txtBuscar
        }) tf.setText("");

        idSeleccionado = -1;
        btnGuardar   .setEnabled(true);
        btnActualizar.setEnabled(false);
        btnEliminar  .setEnabled(false);
        cargarTabla();
    }

    private void cargarTabla() {
        mdlPersonas.setRowCount(0);
        ctrl.obtenerTodasLasPersonas().forEach(p -> mdlPersonas.addRow(filaPersona(p)));
    }

    private void cargarReporte() {
        mdlReporte.setRowCount(0);
        ctrl.obtenerReporte().forEach(mdlReporte::addRow);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  UTILIDADES / HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    private Object[] filaPersona(Persona p) {
        return new Object[]{
            p.getIdPersona(), p.getNombre(), p.getApellidos(),
            p.getEdad(), p.getCedula(), safe(p.getEmail()), safe(p.getTelefono())
        };
    }

    private Date parseFecha(String txt) {
        try {
            if (txt != null && !txt.trim().isEmpty()) return SDF.parse(txt.trim());
        } catch (ParseException e) {
            JOptionPane.showMessageDialog(this,
                "Formato de fecha incorrecto. Use DD/MM/AAAA.",
                "Fecha inválida", JOptionPane.WARNING_MESSAGE);
        }
        return null;
    }

    private JButton btn(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        return b;
    }

    private JTextField campo(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return tf;
    }

    private JLabel lbl(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return l;
    }

    private JTable tabla(DefaultTableModel mdl) {
        JTable t = new JTable(mdl);
        t.setRowHeight(23);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(AZUL_OSCURO);
        t.getTableHeader().setForeground(Color.WHITE);
        t.setSelectionBackground(new Color(180, 210, 255));
        t.setGridColor(new Color(210, 220, 235));
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        return t;
    }

    private void ocultarColumna(JTable t, int col) {
        t.getColumnModel().getColumn(col).setMinWidth(0);
        t.getColumnModel().getColumn(col).setMaxWidth(0);
        t.getColumnModel().getColumn(col).setWidth(0);
    }

    private String safe(String s) { return s != null ? s : ""; }

    // ══════════════════════════════════════════════════════════════════════════
    //  MAIN
    // ══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}