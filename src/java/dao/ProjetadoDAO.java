/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import models.Item;
import models.Projecao;
import models.Projetado;
import java.sql.SQLException;

/**
 *
 * @author T1092408
 */
public class ProjetadoDAO {
  


public List<Projetado> getProjetadosJustificativaMesByDependencia(Connection conn, Connection conndb2, int dependencia, List<Item> itens, int mesProjetado, int anoProjetado) throws SQLException {
    ProjecaoDAO projecaoDAO = new ProjecaoDAO(); 
    List<Projecao> projecoes = projecaoDAO.getProjecoesByDependencia(conn,conndb2, dependencia, itens);
    List<Projetado> valoresMes = new ArrayList<>();

    if (projecoes == null) {
        return null;
    }

    for (Projecao projecao : projecoes) {
        double valorMes;
        switch (mesProjetado) {
            case 1:
                valorMes = projecao.getJaneiro();
                break;
            case 2:
                valorMes = projecao.getFevereiro();
                break;
            case 3:
                valorMes = projecao.getMarco();
                break;
            case 4:
                valorMes = projecao.getAbril();
                break;
            case 5:
                valorMes = projecao.getMaio();
                break;
            case 6:
                valorMes = projecao.getJunho();
                break;
            case 7:
                valorMes = projecao.getJulho();
                break;
            case 8:
                valorMes = projecao.getAgosto();
                break;
            case 9:
                valorMes = projecao.getSetembro();
                break;
            case 10:
                valorMes = projecao.getOutubro();
                break;
            case 11:
                valorMes = projecao.getNovembro();
                break;
            case 12:
                valorMes = projecao.getDezembro();
                break;
            default:
                throw new IllegalArgumentException("Mês inválido: " + mesProjetado);
        }

        Projetado projetado = new Projetado();
        projetado.setValor(valorMes);
        projetado.setAnoProjetado(anoProjetado);
        projetado.setMesProjetado(mesProjetado);
        projetado.setItem(projecao.getItem()); // se o Projecao tiver o item
        valoresMes.add(projetado);
    }

    return valoresMes;
}

public List<Projetado> getAllProjetadosJustificativaMes(Connection conn, Connection conndb2, int mesProjetado, int anoProjetado) {
    ProjecaoDAO projecaoDAO = new ProjecaoDAO(); 
    List<Projecao> projecoes = projecaoDAO.getAllProjecoes(conn);
    List<Projetado> valoresMes = new ArrayList<>();

    if (projecoes == null) {
        return null;
    }

    for (Projecao projecao : projecoes) {
        double valorMes;
        switch (mesProjetado) {
            case 1:
                valorMes = projecao.getJaneiro();
                break;
            case 2:
                valorMes = projecao.getFevereiro();
                break;
            case 3:
                valorMes = projecao.getMarco();
                break;
            case 4:
                valorMes = projecao.getAbril();
                break;
            case 5:
                valorMes = projecao.getMaio();
                break;
            case 6:
                valorMes = projecao.getJunho();
                break;
            case 7:
                valorMes = projecao.getJulho();
                break;
            case 8:
                valorMes = projecao.getAgosto();
                break;
            case 9:
                valorMes = projecao.getSetembro();
                break;
            case 10:
                valorMes = projecao.getOutubro();
                break;
            case 11:
                valorMes = projecao.getNovembro();
                break;
            case 12:
                valorMes = projecao.getDezembro();
                break;
            default:
                throw new IllegalArgumentException("Mês inválido: " + mesProjetado);
        }

        Projetado projetado = new Projetado();
        projetado.setValor(valorMes);
        projetado.setAnoProjetado(anoProjetado);
        projetado.setMesProjetado(mesProjetado);
        projetado.setItem(projecao.getItem()); // se o Projecao tiver o item
        valoresMes.add(projetado);
    }

    return valoresMes;
}



}

