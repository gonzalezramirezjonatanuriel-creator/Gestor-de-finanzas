package com.mycompany.finanzas;

import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CMovimiento {

    // ─── AGREGAR ────────────────────────────────────────────────────
    public void AgregarMovimiento(JTextField descripcion,
                                   JTextField monto,
                                   JComboBox<String> tipo,
                                   JComboBox<String> categoria,
                                   JTextField fecha) {

        if (descripcion.getText().trim().isEmpty() || monto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Completa descripción y monto");
            return;
        }

        ConexionBD bd = new ConexionBD();
        String sql = "INSERT INTO movimientos (descripcion, monto, tipo, categoria, fecha) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try {
            PreparedStatement ps = bd.EstablecerConexion().prepareStatement(sql);
            ps.setString(1, descripcion.getText().trim());
            ps.setDouble(2, Double.parseDouble(monto.getText().trim().replace(",", ".")));
            ps.setString(3, tipo.getSelectedItem().toString());
            ps.setString(4, categoria.getSelectedItem().toString());
            ps.setString(5, fecha.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Movimiento guardado ✓");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al guardar: " + e.toString());
        } finally {
            bd.CerrarConexion();
        }
    }

    // ─── MOSTRAR FILTRADO POR MES ────────────────────────────────────
    public void MostrarPorMes(JTable tabla, String anio, String mes) {

        ConexionBD bd = new ConexionBD();
        DefaultTableModel modelo = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        modelo.addColumn("ID");
        modelo.addColumn("Descripción");
        modelo.addColumn("Monto");
        modelo.addColumn("Tipo");
        modelo.addColumn("Categoría");
        modelo.addColumn("Fecha");
        tabla.setModel(modelo);

        // MySQL usa DATE_FORMAT para filtrar año-mes
        String sql = "SELECT * FROM movimientos "
                   + "WHERE DATE_FORMAT(fecha, '%Y-%m') = ? "
                   + "ORDER BY fecha DESC";
        try {
            PreparedStatement ps = bd.EstablecerConexion().prepareStatement(sql);
            ps.setString(1, anio + "-" + mes);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("descripcion"),
                    String.format("$%.2f", rs.getDouble("monto")),
                    rs.getString("tipo"),
                    rs.getString("categoria"),
                    rs.getString("fecha")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al mostrar: " + e.toString());
        } finally {
            bd.CerrarConexion();
        }
    }

    // ─── ELIMINAR ────────────────────────────────────────────────────
    public void EliminarMovimiento(JTextField id) {
        if (id.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Selecciona un movimiento de la tabla");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(null, "¿Eliminar este movimiento?",
                        "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        ConexionBD bd = new ConexionBD();
        try {
            PreparedStatement ps = bd.EstablecerConexion()
                .prepareStatement("DELETE FROM movimientos WHERE id = ?");
            ps.setInt(1, Integer.parseInt(id.getText().trim()));
            ps.executeUpdate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar: " + e.toString());
        } finally {
            bd.CerrarConexion();
        }
    }

    // ─── RESUMEN: ingresos, gastos, balance ──────────────────────────
    public double[] calcularResumen(String anio, String mes) {
        double ingresos = 0, gastos = 0;
        ConexionBD bd = new ConexionBD();
        String sql = "SELECT tipo, SUM(monto) as total FROM movimientos "
                   + "WHERE DATE_FORMAT(fecha, '%Y-%m') = ? GROUP BY tipo";
        try {
            PreparedStatement ps = bd.EstablecerConexion().prepareStatement(sql);
            ps.setString(1, anio + "-" + mes);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                if ("ingreso".equals(rs.getString("tipo"))) ingresos = rs.getDouble("total");
                else                                         gastos   = rs.getDouble("total");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error en resumen: " + e.toString());
        } finally {
            bd.CerrarConexion();
        }
        return new double[]{ ingresos, gastos, ingresos - gastos };
    }

    // ─── RESUMEN POR CATEGORÍA ────────────────────────────────────────
    public void MostrarResumenCategorias(JTable tabla, String anio, String mes) {
        ConexionBD bd = new ConexionBD();
        DefaultTableModel modelo = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        modelo.addColumn("Categoría");
        modelo.addColumn("Total gastado");
        tabla.setModel(modelo);

        String sql = "SELECT categoria, SUM(monto) as total FROM movimientos "
                   + "WHERE tipo = 'gasto' AND DATE_FORMAT(fecha, '%Y-%m') = ? "
                   + "GROUP BY categoria ORDER BY total DESC";
        try {
            PreparedStatement ps = bd.EstablecerConexion().prepareStatement(sql);
            ps.setString(1, anio + "-" + mes);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getString("categoria"),
                    String.format("$%.2f", rs.getDouble("total"))
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error categorías: " + e.toString());
        } finally {
            bd.CerrarConexion();
        }
    }

    // ─── SELECCIONAR FILA → LLENAR CAMPOS ────────────────────────────
    public void seleccionarFila(JTable tabla, JTextField id,
                                 JTextField descripcion, JTextField monto,
                                 JComboBox<String> tipo, JComboBox<String> categoria,
                                 JTextField fecha) {
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            id.setText(tabla.getValueAt(fila, 0).toString());
            descripcion.setText(tabla.getValueAt(fila, 1).toString());
            monto.setText(tabla.getValueAt(fila, 2).toString().replace("$", ""));
            tipo.setSelectedItem(tabla.getValueAt(fila, 3).toString());
            categoria.setSelectedItem(tabla.getValueAt(fila, 4).toString());
            fecha.setText(tabla.getValueAt(fila, 5).toString());
        }
    }

    // ─── LIMPIAR CAMPOS ───────────────────────────────────────────────
    public void limpiarCampos(JTextField id, JTextField descripcion,
                               JTextField monto, JTextField fecha) {
        id.setText("");
        descripcion.setText("");
        monto.setText("");
        fecha.setText("");
    }
}
