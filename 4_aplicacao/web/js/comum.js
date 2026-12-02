async function buscar(url) {
    const resposta = await fetch(url);
    if (!resposta.ok) {
        alert(await resposta.text());
        return [];
    }
    return await resposta.json();
}

async function enviar(url, dados) {
    const resposta = await fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams(dados)
    });
    if (resposta.ok) {
        return "";
    }
    return await resposta.text();
}

function montarTabela(idTabela, lista, colunas) {
    const tabela = document.getElementById(idTabela);
    let html = "<tr>";
    for (const coluna of colunas) {
        html += "<th>" + coluna.titulo + "</th>";
    }
    html += "</tr>";

    if (lista.length == 0) {
        html += "<tr><td colspan='" + colunas.length + "'>Nenhum registro encontrado.</td></tr>";
    }

    for (const item of lista) {
        html += "<tr>";
        for (const coluna of colunas) {
            let valor = item[coluna.campo];
            if (valor == null) {
                valor = "-";
            } else if (coluna.formato) {
                valor = coluna.formato(valor);
            }
            html += "<td>" + valor + "</td>";
        }
        html += "</tr>";
    }
    tabela.innerHTML = html;
}

function preencherSelect(idSelect, lista, campoValor, campoTexto) {
    const select = document.getElementById(idSelect);
    select.innerHTML = "<option value=''>Selecione...</option>";
    for (const item of lista) {
        select.innerHTML += "<option value='" + item[campoValor] + "'>" + campoTexto(item) + "</option>";
    }
}

function formatarData(data) {
    if (data == null) {
        return "-";
    }
    const partes = data.substring(0, 10).split("-");
    return partes[2] + "/" + partes[1] + "/" + partes[0] + data.substring(10);
}

function formatarDinheiro(valor) {
    return "R$ " + Number(valor).toFixed(2).replace(".", ",");
}
