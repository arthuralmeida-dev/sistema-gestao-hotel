import com.sun.net.httpserver.HttpExchange;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class Util {

    // transforma o resultado de um SELECT em uma lista JSON
    public static String paraJson(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int colunas = meta.getColumnCount();
        StringBuilder json = new StringBuilder("[");
        boolean primeiro = true;

        while (rs.next()) {
            if (!primeiro) {
                json.append(",");
            }
            primeiro = false;
            json.append("{");
            for (int i = 1; i <= colunas; i++) {
                String nome = meta.getColumnLabel(i);
                String valor = rs.getString(i);
                json.append("\"").append(nome).append("\":");
                if (valor == null) {
                    json.append("null");
                } else {
                    json.append("\"").append(valor.replace("\\", "\\\\").replace("\"", "\\\"")).append("\"");
                }
                if (i < colunas) {
                    json.append(",");
                }
            }
            json.append("}");
        }
        json.append("]");
        return json.toString();
    }

    // le os campos enviados pelo formulario (nome=valor&nome2=valor2)
    public static Map<String, String> lerFormulario(HttpExchange troca) throws IOException {
        String corpo = new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return separarParametros(corpo);
    }

    // le os parametros da URL (?id=1)
    public static Map<String, String> lerParametros(HttpExchange troca) {
        return separarParametros(troca.getRequestURI().getRawQuery());
    }

    private static Map<String, String> separarParametros(String texto) {
        Map<String, String> dados = new HashMap<>();
        if (texto == null || texto.isEmpty()) {
            return dados;
        }
        for (String par : texto.split("&")) {
            String[] partes = par.split("=", 2);
            String nome = URLDecoder.decode(partes[0], StandardCharsets.UTF_8);
            String valor = partes.length > 1 ? URLDecoder.decode(partes[1], StandardCharsets.UTF_8) : "";
            dados.put(nome, valor);
        }
        return dados;
    }

    public static void enviar(HttpExchange troca, int status, String texto, String tipo) throws IOException {
        byte[] bytes = texto.getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().set("Content-Type", tipo + "; charset=UTF-8");
        troca.sendResponseHeaders(status, bytes.length);
        OutputStream saida = troca.getResponseBody();
        saida.write(bytes);
        saida.close();
    }

    public static void enviarJson(HttpExchange troca, String json) throws IOException {
        enviar(troca, 200, json, "application/json");
    }

    public static void enviarErro(HttpExchange troca, String mensagem) throws IOException {
        enviar(troca, 400, mensagem, "text/plain");
    }

    public static void enviarArquivo(HttpExchange troca, String caminho) throws IOException {
        File arquivo = new File("web" + caminho);
        if (caminho.contains("..") || !arquivo.isFile()) {
            enviar(troca, 404, "Pagina nao encontrada", "text/plain");
            return;
        }
        byte[] bytes = Files.readAllBytes(arquivo.toPath());

        String tipo = "text/html";
        if (caminho.endsWith(".css")) {
            tipo = "text/css";
        } else if (caminho.endsWith(".js")) {
            tipo = "application/javascript";
        }
        troca.getResponseHeaders().set("Content-Type", tipo + "; charset=UTF-8");
        troca.sendResponseHeaders(200, bytes.length);
        OutputStream saida = troca.getResponseBody();
        saida.write(bytes);
        saida.close();
    }
}
