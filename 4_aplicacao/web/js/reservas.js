async function carregarListas() {
    const hospedes = await buscar("/api/hospedes");
    preencherSelect("selectHospede", hospedes, "id_hospede", h => h.nome + " - " + h.cpf);

    const quartos = await buscar("/api/quartos");
    preencherSelect("selectQuarto", quartos, "id_quarto",
        q => q.numero + " - " + q.categoria + " (" + formatarDinheiro(q.valor_diaria) + ")");

    const recepcionistas = await buscar("/api/recepcionistas");
    preencherSelect("selectRecepcionista", recepcionistas, "id_recepcionista", r => r.nome);
    preencherSelect("selectRecepcionistaCheckin", recepcionistas, "id_recepcionista", r => r.nome);
}

async function carregarAguardando() {
    const reservas = await buscar("/api/reservas-checkin");
    preencherSelect("selectReserva", reservas, "id_reserva",
        r => "Nº " + r.id_reserva + " - " + r.hospede + " - Quarto " + r.quarto);

    montarTabela("tabelaAguardando", reservas, [
        { campo: "id_reserva", titulo: "Nº" },
        { campo: "hospede", titulo: "Hóspede" },
        { campo: "quarto", titulo: "Quarto" },
        { campo: "data_entrada", titulo: "Entrada", formato: formatarData },
        { campo: "data_saida", titulo: "Saída", formato: formatarData }
    ]);
}

document.getElementById("formReserva").addEventListener("submit", async function (evento) {
    evento.preventDefault();
    const erro = await enviar("/api/reserva/nova", new FormData(this));
    const mensagem = document.getElementById("mensagemReserva");
    if (erro == "") {
        mensagem.textContent = "Reserva realizada com sucesso!";
        this.reset();
        carregarAguardando();
    } else {
        mensagem.textContent = erro;
    }
});

document.getElementById("formCheckin").addEventListener("submit", async function (evento) {
    evento.preventDefault();
    const erro = await enviar("/api/checkin", new FormData(this));
    const mensagem = document.getElementById("mensagemCheckin");
    if (erro == "") {
        mensagem.textContent = "Check-in realizado com sucesso!";
        this.reset();
        carregarAguardando();
    } else {
        mensagem.textContent = erro;
    }
});

carregarListas();
carregarAguardando();
