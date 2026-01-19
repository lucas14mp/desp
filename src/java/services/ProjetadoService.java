/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import dao.ProjetadoDAO;
import dao.ProjetadoUpeDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import models.Item;
import models.Projetado;
import models.ProjetadoUpe;
import java.sql.SQLException;

/**
 *
 * @author T1092408
 */
public class ProjetadoService {
    
    public static List<Projetado> obterProjetadosJustificativaMesByDependencia(Connection conn, Connection connd2b, int dependencia,List<Item> itens, int mesProjetado, int anoProjetado) throws SQLException {
        ProjetadoDAO dao = new ProjetadoDAO();
        return dao.getProjetadosJustificativaMesByDependencia(conn, connd2b, dependencia, itens, mesProjetado,  anoProjetado);
    }
    
    public static List<Projetado> obterProjetadosJustificativaMesTodasDependencias(Connection conn, Connection connd2b, int mesProjetado, int anoProjetado) throws SQLException {
        ProjetadoDAO dao = new ProjetadoDAO();
        return dao.getAllProjetadosJustificativaMes(conn, connd2b,  mesProjetado,  anoProjetado);
    }  
  
    
    public static List<ProjetadoUpe> obterProjetadosJustificativaMesByEmpresa(Connection conn, String itemUpe, String visao, int mesProjetado, int anoProjetado) {
        ProjetadoUpeDAO dao = new ProjetadoUpeDAO();
        return dao.getProjetadosJustificativaMesByEmpresa(conn, itemUpe, visao, mesProjetado,  anoProjetado);
    }
    
}
