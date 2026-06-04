package com.mycompany.finanzas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class ConexionBD {

    // ─── CONFIGURACIÓN ─────────────────────────────────────────────
    // Cambia estos 3 valores según tu instalación de XAMPP/WAMP
    private static final String HOST     = "jdbc:mysql://localhost:3306/finanzas";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "";   // vacío si usas XAMPP por defecto

    Connection conectar = null;

    public Connection EstablecerConexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conectar = DriverManager.getConnection(HOST, USUARIO, PASSWORD);
            crearTabla();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Error de conexión a MySQL.\n"
              + "Verifica que XAMPP esté corriendo y la BD 'finanzas' exista.\n\n"
              + e.toString());
        }
        return conectar;
    }

    public void CerrarConexion() {
        try {
            if (conectar != null && !conectar.isClosed()) conectar.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cerrar: " + e.toString());
        }
    }

    private void crearTabla() {
        try {
            Statement st = conectar.createStatement();
            st.execute("CREATE TABLE IF NOT EXISTS movimientos ("
                + "id          INT AUTO_INCREMENT PRIMARY KEY,"
                + "descripcion VARCHAR(200) NOT NULL,"
                + "monto       DECIMAL(10,2) NOT NULL,"
                + "tipo        VARCHAR(10) NOT NULL,"
                + "categoria   VARCHAR(50) NOT NULL,"
                + "fecha       DATE NOT NULL"
                + ")");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al crear tabla: " + e.toString());
        }
    }
}
