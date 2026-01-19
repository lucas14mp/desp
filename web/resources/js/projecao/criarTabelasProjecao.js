let sinalInvertido = false;

function desformatarMoeda(valorFormatado) {
//    console.log("PASSOU DESFORMATAR");
    if (typeof valorFormatado !== 'string') {
//        console.log("STRINGZADA GARAI");
        valorFormatado = valorFormatado?.toString() ?? '0';
    }

    if ((valorFormatado.match(/\./g) || []).length === 1 && !valorFormatado.includes(',')) {
//        console.log("TEM PONTINHO");

        // Trunca para no máximo duas casas decimais após o ponto
        let valorTruncado = valorFormatado.replace(/^(-?\d+)\.(\d{2})\d*$/, '$1.$2');

        // Se tiver apenas uma casa decimal, adiciona um zero
        valorTruncado = valorTruncado.replace(/^(-?\d+)\.(\d)$/, '$1.$20');

        var varformatado = parseFloat(valorTruncado);

//        console.log("FORMATADO");
//        console.log(varformatado);
        return varformatado;
    }


    const negativo = valorFormatado.includes('-');
    const valor = parseFloat(valorFormatado.replace(/\./g, '').replace(',', '.')) || 0;
//    console.log(valor);
    return valor;
}

//MASCARA PARA ALGUNS VALORES QUE PRECISAM SEREM 
function aplicarMascaraCalculo(valor) {
//    console.log(valor);

    if (valor === null || valor === undefined) {
                return "0,00";
        }

    if (valor === 0 || valor === '0') {
        //        console.log("ZERO");
        return '0,00';
    }
//    console.log("valor");
//    console.log(valor);
    valor = valor.toString(); // <-- conversão segura


    if ((valor.match(/\./g) || []).length === 1 && !valor.includes(',')) {
//        console.log("TEM PONTINHO");

        // Trunca para no máximo duas casas decimais após o ponto
        let valorTruncado = valor.replace(/^(-?\d+)\.(\d{2})\d*$/, '$1.$2');

        // Se tiver apenas uma casa decimal, adiciona um zero
        valorTruncado = valorTruncado.replace(/^(-?\d+)\.(\d)$/, '$1.$20');

        let formatado = valorTruncado
                .replace('.', ',')
                .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

//        console.log("FORMATADO");
//        console.log(formatado);
        return formatado;
    }



    valor = valor.replace(/\./g, '').replace(',', '.');

    valor = parseFloat(valor).toFixed(2);


    let formatado = valor
            .replace('.', ',')
            .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

//    console.log("FORMATADO");
//    console.log(formatado);
    return formatado;
}

//ESSA AQU
function aplicarMascaraMoeda(valor) {
//    console.log(valor);

    if (valor === null || valor === undefined) {
                return "0,00";
        }

    if (valor === 0 || valor === '0') {
//        console.log("ZERO");
        return '0,00';
    }

    valor = valor.toString(); // <-- conversão segura


    if ((valor.match(/\./g) || []).length === 1 && !valor.includes(',')) {
//      console.log("TEM PONTINHO");

        // Trunca para no máximo duas casas decimais após o ponto
        let valorTruncado = valor.replace(/^(-?\d+)\.(\d{2})\d*$/, '$1.$2');


        // Se tiver apenas uma casa decimal, adiciona um zero
        valorTruncado = valorTruncado.replace(/^(-?\d+)\.(\d)$/, '$1.$20');


        let formatado = valorTruncado
                .replace('.', ',')
                .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

//      console.log("FORMATADO");;
//      console.log(formatado);
        return formatado;
    }



    valor = valor.replace(/\./g, '').replace(',', '.');

    valor = parseFloat(valor).toFixed(2);


    let formatado = valor
            .replace('.', ',')
            .replace(/\B(?=(\d{3})+(?!\d))/g, '.');

//    console.log("FORMATADO");
//    console.log(formatado);
    return formatado;
}

function aplicarMascaraInput(valor) {
    let valorFinal;
//    console.log("INPUT ENTROU QUERO FORMATAR");
//    console.log(valor);

    if (valor === '')
        valor = '0';

    var negativo = false;

    if (valor.includes('-')) {
//        console.log("TEM MENOS");
        valor = valor.replace(/-/g, '');
        negativo = true;
    }


    valor = parseFloat(valor.replace(/\./g, '').replace(',', '.')) || 0;

    if (!sinalInvertido) {
//         console.log("Nao foi invertido iuashdioashfioashfioahf");
        valorFinal = (parseFloat(valor, 10) * 10).toFixed(2);
//         console.log(valorFinal);
        let formatado = valorFinal
                .replace('.', ',')
                .replace(/\B(?=(\d{3})+(?!\d))/g, '.');
//        console.log("FORMATADO " + formatado);
        if (negativo) {
            formatado = "-" + formatado;
//            console.log("FORMATADO COM MENOS NO FINAL" + formatado);
            return formatado;
        }
        return formatado;

    } else {
        valorFinal = valor.toFixed(2);
//        console.log("SINAL INVERTIDO AIOSHDASIOHDIOAWHDIOAWHWDFIOWHDIO");
//        console.log(valorFinal);
        let formatado = valorFinal
                .replace('.', ',')
                .replace(/\B(?=(\d{3})+(?!\d))/g, '.');
        if (negativo) {
            formatado = "-" + formatado;
//            console.log("FORMATADO COM MENOS NO FINAL" + formatado);
            return formatado;
        }
//        console.log("FORMATADO " + formatado);
        return formatado;

    }
}



$(document).ready(function () {

    // Permitir apenas números
    $(document).on('keydown', 'input.valor-projecao', function (e) {
        const $input = $(this);
        const tecla = e.key;
        const permitido = /^[0-9\-]$/.test(tecla) ||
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
//                        console.log("TEM MENOS");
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
                $input.trigger('input'); // agora sim, com o valor atualizado
            }, 0);

        }

        if (!permitido) {
            e.preventDefault();
        }
    });
});
/*
 * 
 * Funções para a projeção normal (sem UPE)
 * 
 */


function criarTabelaProjAtual(dados) {
    /*
     * O filter abaixo retorna apenas os grupos que possuem no mínimo um item cadastrado no banco de dados,
     * caso não haja o elemento do grupo vazio não será criado. 
     */
    const grupos = dados.filter(item => item.itens && item.itens.length !== 0);
    console.log("Grupos com itens: ", grupos);

    grupos.forEach(function (item, index) {
        const form = $('<form class="w-100 h-auto">').attr("id", `formulario${1 + index}`);
        const div = $('<div class="mt-4 w-100">');
        const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text(`${index + 1}. ${item.nomeGrupo}`);
        const divResponsive = $('<div class="table-responsive">');
        const table = $('<table class="table table-bordered">');
        const thead = $('<thead class="thead-dark">');
        const trHead = $('<tr class="bg-azul-banco">');
        const tbody = $('<tbody>');
        const divButton = $('<div class="d-flex justify-content-end mt-2">');
        const button = $('<button class="btn bg-primary text-white">').text("Salvar");

        const linhaHr = $('<hr/>');


        const nomeMes = obterNomeDoMes(verificaMes());

        // Adiciona os cabeçalhos
        trHead.append('<th class="fixed-width-subitem text-center bg-azul-banco text-white">Descrição</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Jan</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Fev</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Mar</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Abr</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Mai</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Jun</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Jul</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Ago</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Set</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Out</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Nov</th>');
        trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Dez</th>');
        trHead.append(`<th class="fixed-width-total text-center bg-azul-banco text-white">Total Projetado ${nomeMes} a Dez ${anoAtual}</th>`);
        trHead.append(`<th class="fixed-width-diferenca text-center bg-azul-banco text-white">Diferença Projeção ${nomeMes} a Dez ${anoAtual}</th>`);
        trHead.append(`<th class="fixed-width-justificativa text-center bg-azul-banco text-white">Justificativa Diferença Projeção ${nomeMes} a Dez ${anoAtual}</th>`);
        trHead.append(`<th class="fixed-width-orcamento text-center bg-azul-banco text-white">Total Orçado ${anoAtual}</th>`);
        trHead.append(`<th class="fixed-width-total-ano text-center bg-azul-banco text-white">Total Projetado ${anoAtual}</th>`);
        trHead.append('<th class="fixed-width-responsavel text-center bg-azul-banco text-white">Autor da última modificação</th>');
        trHead.append('<th class="fixed-width-data text-center bg-azul-banco text-white">Data da última modificação</th>');

        // Colunas escondidas
        trHead.append('<th class="fixed-width-status-envio text-center bg-azul-banco text-white" hidden>Status do Envio</th>');
        trHead.append('<th class="fixed-width-id-projecao text-center bg-azul-banco text-white" hidden>Id da projeção</th>');
        // trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Status do Gestor</th>');

        thead.append(trHead);
        tbody.append(criarTabelaProjAtualRegistros(item.itens));
        table.append(thead);
        table.append(tbody);
        divResponsive.append(table);
        div.append(h2Titulo);
        div.append(divResponsive);
        divButton.append(button);
        div.append(divButton);

        form.append(div);
        form.append(linhaHr);

        // Atribuição a função de pegar os itens
        $("#formularios").append(form);
        form.on("submit", function (e) {
            submeterFormulario(e, $(this));
        });
    });
}


//Copiar essa função aqui
function criarTabelaProjAtualRegistros(itens) {
    const fragmento = $(document.createDocumentFragment()); // Agrupar tds
    const valoresTabela = [];

    itens.forEach(function (item) {
        const tr = $('<tr class="registros">');
        const valoresLinha = [];
        // Td da Descrição
        const tdDescricao = $('<td class="fixed-width-subitem text-center">');
        const spanNumeroItem = $('<span class="numero-item">').text(item.numeroItem);
        tdDescricao.append(spanNumeroItem);
        tdDescricao.html(`${spanNumeroItem.prop('outerHTML')} - ${item.nomeItem}`);
        tr.append(tdDescricao);
        // Tds valores do realizado
        item.valoresRealizado.sort(function (a, b) {
            return new Date(a.dataRealizado) - new Date(b.dataRealizado);
        });
        /*
         * Condicional abaixo faz uma vaerificação para ver se possuem os realizados
         * do mês anterior, caso não tenha, será atribuido como 0 (valor padrão),
         * caso o tenha será alocado o valor do realizado.
         */
        const valoresRealizadosParaLinhas = verificarRealizados(item);
        valoresRealizadosParaLinhas.forEach(function (valorRealizado) {
            const tdRealizado = $('<td class="fixed-width">');
            const inputRealizado = $('<input type="text" class="form-control valor-projecao mascara" disabled data-tipo="realizado">').val(aplicarMascaraMoeda(valorRealizado));
            valoresLinha.push(valorRealizado);
            tdRealizado.append(inputRealizado);
            tr.append(tdRealizado);
        });
        /*
         * Abaixo para criar tabela dos realizados, primeiro separa as projeções do ciclo anterior, pois já se tornaram realizado
         * e após filtrar apenas pelas atuais é criada as tds
         * 
         * Tds valores da Projeção
         */
        const valoresFiltrados = verificarProjecoes(item);
        valoresFiltrados.sort((a, b) => ordemMeses.indexOf(a[0]) - ordemMeses.indexOf(b[0]));
        const valoresProjecaoOrdenado = Object.fromEntries(valoresFiltrados);
        // Extraindo apenas os valores ordenados
        const valoresOrdenados = valoresFiltrados.map(([mes, valor]) => valor);
        Object.entries(valoresProjecaoOrdenado).forEach(function ([mes, valor], index) {
            const tdProjecao = $('<td class="fixed-width">');
            const {cargo, prefixoDependencia} = pegarDadosLocalStorage();
            var inputProjecao = item.statusGestor === 1 && item.statusEnvio === 1
                    ? $('<input type="text" class="form-control valor-projecao mascara" disabled data-tipo="projecao">').val(aplicarMascaraMoeda(valor))
                    : $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));
            if (cargo && typeof cargo === "string") {// preciso mesmo fazer essa verificação?
                if (cargo.slice(0, 3).toUpperCase() === "GER") {
                    inputProjecao = $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));
                }
            }

            if (prefixoDependencia === 8550) {
                inputProjecao = $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));
            }

            valoresLinha.push(desformatarMoeda(valor)); // Aqui usamos o valor numérico para cálculo

            inputProjecao.on("input", function () {
                const valorNumerico = $(this).val();
                valoresLinha[index + verificaMes()] = aplicarMascaraInput(valorNumerico);
                $(this).val(aplicarMascaraInput(valorNumerico));
                const {totalProjetado, totalProjetadoAno} = atualizarTotalProjetado(tr);
                let diferenca = 0;
                if ((hoje.getDate() > 20 && hoje.getMonth() === 11) || (hoje.getDate() < 21 && hoje.getMonth() === 0)) {
                    diferenca = 0;
                } else {
                    diferenca = calcularDiferenca(tr, item.totalProjetadoPeriodoAnterior, totalProjetado);
                }

                valoresLinha[12] = totalProjetado;
                valoresLinha[13] = diferenca;
                valoresLinha[15] = totalProjetadoAno;
                let valoresTabelaFinal = valoresTabela;
                valoresTabelaFinal.forEach((linha, i) => {
                    linha.forEach((celula, j) => {
                        if (typeof celula === 'string') {
                            valoresTabelaFinal[i][j] = desformatarMoeda(aplicarMascaraInput(valorNumerico));
                        }
                    });
                });

                const idForm = $(this).closest("form").attr("id"); // Esse id é para quando for editado alguma coisa na tabela, eu identico qual tabela foi para atualizar os somatórios
                setTimeout(() => {
                    atualizarSomatorios(valoresTabelaFinal, idForm);
                }, 10);
                sinalInvertido = false;
                atualizarSomatorios(valoresTabela, idForm);
            });
            tdProjecao.append(inputProjecao);
            tr.append(tdProjecao);
        });
        // Calcula o total projetado e total projetado ano
        const totalProjetado = calcularTotalProjetado(valoresOrdenados);
        const totalProjetadoAno = calcularTotalProjetadoAno(valoresRealizadosParaLinhas, valoresOrdenados);
        let diferenca;
        if ((hoje.getDay() > 20 && hoje.getMonth() === 12) || (hoje.getDay() < 21 && hoje.getMonth() === 1)) {
            diferenca = 0;
        } else {
            diferenca = calcularDiferenca(tr, item.totalProjetadoPeriodoAnterior, totalProjetado);
        }
        // Td total projetado
        const tdTotalProjetado = $('<td class="fixed-width-total">');
        const inputTotalProjetado = $('<input type="text" class="form-control total-projecao mascara" disabled>').val(aplicarMascaraMoeda(totalProjetado));
        tdTotalProjetado.append(inputTotalProjetado);
        valoresLinha.push(totalProjetado);
        tr.append(tdTotalProjetado);
        // Td total diferença
        const tdDiferenca = $('<td class="fixed-width-diferenca">');
        const inputDiferenca = $('<input type="text" class="form-control diferenca mascara" disabled>').val(aplicarMascaraMoeda(diferenca));
        tdDiferenca.append(inputDiferenca);
        valoresLinha.push(diferenca);
        tr.append(tdDiferenca);
        // Td justificativa 
        const tdJustificativa = $('<td class="fixed-width-justificativa">');
        const textareaJustificativa = $('<textarea class="form-control justificativa mascara" rows="1">').text(item.justificativa);

        // Condição para desabilitar o campo de justificativa
        let deveDesabilitarJustificativa = false;
        // Verifica se a diferença é zero
        const {cargo, prefixoDependencia} = pegarDadosLocalStorage();

        if (diferenca === 0) {
            deveDesabilitarJustificativa = true;
        } else if (item.statusGestor === 1 && item.statusEnvio === 1) {
            // Verifica se o cargo não é "GER" e a dependência não é 8550
            const Gerente = cargo && typeof cargo === "string" && cargo.slice(0, 3).toUpperCase() === "GER";
            const DependenciaEspecial = prefixoDependencia === 8550;

            if (!Gerente && !DependenciaEspecial) {
                deveDesabilitarJustificativa = true;
            }
        }

        if (deveDesabilitarJustificativa) {
            textareaJustificativa.prop("disabled", true);
        }

        tdJustificativa.append(textareaJustificativa);
        tr.append(tdJustificativa);

        // Td orçado 
        const tdOrcado = $('<td class="fixed-width-orcamento">');
        const inputOrcado = $('<input type="text" class="form-control orcamento mascara" disabled>').val(aplicarMascaraMoeda(item.orcado));
        tdOrcado.append(inputOrcado);
        valoresLinha.push(item.orcado);
        tr.append(tdOrcado);
        // Td projetado 
        const tdProjetado = $('<td class="fixed-width-total-ano">');
        const inputProjetado = $('<input type="text" class="form-control total-ano mascara" disabled>').val(aplicarMascaraMoeda(totalProjetadoAno));
        tdProjetado.append(inputProjetado);
        valoresLinha.push(totalProjetadoAno);
        tr.append(tdProjetado);
        // Td responsável
        const tdResponsavel = $('<td class="fixed-width-responsavel text-center align-middle">').text(item.nomeFuncionario);
        tr.append(tdResponsavel);
        // Td data
        let dataMontada;
        if (item.dataHoraPreenchimento !== null) {
            const dataCriacao = new Date(item.dataHoraPreenchimento);
            const diaData = dataCriacao.getDate().toString().padStart(2, "0");
            const mesData = (dataCriacao.getMonth() + 1).toString().padStart(2, "0");
            const anoData = dataCriacao.getFullYear();
            const horaData = dataCriacao.getHours().toString().padStart(2, "0");
            const minutosData = dataCriacao.getMinutes().toString().padStart(2, "0");
            dataMontada = `${horaData}:${minutosData} - ${diaData}/${mesData}/${anoData}`;
        } else {
            dataMontada = "Não há modificações";
        }

        const tdData = $('<td class="fixed-width-data text-center align-middle">').text(dataMontada);
        tr.append(tdData);
        /*
         * As tds abaixo estão ocultas, pois são utilizadas para pegar os valores no momento que será enviado a projeção
         */
        // Tds Status

        const tdStatusEnvio = $('<td class="fixed-width-status-envio text-center align-middle" hidden>').text(item.statusEnvio);
        tr.append(tdStatusEnvio);
        // Td ID Projeção
        const tdIdProjecao = $('<td class="fixed-width-id-projecao text-center align-middle" hidden>').text(item.idProjecao);
        tr.append(tdIdProjecao);
        fragmento.append(tr);

        valoresTabela.push(valoresLinha);
    });

    let somasColuna = somasTabela(valoresTabela);
    const linhaSomatorios = criarLinhaSomatorios(somasColuna);
    fragmento.append(linhaSomatorios);
    fragmento.find('input.valor-projecao').each(function () {
        const valorNumerico = $(this).val();
//        console.log("SERÁ QUE É AQUI?");
        $(this).val(aplicarMascaraMoeda(valorNumerico));
    });


    return fragmento;
}

/*
 * 
 * Funções para a projeção gerencial da UPE
 * 
 */


function criarTabelaGerencialGrupo(dadosGrupo) {
    const nomeMes = obterNomeDoMes(verificaMes());

    dadosGrupo.forEach(function (item, index) {
        const formGrupo = $('<form class="w-100 h-auto">').attr("id", `formularioGrupo${index}`);
        const divGrupo = $('<div class="mt-4 w-100">');
        const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text(`${index + 1}. ${item.nomeGrupo}`);
        const divResponsive = $('<div class="table-responsive">');
        const table = $('<table class="table table-bordered">');
        const thead = $('<thead class="thead-dark">');
        const trHead = $('<tr class="bg-azul-banco">');
        const tbody = $('<tbody>');
        const divButton = $('<div class="d-flex justify-content-end mt-2">');
        const button = $('<button class="btn bg-primary text-white">').text("Salvar");
        const linhaHr = $('<hr/>');

        trHead.append('<th class="fixed-width-subitem text-center bg-azul-banco text-white">Descrição</th>');
        ['Jan', 'Fev', 'Mar', 'Abr', 'Mai', 'Jun', 'Jul', 'Ago', 'Set', 'Out', 'Nov', 'Dez'].forEach(mes => {
            trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">${mes}</th>`);
        });
        trHead.append(`<th class="fixed-width-total text-center bg-azul-banco text-white">Total Projetado ${nomeMes} a Dez ${anoAtual}</th>`);
        trHead.append(`<th class="fixed-width-diferenca text-center bg-azul-banco text-white">Diferença Projeção ${nomeMes} a Dez ${anoAtual}</th>`);
        trHead.append(`<th class="fixed-width-justificativa text-center bg-azul-banco text-white">Justificativa Diferença Projeção ${nomeMes} a Dez ${anoAtual}</th>`);
        trHead.append(`<th class="fixed-width-orcamento text-center bg-azul-banco text-white">Total Orçado ${anoAtual}</th>`);
        trHead.append(`<th class="fixed-width-total-ano text-center bg-azul-banco text-white">Total Projetado ${anoAtual}</th>`);
        trHead.append('<th class="fixed-width-responsavel text-center bg-azul-banco text-white">Autor da última modificação</th>');
        trHead.append('<th class="fixed-width-data text-center bg-azul-banco text-white">Data da última modificação</th>');
        trHead.append('<th class="fixed-width-status-envio text-center bg-azul-banco text-white" hidden>Status do Envio</th>');
        trHead.append('<th class="fixed-width-id-projecao text-center bg-azul-banco text-white" hidden>Id da projeção</th>');

        thead.append(trHead);
        tbody.append(criarTabelaProjAtualRegistros(item.itens));
        table.append(thead).append(tbody);
        divResponsive.append(table);
        divGrupo.append(h2Titulo, divResponsive, divButton.append(button));
        formGrupo.append(divGrupo, linhaHr);

        $("#formularios").append(formGrupo);
        formGrupo.on("submit", function (e) {
            submeterFormulario(e, $(this), "projecaoNormal");
        });
    });
}

function criarTabelaGerencialEmpresa(dadosEmpresa) {
    const nomeMes = obterNomeDoMes(verificaMes());

    const formGerencial = $('<form class="w-100 h-auto">').attr("id", "formularioItens");
    const divGerencial = $('<div class="mt-4 w-100">');
    const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text("2. ENTIDADES LIGADAS - VISÃO GERENCIAL");
    const divResponsive = $('<div class="table-responsive">');
    const table = $('<table class="table table-bordered">');
    const thead = $('<thead class="thead-dark">');
    const trHead = $('<tr class="bg-azul-banco">');
    const tbody = $('<tbody>');
    const divButton = $('<div class="d-flex justify-content-end mt-2">');
    const button = $('<button class="btn bg-primary text-white">').text("Salvar");
    const linhaHr = $('<hr/>');

    trHead.append('<th class="fixed-width-prefixo text-center bg-azul-banco text-white">Prefixo</th>');
    trHead.append('<th class="fixed-width-tipo text-center bg-azul-banco text-white">Tipo</th>');
    trHead.append('<th class="fixed-width-empresa text-center bg-azul-banco text-white">Empresa</th>');
    meses.forEach(mes => {
        trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">${mes}</th>`);
    });
    trHead.append(`<th class="fixed-width-total text-center bg-azul-banco text-white">Total Projetado ${nomeMes} a Dez ${anoAtual}</th>`);
    trHead.append(`<th class="fixed-width-diferenca text-center bg-azul-banco text-white">Diferença Projeção ${nomeMes} a Dez ${anoAtual}</th>`);
    trHead.append(`<th class="fixed-width-justificativa text-center bg-azul-banco text-white">Justificativa Diferença Projeção ${nomeMes} a Dez ${anoAtual}</th>`);
    trHead.append(`<th class="fixed-width-orcamento text-center bg-azul-banco text-white">Total Orçado ${anoAtual}</th>`);
    trHead.append(`<th class="fixed-width-total-ano text-center bg-azul-banco text-white">Total Projetado ${anoAtual}</th>`);
    trHead.append('<th class="fixed-width-responsavel text-center bg-azul-banco text-white">Autor da última modificação</th>');
    trHead.append('<th class="fixed-width-data text-center bg-azul-banco text-white">Data da última modificação</th>');
    trHead.append('<th class="fixed-width-status-envio text-center bg-azul-banco text-white" hidden>Status do Envio</th>');
    trHead.append('<th class="fixed-width-id-projecao text-center bg-azul-banco text-white" hidden>Id da projeção</th>');
    trHead.append('<th class="fixed-width-id-item-upe text-center bg-azul-banco text-white" hidden>Id do Item Upe</th>');

    thead.append(trHead);
    tbody.append(criarTabelaProjUpeGerencialRegistros(dadosEmpresa));
    table.append(thead).append(tbody);
    divResponsive.append(table);
    divGerencial.append(h2Titulo, divResponsive, divButton.append(button));
    formGerencial.append(divGerencial, linhaHr);

    $("#formularios").append(formGerencial);
    formGerencial.on("submit", function (e) {
        submeterFormulario(e, $(this), "projecaoUpe");
    });
}


function criarTabelaProjUpeGerencialRegistros(itens) {
    console.log(itens);
    const fragmento = $(document.createDocumentFragment()); // Agrupar tds
    const valoresTabela = [];

    itens.forEach(function (item) {
        const tr = $('<tr class="registros">');
        const valoresLinha = [];
        // Td do Prefixo
        const tdPrefixo = $('<td class="fixed-width-prefixo text-center">');
        const spanPrefixo = $('<span class="prefixo">').text(item.prefixo);
        tdPrefixo.append(spanPrefixo);
        tr.append(tdPrefixo);
        // Td do Tipo
        const tdTipo = $('<td class="fixed-width-tipo text-center">');
        const spanTipo = $('<span class="tipo">').text(item.tipo);
        tdTipo.append(spanTipo);
        tr.append(tdTipo);
        // Td da Empresa
        const tdEmpresa = $('<td class="fixed-width-empresa text-center">');
        const spanEmpresa = $('<span class="nome-empresa">').text(item.nomeEmpresa);
        tdEmpresa.append(spanEmpresa);
        tr.append(tdEmpresa);
        // Tds valores do realizado
        item.valoresRealizado.sort(function (a, b) {
            return new Date(a.dataRealizado) - new Date(b.dataRealizado);
        });
        /*
         * Condicional abaixo faz uma verificação para ver se possuem os realizados
         * do mês anterior, caso não tenha, será atribuido como 0 (valor padrão),
         * caso o tenha será alocado o valor do realizado.
         */
        const valoresRealizadosParaLinhas = verificarRealizados(item);
        valoresRealizadosParaLinhas.forEach(function (valorRealizado) {
            const tdRealizado = $('<td class="fixed-width">');
            const inputRealizado = $('<input type="text" class="form-control valor-projecao mascara" disabled data-tipo="realizado">').val(aplicarMascaraMoeda(valorRealizado));
            valoresLinha.push(valorRealizado);
            tdRealizado.append(inputRealizado);
            tr.append(tdRealizado);
        });
        /*
         * Abaixo para criar tabela dos realizados, primeiro separa as projeções do ciclo anterior, pois já se tornaram realizado
         * e após filtrar apenas pelas atuais é criada as tds
         * 
         * Tds valores da Projeção
         */
        const valoresFiltrados = verificarProjecoes(item);
        valoresFiltrados.sort((a, b) => ordemMeses.indexOf(a[0]) - ordemMeses.indexOf(b[0]));
        const valoresProjecaoOrdenado = Object.fromEntries(valoresFiltrados);
        // Extraindo apenas os valores ordenados
        const valoresOrdenados = valoresFiltrados.map(([mes, valor]) => valor);
        Object.entries(valoresProjecaoOrdenado).forEach(function ([mes, valor], index) {
            const tdProjecao = $('<td class="fixed-width">');
            const {cargo, prefixoDependencia} = pegarDadosLocalStorage();
            var inputProjecao = item.statusGestor === 1 && item.statusEnvio === 1
                    ? $('<input type="text" class="form-control valor-projecao mascara" disabled data-tipo="projecao">').val(aplicarMascaraMoeda(valor))
                    : $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));
            if (cargo && typeof cargo === "string") {
                if (cargo.slice(0, 3).toUpperCase() === "GER") {
                    inputProjecao = $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));
                }
            } else if (prefixoDependencia === 8550) {
                inputProjecao = $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));
            }


            valoresLinha.push(valor);
            inputProjecao.on("input", function () {
                const valorNumerico = $(this).val();
                valoresLinha[index + verificaMes()] = aplicarMascaraInput(valorNumerico);
                $(this).val(aplicarMascaraInput(valorNumerico));
                const {totalProjetado, totalProjetadoAno} = atualizarTotalProjetado(tr);
                let diferenca = 0;
                if ((hoje.getDate() > 20 && hoje.getMonth() === 11) || (hoje.getDate() < 21 && hoje.getMonth() === 0)) {
                    diferenca = 0;
                } else {
                    diferenca = calcularDiferenca(tr, item.totalProjetadoPeriodoAnterior, totalProjetado);
                }
                valoresLinha[12] = totalProjetado;
                valoresLinha[13] = diferenca; // Trocar o valor pela diferença atualizada
                valoresLinha[15] = totalProjetadoAno;

                let valoresTabelaFinal = valoresTabela;

                valoresTabelaFinal.forEach((linha, i) => {
                    linha.forEach((celula, j) => {
                        if (typeof celula === 'string') {
                            valoresTabelaFinal[i][j] = desformatarMoeda(aplicarMascaraInput(valorNumerico));
                        }
                    });
                });

                const idForm = $(this).closest("form").attr("id"); // Esse id é para quando for editado alguma coisa na tabela, eu identifico qual tabela foi para atualizar os somatórios

                setTimeout(() => {
                    atualizarSomatorios(valoresTabelaFinal, idForm);
                }, 10);
                sinalInvertido = false;
                atualizarSomatorios(valoresTabela, idForm);

            });
            tdProjecao.append(inputProjecao);
            tr.append(tdProjecao);
        });
        // Calcula o total projetado e total projetado ano
        const totalProjetado = calcularTotalProjetado(valoresOrdenados);
        const totalProjetadoAno = calcularTotalProjetadoAno(valoresRealizadosParaLinhas, valoresOrdenados);
        let diferenca;
        if ((hoje.getDay() > 20 && hoje.getMonth() === 12) || (hoje.getDay() < 21 && hoje.getMonth() === 1)) {
            diferenca = 0;
        } else {
            diferenca = calcularDiferenca(tr, item.totalProjetadoPeriodoAnterior, totalProjetado);
        }

        // Td total projetado
        const tdTotalProjetado = $('<td class="fixed-width-total">');
        const inputTotalProjetado = $('<input type="text" class="form-control total-projecao mascara" disabled>').val(aplicarMascaraMoeda(totalProjetado));
        tdTotalProjetado.append(inputTotalProjetado);
        valoresLinha.push(totalProjetado);
        tr.append(tdTotalProjetado);
        // Td total diferença
        const tdDiferenca = $('<td class="fixed-width-diferenca">');
        const inputDiferenca = $('<input type="text" class="form-control diferenca mascara" disabled>').val(aplicarMascaraMoeda(diferenca));
        tdDiferenca.append(inputDiferenca);
        valoresLinha.push(diferenca);
        tr.append(tdDiferenca);
        // Td justificativa 
        const tdJustificativa = $('<td class="fixed-width-justificativa">');
        const textareaJustificativa = $('<textarea class="form-control justificativa mascara" rows="1">').text(item.justificativa);

        // Condição para desabilitar o campo de justificativa
        let deveDesabilitarJustificativa = false;
        // Verifica se a diferença é zero
        const {cargo, prefixoDependencia} = pegarDadosLocalStorage();
        if (diferenca === 0) {
            deveDesabilitarJustificativa = true;
        } else if (item.statusGestor === 1 && item.statusEnvio === 1) {
            // Verifica se o cargo não é "GER" e a dependência não é 8550
            const Gerente = cargo && typeof cargo === "string" && cargo.slice(0, 3).toUpperCase() === "GER";
            const DependenciaEspecial = prefixoDependencia === 8550;

            if (!Gerente && !DependenciaEspecial) {
                deveDesabilitarJustificativa = true;
            }
        }

        if (deveDesabilitarJustificativa) {
            textareaJustificativa.prop("disabled", true);
        }

        tdJustificativa.append(textareaJustificativa);
        tr.append(tdJustificativa);

        // Td orçado 
        const tdOrcado = $('<td class="fixed-width-orcamento">');
        const inputOrcado = $('<input type="text" class="form-control orcamento mascara" disabled>').val(aplicarMascaraMoeda(item.orcado));
        tdOrcado.append(inputOrcado);
        valoresLinha.push(item.orcado);
        tr.append(tdOrcado);
        // Td projetado 
        const tdProjetado = $('<td class="fixed-width-total-ano">');
        const inputProjetado = $('<input type="text" class="form-control total-ano mascara" disabled>').val(aplicarMascaraMoeda(totalProjetadoAno));
        tdProjetado.append(inputProjetado);
        valoresLinha.push(totalProjetadoAno);
        tr.append(tdProjetado);
        // Td responsável
        const tdResponsavel = $('<td class="fixed-width-responsavel text-center align-middle">').text(item.nomeFuncionario);
        tr.append(tdResponsavel);
        // Td data
        let dataMontada;
        if (item.dataHoraPreenchimento !== null) {
            const dataCriacao = new Date(item.dataHoraPreenchimento);
            const diaData = dataCriacao.getDate().toString().padStart(2, "0");
            const mesData = (dataCriacao.getMonth() + 1).toString().padStart(2, "0");
            const anoData = dataCriacao.getFullYear();
            const horaData = dataCriacao.getHours().toString().padStart(2, "0");
            const minutosData = dataCriacao.getMinutes().toString().padStart(2, "0");
            dataMontada = `${horaData}:${minutosData} - ${diaData}/${mesData}/${anoData}`;
        } else {
            dataMontada = "Não há modificações";
        }

        const tdData = $('<td class="fixed-width-data text-center align-middle">').text(dataMontada);
        tr.append(tdData);
        /*
         * As tds abaixo estão ocultas, pois são utilizadas para pegar os valores no momento que será enviado a projeção
         */
        // Tds Status
        const tdStatusEnvio = $('<td class="fixed-width-status-envio text-center align-middle" hidden>').text(item.statusEnvio);
        tr.append(tdStatusEnvio);
        // Td ID Projeção
        const tdIdProjecao = $('<td class="fixed-width-id-projecao text-center align-middle" hidden>').text(item.idProjecao);
        tr.append(tdIdProjecao);
        // Td Id Item Upe
        const tdIdItemUpe = $('<td class="fixed-width-id-item-upe text-center align-middle" hidden>').text(item.itemUpe);
        tr.append(tdIdItemUpe);
        fragmento.append(tr);
        valoresTabela.push(valoresLinha);
    });

    let somasColuna = somasTabela(valoresTabela);
    const linhaSomatorios = criarLinhaSomatoriosUpeGerencial(somasColuna);
    fragmento.append(linhaSomatorios);
    fragmento.find('input.valor-projecao').each(function () {
        const valorNumerico = $(this).val();
//        console.log("SERÁ QUE É AQUI?");
        $(this).val(aplicarMascaraMoeda(valorNumerico));
    });

    /*
     * Validação dos inputs com a mascara e contra a inserção de letras ao invés de números.
     */
//    const campos = $("table tbody tr td input.mascara");
//    console.log("Campos: ", campos);
//
//    campos.each(function () {
//        validaNumeros($(this));
//        $(this).mask("000.000.000.000.000", {reverse: true});
//
//        $(this).on('input', function () {
//            const valor = this.value;
//            this.value = ''; // Limpa o valor temporariamente
//            this.value = valor; // Reatribui o valor para mover o cursor para o final
//        });
//    });


    return fragmento;
}

/*
 * 
 * Funções para a projeção societária da UPE
 * 
 */

function criarTabelaProjecaoUpeSocietaria(dados) {
    // Criando estrutura principal
    const form = $('<form class="w-100 h-auto">').attr("id", "formularioItens");
    const div = $('<div class="mt-4 w-100">');
    const h2Titulo = $('<h2 class="fw-bold fs-5 text-preto">').text("Visão Societária");
    const divResponsive = $('<div class="table-responsive">');
    const table = $('<table class="table table-bordered">');
    const thead = $('<thead class="thead-dark">');
    const trHead = $('<tr class="bg-azul-banco">');
    const tbody = $('<tbody>');
    const divButton = $('<div class="d-flex justify-content-end mt-2">');
    const button = $('<button class="btn bg-primary text-white">').text("Salvar");
    const linhaHr = $('<hr/>');
    const nomeMes = obterNomeDoMes(verificaMes());

    // Adiciona cabeçalhos
    trHead.append('<th class="fixed-width-ior text-center bg-azul-banco text-white">IOR</th>');
    trHead.append('<th class="fixed-width-tipo text-center bg-azul-banco text-white">Tipo</th>');
    trHead.append('<th class="fixed-width-empresa text-center bg-azul-banco text-white">Empresa</th>');
    meses.forEach(mes => {
        trHead.append(`<th class="fixed-width text-center bg-azul-banco text-white">${mes}</th>`);
    });
    trHead.append(`<th class="fixed-width-diferenca text-center bg-azul-banco text-white">Diferença Projeção ${nomeMes} a Dez ${anoAtual}</th>`);
    trHead.append(`<th class="fixed-width-justificativa text-center bg-azul-banco text-white">Justificativa Diferença Projeção ${nomeMes} a Dez ${anoAtual}</th>`);
    trHead.append(`<th class="fixed-width-total-ano text-center bg-azul-banco text-white">Total Projetado ${anoAtual}</th>`);
    trHead.append('<th class="fixed-width-responsavel text-center bg-azul-banco text-white">Autor da última modificação</th>');
    trHead.append('<th class="fixed-width-data text-center bg-azul-banco text-white">Data da última modificação</th>');

    // Colunas escondidas
    trHead.append('<th class="fixed-width-status-envio text-center bg-azul-banco text-white" hidden>Status do Envio</th>');
    trHead.append('<th class="fixed-width-id-projecao text-center bg-azul-banco text-white" hidden>Id da projeção</th>');
    trHead.append('<th class="fixed-width-id-item-upe text-center bg-azul-banco text-white" hidden>Id do Item Upe</th>');
    // trHead.append('<th class="fixed-width text-center bg-azul-banco text-white">Status do Gestor</th

    thead.append(trHead);
    tbody.append(criarTabelaProjUpeSocietariaRegistros(dados));
    table.append(thead);
    table.append(tbody);
    divResponsive.append(table);
    div.append(h2Titulo);
    div.append(divResponsive);
    divButton.append(button);
    div.append(divButton);

    form.append(div);
    form.append(linhaHr);

    // Atribuição a função de pegar os itens
    $("#formularios").append(form);
    form.on("submit", function (e) {
        submeterFormulario(e, $(this), "projecaoUpe");
    });
}

function criarTabelaProjUpeSocietariaRegistros(itens) {
    console.log(itens);
    const fragmento = $(document.createDocumentFragment()); // Agrupar tds
    const valoresTabela = [];

    itens.forEach(function (item) {
        const tr = $('<tr class="registros">');
        const valoresLinha = [];

        // Td do Ior
        const tdIor = $('<td class="fixed-width-ior text-center">');
        const spanIor = $('<span class="ior">').text(item.ior);
        tdIor.append(spanIor);
        tr.append(tdIor);

        // Td do Tipo
        const tdTipo = $('<td class="fixed-width-tipo text-center">');
        const spanTipo = $('<span class="tipo">').text(item.tipo);
        tdTipo.append(spanTipo);
        tr.append(tdTipo);

        // Td da Empresa
        const tdEmpresa = $('<td class="fixed-width-empresa text-center">');
        const spanEmpresa = $('<span class="nome-empresa">').text(item.nomeEmpresa);
        tdEmpresa.append(spanEmpresa);
        tr.append(tdEmpresa);


        /*
         * Abaixo para criar tabela dos realizados, primeiro separa as projeções do ciclo anterior, pois já se tornaram realizado
         * e após filtrar apenas pelas atuais é criada as tds
         * 
         * Tds valores da Projeção
         */

        const valoresProjecaoOrdenado = Object.entries(item.valoresProjecao).sort((a, b) => ordemMeses.indexOf(a[0]) - ordemMeses.indexOf(b[0]));
        const valoresOrdenados = ordemMeses.map(mes => item.valoresProjecao[mes] ?? null);

        ordemMeses.forEach(function (mes, index) {
            const valor = item.valoresProjecao[mes] ?? null;
            const tdProjecao = $('<td class="fixed-width">');

            const {cargo, prefixoDependencia} = pegarDadosLocalStorage();

            var inputProjecao = item.statusGestor === 1 && item.statusEnvio === 1 ? $('<input type="text" class="form-control valor-projecao mascara" disabled data-tipo="projecao">').val(aplicarMascaraMoeda(valor)) : $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));

            if (cargo && typeof cargo === "string") {
                if (cargo.slice(0, 3).toUpperCase() === "GER") {
                    inputProjecao = $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));
                }
            } else if (prefixoDependencia === 8550) {
                inputProjecao = $('<input type="text" class="form-control valor-projecao mascara" data-tipo="projecao">').val(aplicarMascaraMoeda(valor));
            }
            valoresLinha.push(desformatarMoeda(valor));

            inputProjecao.on("input", function () {
//                console.log("real valores");
//                console.log(valoresTabela);
                const valorNumerico = $(this).val();
//                valoresLinha[index + verificaMes()] = aplicarMascaraInput(valorNumerico);
                $(this).val(aplicarMascaraInput(valorNumerico));
                const {totalProjetado, totalProjetadoAno} = atualizarTotalProjetado(tr);
                let diferenca = 0;
                if ((hoje.getDate() > 20 && hoje.getMonth() === 11) || (hoje.getDate() < 21 && hoje.getMonth() === 0)) {
                    diferenca = 0;
                } else {
                    diferenca = calcularDiferenca(tr, item.totalProjetadoPeriodoAnterior, totalProjetado);
                }
                valoresLinha[12] = totalProjetado;
                valoresLinha[13] = diferenca; // Trocar o valor pela diferença atualizada
                valoresLinha[15] = totalProjetadoAno;

                let valoresTabelaFinal = valoresTabela;

//                valoresTabelaFinal.forEach((linha, i) => {
//                    linha.forEach((celula, j) => {
//                        if (typeof celula === 'string') {
//                            valoresTabelaFinal[i][j] = desformatarMoeda(aplicarMascaraInput(valorNumerico));
//                        }
//                    });
//                });

                //GAMBIARRA
                const linhaIndex = $(this).closest("tr").index();
                const colunaIndex = Math.max(0, $(this).closest("td").index() - 3);

                valoresTabelaFinal[linhaIndex][colunaIndex] = desformatarMoeda($(this).val());
//                console.log("ESTÁ FUNCIONANDO?");
//                console.log(valoresTabelaFinal[linhaIndex][colunaIndex]);

                ///////////////////////

                const idForm = $(this).closest("form").attr("id"); // Esse id é para quando for editado alguma coisa na tabela, eu identifico qual tabela foi para atualizar os somatórios

                setTimeout(() => {
                    atualizarSomatoriosSocietaria(valoresTabelaFinal, idForm);
                }, 10);
                sinalInvertido = false;
//                atualizarSomatoriosSocietaria(valoresTabela, idForm);
            });

            tdProjecao.append(inputProjecao);
            tr.append(tdProjecao);
        });


        // Calcula o total projetado e total projetado ano
        const totalProjetado = calcularTotalProjetado(valoresOrdenados);
        let diferenca;
        if ((hoje.getDay() > 20 && hoje.getMonth() === 12) || (hoje.getDay() < 21 && hoje.getMonth() === 1)) {
            diferenca = 0;
        } else {
            diferenca = calcularDiferenca(tr, item.totalProjetadoPeriodoAnterior, totalProjetado);
        }

        // Td total diferença
        const tdDiferenca = $('<td class="fixed-width-diferenca">');
        const inputDiferenca = $('<input type="text" class="form-control diferenca mascara" disabled>').val(aplicarMascaraMoeda(diferenca));
        tdDiferenca.append(inputDiferenca);
        valoresLinha.push(diferenca);
        tr.append(tdDiferenca);

        // Td justificativa 
        const tdJustificativa = $('<td class="fixed-width-justificativa">');
        const textareaJustificativa = $('<textarea class="form-control justificativa mascara" rows="1">').text(item.justificativa);

        // Condição para desabilitar o campo de justificativa
        let deveDesabilitarJustificativa = false;
        // Verifica se a diferença é zero
        const {cargo, prefixoDependencia} = pegarDadosLocalStorage();
        if (diferenca === 0) {
            deveDesabilitarJustificativa = true;
        } else if (item.statusGestor === 1 && item.statusEnvio === 1) {
            // Verifica se o cargo não é "GER" e a dependência não é 8550
            const Gerente = cargo && typeof cargo === "string" && cargo.slice(0, 3).toUpperCase() === "GER";
            const DependenciaEspecial = prefixoDependencia === 8550;

            if (!Gerente && !DependenciaEspecial) {
                deveDesabilitarJustificativa = true;
            }
        }

        if (deveDesabilitarJustificativa) {
            textareaJustificativa.prop("disabled", true);
        }

        tdJustificativa.append(textareaJustificativa);
        tr.append(tdJustificativa);

        // Td total projetado
        const tdTotalProjetado = $('<td class="fixed-width-total">');
        const inputTotalProjetado = $('<input type="text" class="form-control total-projecao mascara" disabled>').val(aplicarMascaraMoeda(totalProjetado));
        tdTotalProjetado.append(inputTotalProjetado);
        valoresLinha.push(totalProjetado);
        tr.append(tdTotalProjetado);

        // Td responsável
        const tdResponsavel = $('<td class="fixed-width-responsavel text-center align-middle">').text(item.nomeFuncionario);
        tr.append(tdResponsavel);

        // Td data
        let dataMontada;
        if (item.dataHoraPreenchimento !== null) {
            const dataCriacao = new Date(item.dataHoraPreenchimento);
            const diaData = dataCriacao.getDate().toString().padStart(2, "0");
            const mesData = (dataCriacao.getMonth() + 1).toString().padStart(2, "0");
            const anoData = dataCriacao.getFullYear();
            const horaData = dataCriacao.getHours().toString().padStart(2, "0");
            const minutosData = dataCriacao.getMinutes().toString().padStart(2, "0");
            dataMontada = `${horaData}:${minutosData} - ${diaData}/${mesData}/${anoData}`;
        } else {
            dataMontada = "Não há modificações";
        }

        const tdData = $('<td class="fixed-width-data text-center align-middle">').text(dataMontada);
        tr.append(tdData);


        /*
         * As tds abaixo estão ocultas, pois são utilizadas para pegar os valores no momento que será enviado a projeção
         */
        // Tds Status
        const tdStatusEnvio = $('<td class="fixed-width-status-envio text-center align-middle" hidden>').text(item.statusEnvio);
        tr.append(tdStatusEnvio);

        // Td ID Projeção
        const tdIdProjecao = $('<td class="fixed-width-id-projecao text-center align-middle" hidden>').text(item.idProjecao);
        tr.append(tdIdProjecao);

        // Td Id Item Upe
        const tdIdItemUpe = $('<td class="fixed-width-id-item-upe text-center align-middle" hidden>').text(item.itemUpe);
        tr.append(tdIdItemUpe);

        fragmento.append(tr);
        valoresTabela.push(valoresLinha);


    });

    let somasColuna = somasTabelaSocietaria(valoresTabela);
    const linhaSomatorios = criarLinhaSomatoriosUpeSocietaria(somasColuna);
    fragmento.append(linhaSomatorios);
//    fragmento.find('input.valor-projecao').each(function () {
//        const valorNumerico = $(this).val();
////        console.log("SERÁ QUE É AQUI?");
//        $(this).val(aplicarMascaraMoeda(valorNumerico));
//    });



    /*
     * Validação dos inputs com a mascara e contra a inserção de letras ao invés de números.
     */
//    const campos = $("table tbody tr td input.mascara");
//    console.log("Campos: ", campos);
//
//    campos.each(function () {
//        validaNumeros($(this));
//        $(this).mask("000.000.000.000.000", {reverse: true});
//
//        $(this).on('input', function () {
//            const valor = this.value;
//            this.value = ''; // Limpa o valor temporariamente
//            this.value = valor; // Reatribui o valor para mover o cursor para o final
//        });
//    });


    return fragmento;
}

/*
 * 
 * Funções auxiliares
 * 
 */
//


function verificarProjecoes(item) {
    const mesAtualIndex = hoje.getMonth();
    const valoresArray = Object.entries(item.valoresProjecao);

    const valoresFiltrados = valoresArray.filter(([mes, valor]) => {
        const mesIndex = ordemMeses.indexOf(mes);

        if (diaAtual > 20) {
            return mesIndex >= (mesAtualIndex + 1) && mesIndex <= ordemMeses.indexOf("dezembro");
        } else {
            return mesIndex >= mesAtualIndex && mesIndex <= ordemMeses.indexOf("dezembro");
    }
    });

    return valoresFiltrados;
}

function verificarRealizados(item) {
    const mesAtualRealizado = hoje.getMonth();
    const valoresLinha = [];

    if (diaAtual > 20) {
        for (let i = 0; i <= mesAtualRealizado; i++) {
            const valorRealizado = item.valoresRealizado[i] ? item.valoresRealizado[i].valorRealizado : 0;
            valoresLinha.push(valorRealizado);
        }
    } else {
        for (let i = 0; i < mesAtualRealizado; i++) {
            const valorRealizado = item.valoresRealizado[i] ? item.valoresRealizado[i].valorRealizado : 0;
            valoresLinha.push(valorRealizado);
        }
    }

//    console.log("valoresLinhaLength ", valoresLinha.length);
    return valoresLinha;
}

function atualizarSomatorios(valoresTabela, idForm) {
//    console.log("VALORES TABELA");
//    console.log(valoresTabela);
    let somasColuna = somasTabela(valoresTabela);
//    console.log("SOMAS COLUNA");
//    console.log(somasColuna);
    const linhaTabela = $("#" + idForm).find(".linhaSomatorios td input");

    linhaTabela.each(function (index) {
        var valorNumerico = somasColuna[index];
        //    console.log("VALOR NUMERICO");
        //    console.log(valorNumerico);
        $(this).val(aplicarMascaraCalculo(valorNumerico));
    });

}

function atualizarSomatoriosSocietaria(valoresTabela, idForm) {
//    console.log("VALORES TABELA");
//    console.log(valoresTabela);
    let somasColuna = somasTabelaSocietaria(valoresTabela);
//    console.log("SOMAS COLUNA");
//    console.log(somasColuna);
    const linhaTabela = $("#" + idForm).find(".linhaSomatorios td input");

    linhaTabela.each(function (index) {
        var valorNumerico = somasColuna[index];
        //    console.log("VALOR NUMERICO");
        //    console.log(valorNumerico);
        $(this).val(aplicarMascaraCalculo(valorNumerico));
    });
}

/*
 * Função abaixo cria apenas a linha que irá conter os 
 * somatórios de cada coluna individualmente.
 */
function criarLinhaSomatorios(valores) {
    const linhaSomatorios = $('<tr class="linhaSomatorios">');
    let valorIndex = 0;

    for (let i = 0; i < 20; i++) {
        let td;
        let input;
        if (i === 0) {
            td = $('<td class="fw-bold text-center align-middle bg-azul-claro">').text("Somatórios");
        } else {
            td = $('<td class="bg-azul-claro">');
            if (i !== 15 && i !== 18 && i !== 19) {
                input = $('<input type="text" class="form-control bg-azul-claro" disabled>').val(aplicarMascaraMoeda(valores[valorIndex]));
                td.append(input);
                valorIndex++;
            }
        }
        linhaSomatorios.append(td);
    }

    return linhaSomatorios;
}

//$(document).on('keydown', 'input.valor-projecao', function (e) {
//    const tecla = e.key;
//
//    const permitido = /^[0-9]$/.test(tecla) ||
//                      ['Backspace', 'Delete', 'ArrowLeft', 'ArrowRight', 'Tab'].includes(tecla) ||
//                      (tecla === '-' && this.selectionStart === 0 && !this.value.includes('-'));
//
//    if (!permitido) {
//        e.preventDefault();
//    }
//});
//
//$(document).on('blur', 'input.valor-projecao', function () {
//    let valor = $(this).val();
//
//    // Aplica a máscara apenas ao sair do campo
//    const negativo = valor.startsWith('-');
//    const valorNumerico = desformatarMoeda(valor);
//    const formatado = aplicarMascaraMoeda(negativo ? '-' + valorNumerico : valorNumerico);
//
//    $(this).val(formatado);
//});

function criarLinhaSomatoriosUpeGerencial(valores) {
    const linhaSomatorios = $('<tr class="linhaSomatorios">');

    let valorIndex = 0;

    for (let i = 0; i < 22; i++) {
        let td;
        let input;
        if (i === 0) {
            td = $(`<td class="fw-bold text-center align-middle bg-azul-claro">`).text("Somatórios");
        } else {
            td = $(`<td class="bg-azul-claro">`);

            if (i !== 1 && i !== 2 && i !== 17 && i !== 20 && i !== 21) {
                input = $('<input type="text" class="form-control bg-azul-claro" disabled>').val(aplicarMascaraMoeda(valores[valorIndex]));
                td.append(input);
                valorIndex++;
            }

        }
        linhaSomatorios.append(td);
    }

    return linhaSomatorios;
}



function criarLinhaSomatoriosUpeSocietaria(valores) {
    const linhaSomatorios = $('<tr class="linhaSomatorios">');
    let valorIndex = 0;


    for (let i = 0; i < 20; i++) {
        let td;
        let input;

        if (i === 0) {
            // Primeira coluna: título "Somatórios"
            td = $('<td class="fw-bold text-center align-middle bg-azul-claro">').text("Somatórios");
        } else {
            td = $(`<td class="bg-azul-claro">`);

            if (i !== 1 && i !== 2 && i !== 16 && i !== 18 && i !== 19) {
                input = $('<input type="text" class="form-control bg-azul-claro" disabled>').val(aplicarMascaraMoeda(valores[valorIndex]));
                td.append(input);
                valorIndex++;
            }

        }

        linhaSomatorios.append(td);
    }

    return linhaSomatorios;
}

