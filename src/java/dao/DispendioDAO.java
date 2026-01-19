package dao;
//@author T1092713

import conexao.Conexao;
import interfaces.IDespesasPrevistas;
import interfaces.IDispendio;
import models.Item;
import models.Dispendio;
import models.DispendioAudit;
import services.DespesasPrevistasService;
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
import java.util.stream.Collectors;
import models.DespesasPrevistas;
import models.DespesasPrevistasAudit;
import services.ItemService;
import services.PropostaOrcService;
import utilities.DataHoraUtils;
import utilities.HistoricoUtils;

public class DispendioDAO {

    public void updateDispendio(IDispendio dispendio, boolean isAudit) throws SQLException {
        System.out.println("entrei no updateDispendio no dao");
        String tabelaDispendio = isAudit ? "dispendio_audit" : "dispendio";
        String campoFkDespesas = isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas";
        String historicoTabela = "historico_" + tabelaDispendio;

        String selectSql = "SELECT * FROM " + tabelaDispendio + " WHERE id_dispendio = ?";
        String insertHistoricoSql = "INSERT INTO " + historicoTabela + " (id_dispendio, dataHoraUpdate, dataHoraPreenchimento, natureza_despesa, "
                + "situacao_despesa, alcada_despesa, data_deliberacao, indice_previsto, "
                + "janeiro, fevereiro, marco, abril, maio, junho, julho, agosto, setembro, outubro, novembro, dezembro, "
                + "anoReferencia, fkFuncionarioChave, " + campoFkDespesas + ", status_gestor) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String updateSql = "UPDATE " + tabelaDispendio + " SET dataHoraPreenchimento = ?, natureza_despesa = ?, situacao_despesa = ?, "
                + "alcada_despesa = ?, data_deliberacao = ?, indice_previsto = ?, "
                + "janeiro = ?, fevereiro = ?, marco = ?, abril = ?, maio = ?, junho = ?, julho = ?, agosto = ?, setembro = ?, outubro = ?, novembro = ?, dezembro = ?, "
                + "anoReferencia = ?, fkFuncionarioChave = ?, " + campoFkDespesas + " = ?, status_gestor = 0 WHERE id_dispendio = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement selectPst = conn.prepareStatement(selectSql)) {
            selectPst.setInt(1, dispendio.getIdDispendio());
            ResultSet rs = selectPst.executeQuery();

            if (rs.next()) {
                boolean hasChanged = HistoricoUtils.houveAlteracoesDispendio(rs, dispendio, isAudit);
                boolean zerado = HistoricoUtils.todasColunasZeradasDispendio(rs);

                if (hasChanged) {
                    if (!zerado) {
                        try ( PreparedStatement pst = conn.prepareStatement(insertHistoricoSql)) {
                            Timestamp timestamp = Timestamp.from(DataHoraUtils.convertToZonedDateTime(dispendio.getDataHoraPreenchimento()).toInstant());

                            pst.setInt(1, rs.getInt("id_dispendio"));
                            pst.setTimestamp(2, timestamp);
                            pst.setTimestamp(3, rs.getTimestamp("dataHoraPreenchimento"));
                            pst.setString(4, rs.getString("natureza_despesa"));
                            pst.setString(5, rs.getString("situacao_despesa"));
                            pst.setString(6, rs.getString("alcada_despesa"));
                            pst.setDate(7, rs.getDate("data_deliberacao"));
                            pst.setInt(8, rs.getInt("indice_previsto"));
                            pst.setObject(9, rs.getObject("janeiro", Double.class));
                            pst.setObject(10, rs.getObject("fevereiro", Double.class));
                            pst.setObject(11, rs.getObject("marco", Double.class));
                            pst.setObject(12, rs.getObject("abril", Double.class));
                            pst.setObject(13, rs.getObject("maio", Double.class));
                            pst.setObject(14, rs.getObject("junho", Double.class));
                            pst.setObject(15, rs.getObject("julho", Double.class));
                            pst.setObject(16, rs.getObject("agosto", Double.class));
                            pst.setObject(17, rs.getObject("setembro", Double.class));
                            pst.setObject(18, rs.getObject("outubro", Double.class));
                            pst.setObject(19, rs.getObject("novembro", Double.class));
                            pst.setObject(20, rs.getObject("dezembro", Double.class));
                            pst.setInt(21, rs.getInt("anoReferencia"));
                            pst.setString(22, rs.getString("fkFuncionarioChave"));
                            pst.setObject(23, rs.getObject(campoFkDespesas));
                            pst.setInt(24, rs.getInt("status_gestor"));

                            pst.executeUpdate();
                        }
                    }

                    try ( PreparedStatement pst = conn.prepareStatement(updateSql)) {
                        Timestamp timestamp = Timestamp.from(DataHoraUtils.convertToZonedDateTime(dispendio.getDataHoraPreenchimento()).toInstant());

                        pst.setTimestamp(1, timestamp);
                        pst.setString(2, dispendio.getNaturezaDespesa());
                        pst.setString(3, dispendio.getSituacaoDespesa());
                        pst.setString(4, dispendio.getAlcadaDespesa());

                        if (dispendio.getDataDeliberacao() != null) {
                            pst.setDate(5, new java.sql.Date(dispendio.getDataDeliberacao().getTime()));
                        } else {
                            pst.setNull(5, java.sql.Types.DATE);
                        }

                        System.out.println("Valor de indicePrevisto: " + dispendio.getIndicePrevisto());
                        pst.setDouble(6, dispendio.getIndicePrevisto());
                        pst.setObject(7, dispendio.getJaneiro(), java.sql.Types.DOUBLE);
                        pst.setObject(8, dispendio.getFevereiro(), java.sql.Types.DOUBLE);
                        pst.setObject(9, dispendio.getMarco(), java.sql.Types.DOUBLE);
                        pst.setObject(10, dispendio.getAbril(), java.sql.Types.DOUBLE);
                        pst.setObject(11, dispendio.getMaio(), java.sql.Types.DOUBLE);
                        pst.setObject(12, dispendio.getJunho(), java.sql.Types.DOUBLE);
                        pst.setObject(13, dispendio.getJulho(), java.sql.Types.DOUBLE);
                        pst.setObject(14, dispendio.getAgosto(), java.sql.Types.DOUBLE);
                        pst.setObject(15, dispendio.getSetembro(), java.sql.Types.DOUBLE);
                        pst.setObject(16, dispendio.getOutubro(), java.sql.Types.DOUBLE);
                        pst.setObject(17, dispendio.getNovembro(), java.sql.Types.DOUBLE);
                        pst.setObject(18, dispendio.getDezembro(), java.sql.Types.DOUBLE);
                        pst.setInt(19, dispendio.getAnoReferencia());
                        pst.setString(20, dispendio.getFuncionario().getChave());

                        // Aqui ainda precisamos do cast para acessar o ID da despesa prevista
                        int idDespesas = isAudit
                                ? ((DispendioAudit) dispendio).getDespesasPrevistasAudit().getIdDespesasPrevistas()
                                : ((Dispendio) dispendio).getDespesasPrevistas().getIdDespesasPrevistas();

                        pst.setInt(21, idDespesas);
                        pst.setInt(22, dispendio.getIdDispendio());

                        pst.executeUpdate();
                    }
                } else {
                    System.out.println("Não houve alterações.");
                }
            }
        }
    }

    public static void addDispendio(IDispendio dispendio, boolean isAudit) throws SQLException {
        String tabela = isAudit ? "dispendio_audit" : "dispendio";
        String fkDespesas = isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas";

        String sql = "INSERT INTO " + tabela + " (dataHoraPreenchimento, natureza_despesa, situacao_despesa, alcada_despesa, "
                + "data_deliberacao, indice_previsto, janeiro, fevereiro, marco, abril, maio, junho, julho, agosto, "
                + "setembro, outubro, novembro, dezembro, anoReferencia, fkFuncionarioChave, "
                + fkDespesas + ", status_gestor) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            Timestamp timestamp = Timestamp.from(DataHoraUtils.convertToZonedDateTime(dispendio.getDataHoraPreenchimento()).toInstant());

            pst.setTimestamp(1, timestamp);
            pst.setString(2, dispendio.getNaturezaDespesa());
            pst.setString(3, dispendio.getSituacaoDespesa());
            pst.setString(4, dispendio.getAlcadaDespesa());

            if (dispendio.getDataDeliberacao() != null) {
                pst.setDate(5, new java.sql.Date(dispendio.getDataDeliberacao().getTime()));
            } else {
                pst.setNull(5, java.sql.Types.DATE);
            }

            
            pst.setObject(6, dispendio.getIndicePrevisto(), java.sql.Types.INTEGER);
            pst.setObject(7, dispendio.getJaneiro(), java.sql.Types.DOUBLE);
            pst.setObject(8, dispendio.getFevereiro(), java.sql.Types.DOUBLE);
            pst.setObject(9, dispendio.getMarco(), java.sql.Types.DOUBLE);
            pst.setObject(10, dispendio.getAbril(), java.sql.Types.DOUBLE);
            pst.setObject(11, dispendio.getMaio(), java.sql.Types.DOUBLE);
            pst.setObject(12, dispendio.getJunho(), java.sql.Types.DOUBLE);
            pst.setObject(13, dispendio.getJulho(), java.sql.Types.DOUBLE);
            pst.setObject(14, dispendio.getAgosto(), java.sql.Types.DOUBLE);
            pst.setObject(15, dispendio.getSetembro(), java.sql.Types.DOUBLE);
            pst.setObject(16, dispendio.getOutubro(), java.sql.Types.DOUBLE);
            pst.setObject(17, dispendio.getNovembro(), java.sql.Types.DOUBLE);
            pst.setObject(18, dispendio.getDezembro(), java.sql.Types.DOUBLE);
            pst.setInt(19, dispendio.getAnoReferencia());
            pst.setString(20, dispendio.getFuncionario().getChave());

            // Aqui ainda precisamos do cast para acessar o ID da despesa prevista
            int idDespesas = isAudit
                    ? ((DispendioAudit) dispendio).getDespesasPrevistasAudit().getIdDespesasPrevistas()
                    : ((Dispendio) dispendio).getDespesasPrevistas().getIdDespesasPrevistas();

            pst.setObject(21, idDespesas, java.sql.Types.INTEGER);

            pst.executeUpdate();
        }
    }

    //para salvar quando salvar o despesas prevista
    public static void addDispendioComFk(int fkId, boolean isAudit, LocalDateTime dataHoraPreenchimento, String chaveFuncionario) throws SQLException {
        System.out.println("Dao insert ");
        System.out.println("fkId :" + fkId);

        String tabela = isAudit ? "dispendio_audit" : "dispendio";
        String fkDespesas = isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas";

        String sql = "INSERT INTO " + tabela + " (" + fkDespesas + ", anoReferencia, dataHoraPreenchimento, fkFuncionarioChave, status_gestor) VALUES (?, ?, ?, ?, 0)";

        int anoAtual = java.time.LocalDate.now().getYear();
        List<Integer> anos = java.util.Arrays.asList(anoAtual + 1, anoAtual + 2, anoAtual + 3);

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {

            Timestamp timestamp = Timestamp.valueOf(dataHoraPreenchimento);

            for (Integer ano : anos) {
                pst.setInt(1, fkId);
                pst.setInt(2, ano);
                pst.setTimestamp(3, timestamp);
                pst.setString(4, chaveFuncionario);
                pst.addBatch();
            }

            int[] resultados = pst.executeBatch();
            System.out.println("Linhas inseridas: " + resultados.length);
            System.out.println("Anos criados: " + anos);
        }

    }

    //    ta errado pq tem item
//    public List<IDispendio> getDispendioByDependencia(int ano, int dependencia, List<Item> itens, boolean isAudit) throws SQLException {
//        List<IDispendio> dispendios = new ArrayList<>();
//        int anoAtual = LocalDateTime.now().getYear();
//
//        String listaItens = itens.stream()
//                .map(i -> "?")
//                .collect(Collectors.joining(", "));
//
//        String tabela = isAudit ? "dispendio_audit" : "dispendio";
//        String fkDespesas = isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas";
//        String joinTabela = isAudit ? "despesas_previstas_audit" : "despesas_previstas";
//
//        String sql = "SELECT d.id_dispendio, d.natureza_despesa, d.situacao_despesa, d.alcada_despesa, d.data_deliberacao, "
//                + "d.indice_previsto, d.janeiro, d.fevereiro, d.marco, d.abril, d.maio, d.junho, d.julho, d.agosto, "
//                + "d.setembro, d.outubro, d.novembro, d.dezembro, d.anoReferencia, d.dataHoraPreenchimento, "
//                + "d.fkFuncionarioChave, d." + fkDespesas + ", d.status_gestor "
//                + "FROM " + tabela + " d "
//                + "INNER JOIN " + joinTabela + " p ON d." + fkDespesas + " = p.id_despesas_previstas "
//                + "WHERE p.cod_item IN (" + listaItens + ") "
//                + "AND YEAR(d.dataHoraPreenchimento) = ? "
//                + "AND d.anoReferencia = ?";
//
//        try ( Connection conn = Conexao.conectar();  Connection conndb2 = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
//
//            int index = 1;
//            for (Item item : itens) {
//                pst.setInt(index++, item.getIdItem());
//
//            }
//            pst.setInt(index++, anoAtual);
//            pst.setInt(index++, ano);
//
//            try ( ResultSet rs = pst.executeQuery()) {
//                while (rs.next()) {
//                    IDispendio dispendio = isAudit ? new DispendioAudit() : new Dispendio();
//
//                    dispendio.setIdDispendio(rs.getInt("id_dispendio"));
//                    dispendio.setNaturezaDespesa(rs.getString("natureza_despesa"));
//                    dispendio.setSituacaoDespesa(rs.getString("situacao_despesa"));
//                    dispendio.setAlcadaDespesa(rs.getString("alcada_despesa"));
//                    dispendio.setDataDeliberacao(rs.getDate("data_deliberacao"));
//                    dispendio.setIndicePrevisto(rs.getInt("indice_previsto"));
//                    dispendio.setJaneiro(rs.getDouble("janeiro"));
//                    dispendio.setFevereiro(rs.getDouble("fevereiro"));
//                    dispendio.setMarco(rs.getDouble("marco"));
//                    dispendio.setAbril(rs.getDouble("abril"));
//                    dispendio.setMaio(rs.getDouble("maio"));
//                    dispendio.setJunho(rs.getDouble("junho"));
//                    dispendio.setJulho(rs.getDouble("julho"));
//                    dispendio.setAgosto(rs.getDouble("agosto"));
//                    dispendio.setSetembro(rs.getDouble("setembro"));
//                    dispendio.setOutubro(rs.getDouble("outubro"));
//                    dispendio.setNovembro(rs.getDouble("novembro"));
//                    dispendio.setDezembro(rs.getDouble("dezembro"));
//                    dispendio.setAnoReferencia(rs.getInt("anoReferencia"));
//                    dispendio.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
//                    dispendio.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
//                    dispendio.setStatusGestor(rs.getInt("status_gestor"));
//
//                    IDespesasPrevistas despesas = DespesasPrevistasService.obterDespesasPrevistasPorId(rs.getInt(fkDespesas), isAudit);
//
//                    if (dispendio instanceof DispendioAudit) {
//                        ((DispendioAudit) dispendio).setDespesasPrevistas((DespesasPrevistasAudit) despesas);
//                    } else if (dispendio instanceof Dispendio) {
//                        ((Dispendio) dispendio).setDespesasPrevistas((DespesasPrevistas) despesas);
//                    }
//                    System.out.println("dispendio no dao agora " + dispendio);
//                    dispendios.add(dispendio);
//                }
//            }
//        }
//
//        return dispendios;
//    }
    public List<IDispendio> getDispendioByFk(int ano, List<Integer> fkIds, boolean isAudit) throws SQLException {
        List<IDispendio> dispendios = new ArrayList<>();

        if (fkIds == null || fkIds.isEmpty()) {
            return dispendios; // retorna lista vazia sem consultar o banco
        }

        String listaFk = fkIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(", "));

        String tabela = isAudit ? "dispendio_audit" : "dispendio";
        String fkDespesas = isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas";
        String joinTabela = isAudit ? "despesas_previstas_audit" : "despesas_previstas";

        // Ajuste: removido filtro YEAR(dataHoraPreenchimento)
        String sql = "SELECT d.id_dispendio, d.natureza_despesa, d.situacao_despesa, d.alcada_despesa, d.data_deliberacao, "
                + "d.indice_previsto, d.janeiro, d.fevereiro, d.marco, d.abril, d.maio, d.junho, d.julho, d.agosto, "
                + "d.setembro, d.outubro, d.novembro, d.dezembro, d.anoReferencia, d.dataHoraPreenchimento, "
                + "d.fkFuncionarioChave, d." + fkDespesas + ", d.status_gestor "
                + "FROM " + tabela + " d "
                + "INNER JOIN " + joinTabela + " p ON d." + fkDespesas + " = p.id_despesas_previstas "
                + "WHERE d." + fkDespesas + " IN (" + listaFk + ") "
                + "AND d.anoReferencia = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {

            int index = 1;
            for (Integer fkId : fkIds) {
                pst.setInt(index++, fkId);
            }
            pst.setInt(index++, ano); // apenas anoReferencia

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    IDispendio dispendio = isAudit ? new DispendioAudit() : new Dispendio();

                    dispendio.setIdDispendio(rs.getInt("id_dispendio"));
                    dispendio.setNaturezaDespesa(rs.getString("natureza_despesa"));
                    dispendio.setSituacaoDespesa(rs.getString("situacao_despesa"));
                    dispendio.setAlcadaDespesa(rs.getString("alcada_despesa"));
                    dispendio.setDataDeliberacao(rs.getDate("data_deliberacao"));
                    dispendio.setIndicePrevisto(rs.getDouble("indice_previsto"));
                    dispendio.setJaneiro(rs.getDouble("janeiro"));
                    dispendio.setFevereiro(rs.getDouble("fevereiro"));
                    dispendio.setMarco(rs.getDouble("marco"));
                    dispendio.setAbril(rs.getDouble("abril"));
                    dispendio.setMaio(rs.getDouble("maio"));
                    dispendio.setJunho(rs.getDouble("junho"));
                    dispendio.setJulho(rs.getDouble("julho"));
                    dispendio.setAgosto(rs.getDouble("agosto"));
                    dispendio.setSetembro(rs.getDouble("setembro"));
                    dispendio.setOutubro(rs.getDouble("outubro"));
                    dispendio.setNovembro(rs.getDouble("novembro"));
                    dispendio.setDezembro(rs.getDouble("dezembro"));
                    dispendio.setAnoReferencia(rs.getInt("anoReferencia"));
                    dispendio.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    dispendio.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    dispendio.setStatusGestor(rs.getInt("status_gestor"));

                    IDespesasPrevistas despesas = DespesasPrevistasService.obterDespesasPrevistasPorId(rs.getInt(fkDespesas), isAudit);

                    if (dispendio instanceof DispendioAudit) {
                        ((DispendioAudit) dispendio).setDespesasPrevistas((DespesasPrevistasAudit) despesas);
                    } else {
                        ((Dispendio) dispendio).setDespesasPrevistas((DespesasPrevistas) despesas);
                    }

                    dispendios.add(dispendio);
                }
            }
        }

        return dispendios;
    }

    public List<IDispendio> getAllDispendio(int ano, boolean isAudit) throws SQLException {
        List<IDispendio> listaDispendios = new ArrayList<>();
        int anoAtual = LocalDateTime.now().getYear();

        String tabela = isAudit ? "dispendio_audit" : "dispendio";
        String fkDespesas = isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas";

        String sql = "SELECT * FROM " + tabela + " WHERE YEAR(dataHoraPreenchimento) = ? AND anoReferencia = ?";

        try (
                 Connection conn = Conexao.conectar();  Connection conndb2 = Conexao.conectarDB2();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, anoAtual);
            pst.setInt(2, ano);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    IDispendio dispendio = isAudit ? new DispendioAudit() : new Dispendio();

                    // Campos comuns
                    dispendio.setIdDispendio(rs.getInt("id_dispendio"));
                    dispendio.setNaturezaDespesa(rs.getString("natureza_despesa"));
                    dispendio.setSituacaoDespesa(rs.getString("situacao_despesa"));
                    dispendio.setAlcadaDespesa(rs.getString("alcada_despesa"));
                    dispendio.setDataDeliberacao(rs.getDate("data_deliberacao"));
                    dispendio.setIndicePrevisto(rs.getDouble("indice_previsto"));
                    dispendio.setJaneiro(rs.getDouble("janeiro"));
                    dispendio.setFevereiro(rs.getDouble("fevereiro"));
                    dispendio.setMarco(rs.getDouble("marco"));
                    dispendio.setAbril(rs.getDouble("abril"));
                    dispendio.setMaio(rs.getDouble("maio"));
                    dispendio.setJunho(rs.getDouble("junho"));
                    dispendio.setJulho(rs.getDouble("julho"));
                    dispendio.setAgosto(rs.getDouble("agosto"));
                    dispendio.setSetembro(rs.getDouble("setembro"));
                    dispendio.setOutubro(rs.getDouble("outubro"));
                    dispendio.setNovembro(rs.getDouble("novembro"));
                    dispendio.setDezembro(rs.getDouble("dezembro"));
                    dispendio.setAnoReferencia(rs.getInt("anoReferencia"));
                    dispendio.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    dispendio.setStatusGestor(rs.getInt("status_gestor"));
                    dispendio.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    // dispendio.setItem(ItemService.obterItemPorId(conn, conndb2, rs.getInt("cod_item"))); // descomente se necessário

                    // Despesas previstas
                    IDespesasPrevistas despesas = DespesasPrevistasService.obterDespesasPrevistasPorId(rs.getInt(fkDespesas), isAudit);

                    if (dispendio instanceof DispendioAudit) {
                        ((DispendioAudit) dispendio).setDespesasPrevistas((DespesasPrevistasAudit) despesas);
                    } else {
                        ((Dispendio) dispendio).setDespesasPrevistas((DespesasPrevistas) despesas);
                    }

                    listaDispendios.add(dispendio);
                }
            }
        }

        return listaDispendios;
    }

    public static void deletarDispendioPorFkDespesas(int fkDespesas, boolean isAudit) throws SQLException {
        String tabela = isAudit ? "dispendio_audit" : "dispendio";
        String fkDespesasColuna = isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas";

        String sql = "DELETE FROM " + tabela + " WHERE " + fkDespesasColuna + " = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, fkDespesas);
            pst.executeUpdate();
        }
    }

//    conferir onde chama esse metodo e ver se ta tudo certo
    public void validacaoStatusGestor(List<Integer> fkIds, boolean isAudit) {
        System.out.println("Entrando no método validacaoStatusGestorPorFk");

        if (fkIds == null || fkIds.isEmpty()) {
            return;
        }

        String listaFk = fkIds.stream()
                .map(id -> "?")
                .collect(Collectors.joining(", "));

        int anoAtual = LocalDateTime.now().getYear();

        String tabelaDispendio = isAudit ? "dispendio_audit" : "dispendio";
        String campoFkDespesas = isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas";

        String sql = "UPDATE " + tabelaDispendio + " SET status_gestor = 1 "
                + "WHERE " + campoFkDespesas + " IN (" + listaFk + ") "
                + "AND YEAR(dataHoraPreenchimento) = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {

            int index = 1;
            for (Integer fkId : fkIds) {
                pst.setInt(index++, fkId);
            }
            pst.setInt(index, anoAtual);

            int rowsUpdated = pst.executeUpdate();
            System.out.println("Linhas atualizadas: " + rowsUpdated);

        } catch (SQLException ex) {
            Logger.getLogger(DespesasPrevistasDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

//    public List<IDispendio> verificarStatusEnvio(List<IDispendio> dispendios, boolean isAudit) {
//        if (dispendios == null) {
//            return new ArrayList<>();
//        }
//
//        int anoAtual = LocalDateTime.now().getYear();
//
//        for (IDispendio dispendio : dispendios) {
//            System.out.println("dispendio:" + dispendio);
//            int anoDispendio = dispendio.getDataHoraPreenchimento().getYear();
//            dispendio.setStatusEnvio(anoDispendio == anoAtual ? 1 : 0);
//        }
//
//        return dispendios;
//    }
    public List<IDispendio> verificarStatusEnvio(List<IDispendio> dispendios, boolean isAudit) {
        if (dispendios == null) {
            return new ArrayList<>();
        }

        int anoAtual = LocalDateTime.now().getYear();

        for (IDispendio dispendio : dispendios) {
//            System.out.println("Verificando dispendio ID: " + dispendio.getIdDispendio());

            LocalDateTime dataHora = dispendio.getDataHoraPreenchimento();
            if (dataHora == null) {
                System.out.println("⚠️  Dispendio com ID " + dispendio.getIdDispendio() + " está com dataHoraPreenchimento nula!");
                dispendio.setStatusEnvio(0); // ou algum valor padrão
                continue;
            }

            int anoDispendio = dataHora.getYear();
            dispendio.setStatusEnvio(anoDispendio == anoAtual ? 1 : 0);
        }

        return dispendios;
    }

}
