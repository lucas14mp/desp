<%-- 
    Document   : tabelasBD
    Created on : 11 de mar de 2025, 11:41:45
    Author     : t1092055 - Lucas Gabriel Gomes de Oliveira
--%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix = "c" uri = "http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>


        <!--        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
                //<title>Projeção</title>-->
        <link rel="shortcut icon" href="../../resources/img/favicon.png" type="image/x-icon">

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
        <link rel="stylesheet" href="../../resources/css/style.css">
    </head>
    <body>
        <header class="d-flex align-items-center justify-content-center border-bottom bg-white w-100">
            <div class="row w-100">
                <div class="col-2">
                    <div class="d-flex align-items-center justify-content-start px-2">
                        <div class="bg-azul-banco d-flex justify-content-center align-items-center rounded" style="width: 50px; height: 50px;">
                            <img src="../../resources/img/logo_bb_branca.png" alt="Banco do Brasil" class="logo-bb"/>
                        </div>
                        <div class="ms-2">
                            <h4 style="font-size: 22px; margin: 0; font-weight: bold" class="text-azul-escuro-banco">Despesas</h4>
                            <h5 style="font-size: 16px; margin: 0; margin-top: 4px" class="text-azul-banco fw-semibold" id="dependencia"></h5>
                        </div>
                    </div>
                </div>
                <div class="col-6">
                    <div class="d-flex column-gap-4 justify-content-center px-2">
                        <a href="../../index.jsp" class="text-azul-banco text-center text-decoration-none fw-semibold d-block py-2">Página inicial</a>
                        <a href="propostaOrcamentaria.jsp" class="text-azul-banco text-center text-decoration-none fw-semibold d-block py-2 border-bottom border-azul-banco">Proposta Orçamentária</a>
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
                        <div class="mt-2" id="div-subMenuProp">
                            <a href="propostaOrcamentaria.jsp" class="text-decoration-none d-block px-3 py-2 w-100 text-start rounded fs-6 btn-ativo mt-2">
                                <i class="bi bi-cart-fill"></i>  Tipo de Proposta
                            </a>
                        </div>
                    </div>
                </div>



                <div class="col-11">


                    <!-- Bloco Orientações Importantes -->

                    <div class="container my-4">
                        <div class="bg-white p-4 rounded m-4 ">
                            <div class="col-10">
                                <!-- Bloco Orientações Importantes -->
                                <div class="accordion" id="accordionOrientacoes">
                                    <div class="accordion-item">
                                        <h2 class="accordion-header" id="headingOrientacoes">
                                            <button class="accordion-button bg-gray fw-bold" type="button" data-bs-toggle="collapse"
                                                    data-bs-target="#collapseOrientacoes" aria-expanded="true"
                                                    aria-controls="collapseOrientacoes">
                                                Orientações Importantes
                                            </button>
                                        </h2>
                                        <div id="collapseOrientacoes" class="accordion-collapse collapse"
                                             aria-labelledby="headingOrientacoes" data-bs-parent="#accordionOrientacoes">
                                            <div class="accordion-body">

                                                <!-- Card 1: Comparativo -->
                                                <div class="card mb-3 shadow-sm">
                                                    <div class="card-header bg-primary text-white fw-bold">
                                                        Comparativo: Despesa Corrente x Despesa Nova
                                                    </div>
                                                    <div class="card-body">
                                                        <table class="table table-bordered table-sm">
                                                            <thead class="table-light">
                                                                <tr>
                                                                    <th>Aspecto</th>
                                                                    <th>Despesa Corrente</th>
                                                                    <th>Despesa Nova</th>
                                                                </tr>
                                                            </thead>
                                                            <tbody>
                                                                <tr>
                                                                    <td>Conceito</td>
                                                                    <td>Gastos necessários para manter o funcionamento contínuo da instituição. Não gera novos bens ou serviços, mas são essenciais à manutenção das atividades.</td>
                                                                    <td>Gastos relacionados a novos compromissos financeiros, que não existiam no orçamento do ano anterior, e representam um novo gasto à instituição.</td>
                                                                </tr>
                                                                <tr>
                                                                    <td>Natureza</td>
                                                                    <td>Manutenção das atividades já contratadas.</td>
                                                                    <td>Criação de novos gastos e/ou incremento de serviço.</td>
                                                                </tr>
                                                                <tr>
                                                                    <td>Frequência</td>
                                                                    <td>Recorrente</td>
                                                                    <td>Inédita ou ampliada</td>
                                                                </tr>
                                                                <tr>
                                                                    <td>Exemplo</td>
                                                                    <td>Salários e encargos sociais, materiais de consumo, aluguéis e contratos de manutenção, pagamento de serviços (água, telefone, luz).</td>
                                                                    <td>Novas estratégias, novos investimentos ou incremento de serviço em contratos já existentes.</td>
                                                                </tr>
                                                            </tbody>
                                                        </table>
                                                    </div>
                                                </div>

                                                <!-- Card 2: Situação da Nova Despesa -->
                                                <div class="card mb-3 shadow-sm">
                                                    <div class="card-header bg-secondary text-white fw-bold">
                                                        Situação da Nova Despesa
                                                    </div>
                                                    <div class="card-body">
                                                        <table class="table table-bordered table-sm">
                                                            <tbody>
                                                                <tr>
                                                                    <td><strong>Deliberada</strong></td>
                                                                    <td>NT já aprovada na instância competente.</td>
                                                                </tr>
                                                                <tr>
                                                                    <td><strong>Em deliberação</strong></td>
                                                                    <td>NT transitou em todo o fluxo decisório, aguardando somente o despacho da instância final competente.</td>
                                                                </tr>
                                                                <tr>
                                                                    <td><strong>Em desenvolvimento</strong></td>
                                                                    <td>NT em elaboração ou em edição, ou seja, ainda não transitou em todo o fluxo decisório e não está em deliberação.</td>
                                                                </tr>
                                                            </tbody>
                                                        </table>
                                                    </div>
                                                </div>

                                                <!-- Card 3: Orientações -->
                                                <div class="card shadow-sm">
                                                    <div class="card-header bg-danger text-white fw-bold">
                                                        Orientações
                                                    </div>
                                                    <div class="card-body text-danger">
                                                        <ul class="mb-0">
                                                            <li>Considerar os impactos de despesas eventuais somente nos meses envolvidos, fazendo a devida observação no campo da coluna "Observação".</li>
                                                            <li>Refletir o valor calculado de Reajuste / Repactuação somente a partir do mês impactado indicado na coluna "Mês Previsto".</li>
                                                            <!--<li>Preencher aba "Resumo dos Ajustes" com informações sobre ação de eficiência, encerramento de dependências, etc., já considerando os valores na aba "Proposta Consolidada" (utilize uma linha para cada ajuste listado).</li>-->
                                                        </ul>
                                                    </div>
                                                </div>

                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>



                        <div id="Parte1" class="bg-white p-4 rounded m-4 ">
                            <h1 class="mb-2 fs-4 fw-semibold"></h1>
                            <div class="w-100 h-100 d-flex justify-content-center align-items-center">
                                <div id="loadingBuscarItens">
                                    <img src="../../resources/img/loading.gif" alt="Loading..." style="width: 150px; height: 150px"/>
                                </div>
                            </div>
                            <div id="formularios"></div>
                            <div class="w-100 d-none justify-content-end align-items-center" id="btnAprovar">
                                <button class="btn btn-primary"><i class="bi bi-arrow-up-right-circle-fill"></i> Aprovar</button>
                            </div>
                        </div>

                        <div id="Parte2" class="bg-white p-4 rounded m-4">
                            <h1 class="mb-2 fs-4 fw-semibold"></h1>
                            <div class="w-100 h-100 d-flex justify-content-center align-items-center">
                                <div id="loadingBuscarItens">
                                    <img src="../../resources/img/loading.gif" alt="Loading..." style="width: 150px; height: 150px"/>
                                </div>
                            </div>
                            <div id="formularios"></div>
                            <div class="w-100 d-none justify-content-end align-items-center" id="btnAprovar">
                                <button class="btn btn-primary"><i class="bi bi-arrow-up-right-circle-fill"></i> Aprovar</button>
                            </div>
                        </div>

                        <div id="Parte3" class="bg-white p-4 rounded m-4">
                            <h1 class="mb-2 fs-4 fw-semibold"></h1>
                            <div class="w-100 h-100 d-flex justify-content-center align-items-center">
                                <div id="loadingBuscarItens">
                                    <img src="../../resources/img/loading.gif" alt="Loading..." style="width: 150px; height: 150px"/>
                                </div>
                            </div>
                            <div id="formularios"></div>
                            <div class="w-100 d-none justify-content-end align-items-center" id="btnAprovar">
                                <button class="btn btn-primary"><i class="bi bi-arrow-up-right-circle-fill"></i> Aprovar</button>
                            </div>
                        </div>

                        <div id="Parte4" class="bg-white p-4 rounded m-4">
                            <h1 class="mb-2 fs-4 fw-semibold"></h1>
                            <div class="w-100 h-100 d-flex justify-content-center align-items-center">
                                <div id="loadingBuscarItens">
                                    <img src="../../resources/img/loading.gif" alt="Loading..." style="width: 150px; height: 150px"/>
                                </div>
                            </div>
                            <div id="formularios"></div>
                            <div class="w-100 d-none justify-content-end align-items-center" id="btnAprovar">
                                <button class="btn btn-primary"><i class="bi bi-arrow-up-right-circle-fill"></i> Aprovar</button>
                            </div>
                        </div>

                        <div id="Parte5" class="bg-white p-4 rounded m-4 ">
                            <h1 class="mb-2 fs-4 fw-semibold"></h1>
                            <div class="w-100 h-100 d-flex justify-content-center align-items-center">
                                <div id="loadingBuscarItens">
                                    <img src="../../resources/img/loading.gif" alt="Loading..." style="width: 150px; height: 150px"/>
                                </div>
                            </div>
                            <div id="formularios"></div> 
                            <div class="w-100 d-none justify-content-end align-items-center mt-3" id="btnAprovar">
                                <button type="button" class="btn btn-primary" id='btnAprovacao'>
                                    <i class="bi bi-arrow-up-right-circle-fill"></i> Aprovar
                                </button>
                            </div>    
                        </div>                      
                    </div>
                </div>        
        </main>


        <script src="../../resources/js/shared/buscarDadosLocalStorage.js"></script>
        <script src="../../resources/js/shared/btnToggle.js"></script><!--
        <script src="../../resources/js/projecao/aprovarProjecao.js"></script> 
        <script src="../../resources/js/shared/verificaMes.js"></script> 
                                                                      
        -->        
        <script src="../../resources/js/propostaOrc/enviarFormulario.js"></script>
        <script src="../../resources/js/propostaOrc/CriarTabelaPropOrc.js"></script>        
        <script src="../../resources/js/propostaOrc/pegarValores.js"></script>

        <!-- <script src="../../resources/js/shared/btnToggle.js"></script>
         <script src="../../resources/js/projecao/calculosProjecao.js"></script>

        <script src="../../resources/js/home/menu.js"></script>-->
        <script src="../../resources/js/propostaOrc/subMenu.js"></script>
        <script src="../../resources/js/propostaOrc/aprovarProposta.js"></script>

    </body>
</html>
