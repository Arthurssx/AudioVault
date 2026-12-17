// Arquivo principal: junta a API, o player e a tela

import * as api from "./api.js";
import * as player from "./player.js";
import * as tela from "./tela.js";
import { lerPreferencia, salvarPreferencia } from "./preferencias.js";
import { iniciarTemas } from "./temas.js";

const CHAVE_FONTE = "audiovault-fonte";

const formBusca = document.querySelector("#form-busca");
const campoBusca = document.querySelector("#campo-busca");
const fonte = document.querySelector("#fonte");
const filtros = document.querySelectorAll(".filtro");
const filtroInicial = document.querySelector('.filtro[data-busca="lo-fi"]');

// O que a lista mostra agora (sem termo, são as curtidas)
let consulta; // { titulo, termo }
let musicas = [];
let listaPronta = false;
let buscaAtual = new AbortController();

// Ids das músicas curtidas
const curtidas = new Set();
const pendentes = new Set(); // ainda salvando

iniciarTemas();
iniciarFonte();
tela.iniciarTela({ aoTocar: tocarMusica, aoCurtir: alternarCurtida });
player.iniciarPlayer({
  aoTocarSemMusica: tocarPrimeira,
  aoTrocar: mostrarMusicaAtual,
  aoMudarEstado: mostrarEstado,
  aoFalhar: avisarFalha,
});
ligarEventos();
abrirFiltro(filtroInicial);

function ligarEventos() {
  formBusca.addEventListener("submit", enviarBusca);
  fonte.addEventListener("change", trocarFonte);
  for (const filtro of filtros) {
    filtro.addEventListener("click", () => abrirFiltro(filtro));
  }
  document.querySelector("#tentar-novamente").addEventListener("click", () => carregar(consulta));
  document.querySelector("#botao-curtir").addEventListener("click", () => {
    alternarCurtida(player.musicaAtual());
  });
  document.addEventListener("keydown", tocarComEspaco);
}

// Busca e filtros

function enviarBusca(evento) {
  evento.preventDefault();
  const termo = campoBusca.value.trim();
  if (!termo) {
    campoBusca.focus();
    return;
  }
  tela.marcarFiltro(null);
  carregar({ titulo: `Resultados para "${termo}"`, termo });
}

function abrirFiltro(filtro) {
  campoBusca.value = "";
  tela.marcarFiltro(filtro);
  carregar({ titulo: filtro.textContent.trim(), termo: filtro.dataset.busca });
}

function iniciarFonte() {
  if (lerPreferencia(CHAVE_FONTE) === "itunes") {
    fonte.value = "itunes";
  }
}

function trocarFonte() {
  salvarPreferencia(CHAVE_FONTE, fonte.value);
  if (vendoCurtidas()) {
    abrirFiltro(filtroInicial);
  } else {
    carregar(consulta);
  }
}

async function carregar(novaConsulta) {
  buscaAtual.abort();
  const estaBusca = new AbortController();
  buscaAtual = estaBusca;
  consulta = novaConsulta;
  musicas = [];
  listaPronta = false;
  tela.mostrarCarregando(consulta.titulo);

  let recebidas;
  let falha;
  try {
    recebidas = await pedirMusicas(estaBusca.signal);
  } catch (erro) {
    falha = erro;
  }

  // Outra busca começou: ignora esta
  if (estaBusca.signal.aborted) {
    return;
  }
  if (falha) {
    tela.mostrarErro(falha.message);
  } else {
    mostrarLista(recebidas);
  }
}

function pedirMusicas(sinal) {
  return vendoCurtidas() ? api.buscarCurtidas(sinal) : api.buscarMusicas(consulta.termo, fonte.value, sinal);
}

function vendoCurtidas() {
  return consulta.termo === undefined;
}

function mostrarLista(recebidas) {
  registrarCurtidas(recebidas);
  musicas = vendoCurtidas() ? recebidas.filter((musica) => curtidas.has(musica.id)) : recebidas;
  listaPronta = true;
  tela.mostrarMusicas(musicas, curtidas);
  tela.marcarAtual(player.musicaAtual()?.id);
  mostrarResumo();
}

function mostrarResumo() {
  if (musicas.length > 0) {
    tela.mostrarMensagem(musicas.length === 1 ? "1 música" : `${musicas.length} músicas`);
  } else if (vendoCurtidas()) {
    tela.mostrarMensagem("Você ainda não curtiu nenhuma música.");
  } else {
    tela.mostrarMensagem(`Nada encontrado para "${consulta.termo}".`);
  }
}

// Tocar

function tocarMusica(musica) {
  if (musica.id === player.musicaAtual()?.id) {
    player.alternarPausa();
  } else {
    player.tocarLista(musicas, musicas.indexOf(musica));
  }
}

function tocarPrimeira() {
  if (musicas.length > 0) {
    player.tocarLista(musicas, 0);
  }
}

function mostrarMusicaAtual(musica) {
  tela.mostrarNaVitrola(musica, curtidas.has(musica.id));
  tela.marcarAtual(musica.id);
}

function mostrarEstado(tocando) {
  tela.mostrarTocando(tocando);
  if (tocando) {
    tela.mostrarAviso("");
  }
}

function avisarFalha(musica) {
  tela.mostrarAviso(`Não foi possível tocar "${musica.titulo}".`);
}

function tocarComEspaco(evento) {
  const usaEspaco = evento.target.closest("input:not([type=range]), button, select, textarea");
  const temOQueTocar = player.musicaAtual() || musicas.length > 0;
  if (evento.key !== " " || usaEspaco || !temOQueTocar) {
    return;
  }
  evento.preventDefault();
  if (!evento.repeat) {
    player.alternarPausa();
  }
}

// Curtidas

// Muda na hora e desfaz se der erro
async function alternarCurtida(musica) {
  if (pendentes.has(musica.id)) {
    return;
  }
  const curtir = !curtidas.has(musica.id);
  const posicaoAntiga = Math.max(posicaoNaLista(musica), 0);
  pendentes.add(musica.id);
  tela.mostrarAviso("");
  aplicarCurtida(musica, curtir, 0);

  try {
    await (curtir ? api.curtir(musica.id) : api.descurtir(musica.id));
    aplicarCurtida(musica, curtir, 0);
  } catch (erro) {
    aplicarCurtida(musica, !curtir, posicaoAntiga);
    tela.mostrarAviso(`A curtida não foi salva. ${erro.message}`);
  }
  pendentes.delete(musica.id);

  if (!listaPronta) {
    carregar(consulta);
  }
}

function aplicarCurtida(musica, curtida, posicao) {
  guardarCurtida(musica.id, curtida);
  if (vendoCurtidas() && listaPronta) {
    atualizarListaDeCurtidas(musica, curtida, posicao);
  }
}

function guardarCurtida(id, curtida) {
  if (curtida) {
    curtidas.add(id);
  } else {
    curtidas.delete(id);
  }
  tela.marcarCurtida(id, curtida);
}

function atualizarListaDeCurtidas(musica, curtida, posicao) {
  const atual = posicaoNaLista(musica);
  if (curtida && atual === -1) {
    musicas.splice(posicao, 0, musica);
    tela.inserirMusica(musica, posicao, true);
    tela.marcarAtual(player.musicaAtual()?.id);
  } else if (!curtida && atual !== -1) {
    musicas.splice(atual, 1);
    tela.removerMusica(atual);
  }
  mostrarResumo();
}

function posicaoNaLista(musica) {
  return musicas.findIndex((outra) => outra.id === musica.id);
}

function registrarCurtidas(recebidas) {
  for (const musica of recebidas) {
    if (!pendentes.has(musica.id)) {
      guardarCurtida(musica.id, musica.curtida);
    }
  }
}
