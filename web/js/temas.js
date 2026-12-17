// Menu de temas

import { salvarPreferencia } from "./preferencias.js";

const CHAVE_TEMA = "audiovault-tema";

const pagina = document.documentElement;
const botao = document.querySelector("#botao-tema");
const menu = document.querySelector("#menu-temas");
const opcoes = [...menu.querySelectorAll("input[name=tema]")];

export function iniciarTemas() {
  marcarTemaAtual();
  for (const opcao of opcoes) {
    opcao.addEventListener("change", () => escolherTema(opcao.value));
  }
  botao.addEventListener("click", () => (menu.hidden ? abrirMenu() : fecharMenu()));
  document.addEventListener("click", fecharAoClicarFora);
  document.addEventListener("keydown", fecharComEsc);
  botao.addEventListener("focusout", fecharAoSairComTab);
  menu.addEventListener("focusout", fecharAoSairComTab);
}

function marcarTemaAtual() {
  for (const opcao of opcoes) {
    opcao.checked = opcao.value === pagina.dataset.tema;
  }
}

function escolherTema(tema) {
  pagina.dataset.tema = tema;
  salvarPreferencia(CHAVE_TEMA, tema);
}

function abrirMenu() {
  menu.hidden = false;
  botao.setAttribute("aria-expanded", "true");
  opcoes.find((opcao) => opcao.checked)?.focus();
}

function fecharMenu() {
  menu.hidden = true;
  botao.setAttribute("aria-expanded", "false");
}

function fazParteDoMenu(elemento) {
  return menu.contains(elemento) || botao.contains(elemento);
}

function fecharAoClicarFora(evento) {
  if (!menu.hidden && !fazParteDoMenu(evento.target)) {
    fecharMenu();
  }
}

function fecharAoSairComTab(evento) {
  const destino = evento.relatedTarget;
  if (!menu.hidden && destino && !fazParteDoMenu(destino)) {
    fecharMenu();
  }
}

function fecharComEsc(evento) {
  if (evento.key === "Escape" && !menu.hidden) {
    fecharMenu();
    botao.focus();
  }
}
