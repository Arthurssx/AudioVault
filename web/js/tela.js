// Tudo que aparece na tela

import { formatarTempo } from "./tempo.js";

const SEM_CAPA = "imagens/favicon.svg";
const LIMITE_TITULO = 38;
const TITULO_LONGO = 22;
// Final como "(Ao Vivo)" ou "[Remix]"
const COMPLEMENTO_NO_FIM = /(\s+[(\[][^()\[\]]*[)\]])+$/;

const corpo = document.body;
const vitrola = document.querySelector("#vitrola");
const capaDisco = document.querySelector("#capa-disco");
const tituloMusica = document.querySelector("#titulo-musica");
const artistaMusica = document.querySelector("#artista-musica");
const tituloPlayer = document.querySelector("#titulo-player");
const linkMusica = document.querySelector("#link-musica");
const botaoCurtir = document.querySelector("#botao-curtir");
const aviso = document.querySelector("#aviso");

const filtros = document.querySelectorAll(".filtro");
const tituloLista = document.querySelector("#titulo-lista");
const estadoLista = document.querySelector("#estado-lista");
const tentarNovamente = document.querySelector("#tentar-novamente");
const lista = document.querySelector("#lista-musicas");
const modelo = document.querySelector("#modelo-musica");

let acoes; // funções do app.js

export function iniciarTela(acoesDoApp) {
  acoes = acoesDoApp;
  tituloLista.tabIndex = -1;
  capaDisco.addEventListener("error", () => (capaDisco.hidden = true));
}

// Mensagens

export function mostrarMensagem(texto) {
  estadoLista.textContent = texto;
}

export function mostrarAviso(texto) {
  aviso.textContent = texto;
}

export function mostrarCarregando(titulo) {
  if (document.activeElement === tentarNovamente) {
    tituloLista.focus();
  }
  tentarNovamente.hidden = true;
  tituloLista.textContent = titulo;
  lista.replaceChildren();
  mostrarMensagem("Carregando...");
}

export function mostrarErro(texto) {
  mostrarMensagem(texto);
  tentarNovamente.hidden = false;
}

// Lista

export function marcarFiltro(escolhido) {
  for (const filtro of filtros) {
    filtro.setAttribute("aria-pressed", filtro === escolhido);
  }
}

export function mostrarMusicas(musicas, curtidas) {
  const itens = musicas.map((musica) => criarItem(musica, curtidas.has(musica.id)));
  lista.replaceChildren(...itens);
}

export function inserirMusica(musica, posicao, curtida) {
  lista.insertBefore(criarItem(musica, curtida), lista.children[posicao] ?? null);
}

export function removerMusica(posicao) {
  const item = lista.children[posicao];
  if (item.contains(document.activeElement)) {
    const vizinho = item.nextElementSibling ?? item.previousElementSibling;
    (vizinho?.querySelector(".musica-curtir") ?? tituloLista).focus();
  }
  item.remove();
}

export function marcarAtual(id) {
  for (const item of lista.children) {
    const atual = item.dataset.id === String(id);
    item.classList.toggle("atual", atual);
    if (atual) {
      item.setAttribute("aria-current", "true");
    } else {
      item.removeAttribute("aria-current");
    }
  }
}

function criarItem(musica, curtida) {
  const item = modelo.content.cloneNode(true).querySelector(".musica");
  item.dataset.id = musica.id;
  item.querySelector(".musica-titulo").textContent = musica.titulo;
  item.querySelector(".musica-artista").textContent = musica.artista;
  item.querySelector(".musica-duracao").textContent = musica.completa ? formatarTempo(musica.duracao) : "prévia";

  const capa = item.querySelector(".musica-capa");
  capa.src = capaPequena(musica.capaUrl) || SEM_CAPA;
  capa.addEventListener("error", () => (capa.src = SEM_CAPA), { once: true });

  const tocar = item.querySelector(".musica-tocar");
  const curtir = item.querySelector(".musica-curtir");
  prepararCurtir(curtir, musica, curtida);
  aoClicarUmaVez(tocar, () => acoes.aoTocar(musica));
  aoClicarUmaVez(curtir, () => acoes.aoCurtir(musica));
  return item;
}

// Ignora o segundo clique de um clique duplo
function aoClicarUmaVez(botao, acao) {
  botao.addEventListener("click", (evento) => {
    if (evento.detail <= 1) {
      acao();
    }
  });
}

function mostrarCapaNoDisco(endereco) {
  capaDisco.hidden = !endereco;
  if (endereco) {
    capaDisco.src = endereco;
  }
}

// Imagem menor para a lista
function capaPequena(endereco) {
  return endereco.replace("600x600bb", "200x200bb").replace("480x480", "150x150");
}

// Vitrola

export function mostrarNaVitrola(musica, curtida) {
  mostrarTituloGrande(musica.titulo);
  tituloPlayer.textContent = musica.titulo;
  artistaMusica.textContent = musica.artista;
  linkMusica.hidden = !musica.link;
  linkMusica.href = musica.link;
  linkMusica.textContent = musica.completa ? "Ver na Audius" : "Ver na Apple Music";
  mostrarCapaNoDisco(musica.capaUrl);
  prepararCurtir(botaoCurtir, musica, curtida);
  botaoCurtir.hidden = false;
}

// A classe "longo" diminui a letra
function mostrarTituloGrande(titulo) {
  const curto = encurtarTitulo(titulo);
  tituloMusica.textContent = curto;
  tituloMusica.title = titulo;
  tituloMusica.classList.toggle("longo", curto.length > TITULO_LONGO);
}

function encurtarTitulo(titulo) {
  const limpo = titulo.replace(COMPLEMENTO_NO_FIM, "").trim() || titulo.trim() || "Sem título";
  if (limpo.length <= LIMITE_TITULO) {
    return limpo;
  }
  const ultimoEspaco = limpo.lastIndexOf(" ", LIMITE_TITULO);
  const corte = ultimoEspaco > 0 ? ultimoEspaco : LIMITE_TITULO;
  return `${limpo.slice(0, corte)}…`;
}

// O CSS usa isso para girar o disco e mover o braço
export function mostrarTocando(tocando) {
  vitrola.dataset.estado = tocando ? "tocando" : "pausada";
  corpo.dataset.tocando = tocando ? "sim" : "nao";
}

// Curtir

function prepararCurtir(botao, musica, curtida) {
  botao.dataset.curtir = musica.id;
  botao.setAttribute("aria-label", `Curtir ${musica.titulo}`);
  botao.setAttribute("aria-pressed", curtida);
}

// Atualiza a lista e a vitrola juntas
export function marcarCurtida(id, curtida) {
  for (const botao of document.querySelectorAll(`[data-curtir="${id}"]`)) {
    botao.setAttribute("aria-pressed", curtida);
  }
}
