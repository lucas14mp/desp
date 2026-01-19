$(document).ready(function () {
    const usuario = JSON.parse(localStorage.getItem("usuario"));
    const dependencia = usuario.dependencia.prefixo;
    const menu = $('#div-menu-closed').children().first();
    const caminhoRaiz = "/ProjetoDespesas/views/projecao";
    console.log("CHEGOU AQUI");
    console.log(menu.length); // Deve ser 1 se encontrou o elemento
    console.log(menu.html()); // Mostra o HTML interno do elemento


    // Criar os botões conforme a dependência
    if (dependencia === 8550) {
        menu.after(criarLink(`${caminhoRaiz}/upe/projecaoSocietaria.jsp`, 'Projeção Societária UPE', 'societaria'));
        menu.after(criarLink(`${caminhoRaiz}/upe/projecaoGerencial.jsp`, 'Projeção Gerencial UPE', 'gerencial'));
        menu.after(criarLink(`${caminhoRaiz}/projecao.jsp`, 'Projeção'));
    } else if (dependencia === 9510) {
        menu.after(criarLink(`${caminhoRaiz}/upe/projecaoSocietaria.jsp`, 'Projeção Societária', 'societaria'));
        menu.after(criarLink(`${caminhoRaiz}/upe/projecaoGerencial.jsp`, 'Projeção Gerencial', 'gerencial'));
    } else {
        menu.after(criarLink(`${caminhoRaiz}/projecao.jsp`, 'Projeção'));
    }

    // Capturar visão ao clicar e salvar no localStorage antes da navegação
    $(".btn-menu").on("click", function () {
        let visao = $(this).attr("data-visao") || null;
        localStorage.setItem("visao", visao);
    });
});

// Função para criar links do menu
function criarLink(href, texto, visao) {
    console.log("CHEGOU AQUI");
    console.log(visao);
    const a = $('<a class="text-decoration-none d-block px-3 py-2 w-100 text-start rounded fs-6 text-cinza btn-menu">');
    const i = $('<i class="bi bi-bar-chart-fill"></i>');
    a.attr('href', href);

    if (visao) {
        a.attr('data-visao', visao);
    }

    a.append(i).append(` ${texto}`);
    return a;
}