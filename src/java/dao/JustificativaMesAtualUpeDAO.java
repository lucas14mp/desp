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
import java.util.stream.Collectors;
import models.JustificativaMesAtualUpe;
import models.JustificativaSemAnoUpe;
import services.FuncionarioService;
import services.JustificativaMesAtualService;
import services.JustificativaSemAnoService;

/**
 *
 * @author T1092408
 */
public class JustificativaMesAtualUpeDAO {

    public static void updateJustificativaMes(JustificativaMesAtualUpe justificativaMes) throws SQLException {
        String sql = "UPDATE justificativa_mes_atual_upe SET dataHoraPreenchimento = ?, justificativaRealizRealiz = ?, justificativaOrcRealiz = ?, fkFuncionarioChave = ? WHERE idJustificativa = ?";
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(justificativaMes.getDataHoraPreenchimento()));
            // ver comoo vou salvar isso (acho que uma condçao no service)
            pst.setString(2, justificativaMes.getJustificativaRealizRealiz());
            pst.setString(3, justificativaMes.getJustificativaOrcRealiz());
            pst.setString(4, justificativaMes.getFuncionario().getChave());
            pst.setInt(5, justificativaMes.getIdJustificativa());
            pst.executeUpdate();
        }
    }

    public static void addJustificativaMes(JustificativaMesAtualUpe justificativaMes) {
        String sql = "INSERT INTO justificativa_mes_atual_upe (dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, item_upe) VALUES (?, ?, ?, ?, ?, ?)";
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

    public List<JustificativaMesAtualUpe> getJustificativasGerencial(List<String> itens) {
        List<JustificativaMesAtualUpe> justificativasMesAtualUpe = new ArrayList<>();

        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));

        String sql = "SELECT idJustificativa, dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, item_upe "
                + "FROM justificativa_mes_atual_upe "
                + "INNER JOIN ("
                + "    SELECT item_upe AS item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_mes_atual_upe "
                + "    WHERE item_upe IN (" + listaItens + ") "
                + "    GROUP BY item_upe "
                + ") sub ON justificativa_mes_atual_upe.item_upe = sub.item AND justificativa_mes_atual_upe.dataHoraPreenchimento = sub.dataHora";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            for (int i = 0; i < itens.size(); i++) {
                pst.setString(i + 1, itens.get(i));
            }

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    JustificativaMesAtualUpe justificativaMesAtualUpe = new JustificativaMesAtualUpe();
                    justificativaMesAtualUpe.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaMesAtualUpe.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaMesAtualUpe.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaMesAtualUpe.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaMesAtualUpe.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                    justificativaMesAtualUpe.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaMesAtualUpe.setItemUpe(rs.getString("item_upe"));
                    justificativasMesAtualUpe.add(justificativaMesAtualUpe);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Verifica se há justificativas dentro do período
        boolean hasJustificativaInPeriodo = JustificativaMesAtualService.verificarJustificativasNoPeriodoUpe(justificativasMesAtualUpe);

        // Se não houver justificativas no período, retorna null
        if (!hasJustificativaInPeriodo) {
            return null;
        }

        return justificativasMesAtualUpe;
    }

    public List<JustificativaMesAtualUpe> verificarJustificativas(List<JustificativaMesAtualUpe> justificativas) {
        if (justificativas == null) {
            return new ArrayList<>();
        }
        for (JustificativaMesAtualUpe justificativa : justificativas) {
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
