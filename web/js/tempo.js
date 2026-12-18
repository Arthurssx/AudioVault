// Mostra o tempo em minutos e segundos

export function formatarTempo(segundos) {
  if (!Number.isFinite(segundos)) {
    return "0:00";
  }
  const minutos = Math.floor(segundos / 60);
  const resto = Math.floor(segundos % 60);
  return `${minutos}:${String(resto).padStart(2, "0")}`;
}
