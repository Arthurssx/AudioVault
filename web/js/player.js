// Player: fila, áudio e controles

import { lerPreferencia, salvarPreferencia } from "./preferencias.js";
import { formatarTempo } from "./tempo.js";

const CHAVE_VOLUME = "audiovault-volume";
const VOLUME_PADRAO = 80;
const SEGUNDOS_PARA_REINICIAR = 3;
const PULO_DO_TECLADO = { ArrowLeft: -5, ArrowDown: -5, ArrowRight: 5, ArrowUp: 5 };

const audio = document.querySelector("#audio");
const botaoTocar = document.querySelector("#botao-tocar");
const botaoAnterior = document.querySelector("#botao-anterior");
const botaoProxima = document.querySelector("#botao-proxima");
const progresso = document.querySelector("#progresso");
const tempoAtual = document.querySelector("#tempo-atual");
const tempoTotal = document.querySelector("#tempo-total");
const botaoMudo = document.querySelector("#botao-mudo");
const volume = document.querySelector("#volume");

let fila = [];
let posicao = -1;
let arrastando = false;
let avisos; // funções do app.js

export function iniciarPlayer(avisosDoApp) {
  avisos = avisosDoApp;
  ligarControles();
  ligarProgresso();
  ligarVolume();
  ligarAudio();
  ligarMediaSession();
}

// Fila

export function musicaAtual() {
  return fila[posicao];
}

export function tocarLista(musicas, indice) {
  fila = [...musicas];
  abrirMusica(indice);
}

export function alternarPausa() {
  if (!musicaAtual()) {
    avisos.aoTocarSemMusica();
  } else if (audio.paused) {
    tocar();
  } else {
    audio.pause();
  }
}

function proxima() {
  if (posicao + 1 < fila.length) {
    abrirMusica(posicao + 1);
  }
}

function anterior() {
  if (audio.currentTime > SEGUNDOS_PARA_REINICIAR || posicao <= 0) {
    audio.currentTime = 0;
  } else {
    abrirMusica(posicao - 1);
  }
}

// Áudio

function abrirMusica(indice) {
  posicao = indice;
  arrastando = false;
  audio.src = musicaAtual().audioUrl;
  mostrarProgresso();
  mostrarNaMediaSession(musicaAtual());
  avisos.aoTrocar(musicaAtual());
  tocar();
}

function tocar() {
  if (audio.error) {
    audio.load();
  }
  // Falha de verdade cai no evento "error"
  audio.play().catch(() => {});
}

function ligarAudio() {
  audio.addEventListener("play", mostrarEstado);
  audio.addEventListener("pause", mostrarEstado);
  audio.addEventListener("ended", proxima);
  audio.addEventListener("error", tratarFalha);
  audio.addEventListener("timeupdate", mostrarProgresso);
  audio.addEventListener("durationchange", mostrarProgresso);
}

function tratarFalha() {
  audio.pause();
  avisos.aoFalhar(musicaAtual());
}

function mostrarEstado() {
  const tocando = !audio.paused;
  botaoTocar.setAttribute("aria-label", tocando ? "Pausar" : "Tocar");
  avisos.aoMudarEstado(tocando);
}

// Controles

function ligarControles() {
  botaoTocar.addEventListener("click", alternarPausa);
  botaoProxima.addEventListener("click", proxima);
  botaoAnterior.addEventListener("click", anterior);
}

function preencher(faixa) {
  faixa.style.setProperty("--preenchido", `${faixa.value}%`);
}

// Progresso

function ligarProgresso() {
  progresso.addEventListener("input", arrastar);
  progresso.addEventListener("change", soltar);
  document.addEventListener("pointerup", soltar);
  document.addEventListener("pointercancel", soltar);
  progresso.addEventListener("keydown", pularComTeclado);
}

// Vale 0 enquanto o áudio não carrega
function duracao() {
  return Number.isFinite(audio.duration) ? audio.duration : 0;
}

function mostrarProgresso() {
  if (arrastando) {
    return;
  }
  progresso.value = duracao() ? (audio.currentTime / duracao()) * 100 : 0;
  mostrarTempos(audio.currentTime);
}

function mostrarTempos(segundos) {
  tempoAtual.textContent = formatarTempo(segundos);
  tempoTotal.textContent = formatarTempo(duracao());
  progresso.setAttribute(
    "aria-valuetext",
    `${formatarTempo(segundos)} de ${formatarTempo(duracao())}`
  );
  preencher(progresso);
}

function segundosEscolhidos() {
  return (progresso.value / 100) * duracao();
}

// O áudio só muda quando solta a barra
function arrastar() {
  arrastando = true;
  mostrarTempos(segundosEscolhidos());
}

function soltar() {
  if (!arrastando) {
    return;
  }
  arrastando = false;
  if (duracao()) {
    audio.currentTime = segundosEscolhidos();
  }
  mostrarProgresso();
}

// Setas do teclado pulam 5 segundos
function pularComTeclado(evento) {
  const pulo = PULO_DO_TECLADO[evento.key];
  if (!pulo) {
    return;
  }
  evento.preventDefault();
  const destino = audio.currentTime + pulo;
  audio.currentTime = Math.min(Math.max(destino, 0), duracao());
  mostrarProgresso();
}

// Volume

function ligarVolume() {
  volume.value = lerVolumeSalvo();
  aplicarVolume();
  volume.addEventListener("input", mudarVolume);
  botaoMudo.addEventListener("click", alternarMudo);
}

function lerVolumeSalvo() {
  const salvo = parseInt(lerPreferencia(CHAVE_VOLUME), 10);
  return salvo >= 0 && salvo <= 100 ? salvo : VOLUME_PADRAO;
}

function mudarVolume() {
  audio.muted = false;
  aplicarVolume();
  salvarPreferencia(CHAVE_VOLUME, volume.value);
}

function aplicarVolume() {
  audio.volume = volume.value / 100;
  preencher(volume);
  mostrarMudo();
}

function estaSemSom() {
  return audio.muted || audio.volume === 0;
}

function alternarMudo() {
  if (audio.volume === 0) {
    volume.value = VOLUME_PADRAO;
    mudarVolume();
  } else {
    audio.muted = !audio.muted;
    mostrarMudo();
  }
}

function mostrarMudo() {
  botaoMudo.setAttribute("aria-pressed", estaSemSom());
}

// Teclas de mídia do teclado

function ligarMediaSession() {
  if (!("mediaSession" in navigator)) {
    return;
  }
  navigator.mediaSession.setActionHandler("play", tocar);
  navigator.mediaSession.setActionHandler("pause", () => audio.pause());
  navigator.mediaSession.setActionHandler("nexttrack", proxima);
  navigator.mediaSession.setActionHandler("previoustrack", anterior);
}

function mostrarNaMediaSession(musica) {
  if (!("mediaSession" in navigator)) {
    return;
  }
  navigator.mediaSession.metadata = new MediaMetadata({
    title: musica.titulo,
    artist: musica.artista,
    artwork: musica.capaUrl ? [{ src: musica.capaUrl }] : [],
  });
}
