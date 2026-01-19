
$(document).ready(function () {
    $('#div-subMenuProp').empty(); // Remove tudo
    const usuario = JSON.parse(localStorage.getItem("usuario"));
    const dependencia = usuario.dependencia.prefixo;

    // Adiciona apenas os menus desejados
    const tipoProposta = criarLink('propostaOrcamentaria.jsp', 'Preenchimento da Proposta', 'normal', 'preenchimento');
    const normalSubMenu = criarMenuComSubmenu('Padrão', 'normal', 'preenchimento');
    const auditSubMenu = criarMenuComSubmenu('Audit', 'audit', 'preenchimento');

    // Adiciona no container principal
    $('#div-subMenuProp').append(tipoProposta).append(normalSubMenu).append(auditSubMenu);

    if (String(dependencia) === "8550"){ 
        const visuProposta = criarLink('propostaOrcamentaria.jsp', 'Visualização da Proposta', 'normal', 'visualizacao');
        const normalSubMenuDirco = criarMenuComSubmenu('Padrão', 'normal', 'visualizacao');
        const auditSubMenuDirco = criarMenuComSubmenu('Audit', 'audit', 'visualizacao');
        
        $('#div-subMenuProp').append(visuProposta).append(normalSubMenuDirco).append(auditSubMenuDirco);
    }
    // Clique nos botões principais
    $(".btn-menu").on("click", function (e) {
        e.preventDefault();

        let visao = $(this).attr("data-visao") || null;
        let tipo = $(this).attr("data-tipo") || null;
        localStorage.setItem("visao", visao);
        localStorage.setItem("tipo", tipo);

        console.log("Chamando buscarItens com:", dependencia, visao);
        buscarPropostaOrcamentaria(dependencia, visao);
        window.location.reload();
    });
});

function criarMenuComSubmenu(titulo, visao, tipo) {
    // Cria container principal
    const container = $('<div>').addClass('menu-item');

    // Cria link principal
    const linkPrincipal = $('<a>', {
        href: '/ProjetoDespesas/views/propostaOrcamentaria/propostaOrcamentaria.jsp',
        text: titulo,
        'data-visao': visao,
        'data-tipo': tipo,
        class: 'text-decoration-none ms-4 d-block px-1 py-3 w-85 text-start rounded fs-6 text-cinza btn-menu link-comparacao'
    });

    // Cria submenu (pode adicionar itens depois)
    const submenu = $('<ul>').addClass('submenu');

    // Monta estrutura
    container.append(linkPrincipal).append(submenu);

    return container;
}



// Função para criar links do menu
function criarLink(href, texto, visao, tipo) {
const a = $('<a class="text-decoration-none d-block px-3 py-2 w-100 text-start rounded fs-6 text-cinza btn-menu"></a>');
        const i = $('<i class="bi bi-cart-fill"></i>'); // Ícone do carrinho
        a.attr('href', href);
        if (visao) {
            a.attr('data-visao', visao);
        }  
        if(tipo){
            a.attr('data-tipo', tipo);
        } 

a.append(i).append(` ${texto}`);
        return a;
        }