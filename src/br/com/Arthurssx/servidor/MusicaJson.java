package br.com.Arthurssx.servidor;

import br.com.Arthurssx.modelos.Musica;

// Música no formato que a página recebe
record MusicaJson(String id, String titulo, String artista, long duracao, String capaUrl,
                  String audioUrl, String link, boolean completa, boolean curtida) {

    MusicaJson(Musica musica, boolean curtida) {
        this(musica.id(), musica.titulo(), musica.artista(), musica.duracao(), musica.capaUrl(),
                musica.audioUrl(), musica.link(), musica.completa(), curtida);
    }
}
