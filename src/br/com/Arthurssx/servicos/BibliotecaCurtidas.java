package br.com.Arthurssx.servicos;

import br.com.Arthurssx.modelos.Musica;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Músicas curtidas, salvas em um arquivo JSON
public class BibliotecaCurtidas {
    private final Path arquivo;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private List<Musica> curtidas; // a mais recente vem primeiro

    public BibliotecaCurtidas(Path arquivo) {
        this.arquivo = arquivo;
        this.curtidas = carregar();
    }

    public synchronized List<Musica> listar() {
        return new ArrayList<>(curtidas);
    }

    // Devolve null se a música não estiver curtida
    public synchronized Musica buscarPorId(String id) {
        for (Musica musica : curtidas) {
            if (musica.id().equals(id)) {
                return musica;
            }
        }
        return null;
    }

    public synchronized void adicionar(Musica musica) {
        if (buscarPorId(musica.id()) != null) {
            return;
        }
        List<Musica> novaLista = new ArrayList<>(curtidas);
        novaLista.addFirst(musica);
        salvar(novaLista);
    }

    public synchronized void remover(String id) {
        List<Musica> novaLista = new ArrayList<>(curtidas);
        if (novaLista.removeIf(musica -> musica.id().equals(id))) {
            salvar(novaLista);
        }
    }

    // Grava em um arquivo temporário e depois troca
    private void salvar(List<Musica> novaLista) {
        Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
        try {
            Files.createDirectories(arquivo.toAbsolutePath().getParent());
            Files.writeString(temporario, gson.toJson(novaLista));
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível salvar as curtidas", e);
        }
        curtidas = novaLista;
    }

    private List<Musica> carregar() {
        if (Files.notExists(arquivo)) {
            return new ArrayList<>();
        }
        try {
            Musica[] salvas = gson.fromJson(Files.readString(arquivo), Musica[].class);
            return conferir(salvas);
        } catch (IOException | JsonParseException e) {
            guardarCorrompido();
            return new ArrayList<>();
        }
    }

    // Tira da lista só o que estiver incompleto
    private List<Musica> conferir(Musica[] salvas) {
        if (salvas == null) {
            throw new JsonParseException("Arquivo vazio");
        }
        List<Musica> validas = new ArrayList<>();
        for (Musica musica : salvas) {
            if (musica != null && musica.id() != null && musica.titulo() != null && musica.audioUrl() != null) {
                validas.add(musica);
            }
        }
        if (validas.size() < salvas.length) {
            guardarCorrompido();
            salvar(validas);
        }
        return validas;
    }

    // Guarda o arquivo com problema em vez de apagar
    private void guardarCorrompido() {
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss"));
        Path copia = arquivo.resolveSibling("curtidas-corrompido-" + data + ".json");
        try {
            Files.move(arquivo, copia);
            System.out.println("O arquivo de curtidas tinha problemas. Original guardado em " + copia);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível guardar a cópia das curtidas", e);
        }
    }
}
