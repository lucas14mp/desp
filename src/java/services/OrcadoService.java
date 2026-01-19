package services;

import dao.OrcadoDAO;
import models.Orcado;
import java.sql.SQLException;
import java.util.List;
import java.sql.Connection;

public class OrcadoService {

    /**
     * Recupera uma lista de todos os objetos Orcado, que representam os valores orçados de itens orçamentários para o ano atual.
     *
     * @return uma lista de objetos Orcado contendo os valores orçados.
     * @throws java.sql.SQLException
     */
    public static List<Orcado> obterOrcados() throws SQLException {
        OrcadoDAO dao = new OrcadoDAO();
        return dao.getAllOrcados();
    }

    /**
     * Recupera um objeto Orcado, que representa o valor orçado de um item orçamentário para o ano atual.
     *
     * @param idItem o ID do item para o qual o valor orçado será obtido.
     * @return um objeto Orcado contendo o valor orçado para o ano atual.
     * @throws java.sql.SQLException
     */
    public static Orcado obterOrcadoPorItem(int idItem) throws SQLException {
        OrcadoDAO dao = new OrcadoDAO();
        return dao.getOrcadoByItem(idItem);
    }
    
    public static List<Orcado> obterOrcadosJustificativaMesByDependencia(Connection conn, Connection conndb2, int idDependencia, int mesOrcado, int anoOrcado) throws SQLException {
        OrcadoDAO dao = new OrcadoDAO();
        return dao.getOrcadosJustificativaMesByDependencia(conn, conndb2, idDependencia, mesOrcado, anoOrcado);
    }
    
    public static List<Orcado> obterOrcadosJustificativaMesTodasDependencias(Connection conn, Connection conndb2, int mesOrcado, int anoOrcado) throws SQLException {
        OrcadoDAO dao = new OrcadoDAO();
        return dao.getAllOrcadosJustificativaMes(conn, conndb2, mesOrcado, anoOrcado);
    }
}
