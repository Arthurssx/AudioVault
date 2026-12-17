// Conversa com o servidor Java

const SEM_CONEXAO = "Sem conexão com o AudioVault. Confira se o servidor está ligado.";
const ERRO_GERAL = "Algo deu errado. Tente de novo.";

export function buscarMusicas(termo, fonte, sinal) {
  return pedirLista(`/api/musicas?fonte=${fonte}&busca=${encodeURIComponent(termo)}`, sinal);
}

export function buscarCurtidas(sinal) {
  return pedirLista("/api/curtidas", sinal);
}

export function curtir(id) {
  return pedir(`/api/curtidas/${id}`, { method: "PUT" });
}

export function descurtir(id) {
  return pedir(`/api/curtidas/${id}`, { method: "DELETE" });
}

async function pedirLista(caminho, sinal) {
  const dados = await pedir(caminho, { signal: sinal });
  if (!Array.isArray(dados?.musicas)) {
    throw new Error(ERRO_GERAL);
  }
  return dados.musicas.map(limparEnderecos);
}

async function pedir(caminho, opcoes) {
  const resposta = await fetch(caminho, opcoes).catch(() => {
    throw new Error(SEM_CONEXAO);
  });
  const dados = await lerJson(resposta);
  if (!resposta.ok) {
    throw new Error(dados?.erro ?? ERRO_GERAL);
  }
  return dados;
}

// Devolve null quando a resposta não tem JSON
async function lerJson(resposta) {
  try {
    return await resposta.json();
  } catch {
    return null;
  }
}

// Só deixa passar links https
function limparEnderecos(musica) {
  return {
    ...musica,
    capaUrl: somenteHttps(musica.capaUrl),
    audioUrl: somenteHttps(musica.audioUrl),
    link: somenteHttps(musica.link),
  };
}

function somenteHttps(endereco) {
  return String(endereco).startsWith("https://") ? endereco : "";
}
