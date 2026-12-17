package br.com.Arthurssx.principal;

import br.com.Arthurssx.servicos.BibliotecaCurtidas;
import br.com.Arthurssx.servicos.Catalogo;
import br.com.Arthurssx.servidor.ServidorWeb;

import java.io.IOException;
import java.net.BindException;
import java.nio.file.Files;
import java.nio.file.Path;

// Liga o AudioVault
public class PrincipalWeb {
    public static void main(String[] args) throws IOException {
        // Funciona abrindo a pasta AudioVault ou a Projeto AudioVault
        Path projeto = Path.of("");
        if (!Files.isDirectory(projeto.resolve("web"))) {
            projeto = Path.of("Projeto AudioVault");
        }

        Path pastaWeb = projeto.resolve("web");
        if (!Files.isDirectory(pastaWeb)) {
            System.out.println("Não encontrei a pasta web em " + Path.of("").toAbsolutePath());
            return;
        }

        Catalogo catalogo = new Catalogo();
        BibliotecaCurtidas biblioteca = new BibliotecaCurtidas(projeto.resolve("dados/curtidas.json"));
        ServidorWeb servidor = new ServidorWeb(pastaWeb, catalogo, biblioteca);

        try {
            servidor.iniciar();
            System.out.println("AudioVault no ar em http://localhost:" + ServidorWeb.PORTA + "/");
            System.out.println("Para encerrar, pare a execução ou aperte Ctrl+C.");
        } catch (BindException e) {
            System.out.println("A porta " + ServidorWeb.PORTA + " já está ocupada.");
            System.out.println("Feche o outro programa (ou outro AudioVault aberto) e tente de novo.");
        }
    }
}
