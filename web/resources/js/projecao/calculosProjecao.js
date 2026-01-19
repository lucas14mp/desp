function calcularTotalProjetado(valoresProjecao) {
    let totalProjetado = 0;



    valoresProjecao.forEach(function (projecao) {
//        console.log("CADA VALOR DE VALOR PROJEÇÃO");
//        console.log(projecao);
        totalProjetado += projecao;
    });



    return totalProjetado;
}



function calcularTotalProjetadoAno(valoresRealizado, valoresProjecao) {
    let totalProjetadoAno = 0;



    valoresRealizado.forEach(function (realizado) {
//        console.log("PROJETADASSO UIASBIASBFUIASBFUIASBFAS");
//        console.log(realizado);
        totalProjetadoAno += realizado;
    });



    valoresProjecao.forEach(function (projecao) {
        totalProjetadoAno += projecao;
    });



    return totalProjetadoAno;
}





function atualizarTotalProjetado(tr) {
    const valoresProjecao = [];
    const valoresRealizados = [];



    tr.find("input.valor-projecao").each(function () {
        const valor = desformatarMoeda($(this).val());
//        const valorArredondado = Math.round(valor);



        if ($(this).data("tipo") === "realizado") {
            valoresRealizados.push(valor);
        } else {
            valoresProjecao.push(valor);
        }
    });
    
//    console.log("VALOR INPUTS ATUALIZANDO PROJECAO");
//    console.log(valoresProjecao);

    const totalProjetado = calcularTotalProjetado(valoresProjecao);
    const totalProjetadoAno = calcularTotalProjetadoAno(valoresRealizados, valoresProjecao);

//    console.log("TOTAL PROJETADO AUSHGDFAUIBHDUIGWBUFIGB:");
//    console.log(totalProjetado);
//    console.log("TOTAL ANO AUIGHDFIOAWJIOFAWIFJAWIOFN:");
//    console.log(totalProjetadoAno);

    tr.find(".total-projecao").val(aplicarMascaraCalculo(totalProjetado));
    tr.find(".total-ano").val(aplicarMascaraCalculo(totalProjetadoAno));





    return {totalProjetado, totalProjetadoAno};
}



function calcularDiferenca(tr, totalProjetadoAnterior, totalProjetadoAtual) {
//    console.log("ANO ANTERIOR");
//    console.log(totalProjetadoAnterior);
//    console.log("ANO ATUAL");
//    console.log(totalProjetadoAtual);
    const diferenca = totalProjetadoAnterior - totalProjetadoAtual;



    if (diferenca !== 0) {
        tr.find("textarea.justificativa").removeAttr("disabled");
        tr.find("textarea.justificativa").attr("required", true);
        tr.find("input.diferenca").val(aplicarMascaraCalculo(diferenca));



    } else {
        tr.find("textarea.justificativa").attr("disabled", true);
        tr.find("textarea.justificativa").removeAttr("required");
        tr.find("input.diferenca").val("0,00");
    }



    return diferenca;
}



/*
* Essa função faz a soma de todas as colunas individualmente
* e retorna o resultado em um objeto.
*/
function somasTabela(valoresTabela) {
    let somaJaneiro = 0;
    let somaFevereiro = 0;
    let somaMarco = 0;
    let somaAbril = 0;
    let somaMaio = 0;
    let somaJunho = 0;
    let somaJulho = 0;
    let somaAgosto = 0;
    let somaSetembro = 0;
    let somaOutubro = 0;
    let somaNovembro = 0;
    let somaDezembro = 0;
    let somaTotalProjetado = 0;
    let somaDiferenca = 0;
    let somaTotalProjetadoPeriodo = 0;
    let somaOrcado = 0;



    for (let i = 0; i < valoresTabela.length; i++) {



        somaJaneiro += valoresTabela[i][0];
        somaFevereiro += valoresTabela[i][1];
        somaMarco += valoresTabela[i][2];
        somaAbril += valoresTabela[i][3];
        somaMaio += valoresTabela[i][4];
        somaJunho += valoresTabela[i][5];
        somaJulho += valoresTabela[i][6];
        somaAgosto += valoresTabela[i][7];
        somaSetembro += valoresTabela[i][8];
        somaOutubro += valoresTabela[i][9];
        somaNovembro += valoresTabela[i][10];
        somaDezembro += valoresTabela[i][11];
        somaTotalProjetado += valoresTabela[i][12];
        somaDiferenca += valoresTabela[i][13];
        somaTotalProjetadoPeriodo += valoresTabela[i][14];
        somaOrcado += valoresTabela[i][15];
    }
    

    return [
        somaJaneiro,
        somaFevereiro,
        somaMarco,
        somaAbril,
        somaMaio,
        somaJunho,
        somaJulho,
        somaAgosto,
        somaSetembro,
        somaOutubro,
        somaNovembro,
        somaDezembro,
        somaTotalProjetado,
        somaDiferenca,
        somaTotalProjetadoPeriodo,
        somaOrcado
    ];

}

function somasTabelaSocietaria(valoresTabela) {
    let somaJaneiro = 0;
    let somaFevereiro = 0;
    let somaMarco = 0;
    let somaAbril = 0;
    let somaMaio = 0;
    let somaJunho = 0;
    let somaJulho = 0;
    let somaAgosto = 0;
    let somaSetembro = 0;
    let somaOutubro = 0;
    let somaNovembro = 0;
    let somaDezembro = 0;
    let somaDiferenca = 0;
    let somaTotalProjetado = 0;
    
    

    for (let i = 0; i < valoresTabela.length; i++) {
        somaJaneiro += valoresTabela[i][0];
        somaFevereiro += valoresTabela[i][1];
        somaMarco += valoresTabela[i][2];
        somaAbril += valoresTabela[i][3];
        somaMaio += valoresTabela[i][4];
        somaJunho += valoresTabela[i][5];
        somaJulho += valoresTabela[i][6];
        somaAgosto += valoresTabela[i][7];
        somaSetembro += valoresTabela[i][8];
        somaOutubro += valoresTabela[i][9];
        somaNovembro += valoresTabela[i][10];
        somaDezembro += valoresTabela[i][11];       
        somaDiferenca += valoresTabela[i][12];
        somaTotalProjetado += valoresTabela[i][13];
        
    }

    return [
        somaJaneiro,
        somaFevereiro,
        somaMarco,
        somaAbril,
        somaMaio,
        somaJunho,
        somaJulho,
        somaAgosto,
        somaSetembro,
        somaOutubro,
        somaNovembro,
        somaDezembro,
        somaDiferenca,
        somaTotalProjetado
    ];
}


