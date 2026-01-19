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
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import models.Item;
import models.JustificativaSemAnoUpe;
import services.FuncionarioService;
import java.sql.Date;


public class JustificativaSemAnoUpeDAO {
    
    public static void updateJustificativaSemAno(JustificativaSemAnoUpe justificativa) throws SQLException {
        System.out.println("atualizando dao 1");
        String sql = "UPDATE justificativa_sem_ano_upe SET dataHoraPreenchimento = ?, justificativaRealizRealiz = ?, justificativaOrcRealiz = ?, fkFuncionarioChave = ? WHERE idJustificativa = ?";
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(justificativa.getDataHoraPreenchimento()));
            // ver comoo vou salvar isso (acho que uma condçao no service)
            pst.setString(2, justificativa.getJustificativaRealizRealiz());
            pst.setString(3, justificativa.getJustificativaOrcRealiz());
            pst.setString(4, justificativa.getFuncionario().getChave());
            pst.setInt(5, justificativa.getIdJustificativa());

            pst.executeUpdate();
        }
    }
 
    
    public static void addJustificativaSemAnoUpe(JustificativaSemAnoUpe justificativa) {
        String sql = "INSERT INTO justificativa_sem_ano_upe (dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, item_upe) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement pst = null;
        try {
            connection = Conexao.conectar();
            pst = connection.prepareStatement(sql);
            pst.setTimestamp(1, Timestamp.valueOf(justificativa.getDataHoraPreenchimento()));
            pst.setDate(2, new java.sql.Date(justificativa.getDataJustificativa().getTime()));
            pst.setString(3, justificativa.getJustificativaRealizRealiz());
            pst.setString(4, justificativa.getJustificativaOrcRealiz());
            pst.setString(5, justificativa.getFuncionario().getChave());
            pst.setString(6, justificativa.getItemUpe());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(connection, pst, null);
        }
    }

   public List<JustificativaSemAnoUpe> getJustificativasGerencialPorPeriodo(List<String> itens, int semestreReferencia, int anoReferencia) {
    List<JustificativaSemAnoUpe> justificativasSemAnoUpe = new ArrayList<>();

    // Validação do semestre
    if (semestreReferencia < 1 || semestreReferencia > 2) {
        throw new IllegalArgumentException("Semestre inválido");
    }

    // Cálculo do período de 7 meses a partir do início do semestre
    int mesInicio = (semestreReferencia == 1) ? 1 : 7;
    LocalDateTime dataInicio = LocalDateTime.of(anoReferencia, mesInicio, 1, 0, 0);
    LocalDateTime dataFim = dataInicio.plusMonths(7);
    java.sql.Date dataReferencia = java.sql.Date.valueOf(dataInicio.toLocalDate());

    // Montagem da lista de placeholders
    String listaItens = itens.stream()
            .map(i -> "?")
            .collect(Collectors.joining(", "));

    String sql = "SELECT idJustificativa, dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, item_upe "
            + "FROM justificativa_sem_ano_upe "
            + "INNER JOIN ("
            + "    SELECT item_upe AS item, MAX(dataHoraPreenchimento) AS dataHora "
            + "    FROM justificativa_sem_ano_upe "
            + "    WHERE item_upe IN (" + listaItens + ") "
            + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
            + "    AND dataJustificativa = ? "
            + "    GROUP BY item_upe "
            + ") sub ON justificativa_sem_ano_upe.item_upe = sub.item AND justificativa_sem_ano_upe.dataHoraPreenchimento = sub.dataHora";

    try (Connection conn = Conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql)) {
        int index = 1;
        for (String item : itens) {
            pst.setString(index++, item);
        }
        pst.setTimestamp(index++, Timestamp.valueOf(dataInicio));
        pst.setTimestamp(index++, Timestamp.valueOf(dataFim));
        pst.setDate(index, dataReferencia);

        try (ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                JustificativaSemAnoUpe justificativaSemAnoUpe = new JustificativaSemAnoUpe();
                justificativaSemAnoUpe.setIdJustificativa(rs.getInt("idJustificativa"));
                justificativaSemAnoUpe.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                justificativaSemAnoUpe.setDataJustificativa(rs.getDate("dataJustificativa"));
                justificativaSemAnoUpe.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                justificativaSemAnoUpe.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                justificativaSemAnoUpe.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                justificativaSemAnoUpe.setItemUpe(rs.getString("item_upe"));
                justificativasSemAnoUpe.add(justificativaSemAnoUpe);
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }

    if (justificativasSemAnoUpe.isEmpty()) {
            return null;
        }
        return justificativasSemAnoUpe;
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

    String sql = "UPDATE justificativa_sem_ano_upe SET status_gestor = 1 "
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

    public List<JustificativaSemAnoUpe> verificarJustificativas(List<JustificativaSemAnoUpe> justificativas) {
        if (justificativas == null) {
            return new ArrayList<>();
        }
        for (JustificativaSemAnoUpe justificativa : justificativas) {
            java.sql.Date dataJustificativaDate = (java.sql.Date) justificativa.getDataJustificativa();
            LocalDate dataJustificativa = dataJustificativaDate.toLocalDate();
            int mesJustificativa = dataJustificativa.getMonthValue();
            int anoJustificativa = dataJustificativa.getYear();

            LocalDate inicioPeriodo = LocalDate.of(anoJustificativa, mesJustificativa, 1);
            LocalDate fimPeriodo = inicioPeriodo.plusMonths(7);

            if ((dataJustificativa.isEqual(inicioPeriodo) || dataJustificativa.isAfter(inicioPeriodo)) && dataJustificativa.isBefore(fimPeriodo)) {
                justificativa.setStatusEnvio(1);
            } else {
                justificativa.setStatusEnvio(0);
            }
        }

        return justificativas;
    }
    
}
