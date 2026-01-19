package controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.IOException;
import java.sql.SQLException;
import java.text.ParseException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import models.Projecao;
import models.ProjecaoUpe;
import services.ProjecaoService;
import services.ProjecaoUpeService;
import utilities.JsonUtil;
import utilities.ResponseUtil;

@WebServlet("/projecao")
public class ProjecaoController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException, JsonProcessingException {

        try {
            Integer dependencia = Integer.parseInt(req.getParameter("dependencia"));
            System.out.println("Parâmetro: " + dependencia);
            String visao = req.getParameter("visao");
            System.out.println("Parâmetro visao: " + visao);
            String json;
            switch (dependencia) {
                case 9510:
                    System.out.println("entrou na upe");
                    json = ProjecaoUpeService.obterDadosProjecaoUpePelaVisao(visao);
                    break;
                case 8550:
                    System.out.println("entrou na dirco");
                    json = ProjecaoService.obterDadosProjecaoTodasDependencias();
                    break;
                default:
                    System.out.println("entrou no normal");
                    json = ProjecaoService.obterDadosProjecaoPorDependencia(dependencia);
                    break;
            }
            System.out.println("JSON: " + json);
            res.setContentType("application/json");
            res.setCharacterEncoding("UTF-8");
            res.getWriter().write(json);
        } catch (SQLException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno do servidor ao processar a solicitação."); //HTTP 500
            Logger.getLogger(ProjecaoController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            String visao = req.getParameter("visao");
            String json = JsonUtil.converterRequisicaoParaJson(req);
//            System.out.println("########################################################" + json);
//            System.out.println("Projeção adicionada com sucesso");
            List<Projecao> projecoes;
            List<ProjecaoUpe> projecoesUpe;

            if (visao == null) {
                projecoes = JsonUtil.converterJsonParaProjecoes(json);
                ProjecaoService.salvarProjecoes(projecoes);
            } else if (visao.equals("gerencial") || visao.equals("societaria")) {
                projecoesUpe = JsonUtil.converterJsonParaProjecoesUpe(json);
                ProjecaoUpeService.salvarProjecoes(projecoesUpe, visao);

            }
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_CREATED, "Projeções salvas com sucesso."); //HTTP 201
        } catch (NullPointerException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro: Campo ausente ou nulo no JSON."); // HTTP 400
            Logger.getLogger(ProjecaoController.class.getName()).log(Level.SEVERE, "NullPointerException", ex);
        } catch (SQLException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno do servidor ao processar a solicitação."); //HTTP 500
            Logger.getLogger(ProjecaoController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ParseException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro ao analisar a solicitação. Verifique o formato dos dados enviados."); //HTTP 400
            Logger.getLogger(ProjecaoController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            String visao = req.getParameter("visao");
            System.out.println("visao: " + visao);
            String json = JsonUtil.converterRequisicaoParaJson(req);
//            System.out.println("########################################################" + json);
            System.out.println("Projeção editada com sucesso");
            List<Projecao> projecoes;
            List<ProjecaoUpe> projecoesUpe;
            if (visao == null) {
                System.out.println("entrou no atualizar projecao");
                projecoes = JsonUtil.converterJsonParaProjecoes(json);
                ProjecaoService.atualizarProjecoes(projecoes);
            } else if (visao.equals("gerencial") || visao.equals("societaria")) {
                projecoesUpe = JsonUtil.converterJsonParaProjecoesUpe(json);
                System.out.println("projecoesUpe: " + projecoesUpe);
                ProjecaoUpeService.atualizarProjecoes(projecoesUpe, visao);

            }
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_CREATED, "Projeções salvas com sucesso."); //HTTP 201
        } catch (NullPointerException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro: Campo ausente ou nulo no JSON."); // HTTP 400
            Logger.getLogger(ProjecaoController.class.getName()).log(Level.SEVERE, "NullPointerException", ex);
        } catch (SQLException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno do servidor ao processar a solicitação."); //HTTP 500
            Logger.getLogger(ProjecaoController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ParseException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro ao analisar a solicitação. Verifique o formato dos dados enviados."); //HTTP 400
            Logger.getLogger(ProjecaoController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
