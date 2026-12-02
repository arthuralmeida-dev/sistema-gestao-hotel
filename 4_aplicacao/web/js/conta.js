let hospedagemAtual = "";

async function carregarListas() {
    const hospedagens = await buscar("/api/hospedagens");
    preencherSelect("selectHospedagem", hospedagens, "id_hospedagem",
        h => "Nº " + h.id_hospedagem + " - " + h.hospede + " - Quarto " + h.quarto + " (" + h.situacao + ")");

    const produtos = await buscar("/api/produtos");
    preencherSelect("selectProduto", produtos, "id_produto",
        p => p.nome + " - " + formatarDinheiro(p.preco));

    const recepcionistas = await buscar("/api/recepcionistas");
    preencherSelect("selectRecepcionista", recepcionistas, "id_recepcionista", r => r.nome);
}

async function carregarConta() {
    if (hospedagemAtual == "") {
        document.getElementById("areaConta").hidden = true;
        return;
    }

    const lista = await buscar("/api/conta?id=" + hospedagemAtual);
    const conta = lista[0];

    document.getElementById("hospede").textContent = conta.hospede + " (CPF " + conta.cpf + ")";
    document.getElementById("quarto").textContent = conta.quarto + " - " + conta.categoria;
    document.getElementById("checkin").textContent = formatarData(conta.data_checkin);
    document.getElementById("checkout").textContent =
        conta.data_checkout == null ? "Hospedagem em andamento" : formatarData(conta.data_checkout);
    document.getElementById("diarias").textContent =
        conta.qtd_diarias + " x " + formatarDinheiro(conta.valor_diaria);

    const totalDiarias = Number(conta.total_diarias);
    const totalConsumos = Number(conta.total_consumos);
    document.getElementById("totalDiarias").textContent = formatarDinheiro(totalDiarias);
    document.getElementById("totalConsumos").textContent = formatarDinheiro(totalConsumos);
    document.getElementById("totalGeral").textContent = formatarDinheiro(totalDiarias + totalConsumos);

    const consumos = await buscar("/api/consumos?id=" + hospedagemAtual);
    montarTabela("tabelaConsumos", consumos, [
        { campo: "data_consumo", titulo: "Data", formato: formatarData },
        { campo: "produto", titulo: "Produto" },
        { campo: "quantidade", titulo: "Qtd." },
        { campo: "valor_unitario", titulo: "Valor unitário", formato: formatarDinheiro },
        { campo: "subtotal", titulo: "Subtotal", formato: formatarDinheiro }
    ]);

    const emAndamento = conta.data_checkout == null;
    document.getElementById("formConsumo").style.display = emAndamento ? "flex" : "none";
    document.getElementById("areaCheckout").style.display = emAndamento ? "block" : "none";
    document.getElementById("areaConta").hidden = false;
}

document.getElementById("selectHospedagem").addEventListener("change", function () {
    hospedagemAtual = this.value;
    document.getElementById("mensagemConsumo").textContent = "";
    document.getElementById("mensagemCheckout").textContent = "";
    carregarConta();
});

document.getElementById("formConsumo").addEventListener("submit", async function (evento) {
    evento.preventDefault();
    const dados = new FormData(this);
    dados.append("id_hospedagem", hospedagemAtual);
    const erro = await enviar("/api/consumo/novo", dados);
    const mensagem = document.getElementById("mensagemConsumo");
    if (erro == "") {
        mensagem.textContent = "Consumo lançado!";
        carregarConta();
    } else {
        mensagem.textContent = erro;
    }
});

document.getElementById("formCheckout").addEventListener("submit", async function (evento) {
    evento.preventDefault();
    const dados = new FormData(this);
    dados.append("id_hospedagem", hospedagemAtual);
    const erro = await enviar("/api/checkout", dados);
    const mensagem = document.getElementById("mensagemCheckout");
    if (erro == "") {
        alert("Check-out realizado com sucesso!");
        await carregarListas();
        document.getElementById("selectHospedagem").value = hospedagemAtual;
        carregarConta();
    } else {
        mensagem.textContent = erro;
    }
});

carregarListas();
