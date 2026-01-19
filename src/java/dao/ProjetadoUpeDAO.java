/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import models.Empresa;
import models.ProjecaoUpe;
import models.ProjetadoUpe;
import services.EmpresaService;

/**
 *
 * @author T1092408
 */
public class ProjetadoUpeDAO {

    public List<ProjetadoUpe> getProjetadosJustificativaMesByEmpresa(Connection conn, String itemUpe, String visao, int mesProjetado, int anoProjetado) {
        Empresa empresa = EmpresaService.obterEmpresaPeloItemUpe(conn, itemUpe);
        Integer prefixo = empresa.getPrefixo();
        String tipoEmpresa = empresa.getTipo();

        ProjecaoUpeDAO projecaoUpeDAO = new ProjecaoUpeDAO();
        ProjecaoUpe projecao = projecaoUpeDAO.getProjecaoMaisRecentePorItemUpe(conn, itemUpe);
        List<ProjetadoUpe> valoresMes = new ArrayList<>();

        if (projecao == null) {
            return null;
        }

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

        ProjetadoUpe projetado = new ProjetadoUpe();
        projetado.setValor(valorMes);
        projetado.setAnoProjetado(anoProjetado);
        projetado.setMesProjetado(mesProjetado);
        projetado.setEmpresa(empresa);
        valoresMes.add(projetado);

        return valoresMes;
    }

}
