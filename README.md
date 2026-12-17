# AudioVault

![Tela do AudioVault tocando Exagerado, do Cazuza](print.webp)

Uma vitrola no navegador. Você busca uma música, ela vai para o disco, o braço desce e o som começa.

O projeto nasceu como um desafio do curso de Java da Alura: uma simulação no console com músicas e podcasts para treinar herança e polimorfismo. Depois eu quis transformar em algo que desse para usar de verdade, e ele virou este app web com back-end em Java.

## O que dá para fazer

- Buscar músicas e artistas, ou usar os filtros prontos (Lo-fi, Rock, Eletrônica, Jazz e MPB).
- Ouvir **músicas completas** de artistas independentes, pela Audius.
- Ouvir **prévias de 30 segundos** de músicas famosas, pela iTunes.
- Tocar, pausar, avançar, voltar, arrastar a barra de progresso e mudar o volume.
- Curtir músicas. As curtidas ficam salvas e continuam lá quando o app abre de novo.
- Escolher entre quatro temas de cores: Synthwave, Maré, Jazz e Clube de jazz.
- Usar no computador ou no celular.

## Tecnologias

- **Java 25**, com o servidor HTTP e o `HttpClient` que já vêm no JDK
- **Gson**, para ler e escrever JSON
- **HTML, CSS e JavaScript** puros na página

Não usei framework de propósito: queria entender o que acontece em cada requisição antes de estudar Spring.

## Como funciona

```
Navegador  ──►  Servidor Java (localhost:8080)  ──►  Audius / iTunes
   ▲                    │
   └── página e JSON ◄──┘── curtidas salvas em dados/curtidas.json
```

1. O Java entrega a página para o navegador.
2. Quando você busca algo, a página pede as músicas para o Java.
3. O Java consulta a Audius ou a iTunes, transforma a resposta em objetos `Musica` e devolve um JSON.
4. O áudio toca direto dos servidores da Audius e da Apple. Nenhuma música fica guardada no projeto.

As duas fontes implementam a mesma interface, `FonteDeMusicas`. Para o resto do código tanto faz de onde a música vem, e uma fonte nova seria só mais uma classe.

## Como executar

Precisa do **JDK 25** e de internet.

**No IntelliJ:** abra a pasta do projeto, execute a classe `PrincipalWeb` e acesse http://localhost:8080.

**No PowerShell**, dentro da pasta do projeto:

```powershell
javac -encoding UTF-8 -cp "lib/gson-2.15.0.jar" -sourcepath src -d out/web src/br/com/Arthurssx/principal/PrincipalWeb.java
java -cp "out/web;lib/gson-2.15.0.jar" br.com.Arthurssx.principal.PrincipalWeb
```

Para encerrar, pare a execução no IntelliJ ou aperte `Ctrl+C`.

Abrir o `index.html` direto ou pelo Live Server não funciona: quem busca as músicas é o Java.

## Estrutura

```
src/br/com/Arthurssx/
  modelos/      Musica
  servicos/     FonteDeMusicas, ClienteAudius, ClienteItunes, Catalogo e BibliotecaCurtidas
  servidor/     rotas da API e entrega dos arquivos da página
  principal/    PrincipalWeb, que liga o app
web/
  css/          estilos e temas de cores
  js/           busca, player, lista e temas
  imagens/      ícones e selos dos discos
  fontes/       Anton e Manrope
lib/            Gson
dados/          curtidas salvas (criada pelo app, fora do Git)
```

## Rotas da API

| Método | Rota | O que faz |
|---|---|---|
| GET | `/api/musicas?fonte=audius&busca=jazz` | Busca músicas (`audius` ou `itunes`) |
| GET | `/api/curtidas` | Lista as curtidas |
| PUT | `/api/curtidas/{id}` | Curte uma música |
| DELETE | `/api/curtidas/{id}` | Tira a curtida |

## O que pratiquei

- Orientação a objetos com interface, records e polimorfismo
- Consumo de APIs com `HttpClient` e conversão de JSON com Gson
- Um servidor HTTP feito à mão, com rotas, códigos de status e tratamento de erros
- Leitura e escrita de arquivos para guardar as curtidas
- HTML, CSS e JavaScript sem framework, com layout para computador e celular

## Próximos passos

- Playlists
- Tocar músicas que estão salvas no computador
- Refazer o back-end com Spring Boot quando chegar nessa parte do curso

## Créditos

- Músicas completas: [API da Audius](https://docs.audius.org)
- Prévias: [iTunes Search API](https://performance-partners.apple.com/search-api)
- [Gson](https://github.com/google/gson), sob licença Apache 2.0
- Fontes [Anton](https://fonts.google.com/specimen/Anton) e [Manrope](https://fonts.google.com/specimen/Manrope), sob licença OFL (os arquivos estão em `web/fontes`)
