/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

$(document).ready(function() {
   const { cargo, prefixoDependencia } = pegarDadosLocalStorage();

    if(cargo.slice(0, 3).toUpperCase() === "GER" && prefixoDependencia !== 8550) {
        console.log("É GERENTE!");
        $("#btnAprovar").removeClass("d-none").addClass("d-flex");
    }

    $("#btnAprovar").on("click", function () {
        aprovarProjecao(prefixoDependencia);
    });
});

function aprovarProjecao(prefixo) {
    console.log("Prefixo:: ", prefixo);
    let visao = localStorage.getItem("visao") || null;
    $.ajax({
        url: '/ProjetoDespesas/status-gestor',
        type: 'POST',
        contentType: 'application/x-www-form-urlencoded; charset=UTF-8',
        data: {dependencia: prefixo, visao: visao},
        dataType: 'json',
        success: function (response) {
            console.log('Success: ', response);
            $.dialog({
                title: 'Status',
                content: "Aprovação das projeções realizada com sucesso!",
                type: 'green',
                typeAnimated: true
            });
            setTimeout(() => {
                window.location.reload();
            }, 1300);
        },
        error: function (error) {
            console.log('Error: ', error);
            console.log('Response Text: ', error.responseText); // Log para verificar a resposta de erro
            $.confirm({
                title: 'Erro',
                content: "Falha ao fazer a aprovação das projeções! Por favor, tente novamente!",
                type: 'red',
                typeAnimated: true,
                buttons: {
                    tryAgain: {
                        text: 'Tentar novamente',
                        btnClass: 'btn-red',
                        action: function () {
                            aprovarProjecao(prefixo);
                        }
                    }
                }
            });
        }
    });
}

