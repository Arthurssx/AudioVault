package br.com.Arthurssx.modelos;

// Uma música da lista
public record Musica(String id, String titulo, String artista, long duracao,
                     String capaUrl, String audioUrl, String link, boolean completa) {
}
