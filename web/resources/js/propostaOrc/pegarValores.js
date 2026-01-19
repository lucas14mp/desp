/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


$(document).ready(function () {
    pegarDadosLocalStorage();
    $("#loadingBuscarItens").hide();

    let usuarioLogado = JSON.parse(localStorage.getItem("usuario"));
    let dependencia = usuarioLogado.dependencia.prefixo;

    // Recuperar a visão salva, se houver
    let visao = localStorage.getItem("visao") || "normal";
    
    let tipo = localStorage.getItem("tipo") || "preenchimento";
    

    console.log("dependencia: ", dependencia);
    console.log("visao: ", visao);
    console.log("tipo: ", tipo);

    buscarPropostaOrcamentaria(dependencia, visao, tipo);
});

function buscarPropostaOrcamentaria(dependencia, visao, tipo) {

    const parametros = {
        dependencia: dependencia,
        visao: visao,
        tipo: tipo
    };

    console.log("parametros");
    console.log(parametros);


    $.ajax({
        url: "/ProjetoDespesas/PropostaOrcamentaria",
        type: "GET",
        data: parametros,
        success: function (data) {
            $("#loadingBuscarItens").hide();
            console.log("Dados completos:", data);

            // Parte 1: Despesas Previstas
            criarTabelaDespesaPrevista(data, visao);

            // Partes 2, 3 e 4: Dispendios (separar por ano)
            console.log("passei no buscarPropostaOrcamentaria 1");
            criarTabelasDispendiosPorAno(data);
            console.log("passei no buscarPropostaOrcamentaria 2");
            criarTabelaPremissa(data);
        },

        error: function (error) {
            console.error("Erro ao chamar /PropostaOrcamentaria:", error);
        }
    });
}