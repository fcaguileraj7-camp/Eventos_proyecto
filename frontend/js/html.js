export function textoHtml(valor) {
  const span = document.createElement('span');
  span.textContent = valor;
  return span.innerHTML;
}
