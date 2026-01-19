/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

var dataIdBotao = 0;
const opcoesNatureza = ["Selecione", "Corrente", "Incremental", "Nova"];

const opcoesSituacao = ["Selecione", "Deliberada", "Em Deliberação", "Em desenvolvimento"];

const opcoesAlcada = ["Selecione", "CD", "CEAO", "OUTRAS"];

let sinalInvertido = false;

function desformatarMoeda(valorFormatado) {
    if (typeof valorFormatado !== 'string') {
        valorFormatado = valorFormatado?.toString() ?? '0';
    }

    if ((valorFormatado.match(/\./g) || []).length === 1 && !valorFormatado.includes(',')) {

        // Trunca para no máximo duas casas decimais após o ponto
        let valorTruncado = valorFormatado.replace(/^(-?\d+)\.(\d{2})\d*$/, '$1.$2');

        // Se tiver apenas uma casa decimal, adiciona um zero
        valorTruncado = valorTruncado.replace(/^(-?\d+)\.(\d)$/, '$1.$20');

        var varformatado = parseFloat(valorTruncado);
        return varformatado;
    }


    const negativo = valorFormatado.includes('-');
    const valor = parseFloat(valorFormatado.replace(/\./g, '').replace(',', '.')) || 0;
    return valor;
}

//MASCARA PARA ALGUNS VALORES QUE PRECISAM SEREM 
function aplicarMascaraCalculo(valor) {

    if (valor === null || valor === undefined) {
                return "0,00";
        }

    if (valor === 0 || valor === '0') {
        return '0,00';
    }
    valor = valor.toString(); // <-- conversão segura


    if ((valor.match(/\./g) || []).length === 1 && !valor.includes(',')) {

        // Trunca para no máximo duas casas decimais após o ponto
        let valorTruncado = valor.replace(/^(-?\d+)\.(\d{2})\d*$/, '$1.$2');

        // Se tiver apenas uma casa decimal, adiciona um zero
        valorTruncado = valorTruncado.replace(/^(-?\d+)\.(\d)$/, '$1.$20');

        let formatado = valorTruncado
                .replace('.', ',')
                .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

        return formatado;
    }



    valor = valor.replace(/\./g, '').replace(',', '.');

    valor = parseFloat(valor).toFixed(2);


    let formatado = valor
            .replace('.', ',')
            .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

    return formatado;
}

//ESSA AQU

function aplicarMascaraMoeda(valor) {
    // Caso nulo/indefinido => retorna zero
    if (valor === null || valor === undefined) {
        return "0,00";
    }

    // Caso zero explícito => retorna zero
    if (valor === 0 || valor === '0') {
        return '-0,00';
    }

    // Converte para string e remove espaços
    valor = valor.toString().trim();

    // Remove qualquer sinal negativo para evitar duplo '-'
//    valor = valor.replace(/^-+/, '');

    // --- Caso 1: possui 1 ponto e não possui vírgula (ex: "1234.5", "1234.56") ---
    if ((valor.match(/\./g) || []).length === 1 && !valor.includes(',')) {

        // Trunca para no máximo duas casas decimais após o ponto
        let valorTruncado = valor.replace(/^(-?\d+)\.(\d{2})\d*$/, '$1.$2');

        // Se tiver apenas uma casa decimal, adiciona um zero
        valorTruncado = valorTruncado.replace(/^(-?\d+)\.(\d)$/, '$1.$20');

        // Aplica máscara brasileira: vírgula decimal e ponto de milhar
        let formatado = valorTruncado
                .replace('.', ',')
                .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

        // Se não é zero, força negativo
        if (formatado === '0,00') {
            formatado = '-' + formatado;
        }
        return formatado;
    }

    // --- Caso 2: quaisquer outros formatos (com vírgula como decimal, ou sem decimais) ---
    // Remove pontos (milhares) e converte vírgula para ponto
    valor = valor.replace(/\./g, '').replace(',', '.');

    // Converte para número com 2 casas
    valor = parseFloat(valor);
    if (isNaN(valor)) {
        // Se não deu para parsear, trata como zero
        return '0,00';
    }

    // Usa valor absoluto para garantir formatação positiva antes de inserir '-'
    valor = Math.abs(valor).toFixed(2);

    // Aplica máscara brasileira: vírgula decimal e ponto de milhar
    let formatado = valor
            .replace('.', ',')
            .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

    // Se não é zero, força negativo
    if (formatado === '0,00') {
        formatado = '-' + formatado;
    }

    return formatado;
}

function aplicarMascaraInput(valor, el) {
    let valorFinal;

    if (valor === '')
        valor = '0';
    let negativo = false;

    if (valor.includes('-')) {
        valor = valor.replace(/-/g, '');
        negativo = true;
    }

    valor = parseFloat(valor.replace(/\./g, '').replace(',', '.')) || 0;

    // Usa sinalInvertido local (no data do input), se disponível
    const sinalLocal = el ? !!$(el).data('sinalInvertido') : sinalInvertido;

    if (!sinalLocal) {
        valorFinal = (parseFloat(valor, 10) * 10).toFixed(2);
    } else {
        valorFinal = valor.toFixed(2);
    }

    let formatado = valorFinal
            .replace('.', ',')
            .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

    if (negativo)
        formatado = '-' + formatado;
    return formatado;
}


$(document).ready(function () {

    // Permitir apenas números
    $(document).on('keydown', 'input.valor-dispendio', function (e) {
        const $input = $(this);
        const tecla = e.key;
        const permitido = /^[0-9]$/.test(tecla) ||
                ['Backspace', 'Delete', 'ArrowLeft', 'ArrowRight', 'Tab'].includes(tecla);


        if (tecla === 'Backspace') {

            e.preventDefault(); // impede o comportamento padrão do backspace

            setTimeout(() => {

                const posicaoCursor = $input[0].selectionStart;

                // Verifica se o caractere anterior ao cursor é "-"
                if (posicaoCursor > 0 && $input.val().charAt(posicaoCursor - 1) === '-') {
                    // Remove o "-" manualmente
                    let novoValor = $input.val().slice(0, posicaoCursor - 1) + $input.val().slice(posicaoCursor);
                    $input.val(novoValor);
                    $input.trigger('input');
                }

                let valorBruto = $input.val() || '0';
                var negativoApg = false;

                if (valorBruto.includes('-')) {
                    valorBruto = valorBruto.replace(/-/g, '');
                    negativoApg = true;
                }

                // Remove o último dígito
                valorBruto = valorBruto.slice(0, -1) || '0';
                $input.data('valor', valorBruto);

                valorBruto = desformatarMoeda(valorBruto);

                // Converte para número e formata
                let numero = parseFloat(valorBruto, 10) / 100;
                let valor = numero.toString();
                let formatado = valor
                        .replace('.', ',')
                        .replace(/\B(?=(\d{3})+(?!\d))/g, '.');
                if (negativoApg)
                    formatado = '-' + formatado;

                // Atualiza o valor do input
                $input.val(formatado);
                $input.trigger('input'); // agora sim, com o valor atualizado
            }, 0);
        }

        if (tecla === '-') {
            // Alterna o sinal
            e.preventDefault(); // impede o navegador de inserir o "-"

            setTimeout(() => {
                let valorAtual = $input.val();

                if (valorAtual.startsWith('-')) {
                    valorAtual = valorAtual.slice(1);
                } else {
                    valorAtual = '-' + valorAtual;
                }
                sinalInvertido = true;
                $input.val(valorAtual);
            }, 0);

        }


        if (!permitido) {
            e.preventDefault();
        }
    });
});

function criarTabelaDespesaPrevista(dados, tipo) {
    const tipoTabela = localStorage.getItem("tipo");
    let usuarioLogado = JSON.parse(localStorage.getItem("usuario"));
    let dependencia = usuarioLogado.dependencia.prefixo;
    console.log("tipo: ", tipoTabela);
    console.log("dependencia: ", dependencia);

    let disable = false;

    if (String(dependencia) === "8550" && tipoTabela === "visualizacao") {
        disable = true;
    }
    const grupos = dados.grupos.filter(item => item.itens && item.itens.length !== 0);

    const listaItens = dados.listaItens;
    const container = $("#Parte1");
    container.empty(); // Limpa antes de renderizar
    var textTipo = '';
    if (tipo === 'audit') {
        textTipo = 'audit';
    }

    // Adiciona título geral
    const tituloGeral = $('<h1 class="fw-bold fs-4 text-dark mb-3">').text("Despesas Previstas " + textTipo);
    container.append(tituloGeral);
    grupos.forEach((grupo, indexGrupo) => {
        if (grupo.itens && Array.isArray(grupo.itens)) {
            const filtrados = grupo.itens.filter(item => item.nomeItem && item.nomeItem.trim() !== "");
            console.log("Itens filtrados:", filtrados);
        } else {
            console.warn("Grupo sem itens:", grupo);
        }
        console.log(`Grupo ${indexGrupo + 1}:`, grupo.nomeGrupo);
        // Cria form para cada grupo
        // Formulário com atributo para identificar tipo
        const form = $('<form class="w-100 h-auto">')
                .attr("id", `formDespesaPrevista_${indexGrupo + 1}`)
                .attr("data-tipo", "despesas");
        const div = $('<div class="mt-4 w-100">');
        const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text(`${indexGrupo + 1}. ${grupo.nomeGrupo}`);
        const divResponsive = $('<div class="table-responsive">');
        const table = $('<table class="table table-bordered">');
        const thead = $('<thead class="thead-dark">');
        const trHead = $('<tr class="bg-azul-banco">');
        const tbody = $('<tbody>');
        const divButton = $('<div class="d-flex justify-content-end mt-2">');
        const button = $('<button type="submit" class="btn bg-primary text-white">').text("Salvar");
        // Cabeçalhos
        trHead.append('<th class="fixed-width-subitem text-center bg-azul-banco text-white">Descrição</th>');
        trHead.append('<th class="fixed-width-text text-center bg-azul-banco text-white">Evento Rubrica</th>');
        trHead.append('<th class="fixed-width-text text-center bg-azul-banco text-white">Número Contrato/Nota</th>');
        trHead.append('<th class="fixed-width-text text-center bg-azul-banco text-white">Descrição Contrato</th>');
        trHead.append('<th class="fixed-width-text text-center bg-azul-banco text-white">Observação</th>');
        trHead.append('<th class="text-center bg-azul-banco text-white">Mês Previsto</th>');
        trHead.append('<th class="text-center bg-azul-banco text-white">Data Vencimento</th>');
        trHead.append('<th class="fixed-width-responsavel text-center bg-azul-banco text-white">Autor da última modificação</th>');
        trHead.append('<th class="text-center bg-azul-banco text-white">Data da última modificação</th>');
        trHead.append('<th class="text-center bg-azul-banco text-white">Status</th>');
        if (!disable) {
            trHead.append('<th class="text-center bg-azul-banco text-white border-0" hidden>Excluir Linha</th>');
        }
        trHead.append('<th class="text-center bg-azul-banco text-white" hidden >Status Gestor</th>');
        trHead.append('<th class="text-center bg-azul-banco text-white" hidden>Status Envio</th>');
        trHead.append('<th class="text-center bg-azul-banco text-white" hidden>ID</th>');
        thead.append(trHead);
        // Adiciona itens do grupo
        tbody.append(criarTabelaDespesaPrevistaRegistros(grupo.itens, listaItens, grupos, grupo.nomeGrupo, dependencia, tipoTabela));
        // Monta tabela
        table.append(thead);
        table.append(tbody);
        divResponsive.append(table);
        // Monta form
        div.append(h2Titulo);
        div.append(divResponsive);
        if (!disable) {
            divButton.append(button);
            div.append(divButton);
        }
        form.append(div);
        form.append('<hr/>');
        // Adiciona no container
        container.append(form);
        // Submit chama função de salvar
        form.on("submit", function (e) {
            e.preventDefault();// para n recarregar 
            submeterFormulario(e, $(this));
        });


    });
    $(document).on('click', '.excluir-linha', function () {
        console.log("excluirLinhaProposta");

        // Dentro do evento de exclusão ou onde precisar
        const idValor = $(this).closest('tr').find('td.fixed-width-id').text();
        console.log("ID da linha:", idValor);
        const visao = localStorage.getItem("visao") || "";
        if (idValor !== '' && idValor !== undefined) {
            $.confirm({
                title: 'Excluir linha Proposta',
                content: 'Deseja Excluir a linha selecionada?',
                buttons: {
                    cancelar: function () {
                        $.alert('Operação cancelada!');
                    },
                    confirmar: {
                        btnClass: 'btn-blue',
                        action: function () {
                            $.ajax({
                                url: '/ProjetoDespesas/PropostaOrcamentaria?id=' + idValor + '&visao=' + visao,
                                type: "DELETE",
                                success: function (response) {
                                    console.log("Resposta do servidor:", response);
                                    $.dialog({
                                        title: 'Sucesso',
                                        content: 'Dados excluídos com sucesso!',
                                        type: 'green'
                                    });
                                    setTimeout(() => {
                                        window.location.reload();
                                    }, 1000);
                                },
                                error: function (error) {
                                    console.error("Erro ao excluir:", error);
                                    $.confirm({
                                        title: 'Erro ao excluir',
                                        content: 'Não foi possível excluir. Tente novamente.',
                                        type: 'red'
                                    });
                                }
                            });
                            $(this).closest('tr').remove();
                        }
                    }
                }
            });
        } else {
            console.log("NÃO TEM ID");
            $(this).closest('tr').remove();
        }
    });
}


function criarTabelaDespesaPrevistaRegistros(itensDoGrupo, listaItens, todosGrupos, nomeGrupoAtual, dependencia, tipo) {
    const fragmento = $(document.createDocumentFragment());
    let disable = false;

    if (String(dependencia) === "8550" && tipo === "visualizacao") {
        disable = true;
    }

    if (!Array.isArray(itensDoGrupo)) {
        console.error("Estrutura inesperada:", {itensDoGrupo});
        return fragmento;
    }

    const linhasValidas = itensDoGrupo.filter(item => item.despesaPrevista && Object.keys(item.despesaPrevista).length > 0);
    const linhasParaCriar = linhasValidas.length > 0 ? linhasValidas : [{}];

    linhasParaCriar.forEach(item => {
        const prev = item.despesaPrevista || {};
        const tr = $('<tr class="registros">');

        // Coluna descrição com select
        const tdDescricao = $('<td class="fixed-width-subitem text-center">');
        const selectDescricao = $('<select class="form-select" name="itemSelecionado">')
                .attr("id", `selectItem_${item.numeroItem || 'novo'}`).prop('disabled', disable);
        const textAlt = 'Selecione uma opção';
        let itemOption = prev.item || textAlt;
        let itemOptionTeste = itemOption;
        if (itemOption !== textAlt) {
            itemOption = item.numeroItem + ' - ' + item.nomeItem;
        }
        numeroOption = item.numeroItem || "0";
        selectDescricao.append('<option value="' + numeroOption + '">' + itemOption + '</option>');

        const grupoAtual = todosGrupos.find(grupo => grupo.nomeGrupo === nomeGrupoAtual);
        if (grupoAtual && Array.isArray(grupoAtual.itens)) {
            grupoAtual.itens.forEach(opcao => {
                if (opcao.numeroItem !== itemOptionTeste) {
                    const option = $('<option>')
                            .val(opcao.numeroItem)
                            .text(`${opcao.numeroItem} - ${opcao.nomeItem}`);
                    selectDescricao.append(option);
                }
            });
        }

        tdDescricao.append(selectDescricao);
        tr.append(tdDescricao);

        // Evento rubrica
        const $inputEventoRubrica = $('<input type="text" class="form-control evento-rubrica">')
                .val(prev.eventoRubrica || '')
                .prop('disabled', disable);
        tr.append($('<td class="fixed-width">').append($inputEventoRubrica));

        // Número contrato
        const $inputNumContrato = $('<input type="text" class="form-control num-contrato">')
                .val(prev.numContratoNota || '')
                .prop('disabled', disable);
        tr.append($('<td class="fixed-width">').append($inputNumContrato));

        // Descrição contrato
        const tdDescricaoContrato = $('<td class="fixed-width-descricaoContrato">');
        const textareaDescricaoContrato = $('<textarea class="form-control descricao-contrato" rows="1">')
                .text(prev.descricaoContrato || '').prop('disabled', disable);
        tdDescricaoContrato.append(textareaDescricaoContrato);
        tr.append(tdDescricaoContrato);

        // Observação
        const tdObservacao = $('<td class="fixed-width-observacao">');
        const textareaObservacao = $('<textarea class="form-control observacao" rows="1">')
                .text(prev.observacao || '').prop('disabled', disable);
        tdObservacao.append(textareaObservacao);
        tr.append(tdObservacao);

        // Mês previsto
        const tdMesPrevisto = $('<td class="fixed-width">');
        const selectMes = $('<select class="form-select mes-previsto">').prop('disabled', disable);
        selectMes.append('<option value="0">Selecione uma opção</option>');
        for (let i = 1; i <= 12; i++) {
            const optionMes = $('<option>').val(i).text(i);
            if (parseInt(prev.mesPrevisto) === i) {
                optionMes.attr('selected', 'selected');
            }
            selectMes.append(optionMes);
        }
        tdMesPrevisto.append(selectMes);
        tr.append(tdMesPrevisto);

        // Data vencimento
        tr.append($('<td class="fixed-width">').append($('<input type="date" class="form-control data-vencimento">').val(prev.dataVencimento || '').prop('disabled', disable)));

        // Funcionário
        let chaveFunc = prev.chaveFuncionario || "";
        tr.append($('<td class="fixed-width-funcionario text-center align-middle" data-chave="' + chaveFunc + '">').text(prev.nomeFuncionario || ''));

        // Data preenchimento
        let dataMontada = "Não há modificações";
        if (prev.dataHoraPreenchimento) {
            const dataCriacao = new Date(prev.dataHoraPreenchimento);
            if (!isNaN(dataCriacao)) {
                const dia = String(dataCriacao.getDate()).padStart(2, "0");
                const mes = String(dataCriacao.getMonth() + 1).padStart(2, "0");
                const ano = dataCriacao.getFullYear();
                const hora = String(dataCriacao.getHours()).padStart(2, "0");
                const min = String(dataCriacao.getMinutes()).padStart(2, "0");
                dataMontada = `${hora}:${min} - ${dia}/${mes}/${ano}`;
            }
        }
        tr.append($('<td class="fixed-width-data text-center align-middle">').text(dataMontada));

        let statusFrase = (prev.statusGestor === 0) ? 'Em análise' : 'Aprovado';
        tr.append($('<td class="fixed-width fixed-width-status-frase text-center align-middle">').text(statusFrase));

        if (!disable) {
            const tdExcluir = $('<td class="text-center border-0">');
            const btnExcluir = $('<button type="button" class="btn btn-outline-primary btn-sm excluir-linha">')
                    .append('<i class="bi bi-trash"></i>');
            tdExcluir.append(btnExcluir);
            tr.append(tdExcluir);
        }

        tr.append($('<td class="fixed-width fixed-width-status" hidden>').text(prev.statusGestor || 0));
        tr.append($('<td class="fixed-width fixed-width-status-envio" hidden>').text(prev.statusEnvio || 0));
        tr.append($('<td class="fixed-width-id" hidden>').text(prev.idDespesasPrevistas || ''));

        // ✅ Marca linha como editada ao alterar qualquer input, select ou textarea
        tr.find("input, select, textarea").on("input change", () => tr.attr("data-editada", "true"));

        fragmento.append(tr);

        anexarMonitoresDeLinha(tr, selectDescricao, $inputEventoRubrica, $inputNumContrato);
    });

    if (!disable) {
        const trFinal = $('<tr class="border-0"> <td colspan="4" class="border-0 p-2 text-start" data-botao="' + dataIdBotao + '"> <button type="button" class="btn btn-outline-primary btn-sm" id="btnAddLinha' + dataIdBotao + '"> <i class="bi bi-plus-lg"></i> Nova Linha </button> </td> </tr>');
        fragmento.append(trFinal);
    }

    MonitorarAddLinha(todosGrupos, nomeGrupoAtual, dataIdBotao);
    dataIdBotao += 1;

    return fragmento;
}


function criarTabelasDispendiosPorAno(dados) {
    const grupos = dados.grupos.filter(item => item.itens && item.itens.length !== 0);

    const tipoDispendio = localStorage.getItem("tipo");
    let usuarioLogado = JSON.parse(localStorage.getItem("usuario"));
    let dependencia = usuarioLogado.dependencia.prefixo;
    console.log("tipoDispendio: ", tipoDispendio);
    console.log("dependencia: ", dependencia);

    let disable = false;

    if (String(dependencia) === "8550" && tipoDispendio === "visualizacao") {
        disable = true;
    }

    if (grupos.length === 0) {
        console.warn("Nenhum grupo com itens encontrado!");
        return;
    }

    let anoAtual = new Date().getFullYear();
    let anos = [String(anoAtual + 1), String(anoAtual + 2), String(anoAtual + 3)];

    console.log("ANOS: ", anos); // Exemplo: [2026, 2027, 2028]


    anos.forEach((ano, index) => {
        const container = $(`#Parte${index + 2}`);
        container.empty();

        const tituloGeral = $('<h1 class="fw-bold fs-4 text-dark mb-3">').text(`Dispêndio ${ano}`);
        container.append(tituloGeral);

        grupos.forEach((grupo, indexGrupo) => {
            const form = $('<form class="w-100 h-auto">').attr("id", `formDispendio${ano}_${indexGrupo + 1}`).attr("data-tipo", "dispendios");
            const div = $('<div class="mt-4 w-100">');
            const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text(`${indexGrupo + 1}. ${grupo.nomeGrupo}`);
            const divResponsive = $('<div class="table-responsive">');
            const table = $('<table class="table table-bordered">');
            const thead = $('<thead class="thead-dark">');
            const trHead = $('<tr class="bg-azul-banco">');
            const tbody = $('<tbody>');
            const divButton = $('<div class="d-flex justify-content-end mt-2">');
            const button = $('<button type="submit" class="btn bg-primary text-white">').text("Salvar");

            // Cabeçalhos
            trHead.append('<th class="fixed-width-subitem text-center bg-azul-banco text-white">Item</th>');
            trHead.append('<th class="fixed-width-text text-center bg-azul-banco text-white">Evento Rubrica</th>');
            trHead.append('<th class="fixed-width-text text-center bg-azul-banco text-white">Número Contrato/Nota</th>');
            trHead.append('<th class="fixed-width-diferenca text-center bg-azul-banco text-white">Natureza</th>');
            trHead.append('<th class="fixed-width-situacao text-center bg-azul-banco text-white">Situação</th>');
            trHead.append('<th class="fixed-width-alcada text-center bg-azul-banco text-white">Alçada</th>');
            trHead.append('<th class="text-center bg-azul-banco text-white">Data Deliberação</th>');
            trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Índice<br>(De 0 a 100)</th>');

            // Cabeçalhos dos meses
            const mesesMap = ["janeiro", "fevereiro", "marco", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"];
            mesesMap.forEach(m => {
                trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">${m.charAt(0).toUpperCase() + m.slice(1)}</th>`);
            });

            trHead.append('<th class="fixed-width-total text-center bg-azul-banco text-white">Total</th>');
            trHead.append('<th class="text-center bg-azul-banco text-white ano-referencia">Ano</th>');
            trHead.append('<th class="fixed-width-responsavel text-center bg-azul-banco text-white">Autor da última modificação</th>');
            trHead.append('<th class="text-center bg-azul-banco text-white">Data da última modificação</th>');
            trHead.append('<th class="text-center bg-azul-banco text-white">Status</th>');
            trHead.append('<th class=text-center bg-azul-banco text-white" hidden>ID</th>');//hidden
            trHead.append('<th class="text-center bg-azul-banco text-white" hidden>FK Despesa Prevista</th>');



            thead.append(trHead);

            // ✅ Chamada da função para montar as linhas
            tbody.append(criarTabelaDispendioRegistros(grupo.itens, ano, dependencia, tipoDispendio));

//            console.log("GRUPO ITENS: ", grupo.itens);
            // Montagem final
            table.append(thead).append(tbody);
            divResponsive.append(table);
            div.append(h2Titulo).append(divResponsive);
            if (!disable) {
                divButton.append(button);
                div.append(divButton);
            }
            form.append(div).append('<hr/>');
            container.append(form);

            // ✅ Evento de submit
            form.on("submit", function (e) {
                e.preventDefault();
                submeterFormulario(e, $(this));
            });
        });
    });

}


function criarTabelaDispendioRegistros(itens, anoFiltro = null, dependencia, tipo) {
    const fragmento = $(document.createDocumentFragment());
    const meses = ["janeiro", "fevereiro", "marco", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"];
    let disable = false;
    if (String(dependencia) === "8550" && tipo === "visualizacao") {
        disable = true;
    }

    itens.forEach(item => {
        const despesaPrevistaId = item.despesaPrevista?.idDespesasPrevistas || '-';
        for (const ano in item.dispendios) {
            if (anoFiltro && ano !== anoFiltro)
                continue;

            const disp = item.dispendios[ano];
            const valores = disp.valores_dispendio || {};
            const tr = $('<tr class="registros">');

            // Item
            tr.append(`<td class="fixed-width-subitem">${item.numeroItem} - ${item.nomeItem}</td>`);
            tr.append(`<td class="fixed-width-subEventoRubcrica text-center align-middle">${item.despesaPrevista.eventoRubrica}</td>`);
            tr.append(`<td class="fixed-width-subContrato text-center align-middle">${item.despesaPrevista.numContratoNota}</td>`);

            // Natureza
            const tdNatureza = $('<td class="fixed-width">');
            const selectNatureza = $('<select class="form-select natureza-despesa">').prop('disabled', disable);
            opcoesNatureza.forEach(opcao => {
                const option = $('<option>').val(opcao).text(opcao);
                if (disp.natureza_despesa === opcao)
                    option.attr('selected', 'selected');
                selectNatureza.append(option);
            });
            tdNatureza.append(selectNatureza);
            tr.append(tdNatureza);

            // Situação
            const tdSituacao = $('<td class="fixed-width">');
            const selectSituacao = $('<select class="form-select situacao-despesa">').prop('disabled', disable);
            opcoesSituacao.forEach(opcao => {
                const option = $('<option>').val(opcao).text(opcao);
                if (disp.situacao_despesa === opcao)
                    option.attr('selected', 'selected');
                selectSituacao.append(option);
            });
            tdSituacao.append(selectSituacao);
            tr.append(tdSituacao);

            // Alçada
            const tdAlcada = $('<td class="fixed-width">');
            const selectAlcada = $('<select class="form-select alcada-despesa">').prop('disabled', disable);
            opcoesAlcada.forEach(opcao => {
                const option = $('<option>').val(opcao).text(opcao);
                if (disp.alcada_despesa === opcao)
                    option.attr('selected', 'selected');
                selectAlcada.append(option);
            });
            tdAlcada.append(selectAlcada);
            tr.append(tdAlcada);

            // Data Deliberação
            const dataDeliberacao = disp.data_deliberacao ? new Date(disp.data_deliberacao).toISOString().split('T')[0] : '';
            tr.append($('<td class="fixed-width">').append($('<input type="date" class="form-control data-deliberacao">').val(dataDeliberacao).prop('disabled', disable)));

            // Índice
            const valorIndice = (disp.indice_previsto ?? '').toString().replace(/\./g, ',');
            const inputIndice = $('<input type="text" class="form-control indice-previsto" inputmode="decimal" pattern="[0-9]+(,[0-9]{1,2})?" placeholder="Ex: 50,5">')
                    .val(valorIndice)
                    .prop('disabled', disable);
            tr.append($('<td class="fixed-width">').append(inputIndice));

            // Meses
            let total = 0;
            meses.forEach(mes => {
                const valor = valores[mes] || 0;
                const tdMes = $('<td class="fixed-width">');
                const inputMes = $('<input type="text" class="form-control valor-dispendio mascara" data-tipo="projecao">')
                        .val(aplicarMascaraMoeda(valor))
                        .prop('disabled', disable);
                tdMes.append(inputMes);
                tr.append(tdMes);
                total += valor;

                inputMes.on("input", function () {
                    const valorDigitado = $(this).val();
                    $(this).val(aplicarMascaraInput(valorDigitado, this));
                    atualizarTotal(this);
                    tr.attr("data-editada", "true"); // ✅ Marca linha como editada
                });
            });

            const tdTotal = $('<td class="fixed-width-total">').append($('<input type="text" class="form-control total-projecao mascara" disabled>').val(aplicarMascaraMoeda(total)));
            tr.append(tdTotal);

            // Ano
            tr.append(`<td class="fixed-width text-center align-middle">${disp.ano_referencia || ano}</td>`);

            // Autor última modificação
            tr.append(`<td class="fixed-width-funcionario text-center align-middle">${disp.nome_funcionario || '-'}</td>`);

            // Data modificação
            let dataMontada = "Não há modificações";
            if (disp.hora_preenchimento) {
                const dataCriacao = new Date(disp.hora_preenchimento);
                if (!isNaN(dataCriacao)) {
                    const dia = String(dataCriacao.getDate()).padStart(2, "0");
                    const mes = String(dataCriacao.getMonth() + 1).padStart(2, "0");
                    const anoData = dataCriacao.getFullYear();
                    const hora = String(dataCriacao.getHours()).padStart(2, "0");
                    const min = String(dataCriacao.getMinutes()).padStart(2, "0");
                    dataMontada = `${hora}:${min} - ${dia}/${mes}/${anoData}`;
                }
            }
            tr.append(`<td class="fixed-width-data text-center align-middle">${dataMontada}</td>`);

            // Status
            const statusFrase = disp.statusGestor === 0 ? 'Em análise' : 'Aprovado';
            tr.append($('<td class="fixed-width fixed-width-status-frase text-center align-middle">').text(statusFrase));

            // Hidden fields
            tr.append(`<td class="fixed-width-id" hidden>${disp.id_dispendio || 0}</td>`);
            tr.append(`<td class="fixed-width-fk" hidden>${disp.fk_despesas_previstas || despesaPrevistaId}</td>`);

            // ✅ Marca linha como editada ao alterar qualquer input ou select
            tr.find("input, select").on("change", () => tr.attr("data-editada", "true"));

            fragmento.append(tr);
        }
    });
    return fragmento;
}


function criarTabelaPremissa(dados) {
    const tipoTabela = localStorage.getItem("tipo");
    const usuarioLogado = JSON.parse(localStorage.getItem("usuario"));
    const dependencia = usuarioLogado.dependencia.prefixo;
    console.log("tipo: ", tipoTabela);
    console.log("dependencia: ", dependencia);
    console.log("DADOS: ", dados);
    let disable = false;
    if (String(dependencia) === "8550" && tipoTabela === "visualizacao") {
        disable = true;
    }

    const container = $("#Parte5");
    const areaDinamica = container.find("#formularios"); // <- alvo correto
    areaDinamica.empty(); // NÃO usa container.empty()
    $("#Parte5 h1, #Parte5 > .w-100.h-100.d-flex").remove();
    // Título (se o título já existe no HTML, não duplique; ajuste conforme necessário)
    const tituloGeral = $('<h1 class="fw-bold fs-4 text-dark mb-3">').text("Premissas");
    areaDinamica.append(tituloGeral);
    const form = $('<form class="w-100 h-auto">')
            .attr("id", "formDespesaPrevista_1")
            .attr("data-tipo", "premissa");
    const div = $('<div class="mt-4 w-100">');
    const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text("1. Premissa");
    const divResponsive = $('<div class="table-responsive">');
    const table = $('<table class="table table-bordered">');
    const thead = $('<thead class="thead-dark">');
    const trHead = $('<tr class="bg-azul-banco">');
    const tbody = $('<tbody>');
    const divButton = $('<div class="d-flex justify-content-end mt-2">');
    const button = $('<button type="submit" class="btn bg-primary text-white">').text("Salvar");
    // Cabeçalhos
    trHead.append('<th class="fixed-width-subitem text-center bg-azul-banco text-white">Diretoria</th>');
    trHead.append('<th class="fixed-width-subitem text-center bg-azul-banco text-white">Premissa</th>');
    trHead.append('<th class="fixed-width-responsavel text-center bg-azul-banco text-white">Autor da última modificação</th>');
    trHead.append('<th class="text-center bg-azul-banco text-white">Data da última modificação</th>');
    trHead.append('<th class="text-center bg-azul-banco text-white">Status</th>');
    trHead.append('<th class="text-center bg-azul-banco text-white" hidden>Status Gestor</th>');
    trHead.append('<th class="text-center bg-azul-banco text-white" hidden>Dependencia</th>');
    trHead.append('<th class="text-center bg-azul-banco text-white" hidden>ID</th>');
    thead.append(trHead);
    // Registros
    tbody.append(criarTabelaPremissaRegistros(dados.premissas, dependencia, tipoTabela));
    // Monta tabela
    table.append(thead);
    table.append(tbody);
    divResponsive.append(table);
    // Monta form
    div.append(h2Titulo);
    div.append(divResponsive);
    if (!disable) {
        divButton.append(button);
        div.append(divButton);
    }
    form.append(div);
    form.append('<hr/>');
    // Adiciona no área dinâmica (não no container raiz)
    areaDinamica.append(form);
    // Submit chama função de salvar
    form.on("submit", function (e) {
        e.preventDefault();
        submeterFormulario(e, $(this));
    });
    // Exemplo: mostrar o botão após montar (se ele começa com d-none)
    const {cargo, prefixoDependencia} = pegarDadosLocalStorage();
    if (!disable) {
        console.log("CARGO: ", cargo);
        if (cargo) {
            if (cargo.slice(0, 3).toUpperCase() === "GER" && prefixoDependencia !== 8550) {
                console.log("É GERENTE!");
                $("#btnAprovar").removeClass("d-none");
            }
        }
    }
}

function criarTabelaPremissaRegistros(premissas, tipo) {
    const fragmento = $(document.createDocumentFragment());
    let disable = false;
    // Se for visualização e dependência específica, desabilita
    if (tipo === "visualizacao") {
        disable = true;
    }

    if (!Array.isArray(premissas)) {
        console.error("Estrutura inesperada:", {premissas});
        return fragmento;
    }

    premissas.forEach(premissa => {
        const tr = $('<tr class="registros">');
        // Diretoria (visível)
        tr.append(
                $('<td class="fixed-width-diretoria text-center align-middle diretoria">')
                .text(premissa.dependencia || '')
                );
        // Premissa (textarea, visível)
        const tdPremissa = $('<td class="fixed-width-premissa">');

        const textareaPremissa = $('<textarea class="form-control premissa" rows="1">')
                .text(premissa.premissa || '')
                .prop('disabled', disable)
                .on("input", function () {
                    $(this).closest("tr").attr("data-editada", "true");
                });

        tdPremissa.append(textareaPremissa);
        tr.append(tdPremissa);
        // Nome Funcionário
        const chaveFunc = premissa.chaveFuncionario || "";
        tr.append(
                $('<td class="fixed-width-funcionario text-center align-middle">')
                .attr('data-chave', chaveFunc)
                .text(premissa.nomeFuncionario || '')
                );
        // Data Modificação
        let dataMontada = "Não há modificações";
        if (premissa.dataHoraPreenchimento) {
            const dataCriacao = new Date(premissa.dataHoraPreenchimento);
            if (!isNaN(dataCriacao)) {
                const dia = String(dataCriacao.getDate()).padStart(2, "0");
                const mes = String(dataCriacao.getMonth() + 1).padStart(2, "0");
                const anoData = dataCriacao.getFullYear();
                const hora = String(dataCriacao.getHours()).padStart(2, "0");
                const min = String(dataCriacao.getMinutes()).padStart(2, "0");
                dataMontada = `${hora}:${min} - ${dia}/${mes}/${anoData}`;
            }
        }
        tr.append($('<td class="fixed-width-data text-center align-middle">').text(dataMontada));
        // Status Visível
        let statusFrase = premissa.statusGestor === 0 ? 'Em análise' : 'Aprovado';
        tr.append($('<td class="fixed-width fixed-width-status text-center align-middle">').text(statusFrase));
        // Status (oculto)
        tr.append($('<td class="fixed-width fixed-width-status" hidden>').text(premissa.statusGestor ?? 0));
        // Dependência (oculto)
        tr.append($('<td class="fixed-width fixed-width-dependencia" hidden>').text(premissa.dependenciaPrefixo ?? 0));
        // ID (oculto)
        tr.append($('<td class="fixed-width-id" hidden>').text(premissa.idPremissa ?? ''));
        fragmento.append(tr);
    });
    return fragmento;
}


function atualizarTotal(inputAlterado) {
// Garante que temos um jQuery-wrapped element
    const $input = $(inputAlterado);
    // Encontra o <tr> correspondente à linha alterada
    const $tr = $input.closest('tr');
    // Soma apenas os inputs daquela linha
    let total = 0;
    $tr.find('.valor-dispendio').each(function () {
        const valorStr = $(this).val() ?? '0';
        const valorNum = desformatarMoeda(valorStr);
        if (!isNaN(valorNum)) {
            total += valorNum;
        }
    });
    // Atualiza o campo de total somente dessa linha
    $tr.find('.total-projecao').val(aplicarMascaraMoeda(total));
}


function MonitorarAddLinha(todosGrupos, nomeGrupoAtual, dataIdBotao) {
    $(document).on('click', '#btnAddLinha' + dataIdBotao, function () {
        const tbody = $(this).closest('table').find('tbody')[0];
        const dataBotao = $(this).closest('td').data('botao');
        const novaLinha = criarLinhaDespesaPrevistaVazia(todosGrupos, nomeGrupoAtual);
        tbody.insertBefore(novaLinha[0], tbody.lastElementChild);
    });
}




function criarLinhaDespesaPrevistaVazia(todosGrupos, nomeGrupoAtual, disable = false, prev = {}) {
    const tr = $('<tr class="registros">');
    // Coluna descrição com select
    const tdDescricao = $('<td class="fixed-width-subitem text-center">');
    const selectDescricao = $('<select class="form-select" name="itemSelecionado">')
            .attr("id", `selectItem_novo`);
    selectDescricao.append('<option value="">Selecione uma opção</option>');
    // Filtra pelo grupo atual
    const grupoAtual = todosGrupos.find(grupo => grupo.nomeGrupo === nomeGrupoAtual);
    if (grupoAtual && Array.isArray(grupoAtual.itens)) {
        grupoAtual.itens.forEach(opcao => {
            const option = $('<option>')
                    .val(opcao.numeroItem)
                    .text(`${opcao.numeroItem} - ${opcao.nomeItem}`);
            selectDescricao.append(option);
        });
    }

    tdDescricao.append(selectDescricao);
    tr.append(tdDescricao);
    // Outras colunas iguais à função original
    tr.append($('<td class="fixed-width">').append($('<input type="text" class="form-control evento-rubrica">')));
    tr.append($('<td class="fixed-width">').append($('<input type="text" class="form-control num-contrato">')));
    tr.append($('<td class="fixed-width-descricaoContrato">').append($('<textarea class="form-control descricao-contrato" rows="1">')));
    tr.append($('<td class="fixed-width-observacao">').append($('<textarea class="form-control observacao" rows="1">')));
    // ✅ Mês previsto (versão ajustada)
    const tdMesPrevisto = $('<td class="fixed-width">');
    const selectMes = $('<select class="form-select mes-previsto">').prop('disabled', disable);
    // Adiciona a primeira opção padrão
    selectMes.append('<option value="0">Selecione uma opção</option>');
    // Adiciona os meses de 1 a 12
    for (let i = 1; i <= 12; i++) {
        const optionMes = $('<option>').val(i).text(i);
        if (parseInt(prev.mesPrevisto) === i) {
            optionMes.attr('selected', 'selected');
        }
        selectMes.append(optionMes);
    }

    tdMesPrevisto.append(selectMes);
    tr.append(tdMesPrevisto);
    // Data vencimento
    tr.append($('<td class="fixed-width">').append($('<input type="date" class="form-control data-vencimento">')));
    // Funcionário
    tr.append($('<td class="fixed-width">').text(''));
    // Data preenchimento
    tr.append($('<td class="fixed-width-data text-center align-middle">').text('Não há modificações'));
    // Coluna excluir
    const tdExcluir = $('<td class="text-center border-0">');
    const btnExcluir = $('<button type="button" class="btn btn-outline-primary btn-sm excluir-linha">')
            .append('<i class="bi bi-trash"></i>');
    tdExcluir.append(btnExcluir);
    tr.append(tdExcluir);
    // Status ocultos
    tr.append($('<td class="fixed-width fixed-width-status" hidden>').text(0));
    tr.append($('<td class="fixed-width fixed-width-status-envio" hidden>').text(0));
    tr.append($('<td class="fixed-width-id" hidden>').text(''));
    return tr;
}




// IDs das tabelas alvo
const TABELAS_ALVO = ['#Parte2', '#Parte3', '#Parte4'];
/**
 * Lê o ID (hidden) da linha da tabela monitorada.
 * Estrutura: <td class="fixed-width-id" hidden>45</td>
 */
function obterIdDaLinha($tr) {
    return parseInt(($tr.find('td.fixed-width-id').text() || '0'), 10) || 0;
}

/**
 * Encontra linhas nas tabelas alvo cujo FK (hidden) == fkAlvo.
 * Estrutura esperada do FK nas tabelas alvo: <td class="fixed-width-fk" hidden>45</td>
 */
function encontrarLinhasPorFK(selectorTabela, fkAlvo) {
    return $(selectorTabela).find('tbody tr.registros').filter(function () {
        const $fkCell = $(this).find('td.fixed-width-fk[hidden], td.fixed-width-fk:hidden').first();
        const fkVal = parseInt(($fkCell.text() || '0'), 10) || 0;
        return fkVal === fkAlvo;
    });
}

/**
 * Define o valor em uma célula: se tiver select/input/textarea, usa .val(),
 * senão escreve texto. Dispara eventos para reatividade.
 */
function setCellValue($cell, value, labelIfText) {
    const $select = $cell.find('select');
    const $inputOrTextarea = $cell.find('input, textarea');
    if ($select.length) {
        $select.val(value).trigger('change');
        return;
    }
    if ($inputOrTextarea.length) {
        $inputOrTextarea.val(value).trigger('input');
        return;
    }
    $cell.text(labelIfText != null ? labelIfText : value);
}

/**
 * Atualiza Item, Evento Rubrica, Número Contrato nas tabelas #Parte2/#Parte3/#Parte4
 * para todas as linhas cujo FK == fk.
 *
 * - itemValue: o value do select (ex.: "899040")
 * - itemLabel: o texto do option (ex.: "899040 - OUTRAS DESPESAS ...")
 * - eventoRubrica: string
 * - numeroContrato: string
 *
 * Procura por classes das colunas (mais robusto) e, se não encontrar, cai para índices 0/1/2.
 */
function atualizarTabelasVinculadas(fk, itemValue, itemLabel, eventoRubrica, numeroContrato) {
    TABELAS_ALVO.forEach(selector => {
        const $linhas = encontrarLinhasPorFK(selector, fk);
        $linhas.each(function () {
            const $row = $(this);
            // Preferência por classes explícitas:
            let $tdItem = $row.find('td.fixed-width-subitem').first();
            let $tdEvento = $row.find('td.fixed-width-subEventoRubcrica, td.fixed-width-evento').first();
            let $tdNumCtr = $row.find('td.fixed-width-subContrato, td.fixed-width-num-contrato').first();
            // Fallback para os 3 primeiros tds se não achar pelas classes
            const $tds = $row.find('td');
            if ($tdItem.length === 0)
                $tdItem = $tds.eq(0);
            if ($tdEvento.length === 0)
                $tdEvento = $tds.eq(1);
            if ($tdNumCtr.length === 0)
                $tdNumCtr = $tds.eq(2);
            setCellValue($tdItem, itemValue, itemLabel);
            setCellValue($tdEvento, eventoRubrica);
            setCellValue($tdNumCtr, numeroContrato);
        });
    });
}

/**
 * Anexa listeners de mudança à linha monitorada para propagar atualizações às tabelas alvo.
 *
 * @param {jQuery} $tr - a TR criada (linha da tabela monitorada)
 * @param {jQuery} $selectDescricao - select do Item (name="itemSelecionado")
 * @param {jQuery} $inputEventoRubrica - input texto (class="evento-rubrica")
 * @param {jQuery} $inputNumContrato - input texto (class="num-contrato")
 */
function anexarMonitoresDeLinha($tr, $selectDescricao, $inputEventoRubrica, $inputNumContrato) {
    const fk = obterIdDaLinha($tr); // ID da linha monitorada que será comparado com FK (Parte2/3/4)

    if (!fk || fk <= 0) {
        console.warn("Linha sem ID (fixed-width-id) válido; monitores não vão propagar.", $tr);
        return;
    }

    // Helper para coletar valores atuais e disparar atualização
    function propagar() {
        const textoPadrao = 'Selecione uma opção';
        // Item: pegue value e texto do option selecionado
        const itemValue = ($selectDescricao.val() || "").trim();
        const itemLabel = ($selectDescricao.find('option:selected').text() || "").trim();
        const itemLabelValido = itemLabel && itemLabel !== textoPadrao && itemValue && itemValue !== "0";
        // Campos texto
        const eventoRubrica = ($inputEventoRubrica.val() || "").trim();
        const numeroContrato = ($inputNumContrato.val() || "").trim();
        atualizarTabelasVinculadas(
                fk,
                itemLabelValido ? itemValue : "",
                itemLabelValido ? itemLabel : "",
                eventoRubrica,
                numeroContrato
                );
    }

    // Select Item
    $selectDescricao.on('change', function () {
        if ($(this).prop('disabled'))
            return;
        propagar();
    });
    // Evento Rubrica
    $inputEventoRubrica.on('input change blur', function () {
        if ($(this).prop('disabled'))
            return;
        propagar();
    });
    // Número Contrato
    $inputNumContrato.on('input change blur', function () {
        if ($(this).prop('disabled'))
            return;
        propagar();
    });
}
