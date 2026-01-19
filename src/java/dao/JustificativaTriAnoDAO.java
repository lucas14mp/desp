package dao;

import models.JustificativaTriAno;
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
//import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import models.Item;
import services.FuncionarioService;
import services.ItemService;
import java.sql.Date;

public class JustificativaTriAnoDAO {

    public static void updateJustificativaTriAno(JustificativaTriAno justificativaTriAno) throws SQLException {
        String sql = "UPDATE justificativa_tri_ano SET dataHoraPreenchimento = ?, justificativaRealizRealiz = ?, justificativaOrcRealiz = ?, fkFuncionarioChave = ? WHERE idJustificativa = ?";
        try ( Connection conn = Conexao.conectar();  PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setTimestamp(1, Timestamp.valueOf(justificativaTriAno.getDataHoraPreenchimento()));
            pst.setString(2, justificativaTriAno.getJustificativaRealizRealiz());
            pst.setString(3, justificativaTriAno.getJustificativaOrcRealiz());
            pst.setString(4, justificativaTriAno.getFuncionario().getChave());
            pst.setInt(5, justificativaTriAno.getIdJustificativa());
            pst.executeUpdate();
        }
    }

    public static void addJustificativaTriAno(JustificativaTriAno justificativaTriAno) {
        String sql = "INSERT INTO justificativa_tri_ano (dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, cod_item) VALUES (?, ?, ?, ?, ?, ?)";
        Connection connection = null;
        PreparedStatement pst = null;
        try {
            connection = Conexao.conectar();
            pst = connection.prepareStatement(sql);
            pst.setTimestamp(1, Timestamp.valueOf(justificativaTriAno.getDataHoraPreenchimento()));
            pst.setDate(2, new java.sql.Date(justificativaTriAno.getDataJustificativa().getTime()));
            pst.setString(3, justificativaTriAno.getJustificativaRealizRealiz());
            pst.setString(4, justificativaTriAno.getJustificativaOrcRealiz());
            pst.setString(5, justificativaTriAno.getFuncionario().getChave());
            pst.setInt(6, justificativaTriAno.getItem().getIdItem());
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            Conexao.fecharConexao(connection, pst, null);
        }
    }

    //metodo pra pegar por dependencia
    public List<JustificativaTriAno> getJustificativasRecentesPorPeriodoByDependencia(List<Item> itens, int trimestreReferencia, int anoReferencia) {
        List<JustificativaTriAno> justificativasTriAno = new ArrayList<>();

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

        String sql = "SELECT idJustificativa, dataHoraPreenchimento, dataJustificativa, justificativaRealizRealiz, justificativaOrcRealiz, fkFuncionarioChave, cod_item "
                + "FROM justificativa_tri_ano "
                + "INNER JOIN ("
                + "    SELECT cod_item AS item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_tri_ano "
                + "    WHERE cod_item IN (" + listaItens + ") "
                + "    AND dataHoraPreenchimento BETWEEN ? AND ? "
                + "    AND dataJustificativa = ? "
                + "    GROUP BY cod_item "
                + ") sub ON justificativa_tri_ano.cod_item = sub.item AND justificativa_tri_ano.dataHoraPreenchimento = sub.dataHora";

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
                    JustificativaTriAno justificativaTriAno = new JustificativaTriAno();
                    justificativaTriAno.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaTriAno.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaTriAno.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaTriAno.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaTriAno.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                    justificativaTriAno.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaTriAno.setItem(ItemService.obterItemPorId(null, null, rs.getInt("cod_item")));
                    justificativasTriAno.add(justificativaTriAno);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (justificativasTriAno.isEmpty()) {
            return null;
        }
        return justificativasTriAno;

    }

    public List<JustificativaTriAno> getAllJustificativasRecentesPorPeriodo(int trimestreReferencia, int anoReferencia) {
        System.out.println("trimestreReferencia:::" + trimestreReferencia);
        List<JustificativaTriAno> justificativasTriAno = new ArrayList<>();

        // Validação do trimestre
        if (trimestreReferencia < 1 || trimestreReferencia > 4) {
            throw new IllegalArgumentException("Trimestre inválido");
        }

        // Cálculo das datas
        int mesInicio = (trimestreReferencia - 1) * 3 + 1;
        LocalDateTime dataInicio = LocalDateTime.of(anoReferencia, mesInicio, 1, 0, 0);
        LocalDateTime dataFim = dataInicio.plusMonths(4);
        java.sql.Date dataReferencia = java.sql.Date.valueOf(dataInicio.toLocalDate());

        String sql = "SELECT j.* "
                + "FROM justificativa_tri_ano j "
                + "INNER JOIN ("
                + "    SELECT cod_item, MAX(dataHoraPreenchimento) AS dataHora "
                + "    FROM justificativa_tri_ano "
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
                    JustificativaTriAno justificativaTriAno = new JustificativaTriAno();
                    justificativaTriAno.setIdJustificativa(rs.getInt("idJustificativa"));
                    justificativaTriAno.setDataHoraPreenchimento(rs.getTimestamp("dataHoraPreenchimento").toLocalDateTime());
                    justificativaTriAno.setDataJustificativa(rs.getDate("dataJustificativa"));
                    justificativaTriAno.setJustificativaRealizRealiz(rs.getString("justificativaRealizRealiz"));
                    justificativaTriAno.setJustificativaOrcRealiz(rs.getString("justificativaOrcRealiz"));
                    justificativaTriAno.setFuncionario(FuncionarioService.obterFuncionario(null, rs.getString("fkFuncionarioChave")));
                    justificativaTriAno.setItem(ItemService.obterItemPorId(null, null, rs.getInt("cod_item")));

                    justificativasTriAno.add(justificativaTriAno);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (justificativasTriAno.isEmpty()) {
            return null;
        }
        return justificativasTriAno;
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

        String sql = "UPDATE justificativa_tri_ano SET status_gestor = 1 "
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

    public List<JustificativaTriAno> verificarJustificativas(List<JustificativaTriAno> justificativas) {
    if (justificativas == null) {
        return new ArrayList<>();
    }

    for (JustificativaTriAno justificativa : justificativas) {
        java.sql.Date dataJustificativaDate = (java.sql.Date) justificativa.getDataJustificativa();
        LocalDate dataJustificativa = dataJustificativaDate.toLocalDate();

        int mesJustificativa = dataJustificativa.getMonthValue();
        int anoJustificativa = dataJustificativa.getYear();

        LocalDate inicioPeriodo = LocalDate.of(anoJustificativa, mesJustificativa, 1);
        LocalDate fimPeriodo = inicioPeriodo.plusMonths(4);

            if ((dataJustificativa.isEqual(inicioPeriodo) || dataJustificativa.isAfter(inicioPeriodo))
                    && dataJustificativa.isBefore(fimPeriodo)) {
            justificativa.setStatusEnvio(1);
        } else {
            justificativa.setStatusEnvio(0);
        }
    }

    return justificativas;
}

}
