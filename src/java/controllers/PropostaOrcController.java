/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import interfaces.IDespesasPrevistas;
import interfaces.IPremissa;
import interfaces.IDispendio;
import services.PropostaOrcService;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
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
import utilities.JsonUtil;
import utilities.ResponseUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 *
 * @author T1092408
 */
@WebServlet("/PropostaOrcamentaria")
public class PropostaOrcController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Integer dependencia = Integer.parseInt(req.getParameter("dependencia"));
            String visao = req.getParameter("visao");
            String tipo = req.getParameter("tipo"); // novo parâmetro

            System.out.println("Parâmetro dependencia: " + dependencia);
            System.out.println("Parâmetro visao: " + visao);
            System.out.println("Parâmetro tipo: " + tipo);

            boolean isAudit = "audit".equalsIgnoreCase(visao);
            String json;

            if (dependencia == 8550) {
                if ("visualizacao".equalsIgnoreCase(tipo)) {
                    if (isAudit) {
                        System.out.println("entrou na audit (todas dependências)");
                        json = PropostaOrcService.obterDadosDespesasPrevistasTodasDependencia(true);
                    } else {
                        System.out.println("entrou na normal (todas dependências)");
                        json = PropostaOrcService.obterDadosDespesasPrevistasTodasDependencia(false);
                    }
                } else if ("preenchimento".equalsIgnoreCase(tipo)) {
                    if (isAudit) {
                        System.out.println("entrou na audit (por dependência)oiii ");
                        json = PropostaOrcService.obterDadosDespesasPrevistasPorDependenciasDirco(true);
                    } else {
                        System.out.println("entrou na normal (por dependência) oiiii");
                        json = PropostaOrcService.obterDadosDespesasPrevistasPorDependenciasDirco(false);
                    }
                } else {
                    throw new IllegalArgumentException("Tipo inválido: " + tipo);
                }
            } else {
                if (isAudit) {
                    System.out.println("entrou na audit (por dependência)");
                    json = PropostaOrcService.obterDadosDespesasPrevistasPorDependencia(dependencia, true);
                } else {
                    System.out.println("entrou na normal (por dependência)");
                    json = PropostaOrcService.obterDadosDespesasPrevistasPorDependencia(dependencia, false);
                }
            }

            res.setContentType("application/json");
            res.setCharacterEncoding("UTF-8");
            res.getWriter().write(json);

        } catch (SQLException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erro interno do servidor ao processar a solicitação."); // HTTP 500
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IllegalArgumentException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST,
                    "Parâmetro 'tipo' inválido."); // HTTP 400
        } catch (Exception ex) {
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
            System.out.println("entrei na classe"); 
        try {
            String json = JsonUtil.converterRequisicaoParaJson(req);
            System.out.println("JSON recebido POST : " + json);
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);

            String visao = root.get("visao").asText();
            String tipo = root.get("tipo").asText();
            boolean isAudit = "audit".equalsIgnoreCase(visao);

            if (tipo == null || tipo.isEmpty()) {
                throw new IllegalArgumentException("Parâmetro 'tipo' é obrigatório.");
            }

            switch (tipo.toLowerCase()) {
                case "despesas":
                    List<IDespesasPrevistas> inserts = JsonUtil.converterJsonParaDespesas(root.get("inserts").toString(), isAudit);
                    List<IDespesasPrevistas> updates = JsonUtil.converterJsonParaDespesas(root.get("updates").toString(), isAudit);

                    CompletableFuture<Void> insertFuture = CompletableFuture.runAsync(() -> {
                        if (!inserts.isEmpty()) {
                            try {
                                PropostaOrcService.salvarDespesasPrevistasEDispendios(inserts, isAudit);
                            } catch (SQLException e) {
                                throw new RuntimeException("Erro ao salvar despesas previstas", e);
                            }
                        }
                    });

                    CompletableFuture<Void> updateFuture = CompletableFuture.runAsync(() -> {
                        if (!updates.isEmpty()) {
                            try {
                                PropostaOrcService.atualizarDespesasPrevistas(updates, isAudit);
                            } catch (SQLException e) {
                                throw new RuntimeException("Erro ao atualizar despesas previstas", e);
                            }
                        }
                    });

                    CompletableFuture.allOf(insertFuture, updateFuture).join();
                    break;

                case "premissa":
                    System.out.println("PREMISSAS POST");

                    List<IPremissa> insertsPremissas = JsonUtil.converterJsonParaPremissas(root.get("inserts").toString());
                    List<IPremissa> updatesPremissas = JsonUtil.converterJsonParaPremissas(root.get("updates").toString());

                    CompletableFuture<Void> insertFuturePremissa = CompletableFuture.runAsync(() -> {
                        if (!insertsPremissas.isEmpty()) {
                            try {
                                PropostaOrcService.salvarPremissas(insertsPremissas, isAudit);
                            } catch (SQLException ex) {
                                Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, null, ex);
                            }
                        }
                    });

                    CompletableFuture<Void> updateFuturePremissa = CompletableFuture.runAsync(() -> {
                        if (!updatesPremissas.isEmpty()) {
                            try {
                                PropostaOrcService.atualizarPremissas(updatesPremissas, isAudit);
                            } catch (SQLException ex) {
                                Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, null, ex);
                            }
                        }
                    });

                    CompletableFuture.allOf(insertFuturePremissa, updateFuturePremissa).join();
                    break;
                default:
                    throw new IllegalArgumentException("Tipo de dado não reconhecido: " + tipo);
            }

            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_OK, "Operações concluídas com sucesso.");

        } catch (NullPointerException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro: Campo ausente ou nulo no JSON.");
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, "NullPointerException", ex);
        } catch (SQLException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno do servidor.");
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ParseException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro ao analisar a solicitação.");
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IllegalArgumentException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.WARNING, ex.getMessage(), ex);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        System.out.println("Entrei no PUT");
        try {
            String json = JsonUtil.converterRequisicaoParaJson(req);
            System.out.println("JSON recebido no PUT: " + json);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);

            String visao = root.get("visao").asText();
            String tipo = root.get("tipo").asText();
            boolean isAudit = "audit".equalsIgnoreCase(visao);

            if (tipo == null || tipo.isEmpty()) {
                throw new IllegalArgumentException("Parâmetro 'tipo' é obrigatório.");
            }

            switch (tipo.toLowerCase()) {
                case "dispendios":
                    JsonNode dadosNode = root.get("dados");
                    List<IDispendio> dispendios = JsonUtil.converterJsonParaDispendios(dadosNode.toString(), isAudit);

                    if (!dispendios.isEmpty()) {
                        PropostaOrcService.atualizarDispendios(dispendios, isAudit);
                    }
                    break;
//
//                case "premissa":
//                    System.out.println("PREMISSAS PUT");
//                    IPremissa premissa = JsonUtil.converterJsonParaPremissa(root.get("premissa").toString());
//
//                    if (premissa != null) {
//                        PropostaOrcService.atualizarPremissa(premissa, isAudit);
//                    } else {
//                        throw new IllegalArgumentException("Premissa não pode ser nula.");
//                    }
//                    break;

                default:
                    throw new IllegalArgumentException("Tipo de dado não reconhecido: " + tipo);
            }

            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_OK, "Operações concluídas com sucesso.");

        } catch (NullPointerException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro: Campo ausente ou nulo no JSON.");
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, "NullPointerException", ex);
        } catch (SQLException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno do servidor ao processar a solicitação.");
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (ParseException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "Erro ao analisar a solicitação. Verifique o formato dos dados enviados.");
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IllegalArgumentException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.WARNING, ex.getMessage(), ex);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        System.out.println("ENTROU DELETE");
        try {
            String visao = req.getParameter("visao");
            String idParam = req.getParameter("id");

            if (idParam == null || visao == null) {
                throw new IllegalArgumentException("Parâmetros 'id' e 'visao' são obrigatórios.");
            }

            int idDespesasPrevistas = Integer.parseInt(idParam);
            boolean isAudit = "audit".equalsIgnoreCase(visao);

            PropostaOrcService.deletarDespesasEDispendios(idDespesasPrevistas, isAudit);

            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_OK, "Despesa e dispendios deletados com sucesso."); // HTTP 200
        } catch (NumberFormatException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, "ID inválido. Deve ser um número inteiro.");
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, "Erro ao converter ID", ex);
        } catch (IllegalArgumentException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, "Parâmetros inválidos", ex);
        } catch (SQLException ex) {
            ResponseUtil.sendJsonResponse(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno ao deletar dados.");
            Logger.getLogger(PropostaOrcController.class.getName()).log(Level.SEVERE, "Erro SQL", ex);
        }
    }

}
