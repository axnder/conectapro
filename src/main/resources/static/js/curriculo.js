const $ = id => document.getElementById(id);
const LIMITE = 5 * 1024 * 1024; // 5 MB
const FORMATOS = ['pdf'];

const id = Number(new URLSearchParams(location.search).get('vaga'));
let vaga = null;
let arquivo = null;

function mostrarErro(msg) {
  $('erro').textContent = msg;
  $('erro').hidden = !msg;
}

function limparArquivo() {
  arquivo = null;
  $('arquivo').value = '';
  $('nomeArquivo').hidden = true;
}

function mostrarSucesso(jaEnviado) {
  $('formEnvio').hidden = true;
  $('sucesso').hidden = false;
  $('tituloSucesso').textContent = jaEnviado ? 'Você já enviou seu currículo' : 'Currículo enviado!';
  $('textoSucesso').textContent = 'Sua candidatura para ' + vaga.titulo + ' na ' + vaga.empresa.nome + ' está registrada. Boa sorte!';
  $('tituloSucesso').focus();
}

// Estado inicial da página: busca a vaga no servidor
async function iniciar() {
  try {
    vaga = await api('/api/vagas/' + id);
  } catch (e) {
    $('vaga').innerHTML = '<h2>Vaga não encontrada</h2><p>Volte para a lista e escolha uma vaga.</p><a class="btn btn-roxo" href="index.html">Ver vagas</a>';
    $('formEnvio').hidden = true;
    return;
  }
  $('vaga').innerHTML = htmlVaga(vaga);
  document.title = 'Enviar currículo | ' + vaga.titulo;
  if ((await lerCandidaturas()).includes(vaga.id)) mostrarSucesso(true);
}

// Alternar entre "anexar arquivo" e "currículo digital"
document.querySelectorAll('input[name="tipo"]').forEach(r => {
  r.addEventListener('change', () => {
    const digital = r.value === 'digital' && r.checked;
    $('blocoArquivo').hidden = digital;
    $('blocoDigital').hidden = !digital;
    mostrarErro('');
  });
});

$('btnAnexar').addEventListener('click', () => $('arquivo').click());
$('btnRemover').addEventListener('click', limparArquivo);

$('arquivo').addEventListener('change', e => {
  const f = e.target.files[0];
  if (!f) return;
  const ext = f.name.split('.').pop().toLowerCase();
  if (!FORMATOS.includes(ext)) {
    limparArquivo();
    return mostrarErro('Formato não aceito. Envie um arquivo PDF.');
  }
  if (f.size > LIMITE) {
    limparArquivo();
    return mostrarErro('O arquivo tem mais de 5 MB. Envie um arquivo menor.');
  }
  arquivo = f;
  mostrarErro('');
  $('txtArquivo').textContent = f.name + ' (' + Math.max(1, Math.round(f.size / 1024)) + ' KB)';
  $('nomeArquivo').hidden = false;
});

// Envia o currículo para o servidor
$('formEnvio').addEventListener('submit', async e => {
  e.preventDefault();
  const tipo = document.querySelector('input[name="tipo"]:checked').value;
  if (tipo === 'arquivo' && !arquivo) return mostrarErro('Anexe seu currículo para continuar.');
  mostrarErro('');

  const btn = $('btnEnviar');
  btn.disabled = true;
  btn.textContent = 'Enviando...';

  const dados = new FormData();
  dados.append('vagaId', vaga.id);
  if (tipo === 'arquivo') dados.append('arquivo', arquivo);
  if ($('msg').value.trim()) dados.append('mensagem', $('msg').value.trim());

  try {
    await api('/api/candidaturas', { method: 'POST', body: dados });
    mostrarSucesso(false);
  } catch (err) {
    mostrarErro(err.message);
    btn.disabled = false;
    btn.textContent = 'Enviar currículo';
  }
});

iniciar();
