<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix = "c" uri = "http://java.sun.com/jsp/jstl/core" %>
<%--<jsp:useBean id="justificativaDAO" class="dao.JustificativaMesDAO"/>--%>
<!DOCTYPE html>
<html>
    <head>
        <meta charset="UTF-8">
        <title>Página Inicial</title>
        <link rel="shortcut icon" href="./resources/img/favicon.png" type="image/x-icon">

        <!-- CDN jQuery -->
        <script src="https://ajax.googleapis.com/ajax/libs/jquery/3.7.1/jquery.min.js"></script>
        
        <!-- CDN jQuery Confirm -->
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/jquery-confirm/3.3.4/jquery-confirm.min.css">
        <script src="https://cdnjs.cloudflare.com/ajax/libs/jquery-confirm/3.3.4/jquery-confirm.min.js"></script>

        <!-- Latest compiled and minified CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

        <!-- Latest compiled JavaScript -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

        <!-- Biblioteca Icones Bootstrap -->
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <!-- CSS da página -->
        <link rel="stylesheet" href="./resources/css/style.css">
    </head>
    <body>
        <header class="d-flex align-items-center justify-content-center border-bottom bg-white w-100">
            <div class="row w-100">
                <div class="col-6">
                    <div class="d-flex align-items-center justify-content-start px-2">
                        <div class="bg-azul-banco d-flex justify-content-center align-items-center rounded" style="width: 50px; height: 50px;">
                            <img src="./resources/img/logo_bb_branca.png" alt="Banco do Brasil" class="logo-bb"/>
                        </div>
                        <div class="ms-2">
                            <h4 style="font-size: 22px; margin: 0; font-weight: bold" class="text-azul-escuro-banco">Despesas</h4>
                            <h5 style="font-size: 16px; margin: 0; margin-top: 4px" class="text-azul-banco fw-semibold" id="dependencia"></h5>
                        </div>
                    </div>
                </div>
                <div class="col-6">
                    <div class="d-flex align-items-center justify-content-end px-2">
                        <h5 style="font-size: 16px; margin: 0; margin-top: 4px" class="text-azul-banco fw-bold">Olá, <span id="usuario"></span></h5>
                        <div class="ms-2">
                            <img src="" alt="Foto usuário" id="avatar" style="width: 50px; height: 50px; border-radius: 999px;"/>
                        </div>
                    </div>
                </div>
            </div>
        </header>
        <main class="p-4 w-100 d-flex flex-column justify-content-center align-items-center my-4" style="height: 100%">
            <div>
                <h1 class="fs-3 text-preto text-center fw-bold">Planejamento Orçamentário e Projeções</h1>
                <h2 class="fs-5 text-center text-cinza fw-normal">Cada uma dessas opções oferece uma visão detalhada e <br> específica para melhor planejar e gerenciar seus recursos.</h2>
            </div>
            <div class="mt-4 w-100">
                <div class="container d-flex justify-content-center column-gap-4">
                    <a href="./views/projecao/projecao.jsp" class="d-block text-decoration-none">
                        <div style="width: 280px; height: 230px" class=" bg-white rounded shadow-sm p-4 d-flex flex-column justify-content-center align-items-center mb-1">
                            <img src="./resources/img/icone-projecao.png" alt="Projeções" class="icone-card"/>
                            <div class="d-flex flex-column row-gap-2">
                                <h4 class="fw-bold text-azul-banco text-center" style="font-size: 20px; margin: 0px">Projeções</h4>
                                <p class="text-center text-cinza" style="font-size: 14px; margin: 0px">Processo de projeção de gastos mensais e comparações entre valores projetados, orçados e realizados</p>
                                <h5 class="text-azul-banco text-center" style="font-size: 14px; margin: 0px">Ver mais <i class="bi bi-arrow-right"></i></h5>
                            </div>
                        </div>
                    </a>
                    <a href="views/propostaOrcamentaria/propostaOrcamentaria.jsp" class="d-block text-decoration-none">
                        <!--COLOCAR NO LINK DEPOIS disabled-link--> 
                      <div style="width: 280px; height: 230px" class=" bg-white rounded shadow-sm p-4 d-flex flex-column justify-content-center align-items-center mb-1">

                            <img src="./resources/img/icone-porpostas.png" alt="Propostas Orçamentárias" class="icone-card"/>
                            <div class="d-flex flex-column row-gap-2">
                                <h4 class="fw-bold text-azul-banco text-center" style="font-size: 20px; margin: 0px">Propostas Orçamentárias</h4>
                                <p class="text-center text-cinza" style="font-size: 14px; margin: 0px">Processo de definição do orçamento.</p>
                                <h5 class="text-azul-banco text-center" style="font-size: 14px; margin: 0px">Ver mais <i class="bi bi-arrow-right"></i></h5>
                            </div>
                        </div>
                    </a>
                    <a href="#" class="d-block text-decoration-none">
                        <div style="width: 280px; height: 230px" class="disabled-link rounded shadow-sm p-4 d-flex flex-column justify-content-center align-items-center mb-1">
                            <img src="./resources/img/icone-acompanhamento.png" alt="Acompanhamento" class="icone-card"/>
                            <div class="d-flex flex-column row-gap-2">
                                <h4 class="fw-bold text-azul-banco text-center" style="font-size: 20px; margin: 0px">Acompanhamento</h4>
                                <p class="text-center text-cinza" style="font-size: 14px; margin: 0px">Processo de comparação de propostas orçamentárias, com variações e descrições mensais.</p>
                                <h5 class="text-azul-banco text-center" style="font-size: 14px; margin: 0px">Ver mais <i class="bi bi-arrow-right"></i></h5>
                            </div>
                        </div>
                    </a>
                    <a href="#" class="d-block text-decoration-none">
                        <div style="width: 280px; height: 230px" class=" bg-white rounded shadow-sm p-4 d-flex flex-column  justify-content-center align-items-center mb-1">
                            <img src="./resources/img/icone-gerencial.png" alt="Gerencial Base" class="icone-card"/>
                            <div class="d-flex flex-column row-gap-2">
                                <h4 class="fw-bold text-azul-banco text-center" style="font-size: 20px; margin: 0px">Gerencial Base</h4>
                                <p class="text-center text-cinza" style="font-size: 14px; margin: 0px">Processo de remanejamento de orçamento e análise dos valores.</p>
                                <h5 class="text-azul-banco text-center" style="font-size: 14px; margin: 0px">Ver mais <i class="bi bi-arrow-right"></i></h5>
                            </div>
                        </div>
                    </a>
                </div>
            </div>
        </main>

        <!--  Login Provisório -->
        <script src="resources/js/home/login.js"></script>
    </body>
</html>

