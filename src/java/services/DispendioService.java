/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import dao.DispendioDAO;
import dao.ProjecaoDAO;
import java.sql.SQLException;
import java.util.List;
import models.Dispendio;
import models.Item;
import interfaces.IDespesasPrevistas;
import interfaces.IDispendio;
import java.time.LocalDateTime;
import models.Projecao;

/**
 *
 * @author T1092408
 */
public class DispendioService {

    public static void atualizarDispendios(IDispendio dispendio, boolean isAudit) throws SQLException {
        System.out.println("entrei no atualizarDispendios no segundo service");
        DispendioDAO dao = new DispendioDAO();
        dao.updateDispendio(dispendio, isAudit);
    }

    public static void adicionarDispendios(int fkId, boolean isAudit, LocalDateTime dataHoraPreenchimento, String chaveFuncionario) throws SQLException {
        DispendioDAO dao = new DispendioDAO();
        dao.addDispendioComFk(fkId, isAudit, dataHoraPreenchimento, chaveFuncionario);
    }

    public static List<IDispendio> obterDispendiosPorAnoEDependencia(int ano, List<Integer> fkIds, boolean isAudit)
            throws SQLException {
        DispendioDAO dao = new DispendioDAO();
        List<IDispendio> listaSemStatusEnvio = dao.getDispendioByFk(ano, fkIds, isAudit);
        return dao.verificarStatusEnvio(listaSemStatusEnvio, isAudit);
    }

    public static List<IDispendio> obterDispendiosPorAnoETodasDependencia(int ano, boolean isAudit) throws SQLException {
        DispendioDAO dao = new DispendioDAO();
        List<IDispendio> listaSemStatusEnvio = dao.getAllDispendio(ano, isAudit);
        return dao.verificarStatusEnvio(listaSemStatusEnvio, isAudit);
    }

    public static void deletarDispendioPorFkDespesas(int fkDespesas, boolean isAudit) throws SQLException {
        DispendioDAO dao = new DispendioDAO();
        dao.deletarDispendioPorFkDespesas(fkDespesas, isAudit);
    }

    public static void validarStatusGestorPorFk(List<Integer> fkIds, boolean isAudit) throws SQLException {
        DispendioDAO dao = new DispendioDAO();
        dao.validacaoStatusGestor(fkIds, isAudit);
    }

}
