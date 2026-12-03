import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.Map;

public class Servidor {

    private static HospedeDAO hospedeDAO = new HospedeDAO();
    private static ListaDAO listaDAO = new ListaDAO();
    private static ReservaDAO reservaDAO = new ReservaDAO();
    private static HospedagemDAO hospedagemDAO = new HospedagemDAO();
    private static ConsumoDAO consumoDAO = new ConsumoDAO();

    public static void main(String[] args) throws Exception {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(8080), 0);
        servidor.createContext("/", Servidor::paginas);
        servidor.createContext("/api/", Servidor::api);
        servidor.start();

        System.out.println("=========================================");
        System.out.println(" Servidor iniciado!");
        System.out.println(" Abra no navegador: http://localhost:8080");
        System.out.println("=========================================");

        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(new URI("http://localhost:8080"));
        }
    }

    private static void paginas(HttpExchange troca) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        if (caminho.equals("/")) {
            caminho = "/index.html";
        }
        Util.enviarArquivo(troca, caminho);
    }

    private static void api(HttpExchange troca) throws IOException {
        String rota = troca.getRequestURI().getPath();
        Map<String, String> url = Util.lerParametros(troca);
        Map<String, String> form = Util.lerFormulario(troca);

        try {
            switch (rota) {
                case "/api/reservas-futuras":
                    Util.enviarJson(troca, reservaDAO.listarFuturas());
                    break;
                case "/api/ocupados":
                    Util.enviarJson(troca, hospedagemDAO.listarOcupados());
                    break;
                case "/api/hospedes":
                    Util.enviarJson(troca, hospedeDAO.listar());
                    break;
                case "/api/recepcionistas":
                    Util.enviarJson(troca, listaDAO.listarRecepcionistas());
                    break;
                case "/api/categorias":
                    Util.enviarJson(troca, listaDAO.listarCategorias());
                    break;
                case "/api/quartos":
                    Util.enviarJson(troca, listaDAO.listarQuartos());
                    break;
                case "/api/produtos":
                    Util.enviarJson(troca, listaDAO.listarProdutos());
                    break;
                case "/api/reservas-checkin":
                    Util.enviarJson(troca, reservaDAO.listarAguardandoCheckin());
                    break;
                case "/api/hospedagens":
                    Util.enviarJson(troca, hospedagemDAO.listarTodas());
                    break;
                case "/api/conta":
                    Util.enviarJson(troca, hospedagemDAO.buscarConta(Integer.parseInt(url.get("id"))));
                    break;
                case "/api/consumos":
                    Util.enviarJson(troca, consumoDAO.listarPorHospedagem(Integer.parseInt(url.get("id"))));
                    break;
                case "/api/mensal":
                    int mes = Integer.parseInt(url.get("mes"));
                    int ano = Integer.parseInt(url.get("ano"));
                    Util.enviarJson(troca, hospedagemDAO.listarPorMes(mes, ano));
                    break;

                case "/api/hospede/novo":
                    hospedeDAO.inserir(form.get("nome"), form.get("cpf"), form.get("telefone"),
                                       form.get("email"), form.get("data_nascimento"));
                    Util.enviarJson(troca, "{\"ok\":true}");
                    break;
                case "/api/reserva/nova":
                    reservaDAO.inserir(Integer.parseInt(form.get("id_hospede")),
                                       Integer.parseInt(form.get("id_quarto")),
                                       Integer.parseInt(form.get("id_recepcionista")),
                                       form.get("data_entrada"), form.get("data_saida"));
                    Util.enviarJson(troca, "{\"ok\":true}");
                    break;
                case "/api/reserva/cancelar":
                    reservaDAO.cancelar(Integer.parseInt(form.get("id_reserva")));
                    Util.enviarJson(troca, "{\"ok\":true}");
                    break;
                case "/api/checkin":
                    hospedagemDAO.fazerCheckin(Integer.parseInt(form.get("id_reserva")),
                                               Integer.parseInt(form.get("id_recepcionista")));
                    Util.enviarJson(troca, "{\"ok\":true}");
                    break;
                case "/api/consumo/novo":
                    consumoDAO.lancar(Integer.parseInt(form.get("id_hospedagem")),
                                      Integer.parseInt(form.get("id_produto")),
                                      Integer.parseInt(form.get("quantidade")));
                    Util.enviarJson(troca, "{\"ok\":true}");
                    break;
                case "/api/checkout":
                    hospedagemDAO.fazerCheckout(Integer.parseInt(form.get("id_hospedagem")),
                                                Integer.parseInt(form.get("id_recepcionista")));
                    Util.enviarJson(troca, "{\"ok\":true}");
                    break;
                default:
                    Util.enviar(troca, 404, "Rota nao encontrada", "text/plain");
            }
        } catch (Exception e) {
            Util.enviarErro(troca, "Erro: " + e.getMessage());
        }
    }
}
