package br.com.Arthurssx.servidor;

import br.com.Arthurssx.modelos.Musica;
import br.com.Arthurssx.servicos.BibliotecaCurtidas;
import br.com.Arthurssx.servicos.Catalogo;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Rotas que a página usa: buscar e curtir
class ApiMusicas {
    private static final String CAMINHO_CURTIDA = "/api/curtidas/";
    private static final int TAMANHO_MAXIMO_DA_BUSCA = 100;

    private final Catalogo catalogo;
    private final BibliotecaCurtidas biblioteca;

    ApiMusicas(Catalogo catalogo, BibliotecaCurtidas biblioteca) {
        this.catalogo = catalogo;
        this.biblioteca = biblioteca;
    }

    void atender(HttpExchange troca) throws IOException {
        String caminho = troca.getRequestURI().getPath();
        if (caminho.equals("/api/musicas")) {
            exigirGet(troca);
            listar(troca, catalogo.buscar(lerFonte(troca), lerBusca(troca)));
        } else if (caminho.equals("/api/curtidas")) {
            exigirGet(troca);
            listar(troca, biblioteca.listar());
        } else if (caminho.startsWith(CAMINHO_CURTIDA)) {
            atenderCurtida(troca, caminho.substring(CAMINHO_CURTIDA.length()));
        } else {
            throw new ErroHttpException(404, "Esse endereço não existe.");
        }
    }

    private void atenderCurtida(HttpExchange troca, String textoId) throws IOException {
        switch (troca.getRequestMethod()) {
            case "PUT" -> Resposta.json(troca, 200, new MusicaJson(curtir(lerId(textoId)), true));
            case "DELETE" -> {
                biblioteca.remover(lerId(textoId));
                Resposta.semConteudo(troca);
            }
            default -> throw Resposta.metodoErrado(troca, "PUT, DELETE");
        }
    }

    private Musica curtir(String id) {
        Musica musica = biblioteca.buscarPorId(id);
        if (musica == null) {
            musica = catalogo.buscarPorId(id);
            if (musica == null) {
                throw new ErroHttpException(404, "Não encontrei essa música.");
            }
            biblioteca.adicionar(musica);
        }
        return musica;
    }

    private void listar(HttpExchange troca, List<Musica> musicas) throws IOException {
        List<MusicaJson> lista = new ArrayList<>();
        for (Musica musica : musicas) {
            boolean curtida = biblioteca.buscarPorId(musica.id()) != null;
            lista.add(new MusicaJson(musica, curtida));
        }
        Resposta.json(troca, 200, Map.of("musicas", lista));
    }

    private void exigirGet(HttpExchange troca) {
        if (!troca.getRequestMethod().equals("GET")) {
            throw Resposta.metodoErrado(troca, "GET");
        }
    }

    private String lerFonte(HttpExchange troca) {
        String fonte = lerParametro(troca, "fonte");
        if (!catalogo.temFonte(fonte)) {
            throw new ErroHttpException(400, "Essa fonte de músicas não existe.");
        }
        return fonte;
    }

    private String lerBusca(HttpExchange troca) {
        String busca = lerParametro(troca, "busca").strip();
        if (busca.isEmpty()) {
            throw new ErroHttpException(400, "Digite o nome de uma música ou artista.");
        }
        if (busca.length() > TAMANHO_MAXIMO_DA_BUSCA) {
            throw new ErroHttpException(400, "A busca pode ter no máximo " + TAMANHO_MAXIMO_DA_BUSCA + " letras.");
        }
        return busca;
    }

    // Pega um valor depois do "?" do endereço
    private String lerParametro(HttpExchange troca, String nome) {
        String parametros = troca.getRequestURI().getRawQuery();
        if (parametros != null) {
            for (String parametro : parametros.split("&")) {
                if (parametro.startsWith(nome + "=")) {
                    return URLDecoder.decode(parametro.substring(nome.length() + 1), StandardCharsets.UTF_8);
                }
            }
        }
        return "";
    }

    private String lerId(String texto) {
        if (!texto.matches("(audius|itunes)-[A-Za-z0-9]{1,20}")) {
            throw new ErroHttpException(400, "O código da música é inválido.");
        }
        return texto;
    }
}
