/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.util.ArrayList;
import java.io.IOException;
import java.util.List;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import services.PropostaOrcService;
import utilities.ResponseUtil;

/**
 *
 * @author T1092408
 */
@WebServlet("/status-gestor-prop-orc")
public class StatusPropOrcController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            // Recupera parâmetros da requisição
            String visao = req.getParameter("visao");
            String[] fksArray = req.getParameterValues("listaFk[]"); // vindo do AJAX
            int prefixoDependencia = Integer.parseInt(req.getParameter("prefixoDependencia"));

            // Converte FKs para lista de Integer
            List<Integer> fks = new ArrayList<>();
            if (fksArray != null) {
                for (String fk : fksArray) {
                    try {
                        fks.add(Integer.parseInt(fk));
                    } catch (NumberFormatException e) {
                        // Ignora valores inválidos
                    }
                }
            }

            // Define isAudit com base na visao
            boolean isAudit = "audit".equalsIgnoreCase(visao);

            System.out.println("Visão recebida: " + visao);
            System.out.println("isAudit: " + isAudit);
            System.out.println("Chamando validação do status gestor...");

            PropostaOrcService.validarStatusGestor(prefixoDependencia, fks, isAudit);

            // Retorna resposta de sucesso
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_OK, "Status gestor validado com sucesso.");
        } catch (NumberFormatException e) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Parâmetro inválido.");
        } catch (Exception e) {
            e.printStackTrace();
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro ao processar a solicitação.");
        }
    }
}
