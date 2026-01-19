/* global dados */

$(document).ready(function () {
    $("#loadingBuscarItens").hide();

    let usuarioLogado = JSON.parse(localStorage.getItem("usuario"));
    let visao = localStorage.getItem("visao") || null;
    let comparacao = parseInt(localStorage.getItem("comparacao")) || 0;
    let dependenciaFinal = localStorage.getItem("dependenciaFinal") || 0;

    // Aplica a lógica de substituição da dependência
    let dependencia = (usuarioLogado.dependencia.prefixo);

    if (dependenciaFinal === 9510 || dependenciaFinal === "9510") {
        dependencia = dependenciaFinal;
    }

    console.log("dependencia:", dependencia);
    console.log("visao:", visao);
    console.log("comparacao: ", comparacao);

    buscarItens(dependencia, visao, comparacao);
});

let periodosReferencia = [];
function extrairPeriodos(data) {
    periodosReferencia = [];
    let dependenciaFinal = localStorage.getItem("dependenciaFinal") || 0;
    let usuarioLogado = JSON.parse(localStorage.getItem("usuario")) || {};
    let dependencia = usuarioLogado?.dependencia?.prefixo || 0;

    if (dependenciaFinal === "9510" || dependenciaFinal === 9510) {
        dependencia = dependenciaFinal;
    }



    // Se for diretoria 9510 (formato especial)
    if (dependencia === "9510" || dependencia === 9510) {
        //LÓGICA PARA PUXAR O PERIODO
        //É feito um forEach no data e cada item (grupos, empresas) chamamos de valor
        //Depois é feio um obect.Entries(valor).foreach pois o valor é um objeto e não array, deve ser feito dessa forma
        //Apesar de ser um objeto ainda temos chave valor (no caso de grupos seria "grupos: itens[nome, id, etc...]")
        //Para esse primeiro object.Entries damos o nome da chave valor de chave, agrupamento
        //Depois fazemos o mesmo para a lista de intem em grupos e empresa para empresas
        //Damos o nome para a chave valor de forma genérica como chave, grupos
        Object.values(data).forEach(valor => {
            console.log("VALORES");
            console.log(valor);
            console.log("Tipo de valor:", typeof valor);
            Object.entries(valor).forEach(([chave, agrupamento]) => {
                console.log("ENTROU FOR EACH");
                console.log("CHAVE: ", chave);
                console.log("AGRUPAMENTO: ", agrupamento);
                console.log("Tipo de valor:", typeof agrupamento);
                    Object.entries(agrupamento).forEach(([chave, grupos]) => {
                        console.log("ENTROU NO FOR EACH DOS ITENS DO GRUPO");
                        console.log(grupos);
                        if (grupos.periodoReferencia !== undefined && grupos.periodoReferencia !== null) {
                            console.log("TEM PERIODO REFEREBCIA");
                            console.log(grupos.periodoReferencia);
                            periodosReferencia.push(grupos.periodoReferencia);
                        }
                        if (grupos.hasOwnProperty('itens') && Array.isArray(grupos.itens)) {
                            console.log("SERÁ QUE ZIKEI?");
                            console.log(grupos.itens);
                            grupos.itens.forEach(item => {
                                if (item.periodoReferencia !== undefined && item.periodoReferencia !== null) {
                                    console.log("TEM PERIODO REFEREBCIA");
                                    console.log(item.periodoReferencia);
                                    periodosReferencia.push(item.periodoReferencia);
                                }
                            });
                        }
                    });
                });
        });
    } else {
        // Formato padrão (UPE)
        Object.values(data).forEach(valor => {
            if (Array.isArray(valor)) {
                valor.forEach(grupo => {
                    if (Array.isArray(grupo.itens)) {
                        grupo.itens.forEach(item => {
                            if (item.periodoReferencia !== undefined && item.periodoReferencia !== null) {
                                periodosReferencia.push(item.periodoReferencia);
                            }
                        });
                    } else if (grupo.periodoReferencia !== undefined && grupo.periodoReferencia !== null) {
                        periodosReferencia.push(grupo.periodoReferencia);
                    }
                });
            } else if (valor && typeof valor === 'object') {
                if (Array.isArray(valor.itens)) {
                    valor.itens.forEach(item => {
                        if (item.periodoReferencia !== undefined && item.periodoReferencia !== null) {
                            periodosReferencia.push(item.periodoReferencia);
                        }
                    });
                } else if (valor.periodoReferencia !== undefined && valor.periodoReferencia !== null) {
                    periodosReferencia.push(valor.periodoReferencia);
                }
            }
        });
    }

    periodosReferencia = [...new Set(periodosReferencia)];
    console.log("Períodos capturados:", periodosReferencia);

}

 

function buscarItens(dependencia, visao = null, comparacao) {
    console.log("ENTROU na função buscarItens");
    $("#loadingBuscarItens").show();

    let parametrosUrl = {dependencia: dependencia, comparacao: comparacao};

    if (visao !== null) {
        parametrosUrl.visao = visao;
    }

    console.log("parametrosUrl:", JSON.stringify(parametrosUrl));

    $.ajax({
        url: `/ProjetoDespesas/justificativas`,
        type: "GET",
        data: parametrosUrl,
        success: function (data) {
            console.log("Parâmetros enviados:", parametrosUrl);
            $("#loadingBuscarItens").hide();
            console.log("DADOS RECEBIDOS:", data);

            extrairPeriodos(data);
            // UPE
            if (dependencia === 9510 || dependencia === "9510") {
                console.log("ENTRANDO NA UPE");

                Object.entries(data).forEach(([periodo, valores]) => {
                    const dadosGrupo = valores.grupos || [];
                    const dadosEmpresa = valores.empresas || [];

                    console.log("Processando período:", periodo);
                    console.log("Grupos:", dadosGrupo);
                    console.log("Empresas:", dadosEmpresa);

                    if (comparacao === 3 || comparacao === 5) {
                        if (dadosGrupo.length > 0) {
                            criarTabelaGerencialGrupoJustUpe(dadosGrupo, "realizado", comparacao, periodo);
                        }
                        if (dadosEmpresa.length > 0) {
                            criarTabelaGerencialEmpresaUpe(dadosEmpresa, "realizado", comparacao, periodo);
                        }
                    } else {
                        if (dadosGrupo.length > 0) {
                            console.log("CHAMANDO CRIAR GRUPO");
                            criarTabelaGerencialGrupoJustUpe(dadosGrupo, "completo", comparacao, periodo);
                        }
                        if (dadosEmpresa.length > 0) {
                            console.log("CHAMANDO CRIAR EMPRESA");
                            criarTabelaGerencialEmpresaUpe(dadosEmpresa, "completo", comparacao, periodo); //tirei o tipoi
                        }
                }
                });
            } else {
                // Dependências
                if (comparacao === 3 || comparacao === 5) {
                    criarTabela(data, "realizado");
                } else {
                    criarTabela(data, "completo");
                }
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
 