package br.com.Arthurssx.servidor;

import br.com.Arthurssx.servicos.BibliotecaCurtidas;
import br.com.Arthurssx.servicos.Catalogo;
import br.com.Arthurssx.servicos.FonteException;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;

// Recebe as requisições do navegador
public class ServidorWeb {
    public static final int PORTA = 8080;

    // De onde a página pode carregar arquivos
    private static final String POLITICA_DE_CONTEUDO = "default-src 'self'; "
            + "img-src 'self' https:; "
            + "media-src https:; "
            + "style-src 'self' 'unsafe-inline'; "
            + "script-src 'self'";

    private final ApiMusicas api;
    private final ArquivosEstaticos arquivos;

    public ServidorWeb(Path pastaWeb, Catalogo catalogo, BibliotecaCurtidas biblioteca) {
        this.api = new ApiMusicas(catalogo, biblioteca);
        this.arquivos = new ArquivosEstaticos(pastaWeb);
    }

    public void iniciar() throws IOException {
        // 127.0.0.1: só este computador acessa
        HttpServer servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", PORTA), 0);
        servidor.createContext("/", this::atender);
        // Atende várias requisições ao mesmo tempo
        servidor.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        servidor.start();
    }

    // Toda requisição e todo erro passam por aqui
    private void atender(HttpExchange troca) {
        try (troca) {
            definirCabecalhos(troca.getResponseHeaders());
            try {
                encaminhar(troca);
            } catch (ErroHttpException e) {
                Resposta.erro(troca, e.getStatus(), e.getMessage());
            } catch (FonteException e) {
                System.out.println("Falha na busca: " + e.getMessage());
                Resposta.erro(troca, 502, "O serviço de músicas não respondeu agora. Tente de novo em instantes.");
            } catch (RuntimeException e) {
                e.printStackTrace();
                Resposta.erro(troca, 500, "Algo deu errado aqui no servidor.");
            }
        } catch (IOException e) {
            // O navegador desistiu da requisição
        }
    }

    private void encaminhar(HttpExchange troca) throws IOException {
        conferirHost(troca);
        String caminho = troca.getRequestURI().getPath();
        if (caminho.equals("/api") || caminho.startsWith("/api/")) {
            api.atender(troca);
        } else {
            arquivos.atender(troca);
        }
    }

    // Só aceita quem acessa pelo endereço do app
    private void conferirHost(HttpExchange troca) {
        String host = troca.getRequestHeaders().getFirst("Host");
        if (!("localhost:" + PORTA).equalsIgnoreCase(host) && !("127.0.0.1:" + PORTA).equals(host)) {
            throw new ErroHttpException(403, "Acesse pelo endereço http://localhost:" + PORTA + "/");
        }
    }

    private void definirCabecalhos(Headers cabecalhos) {
        cabecalhos.set("X-Content-Type-Options", "nosniff");
        cabecalhos.set("Content-Security-Policy", POLITICA_DE_CONTEUDO);
        cabecalhos.set("Cache-Control", "no-cache");
    }
}
