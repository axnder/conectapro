const $ = id => document.getElementById(id);

function preencher(select, valores) {
  [...new Set(valores)].sort().forEach(v => {
    const o = document.createElement('option');
    o.value = v;
    o.textContent = v;
    select.appendChild(o);
  });
}

function cartao(v, enviadas) {
  const jaEnviou = enviadas.includes(v.id);
  return '<article class="card">' + htmlVaga(v) +
    (jaEnviou ? '<span class="enviado">✔ Currículo enviado</span>' : '') +
    '<a class="btn btn-roxo" href="enviar-curriculo.html?vaga=' + v.id + '">Ver oportunidade</a>' +
    '</article>';
}

async function buscar() {
  const filtros = new URLSearchParams();
  if ($('local').value) filtros.set('localizacao', $('local').value);
  if ($('area').value) filtros.set('areaAtuacao', $('area').value);

  try {
    const [achadas, enviadas] = await Promise.all([api('/api/vagas/filtrar?' + filtros), lerCandidaturas()]);
    $('contador').textContent = achadas.length === 1 ? '1 vaga encontrada' : achadas.length + ' vagas encontradas';
    $('lista').innerHTML = achadas.length
      ? achadas.map(v => cartao(v, enviadas)).join('')
      : '<p class="vazio">Nenhuma vaga encontrada. Tente outra localização ou área.</p>';
  } catch (e) {
    $('contador').textContent = '';
    $('lista').innerHTML = '<p class="vazio">Não foi possível carregar as vagas. Verifique se o servidor está ligado.</p>';
  }
}

async function iniciar() {
  try {
    const todas = await api('/api/vagas');
    preencher($('local'), todas.map(v => v.localizacao));
    preencher($('area'), todas.map(v => v.areaAtuacao));
  } catch (e) {}
  buscar();
}

$('filtros').addEventListener('submit', e => { e.preventDefault(); buscar(); });
$('local').addEventListener('change', buscar);
$('area').addEventListener('change', buscar);
iniciar();
