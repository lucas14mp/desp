/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import models.Item;
import models.JustificativaMesAnteriorUpe;
import services.FuncionarioService;
import services.JustificativaMesAnteriorService;

/**
 *
 * @author T1092408
 */
public class JustificativaMesAnteriorUpeDAO {

    public static void updateJustificativaMes(JustificativaMesAnteriorUpe justificativaMes) throws SQLException {
        String sql = "UPDATE justificativa_mes_anterior_upe SET dataHoraPreenchimento = ?, justificativaRealizRealiz = ?, justificativaOrcRealiz = ?, fkFuncionarioChave = ? WHERE idJustificativa = ?";
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(justificativaMes.getDataHoraPreenchimento()));
            pst.setString(2, justificativaMes.getJustificativaRealizRealiz());
            pst.setString(3, justificativaMes.getJustificativaOrcRealiz());
            pst.setString(4, justificativaMes.getFuncionario().getChave());
            pst.setInt(5, justificativaMes.getIdJustificativa());
            pst.executeUpdate();
        }
    }

    public static void addJustificativaMes(JustificativaMesAnteriorUpe justificativaMes) {
        String sql = "INSERT INTO justificativa_mes_anterior_upe (dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, item_upe) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement pst = null;
        try {
            connection = Conexao.conectar();
            pst = connection.prepareStatement(sql);
            pst.setTimestamp(1, Timestamp.valueOf(justificativaMes.getDataHoraPreenchimento()));
            pst.setDate(2, new java.sql.Date(justificativaMes.getDataJustificativa().getTime()));// ver como vou salvar isso (acho que uma condçao no service)
            pst.setString(3, justificativaMes.getJustificativaRealizRealiz());
            pst.setString(4, justificativaMes.getJustificativaOrcRealiz());
            pst.setString(5, justificativaMes.getFuncionario().getChave());
            pst.setString(6, justificativaMes.getItemUpe());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(connection, pst, null);
        }
    }

    //metodo pra pegar por dependencia
    public List<JustificativaMesAnteriorUpe> getJustificativasGerencial(List<String> itens) {
        List<JustificativaMesAnteriorUpe> JustificativasMesAnteriorUpe = new ArrayList<>();

        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));

        String sql = "SELECT idJustificativa, dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, item_upe "
                + "FROM justificativa_mes_anterior_upe "
                + "INNER JOIN ("
                + "    SELECT item_upe AS item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_mes_anterior_upe "
                + "    WHERE item_upe IN (" + listaItens + ") "
                + "    GROUP BY item_upe "
                + ") sub ON justificativa_mes_anterior_upe.item_upe = sub.item AND justificativa_mes_anterior_upe.dataHoraPreenchimento = sub.dataHora";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            for (int i = 0; i < itens.size(); i++) {
                pst.setString(i + 1, itens.get(i));
            }

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    JustificativaMesAnteriorUpe justificativaMesAnteriorUpe = new JustificativaMesAnteriorUpe();
                    justificativaMesAnteriorUpe.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaMesAnteriorUpe.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaMesAnteriorUpe.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaMesAnteriorUpe.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaMesAnteriorUpe.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                    justificativaMesAnteriorUpe.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaMesAnteriorUpe.setItemUpe(rs.getString("item_upe"));
                    JustificativasMesAnteriorUpe.add(justificativaMesAnteriorUpe);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Verifica se há justificativas dentro do período
        boolean hasJustificativaInPeriodo = JustificativaMesAnteriorService.verificarJustificativasNoPeriodoUpe(JustificativasMesAnteriorUpe);

        // Se não houver justificativas no período, retorna null
        LocalDateTime hoje = LocalDateTime.now();
        if (!hasJustificativaInPeriodo && hoje.isAfter(LocalDateTime.of(hoje.getYear(), Month.DECEMBER, 21, 0, 0))
                && hoje.isBefore(LocalDateTime.of(hoje.getYear() + 1, Month.JANUARY, 20, 23, 59, 59))) {
            return null;
        }

        return JustificativasMesAnteriorUpe;
    }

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

        String sql = "UPDATE justificativa_mes_anteiror SET status_gestor = 1 "
                + "WHERE item_upe IN (" + listaItens + ") "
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
            Logger.getLogger(ProjecaoDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<JustificativaMesAnteriorUpe> verificarJustificativas(List<JustificativaMesAnteriorUpe> justificativas) {
        if (justificativas == null) {
            return new ArrayList<>();
        }
        for (JustificativaMesAnteriorUpe justificativa : justificativas) {
            java.sql.Date dataJustificativaDate = (java.sql.Date) justificativa.getDataJustificativa();
            LocalDate dataJustificativa = dataJustificativaDate.toLocalDate();
            int mesJustificativa = dataJustificativa.getMonthValue();
            int anoJustificativa = dataJustificativa.getYear();

            LocalDate inicioPeriodo = LocalDate.of(anoJustificativa, mesJustificativa, 1);
            LocalDate fimPeriodo = inicioPeriodo.plusMonths(1);

            if ((dataJustificativa.isEqual(inicioPeriodo) || dataJustificativa.isAfter(inicioPeriodo)) && dataJustificativa.isBefore(fimPeriodo)) {
                justificativa.setStatusEnvio(1);
            } else {
                justificativa.setStatusEnvio(0);
            }
        }

        return justificativas;
    }
}
