/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import dao.DespesasPrevistasDAO;
import java.sql.SQLException;
import java.util.List;
import models.DespesasPrevistas;
import models.Item;
import interfaces.IDespesasPrevistas;
import interfaces.IDispendio;

/**
 *
 * @author T1092408
 */
public class DespesasPrevistasService {

    public static void atualizarDespesasPrevistas(IDespesasPrevistas despesas, boolean isAudit) throws SQLException {
        System.out.println("oi atualizarDespesasPrevistas no service");
        DespesasPrevistasDAO dao = new DespesasPrevistasDAO();
        dao.updateDespesasPrevistas(despesas, isAudit);
    }

    public static void adicionarDespesasPrevistas(IDespesasPrevistas despesas, boolean isAudit) throws SQLException {
        DespesasPrevistasDAO dao = new DespesasPrevistasDAO();
        dao.addDespesasPrevistas(despesas, isAudit);
    }

    public static List<IDespesasPrevistas> obterDespesasPrevistasPorDependencia(int dependencia, List<Item> itens, boolean isAudit) throws SQLException {
        DespesasPrevistasDAO dao = new DespesasPrevistasDAO();
        List<IDespesasPrevistas> listaSemStatusEnvio = dao.getDespesasPrevistasByDependencia(dependencia, itens, isAudit);
        return dao.verificarStatusEnvioDespesas(listaSemStatusEnvio, isAudit);
    }

    public static List<IDespesasPrevistas> obterDespesasPrevistasTodasDependencia(boolean isAudit) throws SQLException {
        DespesasPrevistasDAO dao = new DespesasPrevistasDAO();
        List<IDespesasPrevistas> listaSemStatusEnvio = dao.getAllDespesasPrevistas(isAudit);
        return dao.verificarStatusEnvioDespesas(listaSemStatusEnvio, isAudit);
    }

    public static IDespesasPrevistas obterDespesasPrevistasPorId(int id, boolean isAudit) throws SQLException {
        DespesasPrevistasDAO dao = new DespesasPrevistasDAO();
        return dao.getDespesasPrevistasById(id, isAudit);
    }

    public static void deletarDespesasPrevistas(int idDespesasPrevistas, boolean isAudit) throws SQLException {
        DespesasPrevistasDAO dao = new DespesasPrevistasDAO();
        dao.deletarDespesasPrevistasPorId(idDespesasPrevistas, isAudit);
    }

    public static void validarStatusGestorDespesasPrevistas(List<Item> itens, boolean isAudit) throws SQLException {
        DespesasPrevistasDAO dao = new DespesasPrevistasDAO();
        dao.validacaoStatusGestorDespesasPrevistas(itens, isAudit);
    }

}
