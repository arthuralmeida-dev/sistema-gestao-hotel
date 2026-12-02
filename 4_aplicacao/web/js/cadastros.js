async function carregarHospedes() {
    const hospedes = await buscar("/api/hospedes");
    montarTabela("tabelaHospedes", hospedes, [
        { campo: "id_hospede", titulo: "Código" },
        { campo: "nome", titulo: "Nome" },
        { campo: "cpf", titulo: "CPF" },
        { campo: "telefone", titulo: "Telefone" },
        { campo: "email", titulo: "E-mail" },
        { campo: "data_nascimento", titulo: "Nascimento", formato: formatarData }
    ]);
}

async function carregarRecepcionistas() {
    const recepcionistas = await buscar("/api/recepcionistas");
    montarTabela("tabelaRecepcionistas", recepcionistas, [
        { campo: "id_recepcionista", titulo: "Código" },
        { campo: "nome", titulo: "Nome" },
        { campo: "cpf", titulo: "CPF" },
        { campo: "telefone", titulo: "Telefone" },
        { campo: "turno", titulo: "Turno" }
    ]);
}

async function carregarCategorias() {
    const categorias = await buscar("/api/categorias");
    montarTabela("tabelaCategorias", categorias, [
        { campo: "nome", titulo: "Categoria" },
        { campo: "descricao", titulo: "Descrição" },
        { campo: "capacidade", titulo: "Capacidade" },
        { campo: "valor_diaria", titulo: "Valor da diária", formato: formatarDinheiro },
        { campo: "qtd_quartos", titulo: "Qtd. de quartos" }
    ]);
}

document.getElementById("formHospede").addEventListener("submit", async function (evento) {
    evento.preventDefault();
    const dados = new FormData(this);
    const erro = await enviar("/api/hospede/novo", dados);
    const mensagem = document.getElementById("mensagemHospede");
    if (erro == "") {
        mensagem.textContent = "Hóspede cadastrado com sucesso!";
        this.reset();
        carregarHospedes();
    } else {
        mensagem.textContent = erro;
    }
});

carregarHospedes();
carregarRecepcionistas();
carregarCategorias();
