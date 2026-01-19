
/* global fragmento, valoresTabela, itens, diferenca, modo, div, form, justificativaOrcado, justificativaRealizado, comparacao, parametrosUrl */

console.log("Arquivo com criarTabelaGerencialGrupoJustUpe carregado");
let tipoJustificativa = localStorage.getItem("tipoJustificativa");
function aplicarMascaraMoeda(valor) {

    // Se o valor for nulo ou indefinido, retorna "0,00" como padrão
    if (valor === null || valor === undefined) {
        return "0,00";
    }

    // Se o valor for zero (numérico ou string), retorna "0,00"
    if (valor === 0 || valor === '0') {
        return '0,00';
    }

    // Converte o valor para string para facilitar o tratamento
    valor = valor.toString();

    // Verifica se o valor possui apenas um ponto decimal e não contém vírgula
    // Isso indica que o valor está em formato numérico padrão (ex: 1234.56)
    if ((valor.match(/\./g) || []).length === 1 && !valor.includes(',')) {

        // Trunca para no máximo duas casas decimais após o ponto
        let valorTruncado = valor.replace(/^(-?\d+)\.(\d{2})\d*$/, '$1.$2');

        // Se tiver apenas uma casa decimal, adiciona um zero no final
        valorTruncado = valorTruncado.replace(/^(-?\d+)\.(\d)$/, '$1.$20');

        // Formata o valor:
        // - troca ponto por vírgula
        // - insere pontos como separadores de milhar
        let formatado = valorTruncado
                .replace('.', ',')
                .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

        return formatado;
    }

    // Se o valor estiver em outro formato (ex: "1.234,56"), converte para número
    valor = valor.replace(/\./g, '').replace(',', '.'); // remove pontos e troca vírgula por ponto
    valor = parseFloat(valor).toFixed(2); // garante duas casas decimais

    // Formata novamente para o padrão brasileiro: vírgula decimal e ponto de milhar
    let formatado = valor
            .replace('.', ',')
            .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

    return formatado;
}

function obterPeriodosComparacao(periodoTexto, comparacao) {
    // Expressões regulares para identificar trimestres e semestres no texto
    const regexTrimestre = /(\d)° Trimestre de (\d{4})/i;
    const regexSemestre = /(\d)° Semestre de (\d{4})/i;

    // Variáveis que vão armazenar os rótulos dos períodos atual e anterior
    let match, atual, anterior;

    // Verifica se o tipo de comparação é trimestral (comparacao === 3)
    // e se o texto do período corresponde ao formato de trimestre
    if (comparacao === 3 && (match = periodoTexto.match(regexTrimestre))) {
        let trimestre = parseInt(match[1]); // extrai número do trimestre
        let ano = parseInt(match[2]);       // extrai ano

        // Calcula o trimestre anterior
        let trimestreAnterior = trimestre - 1;
        let anoAnterior = ano;

        // Se for o primeiro trimestre, volta para o quarto do ano anterior
        if (trimestreAnterior === 0) {
            trimestreAnterior = 4;
            anoAnterior -= 1;
        }

        // Define os rótulos no formato "Tn/ano"
        anterior = `T${trimestreAnterior}/${anoAnterior}`;
        atual = `T${trimestre}/${ano}`;

        // Verifica se o tipo de comparação é semestral (comparacao === 5)
        // e se o texto do período corresponde ao formato de semestre
    } else if (comparacao === 5 && (match = periodoTexto.match(regexSemestre))) {
        let semestre = parseInt(match[1]); // extrai número do semestre
        let ano = parseInt(match[2]);      // extrai ano

        // Calcula o semestre anterior
        let semestreAnterior = semestre - 1;
        let anoAnterior = ano;

        // Se for o primeiro semestre, volta para o segundo do ano anterior
        if (semestreAnterior === 0) {
            semestreAnterior = 2;
            anoAnterior -= 1;
        }

        // Define os rótulos no formato "Sn/ano"
        anterior = `S${semestreAnterior}/${anoAnterior}`;
        atual = `S${semestre}/${ano}`;

        // Se não for trimestre nem semestre, assume que é uma comparação anual
    } else {
        // Extrai o ano do texto ou usa o ano atual como fallback
        let ano = parseInt(periodoTexto.match(/\d{4}/)?.[0] || new Date().getFullYear());

        // Define os rótulos como anos consecutivos
        anterior = `${ano - 1}`;
        atual = `${ano}`;
    }

    // Retorna os rótulos dos períodos anterior e atual
    return {labelAnterior: anterior, labelAtual: atual};
}

// Função principal que cria uma tabela HTML com base nos dados fornecidos
function criarTabela(dados, modo, comparacao) {

    comparacao = parseInt(localStorage.getItem("comparacao"));
    // usa comparacao normalmente

    if (typeof dados !== "object" || dados === null) {
        console.error("Formato de dados inválido:", dados);
        return;
    }
    Object.entries(dados).forEach(([periodo, grupos]) => {
        if (!Array.isArray(grupos))
            return;
        // Título do período
        const tituloPeriodo = $('<h1 class="fw-bold fs-5 text-preto">').text(`Período: ${periodo}`);
        $("#formularios").append(tituloPeriodo);
        grupos.forEach((item) => {
            // Se itens estiver vazio mas comparacaoRealizado existir, converte os dados
            if ((!item.itens || item.itens.length === 0) && item.comparacaoRealizado) {
                item.itens = Object.values(item.comparacaoRealizado).map(entry => {
                    return {
                        ...entry.item,
                        diferenca: entry.diferenca
                    };
                });
            }

            // Só continua se houver itens após o tratamento
            if (!item.itens || item.itens.length === 0)
                return;
            const form = $('<form class="w-100 h-auto">');
            const div = $('<div class="mt-4 w-100">');
            const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text(item.nomeGrupo);
            const divResponsive = $('<div class="table-responsive">');
            const table = $('<table class="table table-bordered">');
            const thead = $('<thead class="thead-dark">');
            const trHead = $('<tr class="bg-azul-banco">');
            const tbody = $('<tbody>');
            const divButton = $('<div class="d-flex justify-content-end mt-2">');
            const button = $('<button class="btn bg-primary text-white">').text("Salvar");
            const linhaHr = $('<hr/>');
            const {labelAnterior, labelAtual} = obterPeriodosComparacao(periodo, comparacao);


            // Cabeçalhos
            trHead.append('<th class="fixed-width-subitem text-center bg-azul-banco text-white">Item</th>');
            trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAnterior}</th>`);
            trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAtual}</th>`);
            trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação R$</th>');
            trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação %</th>');
            trHead.append('<th class="fixed-width-justificativa-realizado  text-center bg-azul-banco text-white">Justificativa</th>');
            if (modo === "completo") {
                trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white"> Orçado em ${labelAtual}</th>`);
                trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAtual}</th>`);
                trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação R$</th>');
                trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação %</th>');
                trHead.append('<th class="fixed-width-justificativa-orcado text-center bg-azul-banco text-white">Justificativa</th>');
            }
            trHead.append('<th class="fixed-width-status-envio text-center bg-azul-banco text-white" hidden>Status do Envio</th>');
            trHead.append('<th class="fixed-width-id-justificativa text-center bg-azul-banco text-white" hidden>Id da justificativa</th>');
            trHead.append('<th class="fixed-width-status-Gestor text-center bg-azul-banco text-white" hidden>Status do Gestor</th>');
            thead.append(trHead);
            table.append(thead);
            tbody.append(criarValoresTabela(item.itens, modo));
            table.append(tbody);
            divResponsive.append(table);
            div.append(h2Titulo);
            div.append(divResponsive);
            divButton.append(button);
            div.append(divButton);
            form.append(div);
            form.append(linhaHr);
            $("#formularios").append(form);
            form.on("submit", function (e) {
                submeterJustificativa(e, $(this));
            });
        });
    });
}

// Função responsável por criar uma linha da tabela com os dados de um item, incluindo valores realizados, orçados e campos de justificativa.
function criarLinha(item, modo = "completo") {
//    console.log("Criando linha para item:", item.numeroItem, item.nomeItem);
    // Dados do usuário
    const {cargo, prefixoDependencia} = pegarDadosLocalStorage();
    const isGerente = cargo && typeof cargo === "string" && cargo.slice(0, 3).toUpperCase() === "GER";
    const isDependenciaEspecial = prefixoDependencia === 8550;
    const tr = $('<tr class="registros">');
    const valoresLinha = [];

    // Descrição
    const tdDescricao = $('<td class="fixed-width-subitem text-center">');
    const spanNumeroItem = $('<span class="numero-item">').text(item.numeroItem);
    tdDescricao.html(`${spanNumeroItem.prop('outerHTML')} - ${item.nomeItem}`);
    tr.append(tdDescricao);
    valoresLinha.push(item.numeroItem, item.nomeItem);


    // Realizado
    const valorAnterior = item.comparacaoRealizado?.valorAnterior;
    const valorAtual = item.valorAtual ?? item.comparacaoRealizado?.valorAtual;
    const diferenca = item.diferenca ?? item.comparacaoRealizado?.diferenca;
    const percentual = item.percentual ?? item.comparacaoRealizado?.percentual;
    if (valorAnterior !== undefined || valorAtual !== undefined || diferenca !== undefined || percentual !== undefined) {
        const camposRealizado = [valorAnterior, valorAtual, diferenca, percentual];
        camposRealizado.forEach(valor => {
            const td = $('<td class="fixed-width">');
            const input = $('<input type="text" class="form-control valor-projecao mascara" disabled data-tipo="realizado">').val(aplicarMascaraMoeda(valor));
            td.append(input);
            tr.append(td);
            valoresLinha.push(valor);
        });
    } else {
// renderiza 4 <td> vazios
        for (let i = 0; i < 4; i++) {
            const td = $('<td class="fixed-width">');
            const input = $('<input type="text" class="form-control valor-projecao mascara" disabled>').val('');
            td.append(input);
            tr.append(td);
        }
    }
    const tdJustificativaRealizado = $('<td class="fixed-width-justificativa">');
    const textareaJustificativaRealizado = $('<textarea class="form-control justificativa-realizado mascara" rows="1">').val(item.justificativa?.justificativaRealizRealiz ?? '');

    let desabilitarJustificativaRealizado = false;
// Verifica se os campos de realizado estão nulos ou inválidos
    const camposRealizadoInvalidos = [
        item.valorAnterior ?? item.comparacaoRealizado?.valorAnterior,
        item.valorAtual ?? item.comparacaoRealizado?.valorAtual,
        item.diferenca ?? item.comparacaoRealizado?.diferenca,
        item.percentual ?? item.comparacaoRealizado?.percentual
    ].every(valor => valor === null || isNaN(valor));
// Lógica de desabilitação
    if (camposRealizadoInvalidos) {
        desabilitarJustificativaRealizado = true;
    } else if (
            (item.comparacaoRealizado && Math.abs(item.comparacaoRealizado.diferenca) <= 500000) ||
            (Math.abs((item.diferenca ?? item.comparacaoRealizado?.diferenca) / item.valorBase) > 0.05)
            ) {
        desabilitarJustificativaRealizado = false;
    } else if (item.statusGestor === 1 && item.statusEnvio === 1) {
        if (!isGerente && !isDependenciaEspecial) {
            desabilitarJustificativaRealizado = true;
        }
    }

    if (desabilitarJustificativaRealizado) {
        textareaJustificativaRealizado.prop("disabled", true);
    }

    if (textareaJustificativaRealizado.is(':disabled')) {
        console.log("O campo está desabilitado");
    }

    tdJustificativaRealizado.append(textareaJustificativaRealizado);
    tr.append(tdJustificativaRealizado);
    //orçado
    if (modo === "completo") {
        const valorOrcado = item.valorOrcado ?? item.comparacaoOrcado?.valorOrcado;
        const valorRealizado = item.valorRealizado ?? item.comparacaoOrcado?.valorRealizado;
        const diferencaOrcado = item.diferenca ?? item.comparacaoOrcado?.diferenca;
        const percentualOrcado = item.percentual ?? item.comparacaoOrcado?.percentual;
        if (
                valorOrcado !== undefined ||
                valorRealizado !== undefined ||
                diferencaOrcado !== undefined ||
                percentualOrcado !== undefined
                ) {
            const camposOrcado = [valorOrcado, valorRealizado, diferencaOrcado, percentualOrcado];
            camposOrcado.forEach(valor => {
                const td = $('<td class="fixed-width">');
                const input = $('<input type="text" class="form-control valor-projecao mascara" disabled data-tipo="orcado">').val(aplicarMascaraMoeda(valor));
                td.append(input);
                tr.append(td);
                valoresLinha.push(valor);
            });
        } else {
            for (let i = 0; i < 4; i++) {
                const td = $('<td class="fixed-width">');
                const input = $('<input type="text" class="form-control valor-projecao mascara" disabled>').val('');
                td.append(input);
                tr.append(td);
            }
        }

        const tdJustificativaOrcado = $('<td class="fixed-width-justificativa">');
        const textareaJustificativaOrcado = $('<textarea class="form-control justificativa-orcado mascara" rows="1">').val(item.justificativa?.justificativaOrcRealiz ?? '');

        let desabilitarJustificativaOrcado = false;

        // Verifica se os campos de orçado estão nulos ou inválidos
        const camposOrcadoInvalidos = [
            item.valorOrcado ?? item.comparacaoOrcado?.valorOrcado,
            item.valorRealizado ?? item.comparacaoOrcado?.valorRealizado,
            item.diferenca ?? item.comparacaoOrcado?.diferenca,
            item.percentual ?? item.comparacaoOrcado?.percentual
        ].every(valor => valor === null || isNaN(valor));

        // Lógica de desabilitação
        if (camposOrcadoInvalidos) {
            desabilitarJustificativaOrcado = true;
        } else if (
                (item.comparacaoOrcado && Math.abs(item.comparacaoOrcado.diferenca) <= 500000) ||
                (Math.abs((item.diferenca ?? item.comparacaoOrcado?.diferenca) / item.valorBase) > 0.05)
                ) {
            desabilitarJustificativaOrcado = false;
        }


        if (desabilitarJustificativaOrcado) {
            textareaJustificativaOrcado.prop("disabled", true);
        }

        tdJustificativaOrcado.append(textareaJustificativaOrcado);
        tr.append(tdJustificativaOrcado);
    }
//    tr.append(`<td class="fixed-width-status-envio text-center" >${item.justificativa.statusEnvio || ""}</td>`);
//    tr.append(`<td class="fixed-width-id-justificativa text-center" >${item.justificativa.idJustificativa || ""}</td>`);
    tr.append(`<td class="fixed-width-status-envio text-center " hidden >${item.justificativa?.statusEnvio ?? ""} </td>`);
    tr.append(`<td class="fixed-width-id-justificativa text-center " hidden >${item.justificativa?.idJustificativa ?? ""}</td>`);
    tr.append(`<td class="fixed-width-id-item text-center " hidden >${item.numeroItem || 65613210}</td>`);


    return {tr, valoresLinha};
}

// Função que cria as linhas da tabela com base nos itens fornecidos
function criarValoresTabela(itens, modo = "completo") {
    const fragmento = $(document.createDocumentFragment());
    itens.forEach(item => {
        const resultado = criarLinha(item, modo);
        if (resultado && resultado.tr) {
            fragmento.append(resultado.tr);
        } else {
            console.warn("Linha não criada para item:", item);
        }
    });
    return fragmento;
}


//FUNÇÕES EMPRESA UPE 
// Função principal que cria uma tabela HTML com base nos dados fornecidos
function criarTabelaGerencialEmpresaUpe(dadosEmpresa, modo = "completo", comparacao, periodo) {
    // Validação do formato dos dados recebidos
    if (typeof dadosEmpresa !== "object" || dadosEmpresa === null) {
        console.error("Formato de dados inválido:", dadosEmpresa);
        return;
    }
    
    
    console.log("entrou na empresa", tipoJustificativa);
    localStorage.setItem("tipoJustificativa", "empresa");
    
    


    // Obtém os rótulos dos períodos para exibição nos cabeçalhos
    const {labelAnterior, labelAtual} = obterPeriodosComparacao(periodo, comparacao);

    // Criação dos elementos HTML da tabela e do formulário
    const nomeMes = obterNomeDoMes(verificaMes()); // Nome do mês atual (não utilizado diretamente aqui)
    const form = $('<form class="w-100 h-auto">').attr("id", "formularioItens");
    const div = $('<div class="mt-4 w-100">');
    const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text(`2. ENTIDADES LIGADAS - VISÃO GERENCIAL`);
    const divResponsive = $('<div class="table-responsive">');
    const table = $('<table class="table table-bordered">');
    const thead = $('<thead class="thead-dark">');
    const trHead = $('<tr class="bg-azul-banco">');
    const tbody = $('<tbody>');
    const divButton = $('<div class="d-flex justify-content-end mt-2">');
    const button = $('<button class="btn bg-primary text-white">').text("Salvar");
    const linhaHr = $('<hr/>');

    // Cabeçalhos principais da tabela
    trHead.append('<th class="fixed-width-prefixo text-center bg-azul-banco text-white">Prefixo</th>');
    trHead.append('<th class="fixed-width-tipo text-center bg-azul-banco text-white">Tipo</th>');
    trHead.append('<th class="fixed-width-empresa text-center bg-azul-banco text-white">Empresa</th>');
    trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAnterior}</th>`);
    trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAtual}</th>`);
    trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação R$</th>');
    trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação %</th>');
    trHead.append('<th class="fixed-width-justificativa-realizado text-center bg-azul-banco text-white">Justificativa</th>');

    // Cabeçalhos adicionais se o modo for "completo"
    if (modo === "completo") {
        trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Orçado em ${labelAnterior}</th>`);
        trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAtual}</th>`);
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação R$</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação %</th>');
        trHead.append('<th class="fixed-width-justificativa-orcado text-center bg-azul-banco text-white">Justificativa</th>');
    }

    // Colunas ocultas para controle interno
    trHead.append('<th class="fixed-width-status-envio text-center bg-azul-banco text-white" hidden>Status do Envio</th>');
    trHead.append('<th class="fixed-width-id-justificativa text-center bg-azul-banco text-white" hidden>Id da justificativa</th>');
    trHead.append('<th class="fixed-width-id-item-upe text-center bg-azul-banco text-white" hidden>Id do Item Upe</th>');
    trHead.append('<th class="fixed-width-tipo-justificativa text-center bg-azul-banco text-white" hidden>Tipo Justificativa</th>');

    // Monta a estrutura da tabela
    thead.append(trHead);
    table.append(thead);

    // Cria o corpo da tabela com os dados da empresa
    tbody.append(criarValoresTabelaUpeEmpresa(dadosEmpresa, modo, comparacao));
    table.append(tbody);
    divResponsive.append(table);

    // Monta o formulário completo
    div.append(h2Titulo);
    div.append(divResponsive);
    divButton.append(button);
    div.append(divButton);
    form.append(div);
    form.append(linhaHr);
    $("#formularios").append(form);

    // Adiciona evento de envio do formulário
    form.on("submit", function (e) {
        submeterJustificativa(e, $(this));
    });
}


// Função responsável por criar as linhas da tabela gerencial de empresas UPE com base nos itens fornecidos, utilizando a função criarLinhaUpeEmpresa
function criarValoresTabelaUpeEmpresa(itens, modo, comparacao) {
    // Cria um fragmento de documento para otimizar a inserção de múltiplos elementos no DOM
    const fragment = $(document.createDocumentFragment());

    // Itera sobre cada item da lista de empresas
    itens.forEach(item => {
        // Gera a linha da tabela para o item atual
        const resultado = criarLinhaUpeEmpresa(item, modo, comparacao);

        // Se a linha foi criada com sucesso, adiciona ao fragmento
        if (resultado && resultado.tr) {
            fragment.append(resultado.tr);
        } else {
            // Caso a linha não tenha sido criada, exibe um aviso no console
            console.warn("Linha não criada para item:", item);
        }
    });

    // Retorna o fragmento contendo todas as linhas criadas
    return fragment;
}


// Função responsável por criar uma linha da tabela gerencial de empresas UPE
function criarLinhaUpeEmpresa(item, modo = "completo", comparacao) {
    // Recupera dados do usuário armazenados localmente
    const {cargo, prefixoDependencia} = pegarDadosLocalStorage();


let tipoJustificativa = localStorage.getItem("tipoJustificativa");

    // Extrai número e nome do item a partir da string itemUpe
    const numeroItem = item.itemUpe.match(/\d+/)?.[0] ?? "";
    const nomeItem = item.itemUpe.replace(/\d+/, "") ?? "";

    const tr = $("<tr>");

    // Adiciona colunas com informações básicas da empresa
    tr.append(`<td class="text-center">${item.prefixo || ""}</td>`);
    tr.append(`<td class="text-center">${item.tipo || ""}</td>`);
    tr.append(`<td class="text-center">${item.nomeEmpresa || ""}</td>`);

    // Cria campos de valores realizados (anterior, atual, diferença, percentual)
    const valoresRealizado = [
        item.comparacaoRealizado?.valorAnterior,
        item.comparacaoRealizado?.valorAtual,
        item.comparacaoRealizado?.diferenca,
        item.comparacaoRealizado?.percentual
    ];

    valoresRealizado.forEach(valor => {
        const td = $('<td class="fixed-width">');
        const input = $('<input type="text" class="form-control valor-projecao mascara" disabled>')
                .val(aplicarMascaraMoeda(valor));
        td.append(input);
        tr.append(td);
    });

    // Campo de justificativa para valores realizados
    const tdJustificativaRealizado = $('<td class="fixed-width-justificativa">');
    const textareaJustificativaRealizado = $('<textarea class="form-control justificativa-realizado mascara" rows="1">')
            .val(item.justificativa?.justificativaRealizRealiz ?? '');

    // Verifica se os valores realizados são inválidos
    const camposRealizadoInvalidos = valoresRealizado.every(valor => valor === null || isNaN(valor));
    let desabilitarRealizado = false;

    // Lógica para habilitar/desabilitar o campo de justificativa realizado
    if (camposRealizadoInvalidos) {
        desabilitarRealizado = true;
    } else if (
            Math.abs(item.comparacaoRealizado.diferenca) <= 500000 ||
            Math.abs(item.comparacaoRealizado.diferenca / item.valorAnterior) > 0.05
            ) {
        desabilitarRealizado = false;
    } else if (item.justificativa?.statusGestor === 1 && item.justificativa?.statusEnvio === 1) {
        const isGerente = cargo?.slice(0, 3).toUpperCase() === "GER";
        const isDependenciaEspecial = prefixoDependencia === 8550;
        if (!isGerente && !isDependenciaEspecial) {
            console.log("GERENTE DEPENDENCIA ESPECIAL");
            desabilitarRealizado = true;
        }
    }

    textareaJustificativaRealizado.prop("disabled", desabilitarRealizado);
    tdJustificativaRealizado.append(textareaJustificativaRealizado);
    tr.append(tdJustificativaRealizado);

    // Se o modo for "completo", adiciona os campos de valores orçados
    if (modo === "completo") {
        const valoresOrcado = [
            item.comparacaoOrcado?.valorOrcado,
            item.comparacaoOrcado?.valorRealizado,
            item.comparacaoOrcado?.diferenca,
            item.comparacaoOrcado?.percentual
        ];

        valoresOrcado.forEach(valor => {
            const td = $('<td class="fixed-width">');
            const input = $('<input type="text" class="form-control valor-projecao mascara" disabled>')
                    .val(aplicarMascaraMoeda(valor));
            td.append(input);
            tr.append(td);
        });

        // Campo de justificativa para valores orçados
        const tdJustificativaOrcado = $('<td class="fixed-width-justificativa">');
        const textareaJustificativaOrcado = $('<textarea class="form-control justificativa-orcado mascara" rows="1">')
                .val(item.justificativa?.justificativaOrcRealiz ?? '');

        const camposOrcadoInvalidos = valoresOrcado.every(valor => valor === null || isNaN(valor));
        let desabilitarOrcado = false;

        // Lógica para habilitar/desabilitar o campo de justificativa orçado
        if (camposOrcadoInvalidos) {
            desabilitarOrcado = true;
        } else if (
                Math.abs(item.comparacaoOrcado?.diferenca) <= 500000 ||
                Math.abs(item.comparacaoOrcado?.diferenca / item.comparacaoOrcado?.valorOrcado) > 0.05
                ) {
            desabilitarOrcado = false;
        }

        textareaJustificativaOrcado.prop("disabled", desabilitarOrcado);
        tdJustificativaOrcado.append(textareaJustificativaOrcado);
        tr.append(tdJustificativaOrcado);
    }

    // Campos ocultos para controle interno e envio de dados
    tr.append(`<td class="fixed-width-status-envio text-center" hidden>${item.justificativa?.statusEnvio ?? ""}</td>`);
    tr.append(`<td class="fixed-width-id-justificativa text-center" hidden>${item.justificativa?.idJustificativa ?? ""}</td>`);
    tr.append(`<td class="fixed-width-id-item-upe text-center" hidden>${item.itemUpe || ""}</td>`);
    tr.append(`<td class="fixed-width-tipo-justificativa text-center" hidden>${tipoJustificativa || ""}</td>`);

    // Retorna a linha criada
    return {tr};
}

function criarTabelaGerencialGrupoJustUpe(dadosGrupo, modo = "completo", comparacao, periodo) {
    $("#tabelaGrupo").empty();
    console.log('dados grupo: upe teste graziiii');
    console.log('dados grupo DEU CERTO::: ', dadosGrupo);

localStorage.setItem("tipoJustificativa", "item");
console.log("tipop item sera?", tipoJustificativa);

    if (typeof dadosGrupo !== "object" || dadosGrupo === null) {
        console.error("Formato de dados inválido:", dadosGrupo);
        return;
    }

    const tituloPeriodo = $('<h1 class="fw-bold fs-5 text-preto">').text(`Período: ${periodo}`);
    $("#formularios").append(tituloPeriodo);

    const nomeMes = obterNomeDoMes(verificaMes());
    dadosGrupo.forEach(function (itemGrupo, index) {
        const form = $('<form class="w-100 h-auto">').attr("id", `formularioGrupo${index}`);
        const div = $('<div class="mt-4 w-100">');
        const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text(`${index + 1}. ${itemGrupo.nomeGrupo}`);
        const divResponsive = $('<div class="table-responsive">');
        const table = $('<table class="table table-bordered">');
        const thead = $('<thead class="thead-dark">');
        const trHead = $('<tr class="bg-azul-banco">');
        const tbody = $('<tbody>');
        const divButton = $('<div class="d-flex justify-content-end mt-2">');
        const button = $('<button class="btn bg-primary text-white">').text("Salvar");
        const linhaHr = $('<hr/>');
        const {labelAnterior, labelAtual} = obterPeriodosComparacao(periodo, comparacao);

        // Cabeçalhos - Realizado
        trHead.append('<th class="fixed-width-subitem text-center bg-azul-banco text-white">Item</th>');
        trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAnterior}</th>`);
        trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAtual}</th>`);
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação R$</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação %</th>');
        trHead.append('<th class="fixed-width-justificativa-realizado ext-center bg-azul-banco text-white">Justificativa</th>');

        // Cabeçalhos - Orçado
        if (modo === "completo") {
            trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Orçado em ${labelAnterior}</th>`);
            trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">Realizado em ${labelAtual}</th>`);
            trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação R$</th>');
            trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Variação %</th>');
            trHead.append('<th class="fixed-width-justificativa-orcado text-center bg-azul-banco text-white">Justificativa</th>');
        }

        // Colunas ocultas
        trHead.append('<th class="fixed-width-status-envio text-center bg-azul-banco text-white " hidden >Status do Envio</th>');
        trHead.append('<th class="fixed-width-id-justificativa text-center bg-azul-banco text-white " hidden >Id da justificativa</th>');
        trHead.append('<th class="fixed-width-tipo-justificativa text-center bg-azul-banco text-white "  >Tipo Justificativa</th>');

        thead.append(trHead);
        table.append(thead);

        // Corpo da tabela
        tbody.append(criarValoresTabelaUpeGrupo(itemGrupo.itens, modo, "grupo", comparacao));
        table.append(tbody);
        divResponsive.append(table);
        div.append(h2Titulo);
        div.append(divResponsive);
        divButton.append(button);
        div.append(divButton);
        form.append(div);
        form.append(linhaHr);
        $("#formularios").append(form);
        console.log(`Formulário ${index} criado com ${itemGrupo.itens.length} itens`);


        form.on("submit", function (e) {
            submeterJustificativa(e, $(this));

        });
    });
}

function criarLinhaUpeGrupo(item, modo = "completo", comparacao) {
    const {cargo, prefixoDependencia} = pegarDadosLocalStorage();


    let tipoJustificativa = localStorage.getItem("tipoJustificativa");
//    console.log("tipoJustificativa no criarValoresTabelaUpeGrupo " + tipoJustificativa);


    const tr = $("<tr>");


    tr.append(`<td class="text-center">${item.numeroItem || ""} - ${item.nomeItem || ""}</td>`);
    //    // Realizado
    const valoresRealizado = [
        item.comparacaoRealizado?.valorAnterior,
        item.comparacaoRealizado?.valorAtual,
        item.comparacaoRealizado?.diferenca,
        item.comparacaoRealizado?.percentual
    ];
    valoresRealizado.forEach(valor => {
        const td = $('<td class="fixed-width">');
        const input = $('<input type="text" class="form-control valor-projecao mascara" disabled>')
                .val(aplicarMascaraMoeda(valor));
        td.append(input);
        tr.append(td);
    });
    //
    // Justificativa Realizado

    const tdJustificativaRealizado = $('<td class="fixed-width-justificativa">');
    const textareaJustificativaRealizado = $('<textarea class="form-control justificativa-realizado mascara" rows="1">').val(item.justificativa?.justificativaRealizRealiz ?? '');

    //
    const camposRealizadoInvalidos = valoresRealizado
            .every(valor => valor === null || isNaN(valor));
    //
    let desabilitarRealizado = false;
    if (camposRealizadoInvalidos) {
        console.log("ENTROU CAMPOS INVALIDOS");
        desabilitarRealizado = true;
    } else if (
            Math.abs(item.comparacaoRealizado.diferenca) <= 500000 ||
            Math.abs(item.comparacaoRealizado.diferenca / item.valorAnterior) > 0.05
            ) {
        desabilitarRealizado = false;
    } else if (item.justificativa?.statusGestor === 1 && item.justificativa?.statusEnvio === 1) {
        const isGerente = cargo?.slice(0, 3).toUpperCase() === "GER";
        const isDependenciaEspecial = prefixoDependencia === 8550;
        if (!isGerente && !isDependenciaEspecial) {
            console.log("ENTROU GERENTE DEPEDENCIA ESPECIAL");
            desabilitarRealizado = true;
        }
    }

    textareaJustificativaRealizado.prop("disabled", desabilitarRealizado);
    tdJustificativaRealizado.append(textareaJustificativaRealizado);
    tr.append(tdJustificativaRealizado);
    //
    // Orçado (se modo completo)
    if (modo === "completo") {

        const valoresOrcado = [
            item.comparacaoOrcado?.valorOrcado,
            item.comparacaoOrcado?.valorRealizado,
            item.comparacaoOrcado?.diferenca,
            item.comparacaoOrcado?.percentual // Aqui você pode ajustar se o percentual for diferente
        ];
        valoresOrcado.forEach(valor => {
            const td = $('<td class="fixed-width">');
            const input = $('<input type="text" class="form-control valor-projecao mascara" disabled>')
                    .val(aplicarMascaraMoeda(valor));
            td.append(input);
            tr.append(td);
        });

        //        // Justificativa Orçado
        const tdJustificativaOrcado = $('<td class="fixed-width-justificativa">');
        const textareaJustificativaOrcado = $('<textarea class="form-control justificativa-orcado mascara" rows="1">').val(item.justificativa?.justificativaOrcRealiz ?? '');

        const camposOrcadoInvalidos = valoresOrcado
                .every(valor => valor === null || isNaN(valor));

        let desabilitarOrcado = false;
        if (camposOrcadoInvalidos) {
            desabilitarOrcado = true;
        } else if (
                Math.abs(item.comparacaoOrcado?.diferenca) <= 500000 ||
                Math.abs(item.comparacaoOrcado?.diferenca / item.comparacaoOrcado?.valorOrcado) > 0.05
                ) {
            desabilitarOrcado = false;
        }

        textareaJustificativaOrcado.prop("disabled", desabilitarOrcado);
        tdJustificativaOrcado.append(textareaJustificativaOrcado);
        tr.append(tdJustificativaOrcado);
    }
    tr.append(`<td class="fixed-width-status-envio text-center " hidden> ${item.justificativa?.statusEnvio ?? ""} </td>`);
    tr.append(`<td class="fixed-width-id-justificativa text-center " hidden >${item.justificativa?.idJustificativa ?? ""}</td>`);
    tr.append(`<td class="fixed-width-tipo-justificativa text-center "  hidden >${tipoJustificativa || ""}</td>`);
    tr.append(`<td class="fixed-width-id-item text-center"  hidden>${item.numeroItem || 65613210}</td>`);  
    console.log(tr);
    return {tr};
}
function criarValoresTabelaUpeGrupo(itens, modo, comparacao) {
    const fragment = $(document.createDocumentFragment());
//    console.log("ITENS GRUPOS");
//    console.log(itens);


    itens.forEach(item => {
        console.log("QUAL É O GRUPOS?");
        console.log(item);
        const resultado = criarLinhaUpeGrupo(item, modo, comparacao);
        if (resultado && resultado.tr) {
            fragment.append(resultado.tr);
        } else {
            console.warn("Linha não criada para item:", item);
        }
    });

    return fragment;
}