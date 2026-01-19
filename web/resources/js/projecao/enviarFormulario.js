function submeterFormulario(e, formulario, tipoProjecao) {
    e.preventDefault();
    const linhas = formulario.find("tbody tr.registros");

    $.confirm({
        title: 'Enviar',
        content: 'Enviar para análise e aprovação do seu gestor?',
        buttons: {
            cancelar: function () {
                $.alert('Envio cancelado!');
            },
            confirmar: {
                btnClass: 'btn-blue',
                action: function () {
                    if (contemValoresPositivos(linhas)) {
                        $.confirm({
                            title: 'Números positivos',
                            content: 'Foram identificados números positivos na sua projeção. Deseja enviar mesmo assim?',
                            type: 'orange',
                            buttons: {
                                cancelar: function () {
                                    $.alert('Envio cancelado!');
                                },
                                confirmar: {
                                    btnClass: 'btn-orange',
                                    action: function () {
                                        pegarDados(linhas, tipoProjecao);
                                    }
                                }
                            }
                        });
                    } else {
                        pegarDados(linhas, tipoProjecao);
                    }
                }
            }
        }
    });
}

function pegarDados(linhas, tipoProjecao) {
    const tabela = [];
    let index = 0;
    const usuario = JSON.parse(localStorage.getItem("usuario"));
    const visao = tipoProjecao === "projecaoUpe" ? localStorage.getItem("visao") : null;

    linhas.each(function () {
        const valores = [];
        const justificativa = $(this).find("td textarea.justificativa").val();
        const chaveFuncionario = usuario.chave;

        const statusEnvio = parseInt($(this).find("td.fixed-width-status-envio").text());
        const idProjecao = parseInt($(this).find("td.fixed-width-id-projecao").text());

        const linha = {
            justificativa: justificativa,
            chaveFuncionario: chaveFuncionario,
            statusEnvio: statusEnvio,
            idProjecao: idProjecao
        };

        if (tipoProjecao === "projecaoUpe") {
            linha.itemUpe = $(this).find("td.fixed-width-id-item-upe").text();
        } else {
            linha.numeroItem = $(this).find("td span.numero-item").text();
        }

        const inputs = $(this).find("input.valor-projecao");
        inputs.each(function () {
            valores.push($(this).attr("disabled") ? "" : $(this).unmask().val());
        });

        for (let i = 0; i < 12; i++) {
            let valor;

            if (visao === "societaria") {
                valor = valores[i] ?? null;
            } else {
                valor = (i < verificaMes()) ? null : valores[i];
            }

            linha[ordemMeses[i]] = valor;
        }

        if (index < 1) {
            tabela.splice(0, 0, statusEnvio);
        }
        index++;

        tabela.push(linha);
    });

    // Chamando a função correta de envio com a URL adequada
    if (tipoProjecao === "projecaoUpe") {
        enviarFormulario(tabela, visao);
    } else {
        enviarFormulario(tabela);
    }
}

function enviarFormulario(dados, visao = null) {
    const statusGrupo = dados.shift();
    const jsonDados = JSON.stringify(dados);
    console.log(jsonDados);

    // Construindo URL com ou sem visao
    let url = '/ProjetoDespesas/projecao';
    if (visao) {
        url += `?visao=${encodeURIComponent(visao)}`; // Adicionando visao na URL, se existir
    }

    let type = statusGrupo === 0 ? 'POST' : 'PUT';

    $.ajax({
        url: url,
        type: type,
        contentType: 'application/json; charset=UTF-8',
        data: jsonDados,
        dataType: 'json',
        success: function (response) {
            console.log('Success: ', response);
            $.dialog({
                title: 'Status',
                content: 'As respostas foram enviadas e aguardam a aprovação.',
                type: 'green',
                typeAnimated: true
            });
            setTimeout(() => {
                window.location.reload();
            }, 1300);
        },
        error: function (error) {
            console.log('Error: ', error);
            console.log('Response Text: ', error.responseText);
            $.confirm({
                title: 'Erro de envio',
                content: 'Houve um problema ao enviar os dados. Por favor, tente novamente!',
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
        }
    });
}

function contemValoresPositivos(linhas) {
    let temValorPositivo = false;
    linhas.each(function () {
        const inputs = $(this).find("input.valor-projecao");
        inputs.each(function () {
            if (!$(this).attr("disabled")) {
                // console.log("valor que eu quero: " + $(this).unmask().val());
                // console.log($(this).unmask().val());
                if ($(this).unmask().val() > 0) {
                    // console.log("valor que eu quero|entrou no if: " + $(this).unmask().val());
                    temValorPositivo = true;
                }
            }
        });
    });
    return temValorPositivo;
}

