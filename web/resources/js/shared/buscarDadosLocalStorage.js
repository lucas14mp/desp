/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */
function pegarDadosLocalStorage() {
    /*
     *  Dados do usuário logado
     */
    let usuarioLogado = JSON.parse(localStorage.getItem("usuario"));
    $("#usuario").text(usuarioLogado.nomeGuerra);
//    console.log("CARGO!!!");
//    console.log(usuarioLogado);
    let prefixoDependencia = usuarioLogado.dependencia.prefixo;
    let nomeDependencia = usuarioLogado.dependencia.nomeDependencia;
    $("#dependencia").text(nomeDependencia);
    

    let matricula = usuarioLogado.chave;
    $("#avatar").attr("src", `https://humanograma.intranet.bb.com.br/avatar/${matricula}`);
    
    let cargo = usuarioLogado.cargo;
    
    return { cargo, prefixoDependencia }; // Caso precisar incluir as outras variáveis.
}
