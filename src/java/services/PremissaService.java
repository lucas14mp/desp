/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import interfaces.IPremissa;
import dao.PremissaDAO;
import java.sql.SQLException;
import java.util.List;

public class PremissaService {

    public static void atualizarPremissas(IPremissa premissa, boolean isAudit) throws SQLException {
        System.out.println("Entrando no método atualizarPremissas no Service");
        PremissaDAO dao = new PremissaDAO();
        dao.updatePremissa(premissa, isAudit);
    }

    public static void adicionarPremissas(IPremissa premissa, boolean isAudit) throws SQLException {
        System.out.println("Entrando no método adicionarPremissas no Service");
        PremissaDAO dao = new PremissaDAO();
        dao.addPremissa(premissa, isAudit);
    }

    public static IPremissa obterPremissaPorAnoEDependencia(int dependencia, boolean isAudit) throws SQLException {
        System.out.println("Entrando no método obterPremissasPorAnoEDependencia no Service");
        PremissaDAO dao = new PremissaDAO();
        return dao.getPremissaByDependencia(dependencia, isAudit);
    }

    public static List<IPremissa> obterPremissasPorAnoETodasDependencias(boolean isAudit) throws SQLException {
        System.out.println("Entrando no método obterPremissasPorAnoETodasDependencias no Service");
        PremissaDAO dao = new PremissaDAO();
        return dao.getAllPremissas(isAudit);
    }

    public static void validacaoStatusGestorPremissas(int dependencia, boolean isAudit) {
        System.out.println("Entrando no método validacaoStatusGestorPremissas no Service");
        PremissaDAO dao = new PremissaDAO();
        dao.validacaoStatusGestor(dependencia, isAudit);
    }

    public static void validarStatusGestor(int dependencia, boolean isAudit) throws SQLException {
        PremissaDAO dao = new PremissaDAO();
        dao.validacaoStatusGestor(dependencia, isAudit);
    }

}
