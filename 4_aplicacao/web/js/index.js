async function carregarReservas() {
    const reservas = await buscar("/api/reservas-futuras");
    for (const r of reservas) {
        r.acao = "<button class='botao-vermelho' onclick='cancelar(" + r.id_reserva + ")'>Cancelar</button>";
    }
    montarTabela("tabelaReservas", reservas, [
        { campo: "id_reserva", titulo: "Nº" },
        { campo: "hospede", titulo: "Hóspede" },
        { campo: "quarto", titulo: "Quarto" },
        { campo: "categoria", titulo: "Categoria" },
        { campo: "data_entrada", titulo: "Entrada", formato: formatarData },
        { campo: "data_saida", titulo: "Saída", formato: formatarData },
        { campo: "acao", titulo: "" }
    ]);
}

async function carregarOcupados() {
    const ocupados = await buscar("/api/ocupados");
    montarTabela("tabelaOcupados", ocupados, [
        { campo: "quarto", titulo: "Quarto" },
        { campo: "categoria", titulo: "Categoria" },
        { campo: "hospede", titulo: "Hóspede" },
        { campo: "data_checkin", titulo: "Check-in", formato: formatarData },
        { campo: "saida_prevista", titulo: "Saída prevista", formato: formatarData }
    ]);
}

async function cancelar(id) {
    if (!confirm("Deseja cancelar a reserva " + id + "?")) {
        return;
    }
    const erro = await enviar("/api/reserva/cancelar", { id_reserva: id });
    if (erro != "") {
        alert(erro);
    }
    carregarReservas();
}

carregarReservas();
carregarOcupados();
