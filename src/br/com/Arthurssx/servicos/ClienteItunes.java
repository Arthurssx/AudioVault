package br.com.Arthurssx.servicos;

import br.com.Arthurssx.modelos.Musica;

import java.util.ArrayList;
import java.util.List;

// Prévias de 30 segundos de músicas famosas
public class ClienteItunes implements FonteDeMusicas {
    private static final String ENDERECO = "https://itunes.apple.com";

    private final ConsultaJson consulta = new ConsultaJson();

    // Formato do JSON da iTunes
    private record Resposta(List<Faixa> results) {
    }

    private record Faixa(long trackId, String kind, String trackName, String artistName, long trackTimeMillis,
                         String artworkUrl100, String previewUrl, String trackViewUrl) {
    }

    @Override
    public List<Musica> buscar(String termo) {
        return consultar("/search?term=" + ConsultaJson.codificar(termo)
                + "&media=music&entity=song&limit=25&country=BR");
    }

    @Override
    public Musica buscarPorId(String id) {
        List<Musica> encontradas = consultar("/lookup?id=" + id + "&country=BR");
        return encontradas.isEmpty() ? null : encontradas.getFirst();
    }

    private List<Musica> consultar(String caminho) {
        Resposta resposta = consulta.buscar(ENDERECO + caminho, Resposta.class);
        if (resposta == null || resposta.results() == null) {
            throw new FonteException("A iTunes respondeu sem resultados");
        }
        List<Musica> musicas = new ArrayList<>();
        for (Faixa faixa : resposta.results()) {
            if (podeTocar(faixa)) {
                musicas.add(converter(faixa));
            }
        }
        return musicas;
    }

    private boolean podeTocar(Faixa faixa) {
        return faixa != null && "song".equals(faixa.kind())
                && faixa.trackName() != null && faixa.previewUrl() != null;
    }

    private Musica converter(Faixa faixa) {
        // Troca a capa pequena pela grande
        String capa = faixa.artworkUrl100() == null ? null : faixa.artworkUrl100().replace("100x100bb", "600x600bb");
        return new Musica("itunes-" + faixa.trackId(), faixa.trackName(), faixa.artistName(),
                faixa.trackTimeMillis() / 1000, capa, faixa.previewUrl(), faixa.trackViewUrl(), false);
    }
}
