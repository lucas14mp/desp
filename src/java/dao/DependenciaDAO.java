package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import models.Dependencia;

public class DependenciaDAO {

    public Dependencia getDependenciaByPrefixo(Connection conn, int prefixo) throws SQLException {
        boolean verificaConexao = false;

        try {
            if (conn == null || conn.isClosed()) {
                verificaConexao = true;
                conn = Conexao.conectar();
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }

        String sql = "SELECT * FROM dependencia WHERE prefixo = ?";
        try ( PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, prefixo);
            try ( ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Dependencia dependencia = new Dependencia();
                    dependencia.setPrefixo(prefixo);
                    dependencia.setNomeDependencia(rs.getString("nomeDependencia"));
                    return dependencia;
                }
            }
        } finally {
            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return null;
    }

    public List<Dependencia> getTodasDependencias() throws SQLException {
        List<Dependencia> dependencias = new ArrayList<>();

        String sql = "SELECT * FROM Dependencia";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql);  ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Dependencia dependencia = new Dependencia();
                dependencia.setPrefixo(rs.getInt("prefixo"));
                dependencia.setNomeDependencia(rs.getString("nomeDependencia"));
                // Adicione outros campos se necessário
                dependencias.add(dependencia);
            }
        }

        return dependencias;
    }
}
