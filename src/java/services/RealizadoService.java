package services;

import dao.RealizadoDAO;
import models.Realizado;
import java.util.List;
import java.sql.Connection;

public class RealizadoService {

    /**
     * Recupera uma lista de objetos Realizado, que representam os valores realizados de itens orçamentários em um determinado período.
     *
     * @return Uma lista de objetos Realizado contendo os valores realizados, o ano e mês de referência, e o item orçamentário correspondente.
     */
    public static List<Realizado> obterTodosRealizados() {
        RealizadoDAO dao = new RealizadoDAO();
        return dao.getAllRealizados();
    }

    /**
     * Recupera uma lista de objetos Realizado, que representam os valores realizados de itens orçamentários a partir do mês atual no ano atual..
     *
     * @param idItem o ID do item para o qual os realizados serão obtidos.
     * @return os valores realizados, de um item, do mês atual e dos meses passados do ano atual
     */
    public static List<Realizado> obterRealizadosPeloItem(int idItem) {
        RealizadoDAO dao = new RealizadoDAO();
        return dao.getRealizadosDoAnoAtualByItem(idItem);
    }
    
    public static List<Realizado> obterRealizadosPorDependencia(int dependencia) {
        RealizadoDAO dao = new RealizadoDAO();
        return dao.getRealizadosDoAnoAtualByDependencia(dependencia);
    }
    
    public static List<Realizado> obterAllRealizadosJustificativaMes(Connection conn, Connection conndb2, int mesRealizado, int anoRealizado) {
        RealizadoDAO dao = new RealizadoDAO();
        return dao.getAllRealizadosJustificativaMes(conn, conndb2, mesRealizado, anoRealizado);

    }
    
    public static List<Realizado> obterRealizadosJustificativaMesByDependencia(Connection conn, Connection conndb2, int dependencia, int mesRealizado, int anoRealizado) {
        RealizadoDAO dao = new RealizadoDAO();
        return dao.getRealizadosJustificativaMesByDependencia(conn, conndb2, dependencia,  mesRealizado,  anoRealizado);
    }
    
    public static List<Realizado> obterRealizadosJustificativaMesTodasDependencias(Connection conn, Connection conndb2, int mesRealizado, int anoRealizado) {
        RealizadoDAO dao = new RealizadoDAO();
        return dao.getAllRealizadosJustificativaMes(conn, conndb2,   mesRealizado,  anoRealizado);
    }
    
    
}
