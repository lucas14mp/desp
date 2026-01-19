/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import interfaces.IPremissa;
import conexao.Conexao;
import services.FuncionarioService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import models.Premissa;
import models.PremissaAudit;
import services.DependenciaService;
import utilities.DataHoraUtils;
import utilities.HistoricoUtils;

public class PremissaDAO {

    public void updatePremissa(IPremissa premissa, boolean isAudit) throws SQLException {
        System.out.println("entrei no updatePremissa no DAO");

        String tabelaPremissa = isAudit ? "premissas_audit" : "premissas";
        String historicoTabela = isAudit ? "historico_premissas_audit" : "historico_premissas";

        String selectSql = "SELECT * FROM " + tabelaPremissa + " WHERE idPremissa = ?";

        String insertHistoricoSql = "INSERT INTO " + historicoTabela
                + " (id_premissas, dataHoraUpdate, dataHoraPreenchimento, premissa, chave_funcionario, status_gestor, dependencia) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String updateSql = "UPDATE " + tabelaPremissa
                + " SET dataHoraPreenchimento = ?, premissa = ?, fkFuncionarioChave = ?, fkDependencia_prefixo = ?, status_gestor = 0 "
                + "WHERE idPremissa = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement selectPst = conn.prepareStatement(selectSql)) {

            selectPst.setInt(1, premissa.getIdPremissa());
            ResultSet rs = selectPst.executeQuery();

            if (rs.next()) {
                boolean hasChanged = HistoricoUtils.houveAlteracoesPremissa(rs, premissa, isAudit);
                boolean zerado = HistoricoUtils.todasColunasZeradasPremissa(rs);

                if (hasChanged) {
                    if (!zerado) { // ✅ Só insere histórico se não estiver zerado
                        try ( PreparedStatement pst = conn.prepareStatement(insertHistoricoSql)) {
                            Timestamp timestampUpdate = new Timestamp(System.currentTimeMillis());

                            pst.setInt(1, rs.getInt("idPremissa"));
                            pst.setTimestamp(2, timestampUpdate);
                            pst.setTimestamp(3, rs.getTimestamp("dataHoraPreenchimento"));
                            pst.setString(4, rs.getString("premissa"));
                            pst.setString(5, rs.getString("fkFuncionarioChave"));
                            pst.setInt(6, rs.getInt("status_gestor"));
                            pst.setInt(7, rs.getInt("fkDependencia_prefixo"));

                            pst.executeUpdate();
                        }
                    }

                    // Atualiza registro principal
                    try ( PreparedStatement pst = conn.prepareStatement(updateSql)) {
                        Timestamp timestampPreenchimento = Timestamp.from(
                                DataHoraUtils.convertToZonedDateTime(premissa.getDataHoraPreenchimento()).toInstant()
                        );

                        pst.setTimestamp(1, timestampPreenchimento);
                        pst.setString(2, premissa.getPremissa());
                        pst.setString(3, premissa.getFuncionario().getChave());
                        pst.setInt(4, premissa.getDependencia().getPrefixo());
                        pst.setInt(5, premissa.getIdPremissa());

                        pst.executeUpdate();
                    }
                } else {
                    System.out.println("Não houve alterações.");
                }
            }
        }

    }

    public static void addPremissa(IPremissa premissa, boolean isAudit) throws SQLException {
        System.out.println("salvar premissa no DAO");
        String tabela = isAudit ? "premissas_audit" : "premissas";

        String sql = "INSERT INTO " + tabela + " (dataHoraPreenchimento, premissa, fkFuncionarioChave, fkDependencia_prefixo, status_gestor) "
                + "VALUES (?, ?, ?, ?, 0)";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {

            // Converte LocalDateTime para Timestamp
            Timestamp timestamp = Timestamp.from(
                    DataHoraUtils.convertToZonedDateTime(premissa.getDataHoraPreenchimento()).toInstant()
            );
            pst.setTimestamp(1, timestamp);

            pst.setString(2, premissa.getPremissa());
            pst.setString(3, premissa.getFuncionario().getChave());
            pst.setInt(4, premissa.getDependencia().getPrefixo());

            // Executa o insert
            pst.executeUpdate();

            System.out.println("Premissa inserida com sucesso na tabela: " + tabela);
        }

    }

    public IPremissa getPremissaByDependencia(int dependencia, boolean isAudit) throws SQLException {
        IPremissa premissa = null;
        int anoAtual = LocalDateTime.now().getYear();

        String tabela = isAudit ? "premissas_audit" : "premissas";

        String sql = "SELECT t.idPremissa, t.dataHoraPreenchimento, t.premissa, t.fkFuncionarioChave, "
                + "t.fkDependencia_prefixo, t.status_gestor "
                + "FROM " + tabela + " t "
                + "WHERE t.fkDependencia_prefixo = ? "
                + "AND YEAR(t.dataHoraPreenchimento) = ?";

        try ( Connection conn = Conexao.conectar();  Connection conndb2 = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, dependencia);
            pst.setInt(2, anoAtual);

            try ( ResultSet rs = pst.executeQuery()) {
                if (rs.next()) { // ✅ Apenas um registro
                    LocalDateTime dataPreenchimento = rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime();

                    premissa = isAudit ? new PremissaAudit() : new Premissa();
                    premissa.setIdPremissa(rs.getInt("idPremissa"));
                    premissa.setDataHoraPreenchimento(dataPreenchimento);
                    premissa.setPremissa(rs.getString("premissa"));
                    premissa.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    premissa.setDependencia(DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("fkDependencia_prefixo")));
                    premissa.setStatusGestor(rs.getInt("status_gestor"));
                }
            }
        }

        return premissa; // ✅ Retorna um único objeto ou null se não encontrar
    }

    public List<IPremissa> getAllPremissas(boolean isAudit) throws SQLException {
        List<IPremissa> premissas = new ArrayList<>();
        int anoAtual = LocalDateTime.now().getYear();

        String tabela = isAudit ? "premissas_audit" : "premissas";

        // ✅ Query para buscar todas as premissas do ano atual (independente da dependência)
        String sql = "SELECT t.idPremissa, t.dataHoraPreenchimento, t.premissa, t.fkFuncionarioChave, "
                + "t.fkDependencia_prefixo, t.status_gestor "
                + "FROM " + tabela + " t "
                + "WHERE YEAR(t.dataHoraPreenchimento) = ?";

        try ( Connection conn = Conexao.conectar();  Connection conndb2 = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, anoAtual);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime dataPreenchimento = rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime();

                    IPremissa premissa = isAudit ? new PremissaAudit() : new Premissa();
                    premissa.setIdPremissa(rs.getInt("idPremissa"));
                    premissa.setDataHoraPreenchimento(dataPreenchimento);
                    premissa.setPremissa(rs.getString("premissa"));
                    premissa.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    premissa.setDependencia(DependenciaService.obterDependenciaPeloPrefixo(conn, rs.getInt("fkDependencia_prefixo")));
                    premissa.setStatusGestor(rs.getInt("status_gestor"));

                    premissas.add(premissa);
                }
            }
        }

        return premissas;
    }

    public void validacaoStatusGestor(int dependencia, boolean isAudit) {
        System.out.println("Entrando no método validacaoStatusGestorPremissas");

        int anoAtual = LocalDateTime.now().getYear();
        String tabelaPremissas = isAudit ? "premissas_audit" : "premissas";

        String sql = "UPDATE " + tabelaPremissas + " SET status_gestor = 1 "
                + "WHERE fkDependencia_prefixo = ? "
                + "AND YEAR(dataHoraPreenchimento) = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, dependencia);
            pst.setInt(2, anoAtual);

            int linhasAfetadas = pst.executeUpdate();
            System.out.println("Linhas atualizadas: " + linhasAfetadas);

        } catch (SQLException ex) {
            Logger.getLogger(PremissaDAO.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

}
