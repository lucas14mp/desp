package controllers;

import java.io.IOException;
import java.util.List;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import models.Item;
import services.ItemService;
import services.ProjecaoService;
import services.ProjecaoUpeService;
import utilities.ResponseUtil;

@WebServlet("/status-gestor")
public class StatusController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            int prefixoDependencia = Integer.parseInt(req.getParameter("dependencia"));
            String visao = req.getParameter("visao");
            if (prefixoDependencia != 9510) {
                List<Item> listaItens = ItemService.obterItensPorDependencia(prefixoDependencia);
                System.out.println("entrei na validacao, controller");
                ProjecaoService.validarStatusGestor(prefixoDependencia, listaItens);
            } else {
                ProjecaoUpeService.validarStatusGestor(visao);

            }

            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_OK, "Projeções aprovadas com sucesso.");
        } catch (NumberFormatException e) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Parâmetro 'dependencia' inválido.");
        } catch (Exception e) {
            e.printStackTrace(); // Para log
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro ao processar a solicitação.");
        }
    }
}

