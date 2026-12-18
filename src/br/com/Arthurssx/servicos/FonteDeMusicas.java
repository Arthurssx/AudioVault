package br.com.Arthurssx.servicos;

import br.com.Arthurssx.modelos.Musica;

import java.util.List;

// Lugar de onde vêm as músicas
public interface FonteDeMusicas {
    List<Musica> buscar(String termo);

    Musica buscarPorId(String id);
}
