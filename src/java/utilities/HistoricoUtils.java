/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package utilities;

import interfaces.IDespesasPrevistas;
import interfaces.IDispendio;
import interfaces.IPremissa;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.Objects;



/**
 *
 * @author T1092408
 */
public class HistoricoUtils {

//    ------------------------------------------ DISPENDIO ------------------------------------------------------------------
    public static boolean houveAlteracoesDispendio(ResultSet rs, IDispendio dispendio, boolean isAudit) throws SQLException {
        return !Objects.equals(rs.getString("natureza_despesa"), dispendio.getNaturezaDespesa())
                || !Objects.equals(rs.getString("situacao_despesa"), dispendio.getSituacaoDespesa())
                || !Objects.equals(rs.getString("alcada_despesa"), dispendio.getAlcadaDespesa())
                || !Objects.equals(rs.getDate("data_deliberacao"), dispendio.getDataDeliberacao())
                || !Objects.equals(rs.getInt("indice_previsto"), dispendio.getIndicePrevisto())
                || !Objects.equals(rs.getObject("janeiro", Double.class), dispendio.getJaneiro())
                || !Objects.equals(rs.getObject("fevereiro", Double.class), dispendio.getFevereiro())
                || !Objects.equals(rs.getObject("marco", Double.class), dispendio.getMarco())
                || !Objects.equals(rs.getObject("abril", Double.class), dispendio.getAbril())
                || !Objects.equals(rs.getObject("maio", Double.class), dispendio.getMaio())
                || !Objects.equals(rs.getObject("junho", Double.class), dispendio.getJunho())
                || !Objects.equals(rs.getObject("julho", Double.class), dispendio.getJulho())
                || !Objects.equals(rs.getObject("agosto", Double.class), dispendio.getAgosto())
                || !Objects.equals(rs.getObject("setembro", Double.class), dispendio.getSetembro())
                || !Objects.equals(rs.getObject("outubro", Double.class), dispendio.getOutubro())
                || !Objects.equals(rs.getObject("novembro", Double.class), dispendio.getNovembro())
                || !Objects.equals(rs.getObject("dezembro", Double.class), dispendio.getDezembro())
                || !Objects.equals(rs.getInt("anoReferencia"), dispendio.getAnoReferencia())
                || !Objects.equals(rs.getString("fkFuncionarioChave"), dispendio.getFuncionario().getChave())
                || !Objects.equals(
                        rs.getObject(isAudit ? "fk_despesas_previstas_audit" : "fk_despesas_previstas", Integer.class),
                        dispendio.getDespesasPrevistas()
                );
    }

    public static boolean todasColunasZeradasDispendio(ResultSet rs) throws SQLException {
        return rs.getTimestamp("dataHoraPreenchimento") == null
                && isEmpty(rs.getString("natureza_despesa"))
                && isEmpty(rs.getString("situacao_despesa"))
                && isEmpty(rs.getString("alcada_despesa"))
                && rs.getDate("data_deliberacao") == null
                && (rs.getObject("indice_previsto", Integer.class) == null || rs.getInt("indice_previsto") == 0)
                && isZeroOrNull(rs, "janeiro")
                && isZeroOrNull(rs, "fevereiro")
                && isZeroOrNull(rs, "marco")
                && isZeroOrNull(rs, "abril")
                && isZeroOrNull(rs, "maio")
                && isZeroOrNull(rs, "junho")
                && isZeroOrNull(rs, "julho")
                && isZeroOrNull(rs, "agosto")
                && isZeroOrNull(rs, "setembro")
                && isZeroOrNull(rs, "outubro")
                && isZeroOrNull(rs, "novembro")
                && isZeroOrNull(rs, "dezembro")
                && (rs.getObject("anoReferencia", Integer.class) == null || rs.getInt("anoReferencia") == 0);
    }

//    ------------------------------------------ DESPESAS PREVISTAS  ------------------------------------------------------------------
    public static boolean houveAlteracoesDespesasPrevistas(ResultSet rs, IDespesasPrevistas despesas, boolean isAudit) throws SQLException {
        return !Objects.equals(rs.getString("evento_rubrica"), despesas.getEventoRubrica())
                || !Objects.equals(rs.getString("num_contrato_nota"), despesas.getNumContratoNota())
                || !Objects.equals(rs.getString("descricao_contrato"), despesas.getDescricaoContrato())
                || !Objects.equals(rs.getDate("data_vencimento"), despesas.getDataVencimento())
                || !Objects.equals(rs.getString("observacao"), despesas.getObservacao())
                || rs.getInt("mes_previsto") != despesas.getMesPrevisto()
                || !Objects.equals(rs.getString("fkFuncionarioChave"), despesas.getFuncionario().getChave())
                || rs.getInt("status_gestor") != despesas.getStatusGestor()
                || !Objects.equals(
                        rs.getObject("cod_item") != null ? rs.getInt("cod_item") : null,
                        despesas.getItem() != null ? despesas.getItem().getIdItem() : null
                );
    }

    public static boolean todasColunasZeradasDespesasPrevistas(IDespesasPrevistas d) {
        return isEmpty(d.getEventoRubrica())
                && (d.getItem().getIdItem() == null || d.getItem().getIdItem() == 0)
                && isEmpty(d.getNumContratoNota())
                && isEmpty(d.getDescricaoContrato())
                && d.getDataVencimento() == null
                && isEmpty(d.getObservacao())
                && (d.getMesPrevisto() == null || d.getMesPrevisto() == 0)
                && (d.getFuncionario() == null || isEmpty(d.getFuncionario().getChave()))
                && (d.getStatusGestor() == null || d.getStatusGestor() == 0);
    }

//    ------------------------------------------  PREMISSAS   ------------------------------------------------------------------
    
    

public static boolean houveAlteracoesPremissa(ResultSet rs, IPremissa premissa, boolean isAudit) throws SQLException {
    return  !Objects.equals(rs.getString("premissa"), premissa.getPremissa())
            || !Objects.equals(rs.getString("fkFuncionarioChave"), premissa.getFuncionario().getChave());
}



public static boolean todasColunasZeradasPremissa(ResultSet rs) throws SQLException {
    return rs.getTimestamp("dataHoraPreenchimento") == null
            && isEmpty(rs.getString("premissa"))
            && isEmpty(rs.getString("fkFuncionarioChave"))
            && (rs.getObject("fkDependencia_prefixo", Integer.class) == null || rs.getInt("fkDependencia_prefixo") == 0)
            && (rs.getObject("status_gestor", Integer.class) == null || rs.getInt("status_gestor") == 0);
}





    private static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static boolean isZeroOrNull(ResultSet rs, String column) throws SQLException {
        Double value = rs.getObject(column, Double.class);
        return value == null || value == 0.0;
    }
}
