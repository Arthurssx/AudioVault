package br.com.Arthurssx.modelos;

// duracao em segundos; completa é false quando só existe a prévia
public record Musica(String id, String titulo, String artista, long duracao,
                     String capaUrl, String audioUrl, String link, boolean completa) {
}
