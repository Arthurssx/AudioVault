package br.com.Arthurssx.servicos;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

// Faz a requisição e transforma o JSON em objeto
class ConsultaJson {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private final Gson gson = new Gson();

    // Devolve null se a fonte disser que não encontrou
    <T> T buscar(String endereco, Class<T> tipo) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(endereco))
                .timeout(Duration.ofSeconds(10))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 400 || response.statusCode() == 404) {
                return null;
            }
            if (response.statusCode() != 200) {
                throw new FonteException("Resposta com status " + response.statusCode());
            }
            return gson.fromJson(response.body(), tipo);
        } catch (IOException e) {
            throw new FonteException("Sem conexão com a fonte", e);
        } catch (JsonParseException e) {
            throw new FonteException("Resposta com JSON inválido", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FonteException("Consulta interrompida", e);
        }
    }

    static String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }
}
