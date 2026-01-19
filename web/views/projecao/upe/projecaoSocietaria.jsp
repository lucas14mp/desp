<%-- 
    Document   : projecaoSocietaria
    Created on : 28 de abr. de 2025, 14:48:35
    Author     : T1091905 - Arthur de Souza Leite
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Projeção Societária</title>
        <link rel="shortcut icon" href="../../../resources/img/favicon.png" type="image/x-icon">

        <!-- CDN jQuery -->
        <script src="https://ajax.googleapis.com/ajax/libs/jquery/3.7.1/jquery.min.js"></script>

        <!-- CDN jQuery Confirm -->
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/jquery-confirm/3.3.4/jquery-confirm.min.css">
        <script src="https://cdnjs.cloudflare.com/ajax/libs/jquery-confirm/3.3.4/jquery-confirm.min.js"></script>

        <!-- jQuery Mask -->
        <script src="https://cdnjs.cloudflare.com/ajax/libs/jquery.mask/1.14.16/jquery.mask.js"  integrity="sha512-0XDfGxFliYJPFrideYOoxdgNIvrwGTLnmK20xZbCAvPfLGQMzHUsaqZK8ZoH+luXGRxTrS46+Aq400nCnAT0/w==" crossorigin="anonymous" referrerpolicy="no-referrer"></script>

        <!-- Biblioteca Icones Bootstrap -->
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

        <!-- Latest compiled and minified CSS -->
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

        <!-- Latest compiled JavaScript -->
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

        <!-- CSS da página -->
        <link rel="stylesheet" href="../../../resources/css/style.css">
    </head>
    <body>
        <header class="d-flex align-items-center justify-content-center border-bottom bg-white w-100">
            <div class="row w-100">
                <div class="col-2">
                    <h1 id="gerencial"></h1>
                        <div class="d-flex align-items-center justify-content-start px-2">
                            <div class="bg-azul-banco d-flex justify-content-center align-items-center rounded" style="width: 50px; height: 50px;">
                                <img src="../../../resources/img/logo_bb_branca.png" alt="Banco do Brasil" class="logo-bb"/>
                            </div>
                            <div class="ms-2">
                                <h4 style="font-size: 22px; margin: 0; font-weight: bold" class="text-azul-escuro-banco">Despesas</h4>
                                <h5 style="font-size: 16px; margin: 0; margin-top: 4px" class="text-azul-banco fw-semibold" id="dependencia"></h5>
                            </div>
                        </div>
                </div>
                <div class="col-6">
                    <div class="d-flex column-gap-4 justify-content-center px-2">
                        <a href="../../../index.jsp" class="text-azul-banco text-center text-decoration-none fw-semibold d-block py-2">Página inicial</a>
                        <a href="projecao.jsp" class="text-azul-banco text-center text-decoration-none fw-semibold d-block py-2 border-bottom border-azul-banco">Projeções</a>
                    </div>
                </div>
                <div class="col-4">
                    <div class="d-flex align-items-center justify-content-end px-2">
                        <h5 style="font-size: 16px; margin: 0; margin-top: 4px" class="text-azul-banco fw-bold">Olá, <span id="usuario">Usuário</span></h5>
                        <div class="ms-2">
                            <img src="" alt="Foto usuário" id="avatar" style="width: 50px; height: 50px; border-radius: 999px;"/>
                        </div>
                    </div>
                </div>
            </div>
        </header>
        <main class="container-fluid">
            <div class="row h-100">
                <div class="col-1 bg-white">
                    <div class="mt-2">
                        <div class="d-flex w-100 justify-content-between align-items-center" id="btnOpen">
                            <h4 class="px-3 py-2 w-100 text-cinza fs-5 m-0">Menu</h4>
                            <div><i class="bi bi-list fs-3 text-cinza"></i></div>
                        </div>
                    </div>
                </div>
                <div class="col-2 bg-white" hidden>
                    <div class="mt-2" id="div-menu-closed">
                        <div class="d-flex w-100 justify-content-between align-items-center" id="btnClose">
                            <h4 class="px-3 py-2 w-100 text-cinza fs-5">Menu</h4>
                            <div><i class="bi bi-x text-cinza fs-3"></i></div>
                        </div>
                        <a href="justificativasUpe.jsp" class="text-decoration-none text-cinza d-block px-3 py-2 w-100 text-start rounded fs-6 btn-menu mt-2">
                            <i class="bi bi-cart-fill"></i>  Justificativas das Comparações
                        </a>
                    </div>
                </div>
                <div class="col-11">
                    <div class="bg-white p-4 rounded m-4">
                        <h1 class="mb-2 fs-4 fw-semibold">Projeção</h1>
                        <div class="w-100 h-100 d-flex justify-content-center align-items-center">
                            <div id="loadingBuscarItens">
                                <img src="../../../resources/img/loading.gif" alt="Loading..." style="width: 150px; height: 150px"/>
                            </div>
                        </div>
                        <div id="formularios"></div>
                        <div class="w-100 d-none justify-content-end align-items-center" id="btnAprovar">
                            <button class="btn btn-primary"><i class="bi bi-arrow-up-right-circle-fill"></i> Aprovar</button>
                        </div>
                    </div>
                </div>
            </div>
        </main>

        <script src="../../../resources/js/shared/buscarDadosLocalStorage.js"></script>
        <script src="../../../resources/js/projecao/aprovarProjecao.js"></script>
        <script src="../../../resources/js/shared/verificaMes.js"></script>
        <script src="../../../resources/js/projecao/pegarValores.js"></script>
        <script src="../../../resources/js/projecao/criarTabelasProjecao.js"></script>
        <script src="../../../resources/js/shared/btnToggle.js"></script>
        <script src="../../../resources/js/projecao/calculosProjecao.js"></script>
        <script src="../../../resources/js/projecao/enviarFormulario.js"></script>
        <script src="../../../resources/js/home/menu.js"></script>
    </body>
</html>