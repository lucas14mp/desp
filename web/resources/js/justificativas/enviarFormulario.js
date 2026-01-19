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
    let visao = localStorage.getItem("visao") || null;
    let comparacao = localStorage.getItem("comparacao") || 0;


    console.log("dependencia:", dependencia);
    console.log("visao:", visao);
    console.log("comparacao: ", comparacao);

//    buscarItens(dependencia, visao, comparacao);
});

function submeterJustificativa(e, formulario) {
    console.log("submeterJustificativa");
    e.preventDefault();
    const linhas = formulario.find("tbody tr");

    $.confirm({
        title: 'Salvar Justificativas',
        content: 'Deseja salvar as justificativas preenchidas?',
        buttons: {
            cancelar: function () {
                $.alert('Operação cancelada!');
            },
            confirmar: {
                btnClass: 'btn-blue',
                action: function () {
                    const dados = coletarJustificativas(linhas);
                    console.log(dados);
                    enviarJustificativas(dados);
                }
            }
        }
    });
}





function coletarJustificativas(linhas) {
    console.log("coletarJustificativas");
    const dados = [];
    const usuario = JSON.parse(localStorage.getItem("usuario"));
    const tipoTabela = parseInt(localStorage.getItem("comparacao")); // 3 ou 5 = somente realizado


    linhas.each(function () {
        const tipoJustificativa = $(this).find("td.fixed-width-tipo-justificativa").text().trim() || "";
        // Adiciona campo específico dependendo do tipo

        const linhaBase = {
            tipoJustificativa: tipoJustificativa,
            chaveFuncionario: usuario.chave,
//            justificativaRealizado: $(this).find("td textarea.fixed-width-justificativa-realizado  ").val()?.trim(),
            statusEnvio: parseInt($(this).find("td.fixed-width-status-envio").text()),
//        statusGestor: parseInt($(this).find("td.fixed-width-status-Gestor").text()) ,
            idJustificativa: parseInt($(this).find("td.fixed-width-id-justificativa").text())
        };

        if (tipoJustificativa === "empresa") {
            linhaBase.itemUpe = $(this).find("td.fixed-width-id-item-upe").text().trim();
        } else {
            linhaBase.idItem = parseInt($(this).find("td.fixed-width-id-item").text());
        }

        const realizado = $(this).find("textarea.justificativa-realizado ").val() || "";
        const orcado = $(this).find("textarea.justificativa-orcado ").val()?.trim() || "";


        linhaBase.justificativaRealizado = realizado;

        // Justificativa orçado só se não for tabela somente realizado
        if (tipoTabela !== 3 && tipoTabela !== 5) {
            linhaBase.justificativaOrcado = orcado;
        }

        dados.push(linhaBase);
    });

    console.log("Dados coletados:", dados);
    return dados;
}



function enviarJustificativas(dados) {
    pegarDadosLocalStorage();
    console.log("enviarJustificativas");

    const statusGrupo = dados.length > 0 ? dados[0].statusEnvio : 0;

    // Recupera o usuário logado do localStorage
    const usuarioLogado = JSON.parse(localStorage.getItem("usuario"));

    // Verifica se o usuário e a dependência existem
    const dependencia = usuarioLogado?.dependencia?.prefixo || null;
    console.log("dependencia:", dependencia);

    let comparacao = localStorage.getItem("comparacao") || 0;

    if (typeof comparacao === "string" && !isNaN(comparacao)) {
        comparacao = parseInt(comparacao, 10);
    }

    console.log("comparacao:", comparacao);


    let periodoRef = periodosReferencia[0] || 0;

    // Garante que cada justificativa tenha o campo periodoReferencia
    dados.forEach(just => {
        if (!just.periodoReferencia) {
            just.periodoReferencia = periodoRef;
        }
    });

    let type = statusGrupo === 0 ? 'POST' : 'PUT';
    console.log("type: " + type);


    const jsonDados = {
        dependencia: dependencia,
        comparacao: comparacao,
        justificativas: dados
    };

    console.log("Dados para o backend:", jsonDados);

    $.ajax({
        url: '/ProjetoDespesas/justificativas',
        type: type,
        contentType: 'application/json; charset=UTF-8',
        data: JSON.stringify(jsonDados),
        dataType: 'json',
        success: function (response) {
            console.log('Success: ', response);
            $.dialog({
                title: 'Sucesso',
                content: 'Justificativas salvas com sucesso!',
                type: 'green',
                typeAnimated: true
            });
            setTimeout(() => {
                window.location.reload();
            }, 500000000);
        },
        error: function (error) {
            console.log('Erro: ', error);
            $.confirm({
                title: 'Erro ao salvar',
                content: 'Não foi possível salvar as justificativas. Tente novamente.',
                type: 'red',
                buttons: {
                    tentarNovamente: {
                        text: 'Tentar novamente',
                        btnClass: 'btn-red',
                        action: function () {}
                    }
                }
            });
        }
    });
}






