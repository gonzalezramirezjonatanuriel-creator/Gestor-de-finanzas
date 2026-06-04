package com.mycompany.finanzas;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class VistaFinanzas extends JFrame {

    CMovimiento ctrl = new CMovimiento();

    private String mesActual;
    private String anioActual;

    // Paleta de colores (dark theme)
    static final Color BG_MAIN       = new Color(15, 17, 23);
    static final Color BG_PANEL      = new Color(22, 27, 38);
    static final Color BG_CARD       = new Color(30, 37, 52);
    static final Color BG_INPUT      = new Color(38, 46, 64);
    static final Color ACCENT_GREEN  = new Color(52, 211, 153);
    static final Color ACCENT_RED    = new Color(251, 113, 133);
    static final Color ACCENT_BLUE   = new Color(96, 165, 250);
    static final Color ACCENT_PURPLE = new Color(167, 139, 250);
    static final Color TEXT_PRIMARY  = new Color(241, 245, 249);
    static final Color TEXT_SECONDARY= new Color(148, 163, 184);
    static final Color BORDER_COLOR  = new Color(51, 65, 85);

    // Componentes
    private JTextField txtId, txtDescripcion, txtMonto, txtFecha, txtAnio;
    private JComboBox<String> cmbTipo, cmbCategoria, cmbMes;
    private JTable tblMovimientos, tblCategorias;
    private JLabel lblIngresos, lblGastos, lblBalance;
    private JLabel lblStatusBar;
    private JPanel pnlStatus;

    public VistaFinanzas() {
        initComponents();
        setTitle("💰  Finanzas Personales");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        LocalDate hoy = LocalDate.now();
        anioActual = String.valueOf(hoy.getYear());
        mesActual  = String.format("%02d", hoy.getMonthValue());

        txtFecha.setText(hoy.toString());
        txtAnio.setText(anioActual);
        cmbMes.setSelectedIndex(hoy.getMonthValue() - 1);

        actualizarVista();
        pack();
        setMinimumSize(new Dimension(1100, 700));
        setSize(1200, 740);
    }

    private void actualizarVista() {
        ctrl.MostrarPorMes(tblMovimientos, anioActual, mesActual);
        aplicarRendererTablaMovimientos();
        ctrl.MostrarResumenCategorias(tblCategorias, anioActual, mesActual);
        aplicarRendererTablaCategorias();

        double[] r = ctrl.calcularResumen(anioActual, mesActual);
        lblIngresos.setText(formatMonto(r[0]));
        lblGastos.setText(formatMonto(r[1]));
        lblBalance.setText(formatMonto(r[2]));
        lblBalance.setForeground(r[2] >= 0 ? ACCENT_GREEN : ACCENT_RED);

        // Mes actual en el status bar
        String[] meses = {"Enero","Febrero","Marzo","Abril","Mayo","Junio",
                          "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"};
        int idx = Integer.parseInt(mesActual) - 1;
        setStatus("Mostrando: " + meses[idx] + " " + anioActual
                + "   ·   " + tblMovimientos.getRowCount() + " movimientos");
    }

    private String formatMonto(double v) {
        return String.format("$%,.2f", v);
    }

    private void setStatus(String msg) {
        lblStatusBar.setText("  " + msg);
    }

    // ─────────────────────────────────────────────────────────
    //  RENDERERS
    // ─────────────────────────────────────────────────────────
    private void aplicarRendererTablaMovimientos() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setForeground(TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                if (sel) {
                    setBackground(new Color(51, 65, 85));
                } else {
                    Object tipo = t.getValueAt(row, 3);
                    setBackground("ingreso".equals(tipo)
                        ? new Color(26, 46, 38)
                        : new Color(46, 26, 32));
                }

                // Columna Tipo: badge colorido
                if (col == 3) {
                    String tipo = v != null ? v.toString() : "";
                    setText(tipo.equals("ingreso") ? "▲ ingreso" : "▼ gasto");
                    setForeground(tipo.equals("ingreso") ? ACCENT_GREEN : ACCENT_RED);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (col == 2) {
                    // Monto alineado a la derecha
                    setHorizontalAlignment(RIGHT);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    setHorizontalAlignment(LEFT);
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
                return this;
            }
        };
        for (int i = 0; i < tblMovimientos.getColumnCount(); i++)
            tblMovimientos.getColumnModel().getColumn(i).setCellRenderer(r);

        // Anchos de columna
        int[] widths = {50, 220, 110, 90, 130, 100};
        for (int i = 0; i < widths.length && i < tblMovimientos.getColumnCount(); i++)
            tblMovimientos.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Header
        JTableHeader header = tblMovimientos.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(v != null ? v.toString() : "");
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setForeground(TEXT_SECONDARY);
                lbl.setBackground(BG_PANEL);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)));
                return lbl;
            }
        });
    }

    private void aplicarRendererTablaCategorias() {
        // Obtener el total para calcular porcentajes
        double totalGastos = 0;
        for (int i = 0; i < tblCategorias.getRowCount(); i++) {
            String val = tblCategorias.getValueAt(i, 1).toString().replace("$","").replace(",","");
            try { totalGastos += Double.parseDouble(val); } catch (Exception e) {}
        }
        final double total = totalGastos;

        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                if (col == 0) {
                    // Categoria con icono
                    JLabel lbl = new JLabel(getCatIcon(v != null ? v.toString() : "") + "  " + v);
                    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    lbl.setForeground(TEXT_PRIMARY);
                    lbl.setBackground(sel ? new Color(51,65,85) : BG_PANEL);
                    lbl.setOpaque(true);
                    lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 4));
                    return lbl;
                } else {
                    // Barra de progreso embebida
                    String rawVal = v != null ? v.toString().replace("$","").replace(",","") : "0";
                    double monto = 0;
                    try { monto = Double.parseDouble(rawVal); } catch (Exception e) {}
                    double pct = total > 0 ? monto / total : 0;

                    JPanel panel = new JPanel(new BorderLayout(6, 0)) {
                        @Override protected void paintComponent(Graphics g) {
                            super.paintComponent(g);
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            int barW = (int)((getWidth() - 80) * pct);
                            int barH = 6;
                            int barY = (getHeight() - barH) / 2 + 6;
                            // Track
                            g2.setColor(BORDER_COLOR);
                            g2.fillRoundRect(4, barY, getWidth() - 84, barH, barH, barH);
                            // Fill
                            if (barW > 0) {
                                g2.setColor(ACCENT_RED);
                                g2.fillRoundRect(4, barY, barW, barH, barH, barH);
                            }
                            g2.dispose();
                        }
                    };
                    panel.setOpaque(true);
                    panel.setBackground(sel ? new Color(51,65,85) : BG_PANEL);

                    JLabel amtLbl = new JLabel(v != null ? v.toString() : "");
                    amtLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    amtLbl.setForeground(ACCENT_RED);
                    amtLbl.setHorizontalAlignment(SwingConstants.RIGHT);
                    amtLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
                    panel.add(amtLbl, BorderLayout.EAST);
                    panel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
                    return panel;
                }
            }
        };
        for (int i = 0; i < tblCategorias.getColumnCount(); i++)
            tblCategorias.getColumnModel().getColumn(i).setCellRenderer(r);

        // Header categorías
        tblCategorias.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(v != null ? v.toString() : "");
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setForeground(TEXT_SECONDARY);
                lbl.setBackground(BG_PANEL);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_COLOR),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
                return lbl;
            }
        });
    }

    private String getCatIcon(String cat) {
        return switch (cat.toLowerCase()) {
            case "alimentación" -> "🍽";
            case "transporte"   -> "🚌";
            case "salud"        -> "💊";
            case "entretenimiento" -> "🎬";
            case "educación"    -> "📚";
            case "ropa"         -> "👕";
            case "servicios"    -> "💡";
            case "salario"      -> "💼";
            case "freelance"    -> "💻";
            default             -> "📌";
        };
    }

    // ─────────────────────────────────────────────────────────
    //  HELPERS DE UI
    // ─────────────────────────────────────────────────────────
    private JTextField makeField() {
        JTextField f = new JTextField();
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TEXT_PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JComboBox<String> makeCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setBackground(BG_INPUT);
        c.setForeground(TEXT_PRIMARY);
        return c;
    }

    private JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);

        // Hover effect
        Color hover = bg.brighter();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    private JPanel makeCard(String icon, String title, JLabel valueLabel) {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.anchor = GridBagConstraints.WEST;

        JLabel iconLbl = new JLabel(icon + "  " + title);
        iconLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        iconLbl.setForeground(TEXT_SECONDARY);
        card.add(iconLbl, gc);

        gc.gridy = 1; gc.insets = new Insets(4, 0, 0, 0);
        card.add(valueLabel, gc);
        return card;
    }

    private JLabel makeSectionHeader(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(0, 0, 8, 0)));
        return lbl;
    }

    // ─────────────────────────────────────────────────────────
    //  INIT COMPONENTS
    // ─────────────────────────────────────────────────────────
    private void initComponents() {

        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout());

        // ── HEADER ────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)));

        JLabel titleLbl = new JLabel("💰  Gestor de Finanzas Personales");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLbl.setForeground(TEXT_PRIMARY);
        header.add(titleLbl, BorderLayout.WEST);

        JLabel subtitleLbl = new JLabel("MySQL · Java Swing  ");
        subtitleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLbl.setForeground(TEXT_SECONDARY);
        header.add(subtitleLbl, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── SIDEBAR (formulario) ──────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_PANEL);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR),
            BorderFactory.createEmptyBorder(20, 18, 20, 18)));
        sidebar.setPreferredSize(new Dimension(300, 0));

        // — Sección: Nuevo movimiento —
        sidebar.add(makeSectionHeader("NUEVO MOVIMIENTO"));
        sidebar.add(Box.createVerticalStrut(12));

        // Fields
        txtId          = makeField(); txtId.setEditable(false);
        txtDescripcion = makeField();
        txtMonto       = makeField();
        txtFecha       = makeField();
        txtAnio        = makeField();

        cmbTipo      = makeCombo(new String[]{"gasto", "ingreso"});
        cmbCategoria = makeCombo(new String[]{
            "Alimentación","Transporte","Salud","Entretenimiento",
            "Educación","Ropa","Servicios","Salario","Freelance","Otro"});
        cmbMes = makeCombo(new String[]{
            "01 - Enero","02 - Febrero","03 - Marzo","04 - Abril",
            "05 - Mayo","06 - Junio","07 - Julio","08 - Agosto",
            "09 - Septiembre","10 - Octubre","11 - Noviembre","12 - Diciembre"});

        String[][] formRows = {
            {"ID (auto)", null},
            {"Descripción", null},
            {"Monto", null},
            {"Tipo", null},
            {"Categoría", null},
            {"Fecha", null}
        };
        JComponent[] formFields = {txtId, txtDescripcion, txtMonto, cmbTipo, cmbCategoria, txtFecha};

        for (int i = 0; i < formFields.length; i++) {
            JLabel lbl = new JLabel(formRows[i][0]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lbl.setForeground(TEXT_SECONDARY);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(lbl);
            sidebar.add(Box.createVerticalStrut(3));
            formFields[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            formFields[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            sidebar.add(formFields[i]);
            sidebar.add(Box.createVerticalStrut(10));
        }

        // Botones acción
        JButton btnGuardar  = makeBtn("  ✓  Guardar", new Color(16, 185, 129));
        JButton btnEliminar = makeBtn("  ✗  Eliminar", new Color(239, 68, 68));
        JButton btnLimpiar  = makeBtn("  ↺  Limpiar", new Color(71, 85, 105));

        JPanel pBtns = new JPanel(new GridLayout(1, 3, 6, 0));
        pBtns.setOpaque(false);
        pBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        pBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
        pBtns.add(btnGuardar); pBtns.add(btnEliminar); pBtns.add(btnLimpiar);
        sidebar.add(pBtns);
        sidebar.add(Box.createVerticalStrut(24));

        // — Sección: Filtrar —
        sidebar.add(makeSectionHeader("FILTRAR POR PERÍODO"));
        sidebar.add(Box.createVerticalStrut(12));

        JLabel lblAnioLbl = new JLabel("Año");
        lblAnioLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAnioLbl.setForeground(TEXT_SECONDARY);
        lblAnioLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblAnioLbl);
        sidebar.add(Box.createVerticalStrut(3));
        txtAnio.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtAnio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        sidebar.add(txtAnio);
        sidebar.add(Box.createVerticalStrut(10));

        JLabel lblMesLbl = new JLabel("Mes");
        lblMesLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblMesLbl.setForeground(TEXT_SECONDARY);
        lblMesLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblMesLbl);
        sidebar.add(Box.createVerticalStrut(3));
        cmbMes.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbMes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        sidebar.add(cmbMes);
        sidebar.add(Box.createVerticalStrut(10));

        JButton btnFiltrar = makeBtn("🔍  Aplicar filtro", new Color(59, 130, 246));
        btnFiltrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnFiltrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        sidebar.add(btnFiltrar);
        sidebar.add(Box.createVerticalStrut(24));

        // — Tarjetas de resumen —
        sidebar.add(makeSectionHeader("RESUMEN DEL MES"));
        sidebar.add(Box.createVerticalStrut(12));

        lblIngresos = new JLabel("$0.00");
        lblGastos   = new JLabel("$0.00");
        lblBalance  = new JLabel("$0.00");
        for (JLabel l : new JLabel[]{lblIngresos, lblGastos, lblBalance})
            l.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblIngresos.setForeground(ACCENT_GREEN);
        lblGastos.setForeground(ACCENT_RED);
        lblBalance.setForeground(TEXT_PRIMARY);

        JPanel cardI = makeCard("↑", "Ingresos", lblIngresos);
        JPanel cardG = makeCard("↓", "Gastos", lblGastos);
        JPanel cardB = makeCard("◈", "Balance", lblBalance);

        for (JPanel card : new JPanel[]{cardI, cardG, cardB}) {
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
            sidebar.add(card);
            sidebar.add(Box.createVerticalStrut(8));
        }

        add(sidebar, BorderLayout.WEST);

        // ── PANEL CENTRAL (tablas) ────────────────────────────
        JPanel centro = new JPanel(new BorderLayout(0, 0));
        centro.setBackground(BG_MAIN);
        centro.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));

        // Tabla movimientos
        tblMovimientos = new JTable();
        tblMovimientos.setBackground(BG_PANEL);
        tblMovimientos.setForeground(TEXT_PRIMARY);
        tblMovimientos.setSelectionBackground(new Color(51, 65, 85));
        tblMovimientos.setRowHeight(34);
        tblMovimientos.setGridColor(BORDER_COLOR);
        tblMovimientos.setShowHorizontalLines(true);
        tblMovimientos.setShowVerticalLines(false);
        tblMovimientos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblMovimientos.setFillsViewportHeight(true);
        tblMovimientos.setIntercellSpacing(new Dimension(0, 1));

        JScrollPane scrollMov = new JScrollPane(tblMovimientos);
        scrollMov.setBackground(BG_PANEL);
        scrollMov.getViewport().setBackground(BG_PANEL);
        scrollMov.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        JLabel lblMovTitulo = new JLabel("📋  Movimientos del mes");
        lblMovTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblMovTitulo.setForeground(TEXT_PRIMARY);
        lblMovTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel topMov = new JPanel(new BorderLayout());
        topMov.setOpaque(false);
        topMov.add(lblMovTitulo, BorderLayout.WEST);

        centro.add(topMov, BorderLayout.NORTH);
        centro.add(scrollMov, BorderLayout.CENTER);

        // Tabla categorías (sur)
        tblCategorias = new JTable();
        tblCategorias.setBackground(BG_PANEL);
        tblCategorias.setForeground(TEXT_PRIMARY);
        tblCategorias.setSelectionBackground(new Color(51, 65, 85));
        tblCategorias.setRowHeight(32);
        tblCategorias.setGridColor(BORDER_COLOR);
        tblCategorias.setShowHorizontalLines(true);
        tblCategorias.setShowVerticalLines(false);
        tblCategorias.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblCategorias.setFillsViewportHeight(true);

        JScrollPane scrollCat = new JScrollPane(tblCategorias);
        scrollCat.setBackground(BG_PANEL);
        scrollCat.getViewport().setBackground(BG_PANEL);
        scrollCat.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollCat.setPreferredSize(new Dimension(0, 165));

        JLabel lblCatTitulo = new JLabel("💸  Gastos por categoría");
        lblCatTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCatTitulo.setForeground(TEXT_PRIMARY);
        lblCatTitulo.setBorder(BorderFactory.createEmptyBorder(14, 0, 8, 0));

        JPanel surPanel = new JPanel(new BorderLayout());
        surPanel.setOpaque(false);
        surPanel.add(lblCatTitulo, BorderLayout.NORTH);
        surPanel.add(scrollCat, BorderLayout.CENTER);
        centro.add(surPanel, BorderLayout.SOUTH);

        add(centro, BorderLayout.CENTER);

        // ── STATUS BAR ─────────────────────────────────────────
        pnlStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlStatus.setBackground(BG_PANEL);
        pnlStatus.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR));
        lblStatusBar = new JLabel("  Listo");
        lblStatusBar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatusBar.setForeground(TEXT_SECONDARY);
        lblStatusBar.setBorder(BorderFactory.createEmptyBorder(5, 4, 5, 4));
        pnlStatus.add(lblStatusBar);
        add(pnlStatus, BorderLayout.SOUTH);

        // ── ACCIONES ──────────────────────────────────────────
        btnGuardar.addActionListener(e -> {
            ctrl.AgregarMovimiento(txtDescripcion, txtMonto, cmbTipo, cmbCategoria, txtFecha);
            ctrl.limpiarCampos(txtId, txtDescripcion, txtMonto, txtFecha);
            txtFecha.setText(LocalDate.now().toString());
            actualizarVista();
        });

        btnEliminar.addActionListener(e -> {
            ctrl.EliminarMovimiento(txtId);
            ctrl.limpiarCampos(txtId, txtDescripcion, txtMonto, txtFecha);
            actualizarVista();
        });

        btnLimpiar.addActionListener(e -> {
            ctrl.limpiarCampos(txtId, txtDescripcion, txtMonto, txtFecha);
            txtFecha.setText(LocalDate.now().toString());
            setStatus("Formulario limpiado");
        });

        btnFiltrar.addActionListener(e -> {
            anioActual = txtAnio.getText().trim();
            mesActual  = cmbMes.getSelectedItem().toString().substring(0, 2);
            actualizarVista();
        });

        tblMovimientos.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                ctrl.seleccionarFila(tblMovimientos, txtId, txtDescripcion,
                                     txtMonto, cmbTipo, cmbCategoria, txtFecha);
                setStatus("Movimiento seleccionado · ID " + txtId.getText());
            }
        });
    }
}
