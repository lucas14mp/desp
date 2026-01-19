package dao;

import conexao.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import java.util.stream.Collectors;
import models.Item;
import models.Projecao;
import services.FuncionarioService;
import services.ItemService;
import services.ProjecaoService;
import utilities.DataHoraUtils;

public class ProjecaoDAO {
// ta funconando nao salvar o historico zero
//precisa puxar a justificativa

    public void updateProjecao(Projecao projecao) throws SQLException {
        String selectSql = "SELECT * FROM Projecao WHERE idProjecao = ?";
        String insertHistoricoSql = "INSERT INTO historico_projecao (idprojecao, dataHoraUpdate, dataHoraPreenchimento, janeiro, fevereiro, marco, abril, "
                + "maio, junho, julho, agosto, setembro, outubro, novembro, dezembro, "
                + "anoItem, justificativa, fkFuncionarioChave, cod_item, status_gestor) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String updateSql = "UPDATE Projecao SET dataHoraPreenchimento = ?, janeiro = ?, fevereiro = ?, marco = ?, abril = ?, "
                + "maio = ?, junho = ?, julho = ?, agosto = ?, setembro = ?, outubro = ?, novembro = ?, dezembro = ?, "
                + "justificativa = ?, fkFuncionarioChave = ?, cod_item = ? WHERE idProjecao = ?";

        try ( Connection conn = Conexao.conectar()) {
            // pst pegando os valores que estao salvos no banco
            try ( PreparedStatement selectPst = conn.prepareStatement(selectSql)) {
                selectPst.setInt(1, projecao.getIdProjecao());
                ResultSet rs = selectPst.executeQuery();
                if (rs.next()) {
                    boolean hasChanged = false;
                    // |= é um operador que atribui a hasChanged o resultado da comparacao | 
                    hasChanged |= !Objects.equals(rs.getObject("janeiro", Double.class), projecao.getJaneiro());
                    hasChanged |= !Objects.equals(rs.getObject("fevereiro", Double.class), projecao.getFevereiro());
                    hasChanged |= !Objects.equals(rs.getObject("marco", Double.class), projecao.getMarco());
                    hasChanged |= !Objects.equals(rs.getObject("abril", Double.class), projecao.getAbril());
                    hasChanged |= !Objects.equals(rs.getObject("maio", Double.class), projecao.getMaio());
                    hasChanged |= !Objects.equals(rs.getObject("junho", Double.class), projecao.getJunho());
                    hasChanged |= !Objects.equals(rs.getObject("julho", Double.class), projecao.getJulho());
                    hasChanged |= !Objects.equals(rs.getObject("agosto", Double.class), projecao.getAgosto());
                    hasChanged |= !Objects.equals(rs.getObject("setembro", Double.class), projecao.getSetembro());
                    hasChanged |= !Objects.equals(rs.getObject("outubro", Double.class), projecao.getOutubro());
                    hasChanged |= !Objects.equals(rs.getObject("novembro", Double.class), projecao.getNovembro());
                    hasChanged |= !Objects.equals(rs.getObject("dezembro", Double.class), projecao.getDezembro());
                    hasChanged |= !rs.getString("justificativa").equals(projecao.getJustificativa());
                    hasChanged |= !rs.getString("fkFuncionarioChave").equals(projecao.getFuncionario().getChave());

                    boolean todosMesesZerados = true;
                    //todosMesesZerados &= projecao.getJaneiro() == 0.0; ta comparando pra ver se todos os meses sao 0
                    todosMesesZerados &= (rs.getObject("janeiro", Double.class) == null || rs.getObject("janeiro", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("fevereiro", Double.class) == null || rs.getObject("fevereiro", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("marco", Double.class) == null || rs.getObject("marco", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("abril", Double.class) == null || rs.getObject("abril", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("maio", Double.class) == null || rs.getObject("maio", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("junho", Double.class) == null || rs.getObject("junho", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("julho", Double.class) == null || rs.getObject("julho", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("agosto", Double.class) == null || rs.getObject("agosto", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("setembro", Double.class) == null || rs.getObject("setembro", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("outubro", Double.class) == null || rs.getObject("outubro", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("novembro", Double.class) == null || rs.getObject("novembro", Double.class) == 0.0);
                    todosMesesZerados &= (rs.getObject("dezembro", Double.class) == null || rs.getObject("dezembro", Double.class) == 0.0);
                    /* 
                    hasChanged
                        true → Algum valor foi alterado (ex: mês, justificativa, funcionário, etc.).
                        false → Nenhum valor foi alterado; os dados novos são idênticos aos que já estavam no banco.
                    
                    todosMesesZerados
                        true → Todos os meses estão zerados ou nulos.
                        false → Pelo menos um mês tem valor diferente de zero.
                     */

                    if (hasChanged) { // precisa ser true para entrar
                        if (!todosMesesZerados) {// precisa ser true
                            // pst pegando a string para fazer o insert na tabela de historico
                            try ( PreparedStatement insertHistoricoPst = conn.prepareStatement(insertHistoricoSql)) {
                                ZonedDateTime zonedDateTime = DataHoraUtils.convertToZonedDateTime(projecao.getDataHoraPreenchimento());
                                Timestamp timestamp = Timestamp.from(zonedDateTime.toInstant());
                                insertHistoricoPst.setInt(1, rs.getInt("idprojecao"));
                                insertHistoricoPst.setTimestamp(2, timestamp); // dataHoraUpdate
                                insertHistoricoPst.setTimestamp(3, rs.getTimestamp("dataHoraPreenchimento"));
                                insertHistoricoPst.setObject(4, rs.getObject("janeiro", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(5, rs.getObject("fevereiro", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(6, rs.getObject("marco", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(7, rs.getObject("abril", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(8, rs.getObject("maio", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(9, rs.getObject("junho", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(10, rs.getObject("julho", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(11, rs.getObject("agosto", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(12, rs.getObject("setembro", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(13, rs.getObject("outubro", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(14, rs.getObject("novembro", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setObject(15, rs.getObject("dezembro", Double.class), java.sql.Types.DOUBLE);
                                insertHistoricoPst.setInt(16, rs.getInt("anoItem"));
                                insertHistoricoPst.setString(17, rs.getString("justificativa"));
                                insertHistoricoPst.setString(18, rs.getString("fkFuncionarioChave"));
                                insertHistoricoPst.setInt(19, rs.getInt("cod_item"));
                                insertHistoricoPst.setInt(20, rs.getInt("status_gestor"));
                                insertHistoricoPst.executeUpdate();
                            }

                            // pst pegando a string para fazer o update na tabela de projecao
                            try ( PreparedStatement updatePst = conn.prepareStatement(updateSql)) {
                                ZonedDateTime zonedDateTime = DataHoraUtils.convertToZonedDateTime(projecao.getDataHoraPreenchimento());
                                Timestamp timestamp = Timestamp.from(zonedDateTime.toInstant());
                                updatePst.setTimestamp(1, timestamp);
                                updatePst.setObject(2, projecao.getJaneiro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(3, projecao.getFevereiro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(4, projecao.getMarco(), java.sql.Types.DOUBLE);
                                updatePst.setObject(5, projecao.getAbril(), java.sql.Types.DOUBLE);
                                updatePst.setObject(6, projecao.getMaio(), java.sql.Types.DOUBLE);
                                updatePst.setObject(7, projecao.getJunho(), java.sql.Types.DOUBLE);
                                updatePst.setObject(8, projecao.getJulho(), java.sql.Types.DOUBLE);
                                updatePst.setObject(9, projecao.getAgosto(), java.sql.Types.DOUBLE);
                                updatePst.setObject(10, projecao.getSetembro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(11, projecao.getOutubro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(12, projecao.getNovembro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(13, projecao.getDezembro(), java.sql.Types.DOUBLE);
                                updatePst.setString(14, projecao.getJustificativa());
                                updatePst.setString(15, projecao.getFuncionario().getChave());
                                updatePst.setInt(16, projecao.getItem().getIdItem());
                                updatePst.setInt(17, projecao.getIdProjecao());
                                updatePst.executeUpdate();
                            }
                        } else {
                            // pst pegando a string para fazer o update na tabela de projecao
                            try ( PreparedStatement updatePst = conn.prepareStatement(updateSql)) {
                                ZonedDateTime zonedDateTime = DataHoraUtils.convertToZonedDateTime(projecao.getDataHoraPreenchimento());
                                Timestamp timestamp = Timestamp.from(zonedDateTime.toInstant());
                                updatePst.setTimestamp(1, timestamp);
                                updatePst.setObject(2, projecao.getJaneiro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(3, projecao.getFevereiro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(4, projecao.getMarco(), java.sql.Types.DOUBLE);
                                updatePst.setObject(5, projecao.getAbril(), java.sql.Types.DOUBLE);
                                updatePst.setObject(6, projecao.getMaio(), java.sql.Types.DOUBLE);
                                updatePst.setObject(7, projecao.getJunho(), java.sql.Types.DOUBLE);
                                updatePst.setObject(8, projecao.getJulho(), java.sql.Types.DOUBLE);
                                updatePst.setObject(9, projecao.getAgosto(), java.sql.Types.DOUBLE);
                                updatePst.setObject(10, projecao.getSetembro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(11, projecao.getOutubro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(12, projecao.getNovembro(), java.sql.Types.DOUBLE);
                                updatePst.setObject(13, projecao.getDezembro(), java.sql.Types.DOUBLE);
                                updatePst.setString(14, projecao.getJustificativa());
                                updatePst.setString(15, projecao.getFuncionario().getChave());
                                updatePst.setInt(16, projecao.getItem().getIdItem());
                                updatePst.setInt(17, projecao.getIdProjecao());
                                updatePst.executeUpdate();
                            }

                        }
                    } else {
                        System.out.println("nao precisa executar nada");
                    }
                }
            }
        }
    }


    public void addProjecao(Projecao projecao) throws SQLException {
        String sql = "INSERT INTO Projecao (dataHoraPreenchimento, janeiro, fevereiro, marco, abril, "
                + "maio, junho, julho, agosto, setembro, outubro, novembro, dezembro, "
                + "anoItem, justificativa, fkFuncionarioChave, cod_item, status_gestor ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            ZonedDateTime zonedDateTime = DataHoraUtils.convertToZonedDateTime(projecao.getDataHoraPreenchimento());
            Timestamp timestamp = Timestamp.from(zonedDateTime.toInstant());
            pst.setTimestamp(1, timestamp);
            // Inserindo os valores no banco, com tratamento automático de null
            pst.setObject(2, projecao.getJaneiro(), java.sql.Types.DOUBLE);
            pst.setObject(3, projecao.getFevereiro(), java.sql.Types.DOUBLE);
            pst.setObject(4, projecao.getMarco(), java.sql.Types.DOUBLE);
            pst.setObject(5, projecao.getAbril(), java.sql.Types.DOUBLE);
            pst.setObject(6, projecao.getMaio(), java.sql.Types.DOUBLE);
            pst.setObject(7, projecao.getJunho(), java.sql.Types.DOUBLE);
            pst.setObject(8, projecao.getJulho(), java.sql.Types.DOUBLE);
            pst.setObject(9, projecao.getAgosto(), java.sql.Types.DOUBLE);
            pst.setObject(10, projecao.getSetembro(), java.sql.Types.DOUBLE);
            pst.setObject(11, projecao.getOutubro(), java.sql.Types.DOUBLE);
            pst.setObject(12, projecao.getNovembro(), java.sql.Types.DOUBLE);
            pst.setObject(13, projecao.getDezembro(), java.sql.Types.DOUBLE);
            pst.setInt(14, projecao.getAnoItem());
            pst.setString(15, projecao.getJustificativa());
            pst.setString(16, projecao.getFuncionario().getChave());
            pst.setInt(17, projecao.getItem().getIdItem());
            pst.executeUpdate();
        }
    }

//    METODO QUE PEGA A PROJECAO MAIS RECENTE DO BANCO

public List<Projecao> getProjecoesByDependencia(Connection conn, Connection conndb2, int dependencia, List<Item> itens) throws SQLException {

    //VERIFICANDO SE A CONEXÃO ESTÁ NULA, SE SIM ELE ABRE A CONEXÃO AQUY
    boolean verificaConexao = false;
    boolean verificaConexao2 = false; 
   
    try {    
        if (conn == null || conn.isClosed()) {
            verificaConexao = true;
            conn = Conexao.conectar();
        }
        
        if (conndb2 == null || conndb2.isClosed()) {
            verificaConexao2 = true;
            conndb2 = Conexao.conectarDB2();
        }
    } catch (SQLException e) {
        e.printStackTrace(); // ou log apropriado
    }   
    
    
    
        List<Projecao> projecoes = new ArrayList<>();

        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));
    

        String sql = "SELECT idProjecao, dataHoraPreenchimento, janeiro, fevereiro, marco, abril, maio, junho, julho, agosto, setembro, outubro, novembro, dezembro, anoItem, fkFuncionarioChave, cod_item, justificativa, status_gestor "
                + "FROM Projecao "
                + "INNER JOIN ("
                + "    SELECT cod_item AS item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM Projecao "
                + "    WHERE cod_item IN (" + listaItens + ") "
                + "    GROUP BY cod_item "
                + ") sub ON Projecao.cod_item = sub.item AND Projecao.dataHoraPreenchimento = sub.dataHora";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            for (int i = 0; i < itens.size(); i++) {
                pst.setInt(i + 1, itens.get(i).getIdItem());
                
            }

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Projecao projecao = new Projecao();
                    projecao.setIdProjecao(rs.getInt("idProjecao"));
                    projecao.setJaneiro(rs.getDouble("janeiro"));
                    projecao.setFevereiro(rs.getDouble("fevereiro"));
                    projecao.setMarco(rs.getDouble("marco"));
                    projecao.setAbril(rs.getDouble("abril"));
                    projecao.setMaio(rs.getDouble("maio"));
                    projecao.setJunho(rs.getDouble("junho"));
                    projecao.setJulho(rs.getDouble("julho"));
                    projecao.setAgosto(rs.getDouble("agosto"));
                    projecao.setSetembro(rs.getDouble("setembro"));
                    projecao.setOutubro(rs.getDouble("outubro"));
                    projecao.setNovembro(rs.getDouble("novembro"));
                    projecao.setDezembro(rs.getDouble("dezembro"));
                    projecao.setFuncionario(FuncionarioService.obterFuncionario(conn, rs.getString("fkFuncionarioChave")));
                    projecao.setAnoItem(rs.getInt("anoItem"));
                    projecao.setStatusGestor(rs.getInt("status_gestor"));
                    projecao.setItem(ItemService.obterItemPorId(conn, conndb2, rs.getInt("cod_item")));
                    projecao.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    projecao.setJustificativa(rs.getString("justificativa"));
                    projecoes.add(projecao);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            
            if (verificaConexao2 && conndb2 != null) {
                try {
                    conndb2.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        // Verifica se há projeções dentro do período
        boolean hasProjecaoInPeriodo = ProjecaoService.verificarProjecoesNoPeriodo(projecoes);

        // Se não houver projeções no período, retorna null
        LocalDateTime hoje = LocalDateTime.now();
        if (!hasProjecaoInPeriodo && hoje.isAfter(LocalDateTime.of(hoje.getYear(), Month.DECEMBER, 21, 0, 0))
                && hoje.isBefore(LocalDateTime.of(hoje.getYear() + 1, Month.JANUARY, 20, 23, 59, 59))) {
            return null;
        }

        return projecoes;
    }

    // METODO QUE PEGA A PROJECAO MAIS RECENTE DO ULTIMO CICLO PARA SOMAR E VER A DIFERENCA ENTRE PROJECOES
    public Projecao getProjecaoAnteriorParaSomar(int idItem) {
        Projecao projecao = new Projecao();
        String sql;

        LocalDate now = LocalDate.now();
        LocalDate startDate;
        LocalDate endDate;

        if (now.getDayOfMonth() > 20) {
            startDate = now.minusMonths(1).withDayOfMonth(21);
            endDate = now.withDayOfMonth(20);
            sql = "SELECT " + DataHoraUtils.getColunas(now.getMonthValue() + 1) + " "
                    + "FROM Projecao "
                    + "INNER JOIN ("
                    + "    SELECT cod_item AS item, MAX(dataHoraPreenchimento) AS dataHora "
                    + "    FROM Projecao "
                    + "    WHERE cod_item = ? "
                    + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
                    + "    GROUP BY cod_item "
                    + ") sub ON Projecao.cod_item = sub.item AND Projecao.dataHoraPreenchimento = sub.dataHora";
        } else {
            startDate = now.minusMonths(2).withDayOfMonth(21);
            endDate = now.minusMonths(1).withDayOfMonth(20);
            sql = "SELECT " + DataHoraUtils.getColunas(now.getMonthValue()) + " "
                    + "FROM Projecao "
                    + "INNER JOIN ("
                    + "    SELECT cod_item AS item, MAX(dataHoraPreenchimento) AS dataHora "
                    + "    FROM Projecao "
                    + "    WHERE cod_item = ? "
                    + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
                    + "    GROUP BY cod_item "
                    + ") sub ON Projecao.cod_item = sub.item AND Projecao.dataHoraPreenchimento = sub.dataHora";
        }

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, idItem);
            pst.setTimestamp(2, Timestamp.valueOf(startDate.atStartOfDay()));
            pst.setTimestamp(3, Timestamp.valueOf(endDate.atTime(23, 59, 59)));

            try ( ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    DataHoraUtils.setProjecaoMeses(projecao, rs, now.getDayOfMonth() > 20 ? now.getMonthValue() + 1 : now.getMonthValue());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return projecao;
    }

    public List<Projecao> getAllProjecoes(Connection conn) {
        boolean verificaConexao = false;
        try {    
            if (conn == null || conn.isClosed()) {
                verificaConexao = true;
                conn = Conexao.conectar();
            }
        } catch (SQLException e) {
            e.printStackTrace(); // ou log apropriado
        }   
        
        List<Projecao> projecoes = new ArrayList<>();

        String sql = "SELECT p.idProjecao, p.dataHoraPreenchimento, p.janeiro, p.fevereiro, p.marco, p.abril, p.maio, p.junho, p.julho, p.agosto, p.setembro, p.outubro, p.novembro, p.dezembro, p.anoItem, p.fkFuncionarioChave, p.cod_item, p.justificativa, p.status_gestor\n"
                + "FROM projecao p\n"
                + "INNER JOIN (\n"
                + "    SELECT cod_item AS item, MAX(dataHoraPreenchimento) AS dataHora\n"
                + "    FROM projecao\n"
                + "    GROUP BY cod_item\n"
                + ") sub ON\n"
                + "    p.cod_item = sub.item\n"
                + "    AND p.dataHoraPreenchimento = sub.dataHora;";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {

                    Projecao projecao = new Projecao();
                    projecao.setIdProjecao(rs.getInt("idProjecao"));
                    projecao.setJaneiro(rs.getDouble("janeiro"));
                    projecao.setFevereiro(rs.getDouble("fevereiro"));
                    projecao.setMarco(rs.getDouble("marco"));
                    projecao.setAbril(rs.getDouble("abril"));
                    projecao.setMaio(rs.getDouble("maio"));
                    projecao.setJunho(rs.getDouble("junho"));
                    projecao.setJulho(rs.getDouble("julho"));
                    projecao.setAgosto(rs.getDouble("agosto"));
                    projecao.setSetembro(rs.getDouble("setembro"));
                    projecao.setOutubro(rs.getDouble("outubro"));
                    projecao.setNovembro(rs.getDouble("novembro"));
                    projecao.setDezembro(rs.getDouble("dezembro"));
                    projecao.setFuncionario(FuncionarioService.obterFuncionario(conn, rs.getString("fkFuncionarioChave")));
                    projecao.setAnoItem(rs.getInt("anoItem"));
                    projecao.setStatusGestor(rs.getInt("status_gestor"));
                    projecao.setItem(ItemService.obterItemPorId(conn, null, rs.getInt("cod_item")));
                    projecao.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    projecao.setJustificativa(rs.getString("justificativa"));

                    projecoes.add(projecao);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }finally {
            if (verificaConexao && conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        // Verifica se há projeções dentro do período
        boolean hasProjecaoInPeriodo = ProjecaoService.verificarProjecoesNoPeriodo(projecoes);

        // Se não houver projeções no período, retorna null
        LocalDateTime hoje = LocalDateTime.now();
        if (!hasProjecaoInPeriodo && hoje.isAfter(LocalDateTime.of(hoje.getYear(), Month.DECEMBER, 21, 0, 0))
                && hoje.isBefore(LocalDateTime.of(hoje.getYear() + 1, Month.JANUARY, 20, 23, 59, 59))) {
            return null;
        }

        return projecoes;
    }

    public double calcularSomaProjecao(Projecao projecao) {
        double somaTotal = 0;

        if (projecao.getJaneiro() != null) {
            somaTotal += projecao.getJaneiro();
        }
        if (projecao.getFevereiro() != null) {
            somaTotal += projecao.getFevereiro();
        }
        if (projecao.getMarco() != null) {
            somaTotal += projecao.getMarco();
        }
        if (projecao.getAbril() != null) {
            somaTotal += projecao.getAbril();
        }
        if (projecao.getMaio() != null) {
            somaTotal += projecao.getMaio();
        }
        if (projecao.getJunho() != null) {
            somaTotal += projecao.getJunho();
        }
        if (projecao.getJulho() != null) {
            somaTotal += projecao.getJulho();
        }
        if (projecao.getAgosto() != null) {
            somaTotal += projecao.getAgosto();
        }
        if (projecao.getSetembro() != null) {
            somaTotal += projecao.getSetembro();
        }
        if (projecao.getOutubro() != null) {
            somaTotal += projecao.getOutubro();
        }
        if (projecao.getNovembro() != null) {
            somaTotal += projecao.getNovembro();
        }
        if (projecao.getDezembro() != null) {
            somaTotal += projecao.getDezembro();
        }

        return somaTotal;
    }


    public void validacaoStatusGestor(int dependencia, List<Item> itens) {
        System.out.println("esta entranto aqui dao");
        if (itens == null || itens.isEmpty()) {
            return;
        }

        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));

        int diaAtual = LocalDateTime.now().getDayOfMonth();
        int mesAtual = LocalDateTime.now().getMonthValue();
        int anoAtual = LocalDateTime.now().getYear();

        String dataInicio;
        String dataFim;

        if (diaAtual > 20) {
            dataInicio = anoAtual + "-" + String.format("%02d", mesAtual) + "-21";
            if (mesAtual == 12) {
                dataFim = (anoAtual + 1) + "-01-20";
            } else {
                dataFim = anoAtual + "-" + String.format("%02d", (mesAtual + 1)) + "-20";
            }
        } else {
            if (mesAtual == 1) {
                dataInicio = (anoAtual - 1) + "-12-21";
            } else {
                dataInicio = anoAtual + "-" + String.format("%02d", (mesAtual - 1)) + "-21";
            }
            dataFim = anoAtual + "-" + String.format("%02d", mesAtual) + "-20";
        }
        String sql = "UPDATE Projecao SET status_gestor = 1 "
                + "WHERE cod_item IN (" + listaItens + ") "
                + "AND dataHoraPreenchimento BETWEEN ? AND ?";

        try (Connection conn = Conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql)) {
            int index = 1;
            // Preenche os IDs dos itens
            for (Item item : itens) {
                pst.setInt(index++, item.getIdItem()); // ou item.getId()
            }
            // Preenche as datas
            pst.setString(index++, dataInicio);
            pst.setString(index, dataFim);

            pst.executeUpdate();

        } catch (SQLException ex) {
            Logger.getLogger(ProjecaoDAO.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<Projecao> verificarProjecoes(List<Projecao> projecoes) {
        if (projecoes == null) {
            return new ArrayList<>();
        }
        int diaAtual = LocalDateTime.now().getDayOfMonth();
        int mesAtual = LocalDateTime.now().getMonthValue();
        int anoAtual = LocalDateTime.now().getYear();

        for (Projecao projecao : projecoes) {

            int diaProjecao = projecao.getDataHoraPreenchimento().getDayOfMonth();
            int mesProjecao = projecao.getDataHoraPreenchimento().getMonthValue();
            int anoProjecao = projecao.getDataHoraPreenchimento().getYear();

            if (diaAtual > 20) {
                if (mesAtual == mesProjecao) {
                    if (diaProjecao > 20) {
                        projecao.setStatusEnvio(1);
                    } else {
                        projecao.setStatusEnvio(0);
                    }
                } else {
                    projecao.setStatusEnvio(0);
                }
            } else {
                if (mesAtual == mesProjecao) {
                    projecao.setStatusEnvio(1);
                } else if (mesAtual - 1 == mesProjecao || (mesAtual == 1 && mesProjecao == 12 && anoAtual - 1 == anoProjecao)) {
                    if (diaProjecao > 20) {
                        projecao.setStatusEnvio(1);
                    } else {
                        projecao.setStatusEnvio(0);
                    }
                } else {
                    projecao.setStatusEnvio(0);
                }
            }
        }

        return projecoes;
    }
    
  
//    public List<Projecao> verificarProjecoes(List<Projecao> projecoes) {;
//    if (projecoes == null) {
//        return new ArrayList<>();
//    }
//    int diaAtual = LocalDateTime.now().getDayOfMonth();
//    int mesAtual = LocalDateTime.now().getMonthValue();
//    int anoAtual = LocalDateTime.now().getYear();
//
//    for (Projecao projecao : projecoes) {
//
//        int diaProjecao = projecao.getDataHoraPreenchimento().getDayOfMonth();
//        int mesProjecao = projecao.getDataHoraPreenchimento().getMonthValue();
//        int anoProjecao = projecao.getDataHoraPreenchimento().getYear();
//
//        if (diaAtual > 20) {
//            if (mesAtual == mesProjecao) {
//                if (diaProjecao > 20) {
//                    projecao.setStatusEnvio(1);
//                } else {
//                    projecao.setStatusEnvio(0);
//                }
//            } else if (mesAtual - 1 == mesProjecao || (mesAtual == 1 && mesProjecao == 12 && anoAtual - 1 == anoProjecao)) {
//                projecao.setStatusEnvio(0);
//            } else {
//                projecao.setStatusEnvio(0);
//            }
//        } else {
//            if (mesAtual == mesProjecao) {
//                projecao.setStatusEnvio(1);
//            } else if (mesAtual - 1 == mesProjecao || (mesAtual == 1 && mesProjecao == 12 && anoAtual - 1 == anoProjecao)) {
//                if (diaProjecao > 20) {
//                    projecao.setStatusEnvio(1);
//                } else {
//                    projecao.setStatusEnvio(0);
//                }
//            } else {
//                projecao.setStatusEnvio(0);
//            }
//        }
//    }
//
//    return projecoes;
//}


}