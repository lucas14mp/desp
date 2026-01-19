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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import models.Item;
import models.JustificativaMesAtual;
import services.FuncionarioService;
import services.ItemService;
import services.JustificativaMesAtualService;


public class JustificativaMesAtualDAO {

    public static void updateJustificativaMes(JustificativaMesAtual justificativaMes) throws SQLException {
        String sql = "UPDATE justificativa_mes_atual SET dataHoraPreenchimento = ?, justificativaRealizRealiz = ?, justificativaOrcRealiz = ?, fkFuncionarioChave = ? WHERE idJustificativa = ?";
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(justificativaMes.getDataHoraPreenchimento()));
            pst.setString(2, justificativaMes.getJustificativaRealizRealiz());
            pst.setString(3, justificativaMes.getJustificativaOrcRealiz());
            pst.setString(4, justificativaMes.getFuncionario().getChave());
            pst.setInt(5, justificativaMes.getIdJustificativa());
            pst.executeUpdate();
        }
    }

    public static void addJustificativaMes(JustificativaMesAtual justificativaMes) {
        System.out.println("chegou no metodo dao");
        String sql = "INSERT INTO justificativa_mes_atual (dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, cod_item) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement pst = null;
        try {
            connection = Conexao.conectar();
            pst = connection.prepareStatement(sql);
            pst.setTimestamp(1, Timestamp.valueOf(justificativaMes.getDataHoraPreenchimento()));
            pst.setDate(2, new java.sql.Date(justificativaMes.getDataJustificativa().getTime()));
            pst.setString(3, justificativaMes.getJustificativaRealizRealiz());
            pst.setString(4, justificativaMes.getJustificativaOrcRealiz());
            pst.setString(5, justificativaMes.getFuncionario().getChave());
            pst.setInt(6, justificativaMes.getItem().getIdItem());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(connection, pst, null);
        }
    }
//metodo pra pegar todos

    public static List<JustificativaMesAtual> getAllJustificativasMes() {
        List<JustificativaMesAtual> justificativasMesAtual = new ArrayList<>();
        String sql = "SELECT j.*\n"
                + "FROM justificativa_mes_atual j\n"
                + "INNER JOIN (\n"
                + "    SELECT cod_item, MAX(dataHoraPreenchimento) AS dataHora\n"
                + "    FROM justificativa_mes_atual\n"
                + "    GROUP BY cod_item\n"
                + ") sub ON j.cod_item = sub.cod_item\n"
                + "AND j.dataHoraPreenchimento = sub.dataHora;";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql);  ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                JustificativaMesAtual justificativaMesAtual = new JustificativaMesAtual();
                justificativaMesAtual.setIdJustificativa(rs.getInt("idJustificativa"));
                justificativaMesAtual.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                justificativaMesAtual.setDataJustificativa(rs.getDate("dataJustificativa"));
                justificativaMesAtual.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                justificativaMesAtual.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                justificativaMesAtual.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                justificativaMesAtual.setItem(ItemService.obterItemPorId(null, null, rs.getInt("cod_item")));
                justificativasMesAtual.add(justificativaMesAtual);
            }
            System.out.println("Dados recuperados: " + justificativasMesAtual.size());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Verifica se há justificativas dentro do período
        boolean hasJustificativaInPeriodo = JustificativaMesAtualService.verificarJustificativasNoPeriodo(justificativasMesAtual);

        // Se não houver justificativas no período, retorna null
        if (!hasJustificativaInPeriodo) {
            return null;
        }
        
        return justificativasMesAtual;
    }

    //metodo pra pegar por dependencia
    public List<JustificativaMesAtual> getJustificativasByDependencia(int dependencia, List<Item> itens) {
        List<JustificativaMesAtual> justificativasMesAtual = new ArrayList<>();

        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));

        String sql = "SELECT idJustificativa, dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, cod_item "
                + "FROM justificativa_mes_atual "
                + "INNER JOIN ("
                + "    SELECT cod_item AS item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_mes_atual "
                + "    WHERE cod_item IN (" + listaItens + ") "
                + "    GROUP BY cod_item "
                + ") sub ON justificativa_mes_atual.cod_item = sub.item AND justificativa_mes_atual.dataHoraPreenchimento = sub.dataHora";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            for (int i = 0; i < itens.size(); i++) {
                pst.setInt(i + 1, itens.get(i).getIdItem());
            }

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    JustificativaMesAtual justificativaMesAtual = new JustificativaMesAtual();
                    justificativaMesAtual.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaMesAtual.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaMesAtual.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaMesAtual.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaMesAtual.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                    justificativaMesAtual.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaMesAtual.setItem(ItemService.obterItemPorId(null, null, rs.getInt("cod_item")));
                    justificativasMesAtual.add(justificativaMesAtual);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Verifica se há justificativas dentro do período
        boolean hasJustificativaInPeriodo = JustificativaMesAtualService.verificarJustificativasNoPeriodo(justificativasMesAtual);

        // Se não houver justificativas no período, retorna null
        if (!hasJustificativaInPeriodo) {
            return null;
        }
        
        return justificativasMesAtual;
    }

    // tem que aajustar
    public void validacaoStatusGestorJustificativa(int dependencia, List<Item> itens, LocalDateTime dataJustificativa) {
        System.out.println("Entrando na validação de status da justificativa");
        if (itens == null || itens.isEmpty()) {
            return;
        }

        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));

        // Data de início é o início do dia da data da justificativa
        String dataInicio = dataJustificativa.toLocalDate().toString();

        // Data de fim é dois meses após a data da justificativa
        LocalDateTime dataFimDateTime = dataJustificativa.plusMonths(2);
        String dataFim = dataFimDateTime.toLocalDate().toString();

        String sql = "UPDATE justificativa_mes_atual SET status_gestor = 1 "
                + "WHERE cod_item IN (" + listaItens + ") "
                + "AND dataHoraPreenchimento BETWEEN ? AND ? "
                + "AND DATE(dataJustificativa) = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            int index = 1;
            // Preenche os IDs dos itens
            for (Item item : itens) {
                pst.setInt(index++, item.getIdItem());
            }
            // Preenche as datas
            pst.setString(index++, dataInicio);
            pst.setString(index++, dataFim);
            pst.setString(index, dataInicio); // Verifica se a data da justificativa é igual à data de início do período

            pst.executeUpdate();

        } catch (SQLException ex) {
            Logger.getLogger(JustificativaMesAtualDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<JustificativaMesAtual> verificarJustificativas(List<JustificativaMesAtual> justificativas) {
        if (justificativas == null) {
            return new ArrayList<>();
        }       
        for (JustificativaMesAtual justificativa : justificativas) {
            try {
                Date dataJustificativaDate = justificativa.getDataJustificativa();
                LocalDate dataJustificativa = new java.sql.Date(dataJustificativaDate.getTime()).toLocalDate();
                int mesJustificativa = dataJustificativa.getMonthValue();
                int anoJustificativa = dataJustificativa.getYear();

                LocalDate inicioPeriodo = LocalDate.of(anoJustificativa, mesJustificativa, 1);
                LocalDate fimPeriodo = inicioPeriodo.plusMonths(1);

                if ((dataJustificativa.isEqual(inicioPeriodo) || dataJustificativa.isAfter(inicioPeriodo)) && dataJustificativa.isBefore(fimPeriodo)) {
                    justificativa.setStatusEnvio(1);
                } else {
                    justificativa.setStatusEnvio(0);
                } 
            }catch (UnsupportedOperationException e) {
                System.out.println("Erro ao modificar justificativa: " + justificativa);
                e.printStackTrace();
            }
        }     

        return justificativas;
    }

}
