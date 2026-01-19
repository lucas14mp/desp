$(document).ready(function () {
    pegarDadosLocalStorage();
    $("#loadingBuscarItens").hide();

    let usuarioLogado = JSON.parse(localStorage.getItem("usuario"));
    let dependencia = usuarioLogado.dependencia.prefixo;

    // Recuperar a visão salva, se houver
    let visao = localStorage.getItem("visao") || null;

    // Ajustar dependência e visão com base na URL
    if (window.location.href.includes("projecaoGerencial")) {
        dependencia = 9510;
        visao = "gerencial";
    } else if (window.location.href.includes("projecaoSocietaria")) {
        dependencia = 9510;
        visao = "societaria";
    } else if (window.location.href.includes("projecao.jsp")) {
        if (dependencia === 8550) {
            visao = null;
        }
    }

    console.log("dependencia:", dependencia);
    console.log("visao:", visao);

    buscarItens(dependencia, visao);
});


/*
 * Função que busca todos os itens pela dependência e
 * logo em seguida inicia os processos de criação 
 * e cálculos das tabelas.
 */
function buscarItens(dependencia, visao = null) {
    console.log("ENTROU na função buscarItens");
    $("#loadingBuscarItens").show();

    let parametrosUrl = {dependencia: dependencia};

    if (visao !== null) {
        parametrosUrl.visao = visao;
    }

    console.log("parametrosUrl:", JSON.stringify(parametrosUrl));

    $.ajax({
        url: `/ProjetoDespesas/projecao`,
        type: "GET",
        data: parametrosUrl,
        success: function (data) {
            $("#loadingBuscarItens").hide();
            console.log("DADOS RECEBIDOS:", data);

            if (visao === "gerencial") {
                console.log("entrou gerencial");

                // Separar os dados por estrutura
                const dadosGrupo = data.grupos || [];
                const dadosEmpresa = data.empresas || [];


                // Renderizar as duas tabelas
                if (dadosGrupo.length > 0) {
                    criarTabelaGerencialGrupo(dadosGrupo);
                }

                if (dadosEmpresa.length > 0) {
                    criarTabelaGerencialEmpresa(dadosEmpresa);
                }
            } else if (visao === "societaria") {
                console.log("entrou societaria");
                criarTabelaProjecaoUpeSocietaria(data);
            } else {
                console.log("entrou normal");
                criarTabelaProjAtual(data);
            }
        },

        error: function (error) {
            $("#loadingBuscarItens").show();
            $.confirm({
                title: 'Erro na requisição',
                content: "Erro ao buscar os grupos de acordo com a matrícula, por favor tentar novamente!",
                type: 'red',
                typeAnimated: true,
                buttons: {
                    tryAgain: {
                        text: 'Tentar novamente',
                        btnClass: 'btn-red',
                        action: function () {}
                    }
                }
            });

            console.log("Erro ao buscar sub itens:", error);
        }
    });
}

function mascararInputs() {
    const valor = this.value;
    this.value = ''; // Limpa o valor temporariamente
    this.value = valor; // Reatribui o valor para mover o cursor para o final
}
