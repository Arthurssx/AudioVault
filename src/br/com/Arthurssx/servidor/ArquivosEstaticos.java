package br.com.Arthurssx.servidor;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;

// Entrega o HTML, o CSS, o JavaScript e as imagens
class ArquivosEstaticos {
    private final Path raiz;

    ArquivosEstaticos(Path pasta) {
        this.raiz = pasta.toAbsolutePath().normalize();
    }

    void atender(HttpExchange troca) throws IOException {
        String metodo = troca.getRequestMethod();
        if (!metodo.equals("GET") && !metodo.equals("HEAD")) {
            throw Resposta.metodoErrado(troca, "GET, HEAD");
        }
        Path arquivo = localizar(troca.getRequestURI().getPath());
        Resposta.enviar(troca, 200, tipoDoArquivo(arquivo), ler(arquivo));
    }

    private Path localizar(String caminho) {
        String nome = caminho.equals("/") ? "index.html" : caminho.substring(1);
        try {
            Path arquivo = raiz.resolve(nome).normalize();
            // Não deixa sair da pasta web
            if (arquivo.startsWith(raiz) && Files.isRegularFile(arquivo)) {
                return arquivo;
            }
        } catch (InvalidPathException e) {
            // Nome inválido: responde 404
        }
        throw new ErroHttpException(404, "Esse endereço não existe.");
    }

    private byte[] ler(Path arquivo) {
        try {
            return Files.readAllBytes(arquivo);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String tipoDoArquivo(Path arquivo) {
        String nome = arquivo.getFileName().toString().toLowerCase(Locale.ROOT);
        String extensao = nome.substring(nome.lastIndexOf('.') + 1);
        return switch (extensao) {
            case "html" -> "text/html; charset=utf-8";
            case "css" -> "text/css; charset=utf-8";
            case "js" -> "text/javascript; charset=utf-8";
            case "txt" -> "text/plain; charset=utf-8";
            case "svg" -> "image/svg+xml; charset=utf-8";
            case "ttf" -> "font/ttf";
            default -> "application/octet-stream";
        };
    }
}
