/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.SQLException;
import java.text.ParseException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import models.JustificativaMesAnterior;
import models.JustificativaMesAnteriorUpe;
import models.JustificativaMesAtual;
import models.JustificativaMesAtualUpe;
import models.JustificativaTriAno;
import models.JustificativaTriAnoUpe;
import models.JustificativaTriAnterior;
import models.JustificativaTriAnteriorUpe;
import models.JustificativaSemAno;
import models.JustificativaSemAnoUpe;
import models.JustificativaSemAnterior;
import models.JustificativaSemAnteriorUpe;
import models.JustificativaAno;
import models.JustificativaAnoUpe;
import services.JustificativaAnoService;
import services.JustificativaMesAnteriorService;
import services.JustificativaMesAtualService;
import services.JustificativaTriAnoService;
import services.JustificativaSemAnoService;
import services.JustificativaSemAnteriorService;
import services.JustificativaTriAnteriorService;
import utilities.JsonUtil;
import utilities.ResponseUtil;

/**
 *
 * @author T1092408
 */
@WebServlet("/justificativas")
public class JustificativaController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException, JsonProcessingException {
        System.out.println("Controller chamado");
        try {
            Integer dependencia = Integer.parseInt(req.getParameter("dependencia")); //HTTP 500
            System.out.println("Parâmetro/get: " + dependencia);
            String visao = req.getParameter("visao");
            System.out.println("Parâmetro visao: " + visao);
            Integer comparacao = Integer.parseInt(req.getParameter("comparacao"));
            System.out.println("comparacao: " + comparacao);
            String json = "";
            switch (dependencia) {
                case 9510:
                    System.out.println("entrou no case 9510");

                    switch (comparacao) {
                        case 0:
                            System.out.println("comparacao 0 selecionada");
                            json = JustificativaMesAtualService.obterJustificativaMesAtualGerencial();
                            break;
                        case 1:
                            System.out.println("comparacao 1 selecionada");
                            json = JustificativaMesAnteriorService.obterJustificativaMesAnteriorGerencial();
                            break;
                        case 2:
                            System.out.println("comparacao 2 selecionada");
                            json = JustificativaTriAnoService.obterJustificativaTriAnoGerencial();
                            break;
                        case 3:
                            System.out.println("comparacao 3 selecionada");
                            json = JustificativaTriAnteriorService.obterJustificativaTriAnteriorGerencial();
                            break;
                        case 4:
                            System.out.println("comparacao 4 selecionada");
                            json = JustificativaSemAnoService.obterJustificativaSemAnoGerencial();
                            break;
                        case 5:
                            System.out.println("comparacao 5 selecionada");
                            json = JustificativaSemAnteriorService.obterJustificativaSemAnteriorGerencial();
                            break;
                        case 6:
                            System.out.println("comparacao 6 selecionada");
                            json = JustificativaAnoService.obterJustificativaAnoGerencial();
                            break;
                        default:
                            System.out.println("Dependência inválida");
                            break;
                    }
                    break;
                case 8550:
                    System.out.println("entrou no case dirco");

                    switch (comparacao) {
                        case 0:
                            System.out.println("comparacao 0 selecionada");
                            json = JustificativaMesAtualService.obterJustificativaMesAtualTodasDependencias();
                            break;
                        case 1:
                            System.out.println("comparacao 1 selecionada");
                            json = JustificativaMesAnteriorService.obterJustificativaMesAnteriorTodasDependencias();
                            break;
                        case 2:
                            System.out.println("comparacao 2 selecionada");
                            json = JustificativaTriAnoService.obterJustificativaTriAnoTodasDependencias();
                            break;
                        case 3:
                            System.out.println("comparacao 3 selecionada");
                            json = JustificativaTriAnteriorService.obterJustificativaTriAnteriorTodasDependencias();
                            break;
                        case 4:
                            System.out.println("comparacao 4 selecionada");
                            json = JustificativaSemAnoService.obterJustificativaSemAnoTodasDependencias();
                            break;
                        case 5:
                            System.out.println("comparacao 5 selecionada");
                            json = JustificativaSemAnteriorService.obterJustificativaSemAnteriorTodasDependencias();
                            break;
                        case 6:
                            System.out.println("comparacao 6 selecionada");
                            json = JustificativaAnoService.obterJustificativaAnoTodasDependencias();
                            break;
                        default:
                            System.out.println("Dependência inválida");
                            break;
                    }
                    break;
                default:
                    System.out.println("entrou no case normal");

                    switch (comparacao) {
                        case 0:
                            System.out.println("comparacao 0 selecionada");
                            json = JustificativaMesAtualService.obterJustificativaMesAtualPorDependencia(dependencia);
                            break;
                        case 1:
                            System.out.println("comparacao 1 selecionada");
                            json = JustificativaMesAnteriorService.obterJustificativaMesAnteriorPorDependencia(dependencia);
                            break;
                        case 2:
                            System.out.println("comparacao 2 selecionada");
                            json = JustificativaTriAnoService.obterJustificativaTriAnoPorDependencia(dependencia);
                            break;
                        case 3:
                            System.out.println("comparacao 3 selecionada");
                            json = JustificativaTriAnteriorService.obterJustificativaTriAnteriorPorDependencia(dependencia);
                            break;
                        case 4:
                            System.out.println("comparacao 4 selecionada");
                            json = JustificativaSemAnoService.obterJustificativaSemAnoPorDependencia(dependencia);
                            break;
                        case 5:
                            System.out.println("comparacao 5 selecionada");
                            json = JustificativaSemAnteriorService.obterJustificativaSemAnteriorPorDependencia(dependencia);
                            break;
                        case 6:
                            System.out.println("comparacao 6 selecionada");
                            json = JustificativaAnoService.obterJustificativaAnoPorDependencia(dependencia);
                            break;
                        default:
                            System.out.println("Dependência inválida");
                            break;
                    }
                    break;
            }
            System.out.println("JSON no controler get/justificativa: " + json);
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
        System.out.println("ENTROU POST");
        try {

            String json = JsonUtil.converterRequisicaoParaJson(req);

            System.out.println("tentando converter o json" + json);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);

            int dependencia = root.get("dependencia").asInt();
            System.out.println("dependencia" + dependencia);
            Integer comparacao = root.get("comparacao").asInt();
            System.out.println("comparacao" + comparacao);

            JsonNode justificativasNode = root.get("justificativas");

            String tipoJustificativa = null;

            if (justificativasNode != null && justificativasNode.isArray() && justificativasNode.size() > 0) {
                JsonNode primeiraJustificativa = justificativasNode.get(0);
                tipoJustificativa = primeiraJustificativa.get("tipoJustificativa").asText();
                System.out.println("Tipo de Justificativa: " + tipoJustificativa);
                Integer periodoReferencia = primeiraJustificativa.get("periodoReferencia").asInt();
                System.out.println("periodoReferencia" + periodoReferencia);
                String idJustificativa = primeiraJustificativa.get("idJustificativa").asText();
                System.out.println("id Justificativa: " + idJustificativa);

            }

            System.out.println("POST - Dependência: " + dependencia);
            System.out.println("POST - Comparação: " + comparacao);

            List<JustificativaMesAtual> justificativasMesAtual;
            List<JustificativaMesAtualUpe> JustificativasMesAtualUpe;
            List<JustificativaMesAnterior> JustificativasMesAnterior;
            List<JustificativaMesAnteriorUpe> JustificativasMesAnteriorUpe;
            List<JustificativaTriAno> JustificativasTriAno;
            List<JustificativaTriAnoUpe> JustificativasTriAnoUpe;
            List<JustificativaTriAnterior> JustificativasTriAnterior;
            List<JustificativaTriAnteriorUpe> JustificativasTriAnteriorUpe;
            List<JustificativaSemAno> JustificativasSemAno;
            List<JustificativaSemAnoUpe> JustificativasSemAnoUpe;
            List<JustificativaSemAnterior> JustificativasSemAnterior;
            List<JustificativaSemAnteriorUpe> JustificativasSemAnteriorUpe;
            List<JustificativaAno> JustificativasAno;
            List<JustificativaAnoUpe> JustificativasAnoUpe;

            switch (dependencia) {
                case 9510:
                    System.out.println("POST - Entrou no case 9510");
                    switch (comparacao) {
                        case 0:
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasMesAtualUpe = JsonUtil.converterJsonParaJustificativasMesAtualUpe(json);
                                JustificativaMesAtualService.salvarJustificativasUpe(JustificativasMesAtualUpe);
                            } else {
                                System.out.println("do tipo item");
                                justificativasMesAtual = JsonUtil.converterJsonParaJustificativasMesAtual(json);
                                JustificativaMesAtualService.salvarJustificativas(justificativasMesAtual);

                            }
                            break;
                        case 1:
                            System.out.println("comparacao 1 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasMesAnteriorUpe = JsonUtil.converterJsonParaJustificativasMesAnteriorUpe(json);
                                JustificativaMesAnteriorService.salvarJustificativasUpe(JustificativasMesAnteriorUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasMesAnterior = JsonUtil.converterJsonParaJustificativasMesAnterior(json);
                                JustificativaMesAnteriorService.salvarJustificativas(JustificativasMesAnterior);
                            }
                            break;
                        case 2:
                            System.out.println("comparacao 2 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasTriAnoUpe = JsonUtil.converterJsonParaJustificativasTriAnoUpe(json);
                                JustificativaTriAnoService.salvarJustificativasUpe(JustificativasTriAnoUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasTriAno = JsonUtil.converterJsonParaJustificativasTriAno(json);
                                JustificativaTriAnoService.salvarJustificativas(JustificativasTriAno);
                            }

                            break;
                        case 3:
                            System.out.println("comparacao 3 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasTriAnteriorUpe = JsonUtil.converterJsonParaJustificativasTriAnteriorUpe(json);
                                JustificativaTriAnteriorService.salvarJustificativasUpe(JustificativasTriAnteriorUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasTriAnterior = JsonUtil.converterJsonParaJustificativasTriAnterior(json);
                                JustificativaTriAnteriorService.salvarJustificativas(JustificativasTriAnterior);
                            }

                            break;
                        case 4:
                            System.out.println("comparacao 4 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasSemAnoUpe = JsonUtil.converterJsonParaJustificativasSemAnoUpe(json);
                                JustificativaSemAnoService.salvarJustificativasUpe(JustificativasSemAnoUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasSemAno = JsonUtil.converterJsonParaJustificativasSemAno(json);
                                JustificativaSemAnoService.salvarJustificativas(JustificativasSemAno);
                            }

                            break;
                        case 5:
                            System.out.println("comparacao 5 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasSemAnteriorUpe = JsonUtil.converterJsonParaJustificativasSemAnteriorUpe(json);
                                JustificativaSemAnteriorService.salvarJustificativasUpe(JustificativasSemAnteriorUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasSemAnterior = JsonUtil.converterJsonParaJustificativasSemAnterior(json);
                                JustificativaSemAnteriorService.salvarJustificativas(JustificativasSemAnterior);
                            }

                            break;
                        case 6:
                            System.out.println("comparacao 6 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasAnoUpe = JsonUtil.converterJsonParaJustificativasAnoUpe(json);
                                JustificativaAnoService.salvarJustificativasUpe(JustificativasAnoUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasAno = JsonUtil.converterJsonParaJustificativasAno(json);
                                JustificativaAnoService.salvarJustificativas(JustificativasAno);
                            }

                            break;
                        default:
                            System.out.println("comparacao inválida");
                            break;
                    }
                    break;

                default:
                    System.out.println("POST - Entrou no case dirco/normal");
                    switch (comparacao) {
                        case 0:
                            System.out.println("comparacao 0 selecionada/POST");
                            justificativasMesAtual = JsonUtil.converterJsonParaJustificativasMesAtual(json);
                            JustificativaMesAtualService.salvarJustificativas(justificativasMesAtual);
                            break;
                        case 1:
                            System.out.println("comparacao 1 selecionada");
                            JustificativasMesAnterior = JsonUtil.converterJsonParaJustificativasMesAnterior(json);
                            JustificativaMesAnteriorService.salvarJustificativas(JustificativasMesAnterior);
                            break;
                        case 2:
                            System.out.println("comparacao 2 selecionada");
                            JustificativasTriAno = JsonUtil.converterJsonParaJustificativasTriAno(json);
                            JustificativaTriAnoService.salvarJustificativas(JustificativasTriAno);
                            break;
                        case 3:
                            System.out.println("comparacao 3 selecionada");
                            JustificativasTriAnterior = JsonUtil.converterJsonParaJustificativasTriAnterior(json);
                            JustificativaTriAnteriorService.salvarJustificativas(JustificativasTriAnterior);
                            break;
                        case 4:
                            System.out.println("comparacao 4 selecionada");
                            JustificativasSemAno = JsonUtil.converterJsonParaJustificativasSemAno(json);
                            JustificativaSemAnoService.salvarJustificativas(JustificativasSemAno);
                            break;
                        case 5:
                            System.out.println("comparacao 5 selecionada");
                            JustificativasSemAnterior = JsonUtil.converterJsonParaJustificativasSemAnterior(json);
                            JustificativaSemAnteriorService.salvarJustificativas(JustificativasSemAnterior);
                            break;
                        case 6:
                            System.out.println("comparacao 6 selecionada");
                            JustificativasAno = JsonUtil.converterJsonParaJustificativasAno(json);
                            JustificativaAnoService.salvarJustificativas(JustificativasAno);
                            break;
                        default:
                            System.out.println("comparacao inválida");
                            break;
                    }
                    break;

            }

            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_CREATED, "Justificativas salvas com sucesso.");

        } catch (NumberFormatException ex) {
            Logger.getLogger(JustificativaController.class
                    .getName()).log(Level.SEVERE, "Erro de conversão de parâmetros", ex);
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Parâmetros inválidos.");

        } catch (Exception ex) {
            Logger.getLogger(JustificativaController.class
                    .getName()).log(Level.SEVERE, "Erro inesperado", ex);
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro ao processar justificativas.");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            String json = JsonUtil.converterRequisicaoParaJson(req);
            System.out.println("tentando converter o json doPut " + json);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);
//            Integer dependencia = Integer.parseInt(req.getParameter("dependencia"));
            int dependencia = root.get("dependencia").asInt();
            System.out.println("dependencia" + dependencia);

            Integer comparacao = root.get("comparacao").asInt();
            System.out.println("comparacao" + comparacao);

            JsonNode justificativasNode = root.get("justificativas");

            String tipoJustificativa = null;

            if (justificativasNode != null && justificativasNode.isArray() && justificativasNode.size() > 0) {
                JsonNode primeiraJustificativa = justificativasNode.get(0);
                tipoJustificativa = primeiraJustificativa.get("tipoJustificativa").asText();
                System.out.println("Tipo de Justificativa: " + tipoJustificativa);
                Integer periodoReferencia = primeiraJustificativa.get("periodoReferencia").asInt();
                System.out.println("periodoReferencia" + periodoReferencia);
                String idJustificativa = primeiraJustificativa.get("idJustificativa").asText();
                System.out.println("id Justificativa: " + idJustificativa);

            }

            System.out.println("PUT - Dependência: " + dependencia);
            System.out.println("PUT - Comparação: " + comparacao);

            List<JustificativaMesAtual> justificativasMesAtual;
            List<JustificativaMesAtualUpe> JustificativasMesAtualUpe;
            List<JustificativaMesAnterior> JustificativasMesAnterior;
            List<JustificativaMesAnteriorUpe> JustificativasMesAnteriorUpe;
            List<JustificativaTriAno> JustificativasTriAno;
            List<JustificativaTriAnoUpe> JustificativasTriAnoUpe;
            List<JustificativaTriAnterior> JustificativasTriAnterior;
            List<JustificativaTriAnteriorUpe> JustificativasTriAnteriorUpe;
            List<JustificativaSemAno> JustificativasSemAno;
            List<JustificativaSemAnoUpe> JustificativasSemAnoUpe;
            List<JustificativaSemAnterior> JustificativasSemAnterior;
            List<JustificativaSemAnteriorUpe> JustificativasSemAnteriorUpe;
            List<JustificativaAno> JustificativasAno;
            List<JustificativaAnoUpe> JustificativasAnoUpe;

            switch (dependencia) {
                case 9510:
                    System.out.println("PUT - Entrou no case 9510");

                    switch (comparacao) {
                        case 0:
                            System.out.println("comparacao 0 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasMesAtualUpe = JsonUtil.converterJsonParaJustificativasMesAtualUpe(json);
                                JustificativaMesAtualService.atualizarJustificativasUpe(JustificativasMesAtualUpe);
                            } else {
                                System.out.println("do tipo item");
                                justificativasMesAtual = JsonUtil.converterJsonParaJustificativasMesAtual(json);
                                JustificativaMesAtualService.atualizarJustificativas(justificativasMesAtual);

                            }

                            break;
                        case 1:
                            System.out.println("comparacao 1 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasMesAnteriorUpe = JsonUtil.converterJsonParaJustificativasMesAnteriorUpe(json);
                                JustificativaMesAnteriorService.atualizarJustificativasUpe(JustificativasMesAnteriorUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasMesAnterior = JsonUtil.converterJsonParaJustificativasMesAnterior(json);
                                JustificativaMesAnteriorService.atualizarJustificativas(JustificativasMesAnterior);

                            }

                            break;
                        case 2:
                            System.out.println("comparacao 2 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasTriAnoUpe = JsonUtil.converterJsonParaJustificativasTriAnoUpe(json);
                                JustificativaTriAnoService.atualizarJustificativasUpe(JustificativasTriAnoUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasTriAno = JsonUtil.converterJsonParaJustificativasTriAno(json);
                                JustificativaTriAnoService.atualizarJustificativas(JustificativasTriAno);

                            }

                            break;
                        case 3:
                            System.out.println("comparacao 3 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasTriAnteriorUpe = JsonUtil.converterJsonParaJustificativasTriAnteriorUpe(json);
                                JustificativaTriAnteriorService.atualizarJustificativasUpe(JustificativasTriAnteriorUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasTriAnterior = JsonUtil.converterJsonParaJustificativasTriAnterior(json);
                                JustificativaTriAnteriorService.atualizarJustificativas(JustificativasTriAnterior);

                            }

                            break;
                        case 4:
                            System.out.println("comparacao 4 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasSemAnoUpe = JsonUtil.converterJsonParaJustificativasSemAnoUpe(json);
                                JustificativaSemAnoService.atualizarJustificativasUpe(JustificativasSemAnoUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasSemAno = JsonUtil.converterJsonParaJustificativasSemAno(json);
                                JustificativaSemAnoService.atualizarJustificativas(JustificativasSemAno);

                            }

                            break;
                        case 5:
                            System.out.println("comparacao 5 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasSemAnteriorUpe = JsonUtil.converterJsonParaJustificativasSemAnteriorUpe(json);
                                JustificativaSemAnteriorService.atualizarJustificativasUpe(JustificativasSemAnteriorUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasSemAnterior = JsonUtil.converterJsonParaJustificativasSemAnterior(json);
                                JustificativaSemAnteriorService.atualizarJustificativas(JustificativasSemAnterior);

                            }

                            break;
                        case 6:
                            System.out.println("comparacao 6 selecionada");
                            if (tipoJustificativa != null && tipoJustificativa.equals("empresa")) {
                                System.out.println("do tipo empresa");
                                JustificativasAnoUpe = JsonUtil.converterJsonParaJustificativasAnoUpe(json);
                                JustificativaAnoService.atualizarJustificativasUpe(JustificativasAnoUpe);
                            } else {
                                System.out.println("do tipo item");
                                JustificativasAno = JsonUtil.converterJsonParaJustificativasAno(json);
                                JustificativaAnoService.atualizarJustificativas(JustificativasAno);

                            }

                            break;
                        default:
                            System.out.println("comparacao inválida");
                            break;
                    }
                    break;

                default:
                    System.out.println("PUT - Entrou no case dirco/normal");

                    switch (comparacao) {
                        case 0:
                            System.out.println("comparacao 0 selecionada");
                            justificativasMesAtual = JsonUtil.converterJsonParaJustificativasMesAtual(json);
                            JustificativaMesAtualService.atualizarJustificativas(justificativasMesAtual);

                            break;
                        case 1:
                            System.out.println("comparacao 1 selecionada");
                            JustificativasMesAnterior = JsonUtil.converterJsonParaJustificativasMesAnterior(json);
                            JustificativaMesAnteriorService.atualizarJustificativas(JustificativasMesAnterior);
                            break;
                        case 2:
                            System.out.println("comparacao 2 selecionada");
                            JustificativasTriAno = JsonUtil.converterJsonParaJustificativasTriAno(json);
                            JustificativaTriAnoService.atualizarJustificativas(JustificativasTriAno);
                            break;
                        case 3:
                            System.out.println("comparacao 3 selecionada");
                            JustificativasTriAnterior = JsonUtil.converterJsonParaJustificativasTriAnterior(json);
                            JustificativaTriAnteriorService.atualizarJustificativas(JustificativasTriAnterior);
                            break;
                        case 4:
                            System.out.println("comparacao 4 selecionada");
                            JustificativasSemAno = JsonUtil.converterJsonParaJustificativasSemAno(json);
                            JustificativaSemAnoService.atualizarJustificativas(JustificativasSemAno);
                            break;
                        case 5:
                            System.out.println("comparacao 5 selecionada");
                            JustificativasSemAnterior = JsonUtil.converterJsonParaJustificativasSemAnterior(json);
                            JustificativaSemAnteriorService.atualizarJustificativas(JustificativasSemAnterior);
                            break;
                        case 6:
                            System.out.println("comparacao 6 selecionada");
                            JustificativasAno = JsonUtil.converterJsonParaJustificativasAno(json);
                            JustificativaAnoService.atualizarJustificativas(JustificativasAno);
                            break;
                        default:
                            System.out.println("comparacao inválida");
                            break;
                    }
                    break;

            }

            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_CREATED, "Justificativa salvas com sucesso."); //HTTP 201
        } catch (NullPointerException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro: Campo ausente ou nulo no JSON."); // HTTP 400
            Logger
                    .getLogger(ProjecaoController.class
                            .getName()).log(Level.SEVERE, "NullPointerException", ex);
        } catch (SQLException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno do servidor ao processar a solicitação."); //HTTP 500
            Logger
                    .getLogger(ProjecaoController.class
                            .getName()).log(Level.SEVERE, null, ex);
        } catch (ParseException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro ao analisar a solicitação. Verifique o formato dos dados enviados."); //HTTP 400
            Logger
                    .getLogger(ProjecaoController.class
                            .getName()).log(Level.SEVERE, null, ex);

        }

    }

}
