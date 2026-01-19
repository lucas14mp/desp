/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

function submeterFormulario(e, formulario) {
    console.log("submeterFormulario: ", formulario);
    e.preventDefault();
    const linhas = formulario.find("tbody tr");
    const tipoTabela = formulario.data("tipo"); // "despesas" ou "dispendio"
    console.log("tipo: ", tipoTabela);
    $.confirm({
        title: 'Salvar Proposta',
        content: 'Deseja salvar os dados preenchidos?',
        buttons: {
            cancelar: function () {
                $.alert('Operação cancelada!');
            },
            confirmar: {
                btnClass: 'btn-blue',
                action: function () {
                    let dados = [];
                    if (tipoTabela === "despesas") {
                        if (verificarLinhasDespesasPrevistas(linhas)) {
                            console.log("Todas as linhas estão preenchidas!");
                            dados = coletarDespesasPrevistas(linhas);
                            console.log("Dados para envio:", dados);
                            enviarProposta(dados, tipoTabela);
                        } else {
                            console.log("Existem linhas com campos obrigatórios vazios!");
                            $.alert('Existem linhas com campos obrigatórios vazios!');
                        }
                    } else if (tipoTabela === "dispendios") {
                        if (verificarLinhasDispendio(linhas)) {
                            console.log("Todas as linhas estão preenchidas!");
                            dados = coletarDispendios(linhas);
                            console.log("Dados para envio:", dados);
                            enviarProposta(dados, tipoTabela);
                        } else {
                            console.log("Existem linhas com campos obrigatórios vazios!");
                            $.alert('Existem linhas com campos obrigatórios vazios!');
                        }

                    } else if (tipoTabela === "premissa") {
                        console.log("PREMISSAS VÃO SER ENVIADAS ALGUM DIA");
                        if (verificarLinhasPremissas(linhas)) {
                            console.log("Todas as linhas estão preenchidas!");
                            dados = coletarPremissas(linhas);
                            console.log("Dados para envio:", dados);
                            enviarProposta(dados, tipoTabela);
                        } else {
                            console.log("Existem linhas com campos obrigatórios vazios!");
                            $.alert('Existem linhas com campos obrigatórios vazios!');
                        }

                    }

                }
            }
        }
    });
}

function verificarLinhasDespesasPrevistas(linhas) {
    let tudoPreenchido = true;

    console.log("VERIFICANDO LINHAS: ", linhas);

    linhas.each(function (index) {
        const linhaElement = $(this);

        // ✅ Ignora a última linha (botão de adicionar)
        if (index === linhas.length - 1) {
            console.log("IGNORADO (última linha): ", linhaElement);
            return true; // continua para a próxima
        }

        // Campos obrigatórios
        const eventoRubrica = linhaElement.find("input.evento-rubrica").val().trim();
        const selectItem = linhaElement.find("select[name='itemSelecionado']");
        const numeroItem = selectItem.length ? selectItem.val() : "0";
        const numContratoNota = linhaElement.find("input.num-contrato").val().trim();
        const descricaoContrato = linhaElement.find("textarea.descricao-contrato").val().trim();
        const observacao = linhaElement.find("textarea.observacao").val().trim();
        const mesPrevisto = linhaElement.find("select.mes-previsto").val();
        const dataVencimento = linhaElement.find("input.data-vencimento").val().trim();

        console.log("MES PREVISTO: ", mesPrevisto);

        console.log("ITEM: ", numeroItem);

        if (!eventoRubrica && !numeroItem &&
                !numContratoNota && !descricaoContrato && !observacao && !dataVencimento && mesPrevisto === "0") {
            console.log("IGNORANDO LINHAS");
            return true; // interrompe o loop
        }

        // ✅ Verifica se algum obrigatório está vazio ou se mesPrevisto é "0"       
        if (!eventoRubrica || !numeroItem || numeroItem === "0" || numeroItem === undefined ||
                !numContratoNota || !descricaoContrato || !observacao || !dataVencimento || mesPrevisto === "0") {
            console.log("ENTROU FALSE");
            tudoPreenchido = false;
            return false; // interrompe o loop
        }

    });

    return tudoPreenchido;
}

function verificarLinhasDispendio(linhas) {
    let tudoPreenchido = true;

    console.log("VERIFICANDO DISPÊNDIOS: ", linhas);

    linhas.each(function (index) {
        const $linha = $(this);

        // (Opcional) Ignora a última linha se ela for o botão de adicionar
        // Se você realmente tiver esse padrão na tabela de dispendios, descomente:
        // if (index === linhas.length - 1) {
        //     console.log("IGNORADO (última linha): ", $linha);
        //     return true; // continua
        // }

        // --- Campos base/IDs (texto das células) ---
        const idDispendio = parseInt(($linha.find("td.fixed-width-id").text() || "0"), 10) || 0;
        const numeroItem = parseInt(($linha.find("td.fixed-width-numero-item").text() || "0"), 10) || 0;
        const anoReferencia = parseInt(($linha.find("td.fixed-width.text-center.align-middle").first().text() || "0"), 10) || 0;

        // --- Selects obrigatórios ---
        const naturezaDespesa = ($linha.find("select.natureza-despesa").val() || "").trim();
        const situacaoDespesa = ($linha.find("select.situacao-despesa").val() || "").trim();
        const alcadaDespesa = ($linha.find("select.alcada-despesa").val() || "").trim();

        // --- Inputs obrigatórios ---
        const dataDeliberacao = ($linha.find("input.data-deliberacao").val() || "").trim();

        // Índice previsto (numérico, pode ser 0; ajuste se quiser obrigatório > 0)
        const indicePrevistoValRaw = ($linha.find("input.indice-previsto").val() || "").trim();
        const indicePrevisto = parseFloat(indicePrevistoValRaw) || 0;

        // --- Projeções dos meses (como no seu coletor, remove não-dígitos) ---
        const $projecoes = $linha.find("input[data-tipo='projecao']");
        const mesesVal = [];
        for (let i = 0; i < 12; i++) {
            const val = $projecoes.eq(i).val();
            const num = val ? parseFloat(String(val).replace(/\D/g, '')) || 0 : 0;
            mesesVal.push(num);
        }

        // Selects não podem estar vazios nem "0"
        const selectsValidos =
                naturezaDespesa && naturezaDespesa !== "Selecione" &&
                situacaoDespesa && situacaoDespesa !== "Selecione" &&
                alcadaDespesa && alcadaDespesa !== "Selecione";

        const selectNaturezaValido =
                naturezaDespesa && naturezaDespesa !== "Selecione";

        const algumMesPreenchido = mesesVal.some(v => v > 0);//reutilizado na verificação mais abaixo



        if (!selectsValidos && !dataDeliberacao && !algumMesPreenchido) {
            console.log("IGNORANDO LINHAS");
            return true; // interrompe o loop
        }

        if (!selectNaturezaValido) {
            console.warn("Falha: selects obrigatórios vazios/0 na linha:", {index, naturezaDespesa});
            tudoPreenchido = false;
            return false; // interrompe
        }

        // Data de deliberação obrigatória
//        if (!dataDeliberacao) {
//            console.warn("Falha: data de deliberação vazia na linha:", {index});
//            tudoPreenchido = false;
//            return false;
//        }


        if (!anoReferencia || anoReferencia <= 0) {
            console.warn("Falha: ano de referência inválido na linha:", {index, anoReferencia});
            tudoPreenchido = false;
            return false;
        }

        // Pelo menos um mês deve ter valor > 0    
        if (!algumMesPreenchido) {
            console.warn("Falha: nenhum mês de projeção preenchido (> 0) na linha:", {index, mesesVal});
            tudoPreenchido = false;
            return false;
        }

        // Se quiser o índice previsto obrigatório (> 0), descomente:
        // if (!indicePrevisto || indicePrevisto <= 0) {
        //     console.warn("Falha: índice previsto inválido na linha:", { index, indicePrevisto });
        //     tudoPreenchido = false;
        //     return false;
        // }

        // (Opcional) Validar o vínculo com despesas previstas (FK) se necessário:
        // const idDespesasPrevistas = parseInt(($linha.find("td.fixed-width-fk").text() || "0"), 10) || 0;
        // if (!idDespesasPrevistas) {
        //     console.warn("Falha: FK de despesas previstas ausente na linha:", { index, idDespesasPrevistas });
        //     tudoPreenchido = false;
        //     return false;
        // }

        // Se chegou até aqui, a linha está válida
        console.log("Linha válida:", {index, idDispendio, anoReferencia});
    });

    return tudoPreenchido;
}

function verificarLinhasPremissas(linhas) {
    let tudoPreenchido = true;

    console.log("VERIFICANDO PREMISSAS: ", linhas);

    linhas.each(function (index) {
        const $linha = $(this);

        // Campo de premissa (textarea da coluna "Premissa")
        const premissa = ($linha.find("textarea.premissa").val() || "").trim();

        console.log("PREMISSA: ", premissa);

        // Falhou se estiver vazio
        if (!premissa || premissa === "") {
            console.log("Premissa vazia na linha: ", $linha);
            tudoPreenchido = false;
            return false; // interrompe o loop
        }
    });

    return tudoPreenchido;
}


function coletarDespesasPrevistas(linhas) {
    console.log("coletarDespesasPrevistas");
    const dadosPost = [];
    const dadosPut = [];
    const usuario = JSON.parse(localStorage.getItem("usuario") || "{}");

    linhas.each(function (index) {
        const linhaElement = $(this);

        // Ignora a última linha (botão de adicionar)
        if (index === linhas.length - 1) {
            console.log("IGNORADO (última linha): ", linhaElement);
            return true;
        }

        const idDespesasPrevistas = parseInt(linhaElement.find("td.fixed-width-id").text()) || 0;

        // Captura chave original
        let chaveFuncionario = linhaElement.find("td.fixed-width-funcionario").attr("data-chave") || usuario.chave;

        // ✅ Se for update e a linha foi editada, pega do localStorage
        if (idDespesasPrevistas !== 0 && linhaElement.attr("data-editada") === "true") {
            chaveFuncionario = (usuario && usuario.chave) || "";
            console.log(`Linha ${idDespesasPrevistas} editada → chaveFuncionario atualizada para: ${chaveFuncionario}`);
        }

        const linha = {
            idDespesasPrevistas: idDespesasPrevistas,
            statusGestor: parseInt(linhaElement.find("td.fixed-width-status").text()) || 0,
            statusEnvio: parseInt(linhaElement.find("td.fixed-width-status-envio").text()) || 0,
            eventoRubrica: linhaElement.find("input.evento-rubrica").val() || "",
            numeroItem: parseInt(linhaElement.find("select[name='itemSelecionado']").val()) || 0,
            numContratoNota: linhaElement.find("input.num-contrato").val() || "",
            descricaoContrato: linhaElement.find("textarea.descricao-contrato").val() || "",
            observacao: linhaElement.find("textarea.observacao").val() || "",
            mesPrevisto: parseInt(linhaElement.find("select.mes-previsto").val()) || 0,
            dataVencimento: linhaElement.find("input.data-vencimento").val() || "",
            chaveFuncionario: chaveFuncionario
        };

        // ✅ Validação condicional
        if (linhaElement.attr("data-editada") === "true" && !linha.dataVencimento) {
            alert("Preencha a data de vencimento para a linha alterada.");
            throw new Error("Validação falhou: data obrigatória.");
        }

        // Decide se vai para POST ou PUT
        if (linha.idDespesasPrevistas !== 0) {
            dadosPut.push(linha);
        } else {
            dadosPost.push(linha);
        }
    });

    return { inserts: dadosPost, updates: dadosPut };
}




function coletarDispendios(linhas) {
    console.log("coletarDispendios");
    const dados = [];
    const usuario = JSON.parse(localStorage.getItem("usuario") || "{}");

    linhas.each(function () {
        const linhaElement = $(this);

        const idDispendio = parseInt(linhaElement.find("td.fixed-width-id").text()) || 0;

        // Captura chave original da célula
        let chaveFuncionario = linhaElement.find("td.fixed-width-funcionario").attr("data-chave") || usuario.chave;

        // ✅ Se for update e a linha foi editada, pega do localStorage
        if (idDispendio !== 0 && linhaElement.attr("data-editada") === "true") {
            chaveFuncionario = (usuario && usuario.chave) || "";
            console.log(`Linha ${idDispendio} editada → chaveFuncionario atualizada para: ${chaveFuncionario}`);
        }

        // ✅ Debug do índice previsto
        const valorOriginal = linhaElement.find("input.indice-previsto").val();
        const valorConvertido = (valorOriginal || "").replace(/\s/g, '').replace(',', '.');
        const valorFinal = parseFloat(valorConvertido) || 0;

        const linha = {
            idDispendio: idDispendio,

            // Selects
            naturezaDespesa: linhaElement.find("select.natureza-despesa").val() !== "Selecione"
                    ? linhaElement.find("select.natureza-despesa").val()
                    : null,
            situacaoDespesa: linhaElement.find("select.situacao-despesa").val() !== "Selecione"
                    ? linhaElement.find("select.situacao-despesa").val()
                    : null,
            alcadaDespesa: linhaElement.find("select.alcada-despesa").val() !== "Selecione"
                    ? linhaElement.find("select.alcada-despesa").val()
                    : null,

            // Inputs
            dataDeliberacao: linhaElement.find("input.data-deliberacao").val() || "",
            indicePrevisto: valorFinal,

            // Meses
            janeiro: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(0).val())) || 0,
            fevereiro: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(1).val())) || 0,
            marco: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(2).val())) || 0,
            abril: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(3).val())) || 0,
            maio: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(4).val())) || 0,
            junho: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(5).val())) || 0,
            julho: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(6).val())) || 0,
            agosto: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(7).val())) || 0,
            setembro: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(8).val())) || 0,
            outubro: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(9).val())) || 0,
            novembro: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(10).val())) || 0,
            dezembro: parseFloat(desformatarMoedaDisp(linhaElement.find("input[data-tipo='projecao']").eq(11).val())) || 0,

            anoReferencia: parseInt(linhaElement.find("td.fixed-width.text-center.align-middle").first().text()) || 0,

            chaveFuncionario: chaveFuncionario,
            idDespesasPrevistas: parseInt(linhaElement.find("td.fixed-width-fk").text()) || null
        };

        // ✅ Validações
        const selectsValidos =
                linha.naturezaDespesa && linha.naturezaDespesa !== "Selecione" &&
                linha.situacaoDespesa && linha.situacaoDespesa !== "Selecione" &&
                linha.alcadaDespesa && linha.alcadaDespesa !== "Selecione";

        const algumMesPreenchido =
                linha.janeiro > 0 || linha.fevereiro > 0 || linha.marco > 0 || linha.abril > 0 ||
                linha.maio > 0 || linha.junho > 0 || linha.julho > 0 || linha.agosto > 0 ||
                linha.setembro > 0 || linha.outubro > 0 || linha.novembro > 0 || linha.dezembro > 0;

        if (!selectsValidos && !linha.dataDeliberacao && !algumMesPreenchido) {
            console.log("IGNORANDO LINHA");
            return true; // continua para próxima linha
        }

        dados.push(linha);
    });

    console.log("✅ Dados coletados:", dados);
    return dados;
}



function desformatarMoedaDisp(valorFormatado) {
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


//    const negativo = valorFormatado.includes('-');
    const valor = parseFloat(valorFormatado.replace(/\./g, '').replace(',', '.')) || 0;
//    console.log(valor);
    return valor;
}


function coletarPremissas(linhas) {
    console.log("coletarPremissas");
    const dadosPost = [];
    const dadosPut = [];

    const usuario = JSON.parse(localStorage.getItem("usuario") || "{}");

    linhas.each(function () {
        const $linha = $(this);

        const idPremissa = parseInt(($linha.find("td.fixed-width-id").text() || "0"), 10) || 0;
        const premissa = ($linha.find("textarea.premissa").val() || "").trim();

        const $statusGestorCell = $linha.find("td.fixed-width-status[hidden], td.fixed-width-status:hidden").first();
        const statusGestorText = ($statusGestorCell.text() || "").trim();
        const statusGestor = /^\d+$/.test(statusGestorText) ? parseInt(statusGestorText, 10) : 0;

        // Pega a chave original da célula
        let chaveFuncionario = $linha.find("td.fixed-width-funcionario").attr("data-chave") || "";

        // ✅ Se for update e a linha foi editada, pega do localStorage
        if (idPremissa !== 0 && $linha.attr("data-editada") === "true") {
            chaveFuncionario = (usuario && usuario.chave) || "";
            console.log(`Linha ${idPremissa} editada → chaveFuncionario atualizada para: ${chaveFuncionario}`);
        }

        const dependenciaPrefixo = parseInt(($linha.find("td.fixed-width-dependencia").text() || "0"), 10);

        const linha = {
            idPremissa,
            premissa,
            statusGestor,
            chaveFuncionario,
            dependenciaPrefixo
        };

        if (idPremissa !== 0) {
            dadosPut.push(linha);
        } else {
            dadosPost.push(linha);
        }
    });

    return {inserts: dadosPost, updates: dadosPut};
}


function enviarProposta(dados, tipoTabela) {
    console.log("enviarProposta: ", tipoTabela);
    const visao = localStorage.getItem("visao") || ""; // audit ou normal
    let jsonDados = {};
    let type = '';
    if (tipoTabela === "premissa" || tipoTabela === "despesas") {
        type = 'POST'; // Agora tudo via POST (ou PUT se quiser manter para updates)

        // Monta o payload padrão

        jsonDados = {
            visao: visao,
            tipo: tipoTabela,
            inserts: dados.inserts || [],
            updates: dados.updates || []
        };
    } else {
        type = 'PUT'; // Agora tudo via POST (ou PUT se quiser manter para updates)

        // Monta o payload padrão

        jsonDados = {
            visao: visao,
            tipo: tipoTabela,
            dados: dados
        };
    }

    console.log("Dados para envio:", jsonDados);
    $.ajax({
        url: '/ProjetoDespesas/PropostaOrcamentaria',
        type: type,
        contentType: 'application/json; charset=UTF-8',
        data: JSON.stringify(jsonDados),
        success: function (response) {
            console.log("Resposta do servidor:", response);
            $.dialog({
                title: 'Sucesso',
                content: 'Dados salvos com sucesso!',
                type: 'green'
            });
            setTimeout(() => {
                window.location.reload();
            }, 1300);
        },
        error: function (error) {
            console.error("Erro ao salvar:", error);
            $.confirm({
                title: 'Erro ao salvar',
                content: 'Não foi possível salvar. Tente novamente.',
                type: 'red'
            });
        }
    });
}



 