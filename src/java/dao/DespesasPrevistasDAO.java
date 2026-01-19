package dao;
//@author T1092713

import java.sql.Statement;
import conexao.Conexao;
import interfaces.IDespesasPrevistas;
import models.Item;
import services.FuncionarioService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import models.DespesasPrevistas;
import models.DespesasPrevistasAudit;
import services.ItemService;
import utilities.DataHoraUtils;
import utilities.HistoricoUtils;

public class DespesasPrevistasDAO {

    public void updateDespesasPrevistas(IDespesasPrevistas despesas, boolean isAudit) throws SQLException {

        String tabela = isAudit ? "despesas_previstas_audit" : "despesas_previstas";
        String historicoTabela = "historico_" + tabela;
        String selectSql = "SELECT * FROM " + tabela + " WHERE id_despesas_previstas = ?";
        String insertHistoricoSql = "INSERT INTO " + historicoTabela + " (id_despesas_previstas, dataHoraUpdate, dataHoraPreenchimento, evento_rubrica, cod_item, num_contrato_nota, descricao_contrato, data_vencimento, observacao, mes_previsto, fkFuncionarioChave, status_gestor) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String updateSql = "UPDATE " + tabela + " SET dataHoraPreenchimento = ?, evento_rubrica = ?, cod_item = ?, num_contrato_nota = ?, descricao_contrato = ?, data_vencimento = ?, observacao = ?, mes_previsto = ?, fkFuncionarioChave = ?, status_gestor = 0 WHERE id_despesas_previstas = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement selectPst = conn.prepareStatement(selectSql)) {

            selectPst.setInt(1, despesas.getIdDespesasPrevistas());
            ResultSet rs = selectPst.executeQuery();

            if (rs.next()) {
                boolean hasChanged = HistoricoUtils.houveAlteracoesDespesasPrevistas(rs, despesas, isAudit);
                boolean zerado = HistoricoUtils.todasColunasZeradasDespesasPrevistas(despesas);

                System.out.println("hasChanged: " + hasChanged);
                System.out.println("zerado: " + zerado);

                System.out.println("Verificando alterações para o item:");
                System.out.println("item: " + despesas.getItem().getIdItem());

                if (hasChanged) {
                    if (!zerado) {
                        // ✅ Insere histórico antes da atualização
                        try ( PreparedStatement pst = conn.prepareStatement(insertHistoricoSql)) {
                            Timestamp timestampUpdate = Timestamp.from(ZonedDateTime.now().toInstant());

                            pst.setInt(1, rs.getInt("id_despesas_previstas"));
                            pst.setTimestamp(2, timestampUpdate);
                            pst.setTimestamp(3, rs.getTimestamp("dataHoraPreenchimento"));
                            pst.setString(4, rs.getString("evento_rubrica"));
                            pst.setInt(5, rs.getInt("cod_item"));
                            pst.setString(6, rs.getString("num_contrato_nota"));
                            pst.setString(7, rs.getString("descricao_contrato"));
                            pst.setDate(8, rs.getDate("data_vencimento"));
                            pst.setString(9, rs.getString("observacao"));
                            pst.setInt(10, rs.getInt("mes_previsto"));
                            pst.setString(11, rs.getString("fkFuncionarioChave"));
                            pst.setInt(12, rs.getInt("status_gestor"));

                            pst.executeUpdate();
                        }
                    }

                    // ✅ Atualiza apenas se houve alteração
                    try ( PreparedStatement pst = conn.prepareStatement(updateSql)) {
                        Timestamp timestampUpdate = Timestamp.from(ZonedDateTime.now().toInstant());

                        pst.setTimestamp(1, timestampUpdate);
                        pst.setString(2, despesas.getEventoRubrica());
                        pst.setInt(3, (despesas.getItem() != null && despesas.getItem().getIdItem() != null) ? despesas.getItem().getIdItem() : 0);
                        pst.setString(4, despesas.getNumContratoNota());
                        pst.setString(5, despesas.getDescricaoContrato());

                        // ✅ Tratamento seguro para data vencimento
                        if (despesas.getDataVencimento() != null) {
                            pst.setDate(6, new java.sql.Date(despesas.getDataVencimento().getTime()));
                        } else {
                            pst.setNull(6, java.sql.Types.DATE);
                        }

                        pst.setString(7, despesas.getObservacao());
                        pst.setInt(8, despesas.getMesPrevisto() != null ? despesas.getMesPrevisto() : 0);
                        pst.setString(9, (despesas.getFuncionario() != null) ? despesas.getFuncionario().getChave() : null);
                        pst.setInt(10, despesas.getIdDespesasPrevistas());

                        pst.executeUpdate();
                    }
                } else {
                    System.out.println("Não houve alterações.");
                }
            }
        } catch (Exception e) {
            System.err.println("Erro antes do segundo println: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void addDespesasPrevistas(IDespesasPrevistas despesas, boolean isAudit) throws SQLException {
        System.out.println("salvar no dao");
        String tabela = isAudit ? "despesas_previstas_audit" : "despesas_previstas";

        String sql = "INSERT INTO " + tabela + " (evento_rubrica, cod_item, num_contrato_nota, descricao_contrato, "
                + "data_vencimento, observacao, mes_previsto, dataHoraPreenchimento, fkFuncionarioChave, status_gestor) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, despesas.getEventoRubrica());
            pst.setInt(2, despesas.getItem().getIdItem());
            pst.setString(3, despesas.getNumContratoNota());
            pst.setString(4, despesas.getDescricaoContrato());
            pst.setObject(5, despesas.getDataVencimento(), java.sql.Types.DATE);
            pst.setString(6, despesas.getObservacao());
            pst.setInt(7, despesas.getMesPrevisto());

            Timestamp timestamp = Timestamp.from(DataHoraUtils.convertToZonedDateTime(despesas.getDataHoraPreenchimento()).toInstant());
            pst.setTimestamp(8, timestamp);

            pst.setString(9, despesas.getFuncionario().getChave());

            // Executa o insert
            pst.executeUpdate();

            // Recupera o ID gerado
            try ( ResultSet rs = pst.getGeneratedKeys()) {
                if (rs.next()) {
                    int idGerado = rs.getInt(1);
                    despesas.setIdDespesasPrevistas(idGerado); // Atualiza o objeto
                    System.out.println("ID gerado: " + idGerado);
                }
            }
        }
    }

    public List<IDespesasPrevistas> getDespesasPrevistasByDependencia(int dependencia, List<Item> itens, boolean isAudit) throws SQLException {
        List<IDespesasPrevistas> despesasprev = new ArrayList<>();
        int anoAtual = LocalDateTime.now().getYear();

        String tabela = isAudit ? "despesas_previstas_audit" : "despesas_previstas";
        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));

        // ✅ Query ajustada para pegar todos os registros do ano atual
        String sql = "SELECT t.id_despesas_previstas, t.evento_rubrica, t.cod_item, t.num_contrato_nota, t.descricao_contrato, "
                + "t.data_vencimento, t.observacao, t.mes_previsto, t.dataHoraPreenchimento, t.fkFuncionarioChave, t.status_gestor "
                + "FROM " + tabela + " t "
                + "WHERE t.cod_item IN (" + listaItens + ") "
                + "AND YEAR(t.dataHoraPreenchimento) = ?"; // Filtra pelo ano atual

        try ( Connection conn = Conexao.conectar();  Connection conndb2 = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {

            int index = 1;
            for (Item item : itens) {
                pst.setInt(index++, item.getIdItem());
            }
            pst.setInt(index, anoAtual); // Ano atual no último parâmetro

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {

                    System.out.println(
                            "[DB] id=" + rs.getInt("id_despesas_previstas")
                            + ", eventoRubrica=" + rs.getString("evento_rubrica")
                            + ", codItem=" + rs.getInt("cod_item")
                            + ", numContratoNota=" + rs.getString("num_contrato_nota")
                            + ", descricaoContrato=" + rs.getString("descricao_contrato")
                            + ", dataVencimento=" + rs.getDate("data_vencimento")
                            + ", observacao=" + rs.getString("observacao")
                            + ", mesPrevisto=" + rs.getInt("mes_previsto")
                            + ", dataHoraPreenchimento=" + rs.getTimestamp("dataHoraPreenchimento")
                            + ", fkFuncionarioChave=" + rs.getString("fkFuncionarioChave")
                            + ", statusGestor=" + rs.getInt("status_gestor")
                    );

                    LocalDateTime dataPreenchimento = rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime();

                    IDespesasPrevistas despesa = isAudit ? new DespesasPrevistasAudit() : new DespesasPrevistas();
                    despesa.setIdDespesasPrevistas(rs.getInt("id_despesas_previstas"));
                    despesa.setEventoRubrica(rs.getString("evento_rubrica"));

                    Item itemEncontrado = ItemService.obterItemPorIdPropOrc(conn, conndb2, rs.getInt("cod_item"));
                    System.out.println("Item retornado para cod_item=" + rs.getInt("cod_item") + ": " + itemEncontrado);

                    despesa.setItem(itemEncontrado);

                    despesa.setNumContratoNota(rs.getString("num_contrato_nota"));
                    despesa.setDescricaoContrato(rs.getString("descricao_contrato"));
                    despesa.setDataVencimento(rs.getDate("data_vencimento"));
                    despesa.setObservacao(rs.getString("observacao"));
                    despesa.setMesPrevisto(rs.getInt("mes_previsto"));
                    despesa.setDataHoraPreenchimento(dataPreenchimento);
                    despesa.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    despesa.setStatusGestor(rs.getInt("status_gestor"));
                    System.out.println("despesa:      " + despesa);

                    despesasprev.add(despesa);
                }
            }
        }

        return despesasprev;

    }

    public List<IDespesasPrevistas> getAllDespesasPrevistas(boolean isAudit) throws SQLException {
        List<IDespesasPrevistas> listaDespesas = new ArrayList<>();
        int anoAtual = LocalDateTime.now().getYear();
        String tabela = isAudit ? "despesas_previstas_audit" : "despesas_previstas";

        // ✅ Query para pegar todos os registros do ano atual
        String sql = "SELECT p.id_despesas_previstas, p.evento_rubrica, p.cod_item, p.num_contrato_nota, p.descricao_contrato, "
                + "p.data_vencimento, p.observacao, p.mes_previsto, p.dataHoraPreenchimento, p.fkFuncionarioChave, p.status_gestor "
                + "FROM " + tabela + " p "
                + "WHERE YEAR(p.dataHoraPreenchimento) = ? "
                + "ORDER BY p.dataHoraPreenchimento DESC"; // opcional: ordena por mais recente

        try ( Connection conn = Conexao.conectar();  Connection conndb2 = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, anoAtual);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime dataPreenchimento = rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime();

                    IDespesasPrevistas despesa = isAudit ? new DespesasPrevistasAudit() : new DespesasPrevistas();
                    despesa.setIdDespesasPrevistas(rs.getInt("id_despesas_previstas"));
                    despesa.setEventoRubrica(rs.getString("evento_rubrica"));
                    despesa.setItem(ItemService.obterItemPorIdPropOrc(conn, conndb2, rs.getInt("cod_item")));
                    despesa.setNumContratoNota(rs.getString("num_contrato_nota"));
                    despesa.setDescricaoContrato(rs.getString("descricao_contrato"));
                    despesa.setDataVencimento(rs.getDate("data_vencimento"));
                    despesa.setObservacao(rs.getString("observacao"));
                    despesa.setMesPrevisto(rs.getInt("mes_previsto"));
                    despesa.setDataHoraPreenchimento(dataPreenchimento);
                    despesa.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    despesa.setStatusGestor(rs.getInt("status_gestor"));
                    System.out.println("despesa daoooo" + despesa);

                    listaDespesas.add(despesa);
                }
            }
        }

        return listaDespesas;
    }

    public static void deletarDespesasPrevistasPorId(int idDespesasPrevistas, boolean isAudit) throws SQLException {
        String tabela = isAudit ? "despesas_previstas_audit" : "despesas_previstas";

        String sql = "DELETE FROM " + tabela + " WHERE id_despesas_previstas = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, idDespesasPrevistas);
            pst.executeUpdate();
        }
    }

    public void validacaoStatusGestorDespesasPrevistas(List<Item> itens, boolean isAudit) {
        System.out.println("Entrando no método validacaoStatusGestorDespesasPrevistas");

        if (itens == null || itens.isEmpty()) {
            return;
        }

        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));

        int anoAtual = LocalDateTime.now().getYear();
        String tabelaDespesas = isAudit ? "despesas_previstas_audit" : "despesas_previstas";

        String sql = "UPDATE " + tabelaDespesas + " SET status_gestor = 1 "
                + "WHERE cod_item IN (" + listaItens + ") "
                + "AND YEAR(dataHoraPreenchimento) = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {

            int index = 1;
            for (Item item : itens) {
                pst.setInt(index++, item.getIdItem());
            }

            pst.setInt(index, anoAtual);
            pst.executeUpdate();

        } catch (SQLException ex) {
            Logger.getLogger(DespesasPrevistasDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<IDespesasPrevistas> verificarStatusEnvioDespesas(List<IDespesasPrevistas> despesas, boolean isAudit) {
        if (despesas == null) {
            return new ArrayList<>();
        }

        int anoAtual = LocalDateTime.now().getYear();

        for (IDespesasPrevistas d : despesas) {
            d.setStatusEnvio(d.getDataHoraPreenchimento().getYear() == anoAtual ? 1 : 0);
        }

        return despesas;
    }

//nao flexivel
//    public DespesasPrevistas getDespesasPrevistasById(Connection conn, int id) {
//        PreparedStatement pst = null;
//        ResultSet rs = null;
//        DespesasPrevistas despesas = null;
//
//        String sql = "SELECT id_despesas_previstas, evento_rubrica, cod_item, num_contrato_nota, descricao_contrato, "
//                + "data_vencimento, observacao, mes_previsto, dataHoraPreenchimento, fkFuncionarioChave, status_gestor "
//                + "FROM despesas_previstas WHERE id_despesas_previstas = ?";
//
//        try {
//            conn = Conexao.conectar();
//            pst = conn.prepareStatement(sql);
//            pst.setInt(1, id);
//            rs = pst.executeQuery();
//
//            if (rs.next()) {
//                despesas = new DespesasPrevistas();
//                despesas.setIdDespesasPrevistas(rs.getInt("id_despesas_previstas"));
//                despesas.setEventoRubrica(rs.getString("evento_rubrica"));
//                despesas.setItem(ItemService.obterItemPorId(conn, null, rs.getInt("cod_item")));
//                despesas.setNumContratoNota(rs.getString("num_contrato_nota"));
//                despesas.setDescricaoContrato(rs.getString("descricao_contrato"));
//                despesas.setDataVencimento(rs.getDate("data_vencimento"));
//                despesas.setObservacao(rs.getString("observacao"));
//                despesas.setMesPrevisto(rs.getInt("mes_previsto"));
//                despesas.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
//                despesas.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
//                despesas.setStatusGestor(rs.getInt("status_gestor"));
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        } finally {
//            Conexao.fecharConexao(conn, pst, rs);
//        }
//
//        return despesas;
//    }

//flexivel com interface
    public IDespesasPrevistas getDespesasPrevistasById(int id, boolean isAudit) {
        PreparedStatement pst = null;
        ResultSet rs = null;
        IDespesasPrevistas despesas = null;
        Connection conn = null;

        String tabela = isAudit ? "despesas_previstas_audit" : "despesas_previstas";

        String sql = "SELECT id_despesas_previstas, evento_rubrica, cod_item, num_contrato_nota, descricao_contrato, "
                + "data_vencimento, observacao, mes_previsto, dataHoraPreenchimento, fkFuncionarioChave, status_gestor "
                + "FROM " + tabela + " WHERE id_despesas_previstas = ?";

        try {
            conn = Conexao.conectar();
            pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            rs = pst.executeQuery();

            if (rs.next()) {
                despesas = isAudit ? new DespesasPrevistasAudit() : new DespesasPrevistas();

                despesas.setIdDespesasPrevistas(rs.getInt("id_despesas_previstas"));
                despesas.setEventoRubrica(rs.getString("evento_rubrica"));
                despesas.setItem(ItemService.obterItemPorIdPropOrc(conn, null, rs.getInt("cod_item")));
                despesas.setNumContratoNota(rs.getString("num_contrato_nota"));
                despesas.setDescricaoContrato(rs.getString("descricao_contrato"));
                despesas.setDataVencimento(rs.getDate("data_vencimento"));
                despesas.setObservacao(rs.getString("observacao"));
                despesas.setMesPrevisto(rs.getInt("mes_previsto"));
                despesas.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                despesas.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                despesas.setStatusGestor(rs.getInt("status_gestor"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(conn, pst, rs);
        }

        return despesas;
    }
}
