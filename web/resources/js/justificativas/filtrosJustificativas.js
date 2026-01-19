/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

$(document).ready(function () {
    let filtroPeriodo = $("#filtroPeriodo");
    let filtroTrimestre = $("#filtroTrimestre");
    let filtroSemestre = $("#filtroSemestre");
    let filtroMes = $("#filtroMes");

    filtroPeriodo.on("change", function () {
        const valor = $(this).val();

        switch (valor) {
            case "Mensal":
                filtroMes.removeAttr("disabled");
                filtroTrimestre.attr("disabled", true);
                filtroSemestre.attr("disabled", true);
                break;
                
            case "Semestral":
                filtroSemestre.removeAttr("disabled");
                filtroTrimestre.attr("disabled", true);
                filtroMes.attr("disabled", true);
                break;
                
            case "Trimestral":
                filtroTrimestre.removeAttr("disabled");
                filtroSemestre.attr("disabled", true);
                filtroMes.attr("disabled", true);
                break;
                
            default:
                filtroTrimestre.attr("disabled", true);
                filtroSemestre.attr("disabled", true);
                filtroMes.attr("disabled", true);
        }
    });
});


