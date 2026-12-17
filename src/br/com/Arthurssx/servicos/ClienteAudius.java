package br.com.Arthurssx.servicos;

import br.com.Arthurssx.modelos.Musica;
import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

// Músicas completas de artistas independentes
public class ClienteAudius implements FonteDeMusicas {
    private static final String ENDERECO = "https://api.audius.co/v1/tracks/";
    private static final String APP = "app_name=AudioVault";

    private final ConsultaJson consulta = new ConsultaJson();

    // Formato do JSON da Audius
    private record RespostaBusca(List<Faixa> data) {
    }

    private record RespostaFaixa(Faixa data) {
    }

    private record Faixa(String id, String title, long duration, String permalink, Artista user, Capas artwork,
                         @SerializedName("is_streamable") boolean liberada,
                         @SerializedName("is_stream_gated") boolean bloqueada) {
    }

    private record Artista(String name) {
    }

    private record Capas(@SerializedName("480x480") String media) {
    }

    @Override
    public List<Musica> buscar(String termo) {
        RespostaBusca resposta = consulta.buscar(
                ENDERECO + "search?query=" + ConsultaJson.codificar(termo) + "&limit=25&" + APP, RespostaBusca.class);
        if (resposta == null || resposta.data() == null) {
            throw new FonteException("A Audius respondeu sem resultados");
        }
        List<Musica> musicas = new ArrayList<>();
        for (Faixa faixa : resposta.data()) {
            if (podeTocar(faixa)) {
                musicas.add(converter(faixa));
            }
        }
        return musicas;
    }

    @Override
    public Musica buscarPorId(String id) {
        RespostaFaixa resposta = consulta.buscar(ENDERECO + id + "?" + APP, RespostaFaixa.class);
        if (resposta == null || !podeTocar(resposta.data())) {
            return null;
        }
        return converter(resposta.data());
    }

    private boolean podeTocar(Faixa faixa) {
        return faixa != null && faixa.id() != null && faixa.title() != null
                && faixa.liberada() && !faixa.bloqueada();
    }

    private Musica converter(Faixa faixa) {
        String artista = faixa.user() == null ? "" : faixa.user().name();
        String capa = faixa.artwork() == null ? null : faixa.artwork().media();
        String audio = ENDERECO + faixa.id() + "/stream?" + APP;
        return new Musica("audius-" + faixa.id(), faixa.title().strip(), artista, faixa.duration(),
                capa, audio, "https://audius.co" + faixa.permalink(), true);
    }
}
