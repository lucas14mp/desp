/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */


$(document).ready(function () {
    const usuario = JSON.parse(localStorage.getItem("usuario"));
    const dependencia = usuario.dependencia.prefixo;
    const menuJust = $('#div-subMenu').children().first();
    const caminhoRaiz = "/ProjetoDespesas/views/projecao";
//    console.log("CHEGOU SUBZADA");
//    console.log(menuJust.length); // Deve ser 1 se encontrou o elemento
//    console.log(menuJust.html()); // Mostra o HTML interno do elemento       


    // Criar os botões conforme a dependência
    if (dependencia === 8550) {
        const todasDependenciasSubmenu = criarMenuComSubmenu('Todas Dependências', [
            {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Mês Atual', visao: null, comparacao: '0'},
            {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Mês Anterior', visao: null, comparacao: '1'},
            {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Trimestral', visao: null, comparacao: '2'},
            {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Trimestre Atual X Trimestre Anterior', visao: null, comparacao: '3'},
            {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Semestral', visao: null, comparacao: '4'},
            {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Semestre Atual x Semestre Anterior', visao: null, comparacao: '5'},
            {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Anual', visao: null, comparacao: '6'}
        ], 'null', '0');
        const gerencialSubmenu = criarMenuComSubmenu('Gerencial UPE', [
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Mês Atual', visao: 'gerencial', comparacao: '0'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Mês Anterior', visao: 'gerencial', comparacao: '1'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Trimestral', visao: 'gerencial', comparacao: '2'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Trimestre Atual X Trimestre Anterior', visao: 'gerencial', comparacao: '3'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Semestral', visao: 'gerencial', comparacao: '4'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Semestre Atual x Semestre Anterior', visao: 'gerencial', comparacao: '5'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Anual', visao: 'gerencial', comparacao: '6'}
        ], 'gerencial', '0');

        menuJust.after(gerencialSubmenu);
        menuJust.after(todasDependenciasSubmenu);
    

    } else if (dependencia === 9510) {
        const gerencialSubmenu = criarMenuComSubmenu('Gerencial UPE', [
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Mês Atual', visao: 'gerencial', comparacao: '0'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Mês Anterior', visao: 'gerencial', comparacao: '1'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Trimestral', visao: 'gerencial', comparacao: '2'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Trimestre Atual X Trimestre Anterior', visao: 'gerencial', comparacao: '3'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Semestral', visao: 'gerencial', comparacao: '4'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Semestre Atual x Semestre Anterior', visao: 'gerencial', comparacao: '5'},
            {href: `${caminhoRaiz}/upe/justificativasUpe.jsp`, texto: 'Anual', visao: 'gerencial', comparacao: '6'}
        ], 'gerencial', '0');

        menuJust.after(gerencialSubmenu);
    } else {
        // Define o título apenas se for a dependência 8550
        const titulo = dependencia === 8550 ? 'Todas Dependências' : null;
        const todasDependenciasSubmenu = criarMenuComSubmenu(
                titulo,
                [
                    {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Mês Atual', visao: null, comparacao: '0'},
                    {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Mês Anterior', visao: null, comparacao: '1'},
                    {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Trimestral', visao: null, comparacao: '2'},
                    {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Trimestre Atual X Trimestre Anterior', visao: null, comparacao: '3'},
                    {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Semestral', visao: null, comparacao: '4'},
                    {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Semestre Atual x Semestre Anterior', visao: null, comparacao: '5'},
                    {href: `${caminhoRaiz}/justificativas.jsp`, texto: 'Anual', visao: null, comparacao: '6'}
                ],
                'null', '0');

        menuJust.after(todasDependenciasSubmenu);
    }

    //Clique nos submenus: impede redirecionamento e chama buscarItens
        $('.link-comparacao').on('click', function () {

        const comparacao = parseInt($(this).data('comparacao'));
        const visao = $(this).data('visao') || null;

// Se for da 8550 e clicou em item do Gerencial, força a dependência para 9510
        const isGerencial = visao === 'gerencial';
        const dependenciaFinal = (dependencia === 8550 && isGerencial) ? 9510 : dependencia;

        localStorage.setItem('comparacao', comparacao);
        localStorage.setItem('visao', visao);
        localStorage.setItem('dependenciaFinal', dependenciaFinal);


                console.log("Chamando buscarItens com:");
                console.log("Dependência:", dependencia);
                console.log("dependenciaFinal:", dependenciaFinal);
                console.log("Visão:", visao);
                console.log("Comparação:", comparacao);

//                buscarItens(dependencia, visao, comparacao);
        });
});

// Função para criar links do menu
function criarLink(href, texto, comparacao) {
    console.log("CHEGOU AQUI");
    console.log(comparacao);
    const a = $('<a class="text-decoration-none d-block px-3 py-2 w-100 text-start rounded fs-6 text-cinza btn-menu">');
    const i = $('<i class="bi bi-bar-chart-fill"></i>');
    a.attr('href', href);

    if (comparacao) {
        a.attr('data-visao', comparacao);
    }

    a.append(i).append(` ${texto}`);
    return a;
}

function criarMenuComSubmenu(titulo, subitens, visao, comparacao) {
    const container = $('<div>').addClass('menu-item');
    var linkPrincipal;


    if (titulo !== null) {
        linkPrincipal = $('<a>', {// VER ISSO AQUI
            href: '/ProjetoDespesas/views/projecao/justificativas.jsp',
            text: titulo,
            'data-comparacao': comparacao,
            'data-visao': visao,
            class: 'text-decoration-none ms-4 d-block px-1 py-3 w-85 text-start rounded fs-6 text-cinza btn-menu link-comparacao'
        });
    }

    const submenu = $('<ul>').addClass('submenu');
    subitens.forEach(item => {
        const li = $('<li>');
        const link = $('<a>', {
            href: item.href,
            text: item.texto,
            'data-comparacao': item.comparacao,
            'data-visao': item.visao,
            class: 'text-decoration-none ms-5 d-block px-1 py-3 w-85 text-start rounded fs-6 text-cinza btn-menu link-comparacao'
        });
        li.append(link);
        submenu.append(li);
    });

    if (titulo !== null) {
        container.append(linkPrincipal).append(submenu);

        return container;
    }

    container.append(submenu);

    return container;

}


 