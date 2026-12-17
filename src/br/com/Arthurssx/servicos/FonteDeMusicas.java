package br.com.Arthurssx.servicos;

import br.com.Arthurssx.modelos.Musica;

import java.util.List;

// Todo site de onde o app pega músicas
public interface FonteDeMusicas {
    List<Musica> buscar(String termo);

    // Devolve null se a música não existir
    Musica buscarPorId(String id);
}
