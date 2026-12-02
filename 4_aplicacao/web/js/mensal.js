async function pesquisar() {
    const mes = document.getElementById("mes").value;
    const ano = document.getElementById("ano").value;
    const lista = await buscar("/api/mensal?mes=" + mes + "&ano=" + ano);

    document.getElementById("quantidade").textContent = "Total de check-ins no período: " + lista.length;
    montarTabela("tabelaMensal", lista, [
        { campo: "id_hospedagem", titulo: "Nº" },
        { campo: "hospede", titulo: "Hóspede" },
        { campo: "quarto", titulo: "Quarto" },
        { campo: "data_checkin", titulo: "Check-in", formato: formatarData },
        { campo: "data_checkout", titulo: "Check-out", formato: formatarData },
        { campo: "recepcionista", titulo: "Recepcionista" }
    ]);
}

document.getElementById("formMes").addEventListener("submit", function (evento) {
    evento.preventDefault();
    pesquisar();
});

const hoje = new Date();
document.getElementById("mes").value = hoje.getMonth() + 1;
document.getElementById("ano").value = hoje.getFullYear();
pesquisar();
