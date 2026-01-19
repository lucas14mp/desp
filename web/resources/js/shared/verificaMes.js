/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

const ordemMeses = ["janeiro", "fevereiro", "marco", "abril", "maio", "junho", "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"];
const meses = ["Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"];

const hoje = new Date();
const diaAtual = hoje.getDate();
const mesAtual = hoje.getMonth();
const anoAtual = hoje.getFullYear();
const nomeMes = obterNomeDoMes(mesAtual);

/*
 * Função para obter o nome do mês atual 
 */
function obterNomeDoMes(index) {
    if (index >= 0 && index <= 12) {
        return meses[index];
    } else {
        return "Índice inválido";
    }
}

/*
 * Função que faz a verificação do ciclo atual da projeção.
 */
function verificaMes() {
    if (diaAtual <= 20) {
        return mesAtual;
    } else {
        return (mesAtual + 1) % 12;

    }
}
