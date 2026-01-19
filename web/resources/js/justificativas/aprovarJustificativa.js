$(document).ready(function() {
    const { cargo, prefixoDependencia } = pegarDadosLocalStorage();

    if (cargo.slice(0, 3).toUpperCase() === "GER" && prefixoDependencia !== 8550) {
        console.log("É GERENTE!");
        $("#btnAprovar").removeClass("d-none").addClass("d-flex");
    }

    $("#btnAprovar").on("click", function () {
        aprovarJustificativa(prefixoDependencia);
    });
});

function aprovarJustificativa(prefixo) {
    console.log("Prefixo da dependência:", prefixo);
    let visao = localStorage.getItem("visao") || null;

    $.ajax({
        url: '/ProjetoDespesas/status-gestor', // URL ajustada para refletir a nova ação
        type: 'POST',
        contentType: 'application/x-www-form-urlencoded; charset=UTF-8',
        data: {
            dependencia: prefixo,
            visao: visao
        },
        dataType: 'json',
        success: function (response) {
            console.log('Justificativas aprovadas com sucesso:', response);
            $.dialog({
                title: 'Aprovação Concluída',
                content: "As justificativas foram aprovadas com sucesso!",
                type: 'green',
                typeAnimated: true
            });
            setTimeout(() => {
                window.location.reload();
            }, 1300);
        },
        error: function (error) {
            console.error('Erro ao aprovar justificativas:', error);
            $.confirm({
                title: 'Erro na Aprovação',
                content: "Não foi possível aprovar as justificativas. Deseja tentar novamente?",
                type: 'red',
                typeAnimated: true,
                buttons: {
                    tryAgain: {
                        text: 'Tentar novamente',
                        btnClass: 'btn-red',
                        action: function () {
                            aprovarJustificativa(prefixo);
                        }
                    }
                }
            });
        }
    });
}
