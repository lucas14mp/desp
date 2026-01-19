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
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import models.Item;
import services.FuncionarioService;
import services.ItemService;
import models.JustificativaSemAno;
import services.JustificativaSemAnoService;
import java.sql.Date;

/**
 *
 * @author T1092408
 */
public class JustificativaSemAnoDAO {

    public static void updateJustificativaSemAno(JustificativaSemAno justificativaSemAno) throws SQLException {
        String sql = "UPDATE justificativa_sem_ano SET dataHoraPreenchimento = ?, justificativaRealizRealiz = ?, justificativaOrcRealiz = ?, fkFuncionarioChave = ? WHERE idJustificativa = ?";
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(justificativaSemAno.getDataHoraPreenchimento()));
            pst.setString(2, justificativaSemAno.getJustificativaRealizRealiz());
            pst.setString(3, justificativaSemAno.getJustificativaOrcRealiz());
            pst.setString(4, justificativaSemAno.getFuncionario().getChave());
            pst.setInt(5, justificativaSemAno.getIdJustificativa());
            pst.executeUpdate();
        }
    }

    public static void addJustificativaSemAno(JustificativaSemAno justificativaSemAno) {
        String sql = "INSERT INTO justificativa_sem_ano (dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, cod_item) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement pst = null;
        try {
            connection = Conexao.conectar();
            pst = connection.prepareStatement(sql);
            pst.setTimestamp(1, Timestamp.valueOf(justificativaSemAno.getDataHoraPreenchimento()));
            pst.setDate(2, new java.sql.Date(justificativaSemAno.getDataJustificativa().getTime()));
            pst.setString(3, justificativaSemAno.getJustificativaRealizRealiz());
            pst.setString(4, justificativaSemAno.getJustificativaOrcRealiz());
            pst.setString(5, justificativaSemAno.getFuncionario().getChave());
            pst.setInt(6, justificativaSemAno.getItem().getIdItem());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(connection, pst, null);
        }
    }

    //metodo pra pegar por dependencia
    public List<JustificativaSemAno> getJustificativasRecentesPorPeriodoByDependencia(List<Item> itens ,int semestreReferencia, int anoReferencia) {
        List<JustificativaSemAno> justificativasSemAno = new ArrayList<>();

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

        String sql = "SELECT idJustificativa, dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, cod_item "
                + "FROM justificativa_sem_ano "
                + "INNER JOIN ("
                + "    SELECT cod_item AS item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_sem_ano "
                + "    WHERE cod_item IN (" + listaItens + ") "
                + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
                + "    AND dataJustificativa = ? "
                + "    GROUP BY cod_item "
                + ") sub ON justificativa_sem_ano.cod_item = sub.item AND justificativa_sem_ano.dataHoraPreenchimento = sub.dataHora";

        try (Connection conn = Conexao.conectar(); PreparedStatement pst = conn.prepareStatement(sql)) {
            int index = 1;
            for (Item item : itens) {
                pst.setInt(index++, item.getIdItem());
            }
            pst.setTimestamp(index++, Timestamp.valueOf(dataInicio));
            pst.setTimestamp(index++, Timestamp.valueOf(dataFim));
            pst.setDate(index, dataReferencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    JustificativaSemAno justificativaSemAno = new JustificativaSemAno();
                    justificativaSemAno.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaSemAno.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaSemAno.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaSemAno.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaSemAno.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                    justificativaSemAno.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaSemAno.setItem(ItemService.obterItemPorId(null, null, rs.getInt("cod_item")));
                    justificativasSemAno.add(justificativaSemAno);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } 
        if (justificativasSemAno.isEmpty()) {
            return null;
        }
        return justificativasSemAno;
    }

    public List<JustificativaSemAno> getAllJustificativasRecentesPorPeriodo(int semestreReferencia, int anoReferencia) {
        List<JustificativaSemAno> justificativasSemAno = new ArrayList<>();

        // Validação do semestre
        if (semestreReferencia < 1 || semestreReferencia > 2) {
            throw new IllegalArgumentException("Semestre inválido");
        }

        // Cálculo do período de 7 meses a partir do início do semestre
        int mesInicio = (semestreReferencia == 1) ? 1 : 7;
        LocalDateTime dataInicio = LocalDateTime.of(anoReferencia, mesInicio, 1, 0, 0);
        LocalDateTime dataFim = dataInicio.plusMonths(7);
        java.sql.Date dataReferencia = java.sql.Date.valueOf(dataInicio.toLocalDate());

        String sql = "SELECT j.* "
                + "FROM justificativa_sem_ano j "
                + "INNER JOIN ("
                + "    SELECT cod_item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_sem_ano "
                + "    WHERE dataHoraPreenchimento BETWEEN ? AND ? "
                + "    AND dataJustificativa = ? "
                + "    GROUP BY cod_item "
                + ") sub ON j.cod_item = sub.cod_item AND j.dataHoraPreenchimento = sub.dataHora";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(dataInicio));
            pst.setTimestamp(2, Timestamp.valueOf(dataFim));
            pst.setDate(3, dataReferencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    JustificativaSemAno justificativaSemAno = new JustificativaSemAno();
                    justificativaSemAno.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaSemAno.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaSemAno.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaSemAno.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaSemAno.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                    justificativaSemAno.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaSemAno.setItem(ItemService.obterItemPorId(null, null, rs.getInt("cod_item")));

                    justificativasSemAno.add(justificativaSemAno);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        if (justificativasSemAno.isEmpty()) {
            return null;
        }
        return justificativasSemAno;
    }

// tentar mandar do front a data justificativa se nao, mandar List<JustificativaTriAno> justificativas
    public void validacaoStatusGestorJustificativa(int dependencia, List<Item> itens, Date dataJustificativaDate) {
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

        String sql = "UPDATE justificativa_sem_ano SET status_gestor = 1 "
                + "WHERE cod_item IN (" + listaItens + ") "
                + "AND dataHoraPreenchimento BETWEEN ? AND ? "
                + "AND DATE(dataJustificativa) = ?";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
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

    public List<JustificativaSemAno> verificarJustificativas(List<JustificativaSemAno> justificativas) {
        if (justificativas == null) {
            return new ArrayList<>();
        }
        for (JustificativaSemAno justificativa : justificativas) {
            java.sql.Date dataJustificativaDate = (java.sql.Date) justificativa.getDataJustificativa();
            LocalDate dataJustificativa = new java.sql.Date(dataJustificativaDate.getTime()).toLocalDate();
            int mesJustificativa = dataJustificativa.getMonthValue();
            int anoJustificativa = dataJustificativa.getYear();

            LocalDate inicioPeriodo = LocalDate.of(anoJustificativa, mesJustificativa, 1);
            LocalDate fimPeriodo = inicioPeriodo.plusMonths(7);

            if ((dataJustificativa.isEqual(inicioPeriodo) || dataJustificativa.isAfter(inicioPeriodo)) && dataJustificativa.isBefore(fimPeriodo)){

                justificativa.setStatusEnvio(1);
            } else {
                justificativa.setStatusEnvio(0);
            }
        }

        return justificativas;
    }
}
