$(document).ready(function () {
    const {cargo, prefixoDependencia} = pegarDadosLocalStorage();

    console.log("CARGO: ", cargo);
    if (cargo) {
        if (cargo.slice(0, 3).toUpperCase() === "GER" && prefixoDependencia !== 8550) {
            console.log("É GERENTE!");
            $("#btnAprovar").removeClass("d-none");
        }
    }

    $("#btnAprovacao").on("click", function () {
        let Fks = pegarFkDispendio();
        console.log("FKS PARA APROVAR: ", Fks);
        aprovarProposta(prefixoDependencia);
    });
});

function aprovarProposta(prefixo) {
    console.log("Prefixo da dependência:", prefixo);
    let visao = localStorage.getItem("visao") || null;

    let listaFk = pegarFkDispendio();

    $.ajax({
        url: '/ProjetoDespesas/status-gestor-prop-orc', // URL ajustada para refletir a nova ação
        type: 'POST',
        contentType: 'application/x-www-form-urlencoded; charset=UTF-8',
        data: {
            prefixoDependencia: prefixo, // corrigido
            visao: visao,
            'listaFk[]': listaFk

        },
        dataType: 'json',
        success: function (response) {
            console.log('Propostas Orçamentarias aprovadas com sucesso:', response);
            $.dialog({
                title: 'Aprovação Concluída',
                content: "As Propostas Orçamentarias foram aprovadas com sucesso!",
                type: 'green',
                typeAnimated: true
            });
            
                window.location.reload();
         
        },
        error: function (error) {
            console.error('Erro ao aprovar Proposta Orçamentaria:', error);
            $.confirm({
                title: 'Erro na Aprovação',
                content: "Não foi possível aprovar as Propostas Orçamentarias. Deseja tentar novamente?",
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


/**
 * Retorna um único array com todos os valores da coluna "FK Despesa Prevista"
 * das tabelas presentes em #Parte2, #Parte3 e #Parte4.
 * - Lê o índice da coluna pelo cabeçalho (texto do <th>)
 * - Funciona com coluna oculta (hidden/d-none)
 * - Converte para número quando possível; caso contrário, mantém string
 */
function pegarFkDispendio() {
    const partes = ['#Parte2'];
    const resultado = [];

    // Normaliza texto (remove espaços/quebras extras)
    const norm = (t) => String(t || '').replace(/\s+/g, ' ').trim();

    partes.forEach((parteId) => {
        const $parte = $(parteId);
        if ($parte.length === 0)
            return;

        // Pode haver várias tabelas/sections por parte
        $parte.find('table').each((_, tableEl) => {
            const $table = $(tableEl);

            // 1) Descobrir índice do TH "FK Despesa Prevista"
            const $theadRow = $table.find('thead tr').first();
            if ($theadRow.length === 0)
                return;

            let fkIndex = -1;
            $theadRow.find('th').each((i, thEl) => {
                const texto = norm($(thEl).text()).toLowerCase();
                if (texto === 'fk despesa prevista') {
                    fkIndex = i;
                    return false; // break
                }
            });

            if (fkIndex < 0)
                return; // não há a coluna nesta tabela

            // 2) Percorrer o tbody e extrair o TD correspondente
            $table.find('tbody tr').each((__, trEl) => {
                const $tds = $(trEl).find('td');
                if (fkIndex >= $tds.length)
                    return;

                const raw = norm($tds.eq(fkIndex).text());
                const n = parseInt(raw, 10);
                resultado.push(Number.isNaN(n) ? raw : n);
            });
        });
    });

    return resultado;
}