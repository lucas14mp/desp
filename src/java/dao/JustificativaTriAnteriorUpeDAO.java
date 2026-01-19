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
import models.JustificativaTriAnteriorUpe;
import services.FuncionarioService;
import services.JustificativaTriAnteriorService;

/**
 *
 * @author T1092408
 */
public class JustificativaTriAnteriorUpeDAO {
    public static void updateJustificativaTriAnterior(JustificativaTriAnteriorUpe justificativa) throws SQLException {
        String sql = "UPDATE justificativa_tri_upe SET dataHoraPreenchimento = ?, justificativaRealizRealiz = ?, fkFuncionarioChave = ? WHERE idJustificativa = ?";
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(justificativa.getDataHoraPreenchimento()));
            // ver comoo vou salvar isso (acho que uma condçao no service)
            pst.setString(2, justificativa.getJustificativaRealizRealiz());
            pst.setString(3, justificativa.getFuncionario().getChave());
            pst.setInt(4, justificativa.getIdJustificativa());
            pst.executeUpdate();
        }
    }
 
    
    public static void addJustificativaTriAnterior(JustificativaTriAnteriorUpe justificativa) {
        String sql = "INSERT INTO justificativa_tri_upe (dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, fkFuncionarioChave, item_upe) VALUES (?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement pst = null;
        try {
            connection = Conexao.conectar();
            pst = connection.prepareStatement(sql);
            pst.setTimestamp(1, Timestamp.valueOf(justificativa.getDataHoraPreenchimento()));
            pst.setDate(2, new java.sql.Date(justificativa.getDataJustificativa().getTime()));// ver como vou salvar isso (acho que uma condçao no service)
            pst.setString(3, justificativa.getJustificativaRealizRealiz());
            pst.setString(4, justificativa.getFuncionario().getChave());
            pst.setString(5, justificativa.getItemUpe());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(connection, pst, null);
        }
    }
    
    public List<JustificativaTriAnteriorUpe> getJustificativasGerencialPorPeriodo(List<String> itens, int trimestreReferencia, int anoReferencia) {
        List<JustificativaTriAnteriorUpe> justificativasTriAnteriorUpe = new ArrayList<>();

        // Validação do trimestre
        if (trimestreReferencia < 1 || trimestreReferencia > 4) {
            throw new IllegalArgumentException("Trimestre inválido");
        }

        // Cálculo das datas
        int mesInicio = (trimestreReferencia - 1) * 3 + 1;
        LocalDateTime dataInicio = LocalDateTime.of(anoReferencia, mesInicio, 1, 0, 0);
        LocalDateTime dataFim = dataInicio.plusMonths(4);
        java.sql.Date dataReferencia = java.sql.Date.valueOf(dataInicio.toLocalDate());

        // Montagem da lista de placeholders
        String listaItens = itens.stream()
                .map(i -> "?")
                .collect(Collectors.joining(", "));

        String sql = "SELECT idJustificativa, dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, fkFuncionarioChave, item_upe "
                + "FROM justificativa_tri_upe "
                + "INNER JOIN ("
                + "    SELECT item_upe AS item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_tri_upe "
                + "    WHERE item_upe IN (" + listaItens + ") "
                + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
                + "    AND dataJustificativa = ? "
                + "    GROUP BY item_upe "
                + ") sub ON justificativa_tri_upe.item_upe = sub.item AND justificativa_tri_upe.dataHoraPreenchimento = sub.dataHora";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            int index = 1;
            for (String item : itens) {
                pst.setString(index++, item);
            }
            pst.setTimestamp(index++, Timestamp.valueOf(dataInicio));
            pst.setTimestamp(index++, Timestamp.valueOf(dataFim));
            pst.setDate(index, dataReferencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    JustificativaTriAnteriorUpe justificativaTriAnteriorUpe = new JustificativaTriAnteriorUpe();
                    justificativaTriAnteriorUpe.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaTriAnteriorUpe.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaTriAnteriorUpe.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaTriAnteriorUpe.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaTriAnteriorUpe.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaTriAnteriorUpe.setItemUpe(rs.getString("item_upe"));
                    justificativasTriAnteriorUpe.add(justificativaTriAnteriorUpe);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }


        if (justificativasTriAnteriorUpe.isEmpty()) {
            return null;
        }
        return justificativasTriAnteriorUpe;
    }


// tentar mandar do front a data justificativa se nao, mandar List<JustificativaTriAno> justificativas
public void validacaoStatusGestorJustificativa( List<Item> itens, Date dataJustificativaDate) {
    System.out.println("Entrando na validação de status da justificativa");

    if (itens == null || itens.isEmpty()) {
        return;
    }


    // Converte Date para LocalDateTime
    LocalDateTime dataJustificativa = dataJustificativaDate.toInstant()
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime();

    String listaItens = itens.stream()
            .map(i -> "?")
            .collect(Collectors.joining(", "));

    // Define o início e fim do intervalo como Timestamp
    Timestamp timestampInicio = Timestamp.valueOf(dataJustificativa.toLocalDate().atStartOfDay());
    Timestamp timestampFim = Timestamp.valueOf(dataJustificativa.plusMonths(2).toLocalDate().atTime(23, 59, 59));

    // Para a comparação com DATE(dataJustificativa), usamos apenas a parte da data
    String dataComparacao = dataJustificativa.toLocalDate().toString();

    String sql = "UPDATE justificativa_tri_upe SET status_gestor = 1 "
            + "WHERE item_upe IN (" + listaItens + ") "
            + "AND dataHoraPreenchimento BETWEEN ? AND ? "
            + "AND DATE(dataJustificativa) = ?";

    try (Connection conn = Conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql)) {
        int index = 1;
        for (Item item : itens) {
            pst.setInt(index++, item.getIdItem());
        }
        pst.setTimestamp(index++, timestampInicio);
        pst.setTimestamp(index++, timestampFim);
        pst.setString(index, dataComparacao);

        pst.executeUpdate();

    } catch (SQLException ex) {
        Logger.getLogger(ProjecaoDAO.class.getName()).log(Level.SEVERE, null, ex);
    }
}

    public List<JustificativaTriAnteriorUpe> verificarJustificativas(List<JustificativaTriAnteriorUpe> justificativas) {
        if (justificativas == null) {
            return new ArrayList<>();
        }
        for (JustificativaTriAnteriorUpe  justificativa : justificativas) {
            java.sql.Date dataJustificativaDate = (java.sql.Date) justificativa.getDataJustificativa();
            LocalDate dataJustificativa = dataJustificativaDate.toLocalDate();
            int mesJustificativa = dataJustificativa.getMonthValue();
            int anoJustificativa = dataJustificativa.getYear();

            LocalDate inicioPeriodo = LocalDate.of(anoJustificativa, mesJustificativa, 1);
            LocalDate fimPeriodo = inicioPeriodo.plusMonths(4);

            if ((dataJustificativa.isEqual(inicioPeriodo) || dataJustificativa.isAfter(inicioPeriodo)) && dataJustificativa.isBefore(fimPeriodo)) {
                justificativa.setStatusEnvio(1);
            } else {
                justificativa.setStatusEnvio(0);
            }
        }

        return justificativas;
    }
}
