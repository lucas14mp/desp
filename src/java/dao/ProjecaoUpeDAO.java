package dao;

import java.sql.Connection;
import conexao.Conexao;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import models.ProjecaoUpe;
import services.FuncionarioService;
import utilities.DataHoraUtils;

public class ProjecaoUpeDAO {

    public void updateProjecaoUpe(ProjecaoUpe projecaoUpe, String visao) throws SQLException {
        String tabela = "projecao_upe_" + visao;
        String tabelaHistorico = "historico_projecao_upe_" + visao;

        String selectSql = "SELECT * FROM " + tabela + " WHERE idProjecao = ?";

        String insertHistoricoSql = "INSERT INTO " + tabelaHistorico + " (idprojecao, "
                + "dataHoraUpdate, dataHoraPreenchimento, janeiro, fevereiro, marco, abril, "
                + "maio, junho, julho, agosto, setembro, outubro, novembro, dezembro, item_upe, "
                + "fkFuncionarioChave, justificativa, anoItem, status_gestor) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String updateSql = "UPDATE " + tabela + " SET dataHoraPreenchimento = ?, janeiro = ?, fevereiro = ?, marco = ?, abril = ?, "
                + "maio = ?, junho = ?, julho = ?, agosto = ?, setembro = ?, outubro = ?, novembro = ?, dezembro = ?, "
                + "fkFuncionarioChave = ?, justificativa = ? WHERE idProjecao = ?";

        try ( Connection conn = Conexao.conectar()) {
            // pst pegando os valores que estao salvos no banco
            try ( PreparedStatement selectPst = conn.prepareStatement(selectSql)) {
                selectPst.setInt(1, projecaoUpe.getIdProjecao());
                ResultSet rs = selectPst.executeQuery();
                if (rs.next()) {
                    // compara os valores da projecao que esta no banco com a que recebeu como parametro
                    boolean hasChanged = false;
                    // |= é um operador que atribui a hasChanged o resultado da comparacao |
                    hasChanged |= !Objects.equals(rs.getObject("janeiro", Double.class), projecaoUpe.getJaneiro());
                    hasChanged |= !Objects.equals(rs.getObject("fevereiro", Double.class), projecaoUpe.getFevereiro());
                    hasChanged |= !Objects.equals(rs.getObject("marco", Double.class), projecaoUpe.getMarco());
                    hasChanged |= !Objects.equals(rs.getObject("abril", Double.class), projecaoUpe.getAbril());
                    hasChanged |= !Objects.equals(rs.getObject("maio", Double.class), projecaoUpe.getMaio());
                    hasChanged |= !Objects.equals(rs.getObject("junho", Double.class), projecaoUpe.getJunho());
                    hasChanged |= !Objects.equals(rs.getObject("julho", Double.class), projecaoUpe.getJulho());
                    hasChanged |= !Objects.equals(rs.getObject("agosto", Double.class), projecaoUpe.getAgosto());
                    hasChanged |= !Objects.equals(rs.getObject("setembro", Double.class), projecaoUpe.getSetembro());
                    hasChanged |= !Objects.equals(rs.getObject("outubro", Double.class), projecaoUpe.getOutubro());
                    hasChanged |= !Objects.equals(rs.getObject("novembro", Double.class), projecaoUpe.getNovembro());
                    hasChanged |= !Objects.equals(rs.getObject("dezembro", Double.class), projecaoUpe.getDezembro());
                    hasChanged |= !rs.getString("justificativa").equals(projecaoUpe.getJustificativa());
                    hasChanged |= !rs.getString("fkFuncionarioChave").equals(projecaoUpe.getFuncionario().getChave());

                    boolean todosMesesZerados = true;
                    //todosMesesZerados &= projecao.getJaneiro() == 0.0; ta comparando pra ver se todos os meses sao 0
                    todosMesesZerados &= (rs.getObject("janeiro", Double.class) == null || rs.getObject("janeiro", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("fevereiro", Double.class) == null || rs.getObject("fevereiro", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("marco", Double.class) == null || rs.getObject("marco", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("abril", Double.class) == null || rs.getObject("abril", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("maio", Double.class) == null || rs.getObject("maio", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("junho", Double.class) == null || rs.getObject("junho", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("julho", Double.class) == null || rs.getObject("julho", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("agosto", Double.class) == null || rs.getObject("agosto", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("setembro", Double.class) == null || rs.getObject("setembro", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("outubro", Double.class) == null || rs.getObject("outubro", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("novembro", Double.class) == null || rs.getObject("novembro", Double.class) == 0);
                    todosMesesZerados &= (rs.getObject("dezembro", Double.class) == null || rs.getObject("dezembro", Double.class) == 0);

                    if (hasChanged && !todosMesesZerados) {
                        // se o hasChange for true(algum valor é diferente)
                        // se o todosMesesZerados for true(algum valor é diferente de zero)se nao so faz update
                        // pst pegando a string para fazer o insert na tabela de historico
                        try ( PreparedStatement insertHistoricoPst = conn.prepareStatement(insertHistoricoSql)) {
                            ZonedDateTime zonedDateTime = DataHoraUtils.convertToZonedDateTime(projecaoUpe.getDataHoraPreenchimento());
                            Timestamp timestamp = Timestamp.from(zonedDateTime.toInstant());

                            insertHistoricoPst.setInt(1, rs.getInt("idprojecao"));
                            insertHistoricoPst.setTimestamp(2, timestamp);//datahoraUpdate
                            insertHistoricoPst.setTimestamp(3, rs.getTimestamp("dataHoraPreenchimento"));
                            insertHistoricoPst.setDouble(4, rs.getDouble("janeiro"));
                            insertHistoricoPst.setDouble(5, rs.getDouble("fevereiro"));
                            insertHistoricoPst.setDouble(6, rs.getDouble("marco"));
                            insertHistoricoPst.setDouble(7, rs.getDouble("abril"));
                            insertHistoricoPst.setDouble(8, rs.getDouble("maio"));
                            insertHistoricoPst.setDouble(9, rs.getDouble("junho"));
                            insertHistoricoPst.setDouble(10, rs.getDouble("julho"));
                            insertHistoricoPst.setDouble(11, rs.getDouble("agosto"));
                            insertHistoricoPst.setDouble(12, rs.getDouble("setembro"));
                            insertHistoricoPst.setDouble(13, rs.getDouble("outubro"));
                            insertHistoricoPst.setDouble(14, rs.getDouble("novembro"));
                            insertHistoricoPst.setDouble(15, rs.getDouble("dezembro"));
                            insertHistoricoPst.setString(16, rs.getString("item_upe"));
                            insertHistoricoPst.setString(17, rs.getString("fkFuncionarioChave"));
                            insertHistoricoPst.setString(18, rs.getString("justificativa"));
                            insertHistoricoPst.setInt(19, rs.getInt("anoItem"));
                            insertHistoricoPst.setInt(20, rs.getInt("status_gestor"));
                            insertHistoricoPst.executeUpdate();
                        }

                        // pst pegando a string para fazer o update na tabela de projecao
                        try ( PreparedStatement updatePst = conn.prepareStatement(updateSql)) {
                            ZonedDateTime zonedDateTime = DataHoraUtils.convertToZonedDateTime(projecaoUpe.getDataHoraPreenchimento());
                            Timestamp timestamp = Timestamp.from(zonedDateTime.toInstant());
                            updatePst.setTimestamp(1, timestamp);
                            updatePst.setObject(2, projecaoUpe.getJaneiro(), java.sql.Types.DOUBLE);
                            updatePst.setObject(3, projecaoUpe.getFevereiro(), java.sql.Types.DOUBLE);
                            updatePst.setObject(4, projecaoUpe.getMarco(), java.sql.Types.DOUBLE);
                            updatePst.setObject(5, projecaoUpe.getAbril(), java.sql.Types.DOUBLE);
                            updatePst.setObject(6, projecaoUpe.getMaio(), java.sql.Types.DOUBLE);
                            updatePst.setObject(7, projecaoUpe.getJunho(), java.sql.Types.DOUBLE);
                            updatePst.setObject(8, projecaoUpe.getJulho(), java.sql.Types.DOUBLE);
                            updatePst.setObject(9, projecaoUpe.getAgosto(), java.sql.Types.DOUBLE);
                            updatePst.setObject(10, projecaoUpe.getSetembro(), java.sql.Types.DOUBLE);
                            updatePst.setObject(11, projecaoUpe.getOutubro(), java.sql.Types.DOUBLE);
                            updatePst.setObject(12, projecaoUpe.getNovembro(), java.sql.Types.DOUBLE);
                            updatePst.setObject(13, projecaoUpe.getDezembro(), java.sql.Types.DOUBLE);
                            updatePst.setString(14, projecaoUpe.getFuncionario().getChave());
                            updatePst.setString(15, projecaoUpe.getJustificativa());
                            updatePst.setInt(16, projecaoUpe.getIdProjecao());
                            updatePst.executeUpdate();

                        }
                    }
                }
            }
        }
    }
//        } catch (SQLException ex) {
//            Logger.getLogger(ProjecaoUpeDAO.class.getName()).log(Level.SEVERE, null, ex);
// }
// 

    public void addProjecaoUpe(ProjecaoUpe projecaoUpe, String visao) {
        String tabela = "projecao_upe_" + visao;
        String sql = "INSERT INTO " + tabela + " (item_upe, dataHoraPreenchimento, janeiro, fevereiro, marco, abril, maio, junho, julho, agosto, setembro, outubro, novembro, dezembro, fkFuncionarioChave, justificativa, anoItem, status_gestor) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            ZonedDateTime zonedDateTime = DataHoraUtils.convertToZonedDateTime(projecaoUpe.getDataHoraPreenchimento());
            Timestamp timestamp = Timestamp.from(zonedDateTime.toInstant());

            pst.setString(1, projecaoUpe.getItemUpe());
            pst.setTimestamp(2, timestamp);
            pst.setObject(3, projecaoUpe.getJaneiro(), java.sql.Types.DOUBLE);
            pst.setObject(4, projecaoUpe.getFevereiro(), java.sql.Types.DOUBLE);
            pst.setObject(5, projecaoUpe.getMarco(), java.sql.Types.DOUBLE);
            pst.setObject(6, projecaoUpe.getAbril(), java.sql.Types.DOUBLE);
            pst.setObject(7, projecaoUpe.getMaio(), java.sql.Types.DOUBLE);
            pst.setObject(8, projecaoUpe.getJunho(), java.sql.Types.DOUBLE);
            pst.setObject(9, projecaoUpe.getJulho(), java.sql.Types.DOUBLE);
            pst.setObject(10, projecaoUpe.getAgosto(), java.sql.Types.DOUBLE);
            pst.setObject(11, projecaoUpe.getSetembro(), java.sql.Types.DOUBLE);
            pst.setObject(12, projecaoUpe.getOutubro(), java.sql.Types.DOUBLE);
            pst.setObject(13, projecaoUpe.getNovembro(), java.sql.Types.DOUBLE);
            pst.setObject(14, projecaoUpe.getDezembro(), java.sql.Types.DOUBLE);
            pst.setString(15, projecaoUpe.getFuncionario().getChave());
            pst.setString(16, projecaoUpe.getJustificativa());
            pst.setInt(17, projecaoUpe.getAnoItem());

            pst.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ProjecaoUpeDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

// metodo que pega a projecao mais recente de cada "item"
    public List<ProjecaoUpe> getProjecoesUpeByVisao(Connection conn, String visao) {
        boolean verificaConexao = false;

        try {
            if (conn == null || conn.isClosed()) {
                verificaConexao = true;
                conn = Conexao.conectar();
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }
        List<ProjecaoUpe> projecoes = new ArrayList<>();
        String tabela = "projecao_upe_" + visao;

        String sql = "SELECT * FROM " + tabela + " INNER JOIN ("
                + "    SELECT item_upe, MAX(dataHoraPreenchimento) AS dataHora"
                + "    FROM " + tabela + " GROUP BY item_upe"
                + ") sub ON " + tabela + ".item_upe = sub.item_upe AND " + tabela + ".dataHoraPreenchimento = sub.dataHora;"; // nome tabela

        try ( PreparedStatement pst = conn.prepareStatement(sql)) {

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    ProjecaoUpe projecaoUpe = new ProjecaoUpe();
                    projecaoUpe.setItemUpe(rs.getString("item_upe"));
                    projecaoUpe.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    projecaoUpe.setJaneiro(rs.getDouble("janeiro"));
                    projecaoUpe.setFevereiro(rs.getDouble("fevereiro"));
                    projecaoUpe.setMarco(rs.getDouble("marco"));
                    projecaoUpe.setAbril(rs.getDouble("abril"));
                    projecaoUpe.setMaio(rs.getDouble("maio"));
                    projecaoUpe.setJunho(rs.getDouble("junho"));
                    projecaoUpe.setJulho(rs.getDouble("julho"));
                    projecaoUpe.setAgosto(rs.getDouble("agosto"));
                    projecaoUpe.setSetembro(rs.getDouble("setembro"));
                    projecaoUpe.setOutubro(rs.getDouble("outubro"));
                    projecaoUpe.setNovembro(rs.getDouble("novembro"));
                    projecaoUpe.setDezembro(rs.getDouble("dezembro"));
                    projecaoUpe.setFuncionario(FuncionarioService.obterFuncionario(conn, rs.getString("fkFuncionarioChave")));
                    projecaoUpe.setJustificativa(rs.getString("justificativa"));
                    projecaoUpe.setAnoItem(rs.getInt("anoItem"));
                    projecaoUpe.setStatusGestor(rs.getInt("status_gestor"));
                    projecaoUpe.setIdProjecao(rs.getInt("idProjecao"));
                    projecaoUpe.setJustificativa(rs.getString("justificativa"));

                    projecoes.add(projecaoUpe);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ProjecaoUpeDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        LocalDateTime hoje = LocalDateTime.now();

        LocalDateTime inicioPeriodo = null;
        LocalDateTime fimPeriodo = null;

        if (hoje.getMonth() == Month.DECEMBER && hoje.getDayOfMonth() >= 21) {
            inicioPeriodo = LocalDateTime.of(hoje.getYear(), Month.DECEMBER.getValue(), 21, 0, 0);
            fimPeriodo = LocalDateTime.of(hoje.getYear() + 1, Month.JANUARY.getValue(), 20, 23, 59, 59);
        } else if (hoje.getMonth() == Month.JANUARY && hoje.getDayOfMonth() <= 20) {
            inicioPeriodo = LocalDateTime.of(hoje.getYear() - 1, Month.DECEMBER.getValue(), 21, 0, 0);
            fimPeriodo = LocalDateTime.of(hoje.getYear(), Month.JANUARY.getValue(), 20, 23, 59, 59);
        }

        // Verifica se há projeções com dataHoraPreenchimento dentro do período de 21/12 a 20/01
        boolean hasProjecaoInPeriodo = false;

        if (inicioPeriodo != null && fimPeriodo != null) {
            for (ProjecaoUpe projecaoUpe : projecoes) {
                LocalDateTime dataProjecao = projecaoUpe.getDataHoraPreenchimento();
                if ((dataProjecao.isEqual(inicioPeriodo) || dataProjecao.isAfter(inicioPeriodo))
                        && (dataProjecao.isEqual(fimPeriodo) || dataProjecao.isBefore(fimPeriodo))) {
                    hasProjecaoInPeriodo = true;
                    break;
                }
            }
        }

        // Se não houver projeções no período, retorna null
        if (!hasProjecaoInPeriodo && inicioPeriodo != null && fimPeriodo != null
                && (hoje.isEqual(inicioPeriodo) || hoje.isAfter(inicioPeriodo))
                && (hoje.isEqual(fimPeriodo) || hoje.isBefore(fimPeriodo))) {
            return null;
        }

        return projecoes;
    }

    public ProjecaoUpe getProjecaoMaisRecentePorItemUpe(Connection conn, String itemUpe) {
        boolean verificaConexao = false;

        try {
            if (conn == null || conn.isClosed()) {
                verificaConexao = true;
                conn = Conexao.conectar();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = "SELECT * FROM projecao_upe_gerencial  WHERE item_upe = ? AND dataHoraPreenchimento = ("
                + "SELECT MAX(dataHoraPreenchimento) FROM projecao_upe_gerencial WHERE item_upe = ?)";

        try ( PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, itemUpe);
            pst.setString(2, itemUpe);

            try ( ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    ProjecaoUpe projecaoUpe = new ProjecaoUpe();
                    projecaoUpe.setItemUpe(rs.getString("item_upe"));
                    projecaoUpe.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    projecaoUpe.setJaneiro(rs.getDouble("janeiro"));
                    projecaoUpe.setFevereiro(rs.getDouble("fevereiro"));
                    projecaoUpe.setMarco(rs.getDouble("marco"));
                    projecaoUpe.setAbril(rs.getDouble("abril"));
                    projecaoUpe.setMaio(rs.getDouble("maio"));
                    projecaoUpe.setJunho(rs.getDouble("junho"));
                    projecaoUpe.setJulho(rs.getDouble("julho"));
                    projecaoUpe.setAgosto(rs.getDouble("agosto"));
                    projecaoUpe.setSetembro(rs.getDouble("setembro"));
                    projecaoUpe.setOutubro(rs.getDouble("outubro"));
                    projecaoUpe.setNovembro(rs.getDouble("novembro"));
                    projecaoUpe.setDezembro(rs.getDouble("dezembro"));
                    projecaoUpe.setFuncionario(FuncionarioService.obterFuncionario(conn, rs.getString("fkFuncionarioChave")));
                    projecaoUpe.setJustificativa(rs.getString("justificativa"));
                    projecaoUpe.setAnoItem(rs.getInt("anoItem"));
                    projecaoUpe.setStatusGestor(rs.getInt("status_gestor"));
                    projecaoUpe.setIdProjecao(rs.getInt("idProjecao"));
                    return projecaoUpe;
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(ProjecaoUpeDAO.class.getName()).log(Level.SEVERE, null, ex);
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

    public ProjecaoUpe getProjecoesUpeParaSomar(String visao, String itemUpe) {
        String tabela = "projecao_upe_" + visao;
        ProjecaoUpe projecaoUpe = new ProjecaoUpe();
        String sql;

        LocalDate now = LocalDate.now();
        LocalDate startDate;
        LocalDate endDate;

        if (now.getDayOfMonth() > 20) {
            startDate = now.minusMonths(1).withDayOfMonth(21);
            endDate = now.withDayOfMonth(20);
            sql = "SELECT " + DataHoraUtils.getColunas(now.getMonthValue()) + " "
                    + "FROM " + tabela + " INNER JOIN ("
                    + "    SELECT item_upe AS item, MAX(dataHoraPreenchimento) AS dataHora FROM " + tabela + " WHERE item_upe = ? "
                    + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
                    + "    GROUP BY item_upe "
                    + ") sub ON " + tabela + ".item_upe = sub.item AND " + tabela + ".dataHoraPreenchimento = sub.dataHora";
        } else {
            startDate = now.minusMonths(2).withDayOfMonth(21);
            endDate = now.minusMonths(1).withDayOfMonth(20);
            sql = "SELECT " + DataHoraUtils.getColunas(now.getMonthValue()) + " "
                    + "FROM " + tabela + " INNER JOIN ("
                    + "    SELECT item_upe AS item, MAX(dataHoraPreenchimento) AS dataHora "
                    + "    FROM " + tabela + " WHERE item_upe = ? "
                    + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
                    + "    GROUP BY item_upe "
                    + ") sub ON " + tabela + ".item_upe = sub.item AND " + tabela + ".dataHoraPreenchimento = sub.dataHora";
        }

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, itemUpe);
            pst.setTimestamp(2, Timestamp.valueOf(startDate.atStartOfDay()));
            pst.setTimestamp(3, Timestamp.valueOf(endDate.atTime(23, 59, 59)));

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    DataHoraUtils.setProjecaoUpeMeses(projecaoUpe, rs, now.getDayOfMonth() > 20 ? now.getMonthValue() + 1 : now.getMonthValue());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return projecaoUpe;
    }

    public double calcularSomaProjecoesUpe(ProjecaoUpe projecaoUpe) {
        double somaTotal = 0;

        if (projecaoUpe.getJaneiro() != null) {
            somaTotal += projecaoUpe.getJaneiro();
        }
        if (projecaoUpe.getFevereiro() != null) {
            somaTotal += projecaoUpe.getFevereiro();
        }
        if (projecaoUpe.getMarco() != null) {
            somaTotal += projecaoUpe.getMarco();
        }
        if (projecaoUpe.getAbril() != null) {
            somaTotal += projecaoUpe.getAbril();
        }
        if (projecaoUpe.getMaio() != null) {
            somaTotal += projecaoUpe.getMaio();
        }
        if (projecaoUpe.getJunho() != null) {
            somaTotal += projecaoUpe.getJunho();
        }
        if (projecaoUpe.getJulho() != null) {
            somaTotal += projecaoUpe.getJulho();
        }
        if (projecaoUpe.getAgosto() != null) {
            somaTotal += projecaoUpe.getAgosto();
        }
        if (projecaoUpe.getSetembro() != null) {
            somaTotal += projecaoUpe.getSetembro();
        }
        if (projecaoUpe.getOutubro() != null) {
            somaTotal += projecaoUpe.getOutubro();
        }
        if (projecaoUpe.getNovembro() != null) {
            somaTotal += projecaoUpe.getNovembro();
        }
        if (projecaoUpe.getDezembro() != null) {
            somaTotal += projecaoUpe.getDezembro();
        }

        return somaTotal;
    }

    public void validacaoStatusGestorUpe(String visao) {
        System.out.println("visao no dao : " + visao);
        String tabela = "projecao_upe_" + visao;
        int diaAtual = LocalDateTime.now().getDayOfMonth();
        int mesAtual = LocalDateTime.now().getMonthValue();
        int anoAtual = LocalDateTime.now().getYear();

        String dataInicio;
        String dataFim;

        if (diaAtual > 20) {
            dataInicio = anoAtual + "-" + mesAtual + "-21";
            if (mesAtual == 12) {
                dataFim = (anoAtual + 1) + "-01-20";
            } else {
                dataFim = anoAtual + "-" + (mesAtual + 1) + "-20";
            }
        } else {
            if (mesAtual == 1) {
                dataInicio = (anoAtual - 1) + "-12-21";
            } else {
                dataInicio = anoAtual + "-" + (mesAtual - 1) + "-21";
            }
            dataFim = anoAtual + "-" + (mesAtual) + "-20";
        }
        String sql = "UPDATE " + tabela + " SET status_gestor = 1 WHERE dataHoraPreenchimento BETWEEN ? AND ?"; // para as projecoes nesse intervalo de data
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, dataInicio);
            pst.setString(2, dataFim);
            pst.executeUpdate();
        } catch (SQLException ex) {
            Logger.getLogger(ProjecaoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<ProjecaoUpe> verificarProjecoesUpe(List<ProjecaoUpe> projecoesUpe) {
        if (projecoesUpe == null) {
            return new ArrayList<>();
        }

        int diaAtual = LocalDateTime.now().getDayOfMonth();
        int mesAtual = LocalDateTime.now().getMonthValue();

        for (ProjecaoUpe projecaoUpe : projecoesUpe) {

            int diaProjecao = projecaoUpe.getDataHoraPreenchimento().getDayOfMonth();
            int mesProjecao = projecaoUpe.getDataHoraPreenchimento().getMonthValue();

            if (diaAtual > 20) {
                if (mesAtual == mesProjecao) {
                    if (diaProjecao > 20) {
                        projecaoUpe.setStatusEnvio(1);
                    } else {
                        projecaoUpe.setStatusEnvio(0);
                    }
                } else {
                    projecaoUpe.setStatusEnvio(0);
                }
            } else {
                if (mesAtual == mesProjecao) {
                    projecaoUpe.setStatusEnvio(1);
                } else if (mesAtual - 1 == mesProjecao) {
                    if (diaProjecao > 20) {
                        projecaoUpe.setStatusEnvio(1);
                    } else {
                        projecaoUpe.setStatusEnvio(0);
                    }
                } else {
                    projecaoUpe.setStatusEnvio(0);
                }
            }
        }

        return projecoesUpe;
    }

}
