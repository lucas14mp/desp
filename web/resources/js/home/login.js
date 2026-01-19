/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

$(document).ready(function () {
    $.ajax({
        url: "/ProjetoDespesas/buscarFuncionario",
        type: 'GET',
        success: function (data) {
            localStorage.clear();
            localStorage.setItem("usuario", JSON.stringify(data));
            console.log("Usuário: ", data);
            $("#usuario").text(data.nomeGuerra);
            $("#dependencia").text(data.dependencia.nomeDependencia);
            $("#avatar").attr("src", `https://humanograma.intranet.bb.com.br/avatar/${data.chave}`);
            if (data.dependencia.prefixo === 9510) {
                localStorage.setItem("visao", "gerencial");
            }

        },
        error: function (erro) {
            localStorage.clear();
            $("#chaveFunc").val("");

            $.confirm({
                title: 'Erro de Autenticação',
                content: 'Houve um problema ao autenticar sua matrícula. Por favor, tente novamente!',
                type: 'red',
                typeAnimated: true,
                buttons: {
                    tryAgain: {
                        text: 'Tentar novamente',
                        btnClass: 'btn-red',
                        action: function () {
                        }
                    }
                }
            });

        }
    });
});
