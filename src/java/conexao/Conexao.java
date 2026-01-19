package conexao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Conexao {

    public static Connection conectar() throws SQLException {
        Connection conn = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection("jdbc:mysql://root:moonwalker@172.16.12.213:3306/db_despesas_teste4?sslMode=disabled&useOldAliasMetadataBehavior=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=America/Sao_Paulo");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }

    public static Connection conectarDB2() throws SQLException {
        Connection conn = null;
        try {
            Class.forName("com.ibm.db2.jcc.DB2Driver");

            String url = "jdbc:db2://gwdb2.bb.com.br:50100/BDB2P04";
            String user = "DB2I03F8";
            String password = "18905850";

            conn = DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }

    public static void fecharConexao(Connection conn, PreparedStatement pst, ResultSet rs) {
        if (pst != null) {
            try {
                pst.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (rs != null) {
            try {
                rs.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void fecharPst(PreparedStatement pst) {
        if (pst != null) {
            try {
                pst.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}