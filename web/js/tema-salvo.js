// Aplica o tema salvo antes de a página aparecer
try {
  const tema = localStorage.getItem("audiovault-tema");
  if (["synthwave", "mare", "jazz", "clube-de-jazz"].includes(tema)) {
    document.documentElement.dataset.tema = tema;
  }
} catch {
  // Fica o tema padrão
}
