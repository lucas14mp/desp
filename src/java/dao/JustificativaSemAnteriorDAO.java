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
import models.JustificativaSemAnterior;
import services.FuncionarioService;
import services.ItemService;

import java.sql.Date;

public class JustificativaSemAnteriorDAO {

    public static void updateJustificativaSemAnterior(JustificativaSemAnterior justificativa) throws SQLException {
        String sql = "UPDATE justificativa_sem SET dataHoraPreenchimento = ?, justificativaRealizRealiz = ?,   fkFuncionarioChave = ?  WHERE idJustificativa = ?";
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(justificativa.getDataHoraPreenchimento()));
            pst.setString(2, justificativa.getJustificativaRealizRealiz());
            pst.setString(3, justificativa.getFuncionario().getChave());
            pst.setInt(4, justificativa.getIdJustificativa());
            pst.executeUpdate();
        }
    }

    public static void addJustificativaSemAnterior(JustificativaSemAnterior justificativa) {
        String sql = "INSERT INTO justificativa_sem (dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, fkFuncionarioChave, cod_item) VALUES ( ?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement pst = null;
        try {
            connection = Conexao.conectar();
            pst = connection.prepareStatement(sql);
            pst.setTimestamp(1, Timestamp.valueOf(justificativa.getDataHoraPreenchimento()));
            pst.setDate(2, new java.sql.Date(justificativa.getDataJustificativa().getTime()));
            pst.setString(3, justificativa.getJustificativaRealizRealiz());
            pst.setString(4, justificativa.getFuncionario().getChave());
            pst.setInt(5, justificativa.getItem().getIdItem());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(connection, pst, null);
        }
    }

    //metodo pra pegar por dependencia
    public List<JustificativaSemAnterior> getJustificativasRecentesPorPeriodoByDependencia(List<Item> itens, int semestreReferencia, int anoReferencia) {
        List<JustificativaSemAnterior> justificativasSemAnterior = new ArrayList<>();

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

        String sql = "SELECT idJustificativa, dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, fkFuncionarioChave, cod_item "
                + "FROM justificativa_sem "
                + "INNER JOIN ("
                + "    SELECT cod_item AS item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_sem "
                + "    WHERE cod_item IN (" + listaItens + ") "
                + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
                + "    AND dataJustificativa = ? "
                + "    GROUP BY cod_item "
                + ") sub ON justificativa_sem.cod_item = sub.item AND justificativa_sem.dataHoraPreenchimento = sub.dataHora";

        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            int index = 1;
            for (Item item : itens) {
                pst.setInt(index++, item.getIdItem());
            }
            pst.setTimestamp(index++, Timestamp.valueOf(dataInicio));
            pst.setTimestamp(index++, Timestamp.valueOf(dataFim));
            pst.setDate(index, dataReferencia);

            try ( ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    JustificativaSemAnterior justificativaSemAnterior = new JustificativaSemAnterior();
                    justificativaSemAnterior.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaSemAnterior.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaSemAnterior.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaSemAnterior.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaSemAnterior.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaSemAnterior.setItem(ItemService.obterItemPorId(null, null, rs.getInt("cod_item")));
                    justificativasSemAnterior.add(justificativaSemAnterior);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (justificativasSemAnterior.isEmpty()) {
            return null;
        }
        return justificativasSemAnterior;
    }
    
    public List<JustificativaSemAnterior> getAllJustificativasRecentesPorPeriodo(int semestreReferencia, int anoReferencia) {
        List<JustificativaSemAnterior> justificativasSemAnterior = new ArrayList<>();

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
                    JustificativaSemAnterior justificativaSemAnterior = new JustificativaSemAnterior();
                    justificativaSemAnterior.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaSemAnterior.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaSemAnterior.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaSemAnterior.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaSemAnterior.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaSemAnterior.setItem(ItemService.obterItemPorId(null, null, rs.getInt("cod_item")));

                    justificativasSemAnterior.add(justificativaSemAnterior);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        if (justificativasSemAnterior.isEmpty()) {
            return null;
        }
        return justificativasSemAnterior;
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

        String sql = "UPDATE justificativa_sem SET status_gestor = 1 "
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

    public List<JustificativaSemAnterior> verificarJustificativas(List<JustificativaSemAnterior> justificativas) {
        if (justificativas == null) {
            return new ArrayList<>();
        }
        for (JustificativaSemAnterior justificativa : justificativas) {
            java.sql.Date dataJustificativaDate = (java.sql.Date) justificativa.getDataJustificativa();
            LocalDate dataJustificativa = new java.sql.Date(dataJustificativaDate.getTime()).toLocalDate();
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
