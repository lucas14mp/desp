package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import models.Dependencia;
import models.Funcionario;
import java.util.logging.Level;
import java.util.logging.Logger;
import services.DependenciaService;

public class FuncionarioDAO {

    public void addFuncionario(Funcionario funcionario) {
        String sql = "INSERT INTO funcionario (chave, uor_equipe, nome, fkDependencia_prefixo, nome_guerra, uor_dependencia, cargo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, funcionario.getChave());
            pst.setInt(2, funcionario.getUorEquipe());
            pst.setString(3, funcionario.getNome());
            pst.setInt(4, funcionario.getDependencia().getPrefixo());
            pst.setString(5, funcionario.getNomeGuerra());
            pst.setInt(6, funcionario.getUorDependencia());
            pst.setString(7, funcionario.getCargo());
            pst.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(FuncionarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public Funcionario getFuncionarioByChave(Connection conn, String chave) {
        
        boolean verificaConexao = false;
        try {    
            if (conn == null || conn.isClosed()) {
                verificaConexao = true;
                conn = Conexao.conectar();
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }   
        
        String sql = "SELECT * FROM funcionario WHERE chave = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, chave);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Funcionario funcionario = new Funcionario();
                    funcionario.setChave(rs.getString("chave"));
                    funcionario.setUorEquipe(rs.getInt("uor_equipe"));
                    funcionario.setNome(rs.getString("nome"));
                    Dependencia dependencia = DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("fkDependencia_prefixo"));
                    funcionario.setDependencia(dependencia);
                    funcionario.setNomeGuerra(rs.getString("nome_guerra"));
                    funcionario.setUorDependencia(rs.getInt("uor_dependencia"));
                    funcionario.setCargo(rs.getString("cargo"));
                    return funcionario;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(FuncionarioDAO.class.getName()).log(Level.SEVERE, null, ex);
        }finally {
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

    public boolean funcionarioExiste(String chave) {
        String sql = "SELECT * FROM funcionario WHERE chave = ?";
        try (Connection conn = Conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, chave);
            try (ResultSet rs = pst.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

}
