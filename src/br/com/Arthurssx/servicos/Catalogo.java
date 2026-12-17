package br.com.Arthurssx.servicos;

import br.com.Arthurssx.modelos.Musica;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

// Escolhe a fonte e guarda as últimas buscas
public class Catalogo {
    private static final int LIMITE_DE_BUSCAS = 50;

    // Músicas que não aparecem nas buscas
    private static final Set<String> ESCONDIDAS = Set.of(
            "itunes-1443845526"); // Mas, Que Nada! - Jorge Ben Jor

    private final Map<String, FonteDeMusicas> fontes = Map.of(
            "audius", new ClienteAudius(),
            "itunes", new ClienteItunes());
    private final LinkedHashMap<String, List<Musica>> buscas = new LinkedHashMap<>();

    public boolean temFonte(String nome) {
        return fontes.containsKey(nome);
    }

    public List<Musica> buscar(String fonte, String termo) {
        String chave = fonte + ":" + termo.toLowerCase(Locale.ROOT);
        synchronized (buscas) {
            if (buscas.containsKey(chave)) {
                return buscas.get(chave);
            }
        }
        List<Musica> musicas = new ArrayList<>(fontes.get(fonte).buscar(termo));
        musicas.removeIf(musica -> ESCONDIDAS.contains(musica.id()));
        if (!musicas.isEmpty()) {
            guardar(chave, musicas);
        }
        return musicas;
    }

    // O id tem o nome da fonte na frente, como "audius-YmJWK"
    public Musica buscarPorId(String id) {
        synchronized (buscas) {
            for (List<Musica> musicas : buscas.values()) {
                for (Musica musica : musicas) {
                    if (musica.id().equals(id)) {
                        return musica;
                    }
                }
            }
        }
        String[] partes = id.split("-");
        return fontes.get(partes[0]).buscarPorId(partes[1]);
    }

    private void guardar(String chave, List<Musica> musicas) {
        synchronized (buscas) {
            buscas.put(chave, musicas);
            if (buscas.size() > LIMITE_DE_BUSCAS) {
                buscas.pollFirstEntry();
            }
        }
    }
}
