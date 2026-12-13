package aplikasiperpustakaan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class KoneksiDB {

    private static final String URL =
            "jdbc:mysql://localhost:3307/db_siperpus?useSSL=false&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Driver MySQL Connector/J tidak ditemukan:\n" + ex.getMessage(),
                    "Error Driver JDBC",
                    JOptionPane.ERROR_MESSAGE
            );
            return null;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Gagal terhubung ke database db_siperpus (port 3307):\n" + ex.getMessage(),
                    "Error Koneksi Database",
                    JOptionPane.ERROR_MESSAGE
            );
            return null;
        }
    }
}