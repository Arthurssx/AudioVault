package br.com.Arthurssx.servidor;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

// Monta as respostas do servidor
class Resposta {
    private static final Gson GSON = new Gson();

    static void json(HttpExchange troca, int status, Object conteudo) throws IOException {
        byte[] corpo = GSON.toJson(conteudo).getBytes(StandardCharsets.UTF_8);
        enviar(troca, status, "application/json; charset=utf-8", corpo);
    }

    static void erro(HttpExchange troca, int status, String mensagem) throws IOException {
        json(troca, status, Map.of("erro", mensagem));
    }

    static void semConteudo(HttpExchange troca) throws IOException {
        troca.sendResponseHeaders(204, -1);
    }

    static void enviar(HttpExchange troca, int status, String tipo, byte[] corpo) throws IOException {
        troca.getResponseHeaders().set("Content-Type", tipo);
        // -1 quer dizer "sem corpo"
        if (troca.getRequestMethod().equals("HEAD")) {
            troca.getResponseHeaders().set("Content-Length", String.valueOf(corpo.length));
            troca.sendResponseHeaders(status, -1);
        } else if (corpo.length == 0) {
            troca.sendResponseHeaders(status, -1);
        } else {
            troca.sendResponseHeaders(status, corpo.length);
            troca.getResponseBody().write(corpo);
        }
    }

    static ErroHttpException metodoErrado(HttpExchange troca, String permitidos) {
        troca.getResponseHeaders().set("Allow", permitidos);
        return new ErroHttpException(405, "Esse método não é aceito aqui.");
    }
}
