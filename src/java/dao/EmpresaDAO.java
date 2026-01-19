package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.util.ArrayList;

import java.util.List;
import models.Empresa;

public class EmpresaDAO {

    public List<Empresa> getAllEmpresas() {
        List<Empresa> empresas = new ArrayList<>();
        String sql = "SELECT * FROM empresas";
        try (Connection conn = Conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql); ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                while (rs.next()) {
                    Empresa empresa = new Empresa();
                    empresa.setItemUpe(rs.getString("item_upe"));
                    empresa.setIor(rs.getInt("ior"));
                    empresa.setPrefixo(rs.getInt("prefixo"));
                    empresa.setNomeEmpresa(rs.getString("nome_empresa"));
                    empresa.setTipo(rs.getString("tipo"));
                    empresa.setCodVisao(rs.getInt("cod_visao"));
                    empresa.setNomeVisao(rs.getString("nome_visao"));

                    empresas.add(empresa);
                }

            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return empresas;
    }

    public Empresa getEmpresaByItemUpe(Connection conn, String itemUpe) {
        boolean verificaConexao = false;
        try {    
            if (conn == null || conn.isClosed()) {
                verificaConexao = true;
                conn = Conexao.conectar();
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }   
        Empresa empresa = new Empresa();
        String sql = "SELECT * FROM empresas WHERE item_upe = ?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, itemUpe);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    empresa = new Empresa();
                    empresa.setItemUpe(rs.getString("item_upe"));
                    empresa.setIor(rs.getInt("ior"));
                    empresa.setPrefixo(rs.getInt("prefixo"));
                    empresa.setNomeEmpresa(rs.getString("nome_empresa"));
                    empresa.setTipo(rs.getString("tipo"));
                    empresa.setCodVisao(rs.getInt("cod_visao"));
                    empresa.setNomeVisao(rs.getString("nome_visao"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        finally {
            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return empresa;
    }

    public List<Empresa> getEmpresasByCodVisao(int codVisao) {
        List<Empresa> empresas = new ArrayList<>();
        String sql = "SELECT * FROM empresas WHERE cod_visao = ?";
        try (Connection conn = Conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, codVisao);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Empresa empresa = new Empresa();
                    empresa.setItemUpe(rs.getString("item_upe"));
                    empresa.setIor(rs.getInt("ior"));
                    empresa.setPrefixo(rs.getInt("prefixo"));
                    empresa.setNomeEmpresa(rs.getString("nome_empresa"));
                    empresa.setTipo(rs.getString("tipo"));
                    empresa.setCodVisao(rs.getInt("cod_visao"));
                    empresa.setNomeVisao(rs.getString("nome_visao"));
                    empresas.add(empresa);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return empresas;
    }

}
