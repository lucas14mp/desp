/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

$(document).ready(function () {
    $("#btnClose").click(function () {
        toggleMenu($(this), true);
    });

    $("#btnOpen").click(function () {
        toggleMenu($(this), false);
    });
});

function toggleMenu(btn, esconder) {
    let secao = btn.parent().parent().parent();
    
    let primeiraColuna = secao.children(".col-1");
    let segundaColuna = secao.children(".col-2");
    let terceiraColuna = secao.children(esconder ? ".col-10" : ".col-11");
    
    if (esconder) {
        primeiraColuna.removeAttr("hidden");
        segundaColuna.attr("hidden", true);
        terceiraColuna.removeClass("col-10").addClass("col-11");
    } else {
        primeiraColuna.attr("hidden", true);
        segundaColuna.removeAttr("hidden");
        terceiraColuna.removeClass("col-11").addClass("col-10");
    }
}
    