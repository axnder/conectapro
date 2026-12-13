// Endereço da API (vazio = mesmo servidor que entrega as páginas)
const API = '';

async function api(caminho, opcoes) {
  const resp = await fetch(API + caminho, opcoes);
  const corpo = await resp.json().catch(() => null);
  if (!resp.ok) throw new Error((corpo && corpo.erro) || 'Erro ao falar com o servidor.');
  return corpo;
}

const textoLocal = v => (v.localizacao === 'Remoto' ? 'Remoto' : v.localizacao + (v.modalidade ? ' - ' + v.modalidade : ''));

// Ids das vagas que já receberam currículo do candidato
async function lerCandidaturas() {
  try { return await api('/api/candidaturas/vagas'); }
  catch (e) { return []; }
}

function tagsVaga(v) {
  const tags = [v.areaAtuacao, v.nivelExperiencia];
  if (v.inclusivaPcd) tags.push('PCD');
  return tags.filter(Boolean);
}

// Cartão de vaga (usado nas duas páginas)
function htmlVaga(v) {
  return '<h2>' + v.titulo + '</h2>' +
    '<p>' + (v.empresa ? v.empresa.nome : '') + '</p>' +
    '<p>' + textoLocal(v) + '</p>' +
    (v.salario ? '<p>' + v.salario + '</p>' : '') +
    '<ul class="tags">' + tagsVaga(v).map(t => '<li>' + t + '</li>').join('') + '</ul>';
}

// Botão flutuante: aumenta o tamanho do texto
const btnAcess = document.getElementById('acess');
if (btnAcess) {
  btnAcess.addEventListener('click', () => {
    const ativo = document.documentElement.classList.toggle('texto-grande');
    btnAcess.setAttribute('aria-pressed', ativo);
  });
}
