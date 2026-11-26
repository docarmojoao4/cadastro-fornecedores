'use strict';

const $ = (seletor) => document.querySelector(seletor);
const esc = (v) => String(v ?? '').replace(/[&<>"']/g,
  (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const fmtCnpj = (c) => (c && c.length === 14)
  ? c.replace(/^(.{2})(.{3})(.{3})(.{4})(.{2})$/, '$1.$2.$3/$4-$5') : (c || '');

let dominios = {};
let fornecedores = [];
let selecionado = null;      // id do fornecedor selecionado na tabela
let consultou = false;       // "Novo" só habilita depois de uma consulta (CA05)
let cnpjConsulta = '';       // CNPJ usado na busca, recuperado no novo cadastro (P1.3)
let modo = 'novo';           // novo | alterar | ver
let acaoStatus = 'inativar'; // inativar | ativar

class ApiError extends Error {
  constructor(erros) { super(erros.join(' ')); this.erros = erros; }
}

async function api(url, opcoes = {}) {
  const resp = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...opcoes });
  const corpo = await resp.json().catch(() => null);
  if (!resp.ok) {
    throw new ApiError((corpo && corpo.erros) || ['Não foi possível concluir a operação (erro ' + resp.status + ').']);
  }
  return corpo;
}

function opcoes(select, lista, rotulo, vazio) {
  select.innerHTML = (vazio ? `<option value="">${vazio}</option>` : '')
    + lista.map((i) => `<option value="${i.id}">${esc(rotulo(i))}</option>`).join('');
}

let temporizador;
function aviso(texto, falha = false) {
  const el = $('#aviso');
  el.textContent = texto;
  el.className = falha ? 'falha' : '';
  el.hidden = false;
  clearTimeout(temporizador);
  temporizador = setTimeout(() => { el.hidden = true; }, 5000);
}

function mostrarErros(seletor, e) {
  const el = $(seletor);
  const erros = e.erros || [e.message];
  el.innerHTML = '<ul>' + erros.map((m) => `<li>${esc(m)}</li>`).join('') + '</ul>';
  el.hidden = false;
}

function atualizarBotoes() {
  const f = fornecedores.find((x) => x.id === selecionado);
  $('#btnNovo').disabled = !consultou;
  $('#btnVisualizar').disabled = !f;
  $('#btnAlterar').disabled = !f;
  $('#btnInativar').disabled = !(f && f.status === 'ATIVO');
  $('#btnAtivar').disabled = !(f && f.status === 'INATIVO');
}

/* ---------- P1: busca e resultado ---------- */
async function buscar() {
  const p = new URLSearchParams();
  [['codigo', 'bCodigo'], ['razaoSocial', 'bRazao'], ['nomeFantasia', 'bFantasia'],
   ['cnpj', 'bCnpj'], ['cidade', 'bCidade'], ['estadoId', 'bEstado']].forEach(([campo, id]) => {
    const v = $('#' + id).value.trim();
    if (v) p.append(campo, v);
  });
  const status = $('#bStatus').value;
  if (status !== 'TODOS') p.append('status', status);

  try {
    fornecedores = await api('/api/fornecedores?' + p);
    selecionado = null;
    consultou = true;
    cnpjConsulta = $('#bCnpj').value.trim();
    $('#corpo').innerHTML = fornecedores.map((f) => `
      <tr data-id="${f.id}" tabindex="0">
        <td>${esc(f.codigo)}</td><td>${esc(f.razaoSocial)}</td><td>${esc(f.nomeFantasia)}</td>
        <td>${esc(fmtCnpj(f.cnpj))}</td><td>${esc(f.endereco.cidade)}</td><td>${esc(f.endereco.estado.sigla)}</td>
        <td><span class="status ${f.status}">${f.status === 'ATIVO' ? 'Ativo' : 'Inativo'}</span></td>
      </tr>`).join('');
    $('#msgBusca').textContent = fornecedores.length
      ? fornecedores.length + ' fornecedor(es) encontrado(s). Selecione um registro para ver as opções.'
      : 'Nenhum fornecedor encontrado. Use "Novo" para cadastrar.';   // E3
  } catch (e) {
    aviso(e.message, true);
  }
  atualizarBotoes();
}

function selecionar(id) {
  selecionado = id;
  document.querySelectorAll('#corpo tr').forEach((tr) => tr.classList.toggle('selecionada', Number(tr.dataset.id) === id));
  atualizarBotoes();
}

/* ---------- P4: cadastro / alteração / visualização ---------- */
function preencher(f) {
  $('#cCodigo').value = f.codigo || '';
  $('#cRazao').value = f.razaoSocial;
  $('#cFantasia').value = f.nomeFantasia;
  $('#cCnpj').value = fmtCnpj(f.cnpj);
  $('#cEmail').value = f.email;
  $('#cTipoTel').value = f.telefone.tipoTelefone.id;
  $('#cDdd').value = f.telefone.ddd;
  $('#cNumTel').value = f.telefone.numero;
  const e = f.endereco;
  $('#cTipoLog').value = e.tipoLogradouro.id;
  $('#cLogradouro').value = e.logradouro;
  $('#cNumero').value = e.numero;
  $('#cComplemento').value = e.complemento || '';
  $('#cBairro').value = e.bairro;
  $('#cCep').value = e.cep;
  $('#cCidade').value = e.cidade;
  $('#cEstado').value = e.estado.id;
  $('#cPais').value = e.pais.id;
  $('#cStatus').textContent = f.status === 'ATIVO' ? '· Ativo' : '· Inativo';
  $('#cStatus').className = 'status ' + f.status;
}

async function abrirCadastro(novoModo) {
  modo = novoModo;
  $('#erroCad').hidden = true;
  $('#formCad').reset();
  $('#cStatus').textContent = '';
  $('#tituloCad').textContent = { novo: 'Novo fornecedor', alterar: 'Alterar fornecedor', ver: 'Dados do fornecedor' }[modo];
  if (modo === 'novo') {
    $('#cCodigo').value = 'Gerado ao salvar';
    $('#cCnpj').value = cnpjConsulta;
  } else {
    try { preencher(await api('/api/fornecedores/' + selecionado)); }   // A2: consulta pontual
    catch (e) { aviso(e.message, true); return; }
  }
  document.querySelectorAll('#formCad input:not(#cCodigo), #formCad select').forEach((c) => { c.disabled = modo === 'ver'; });
  $('#btnSalvar').hidden = modo === 'ver';
  $('#dlgCadastro').showModal();
}

async function salvar() {
  const v = (id) => $('#' + id).value.trim();
  const ref = (id) => (v(id) ? { id: Number(v(id)) } : null);
  const corpo = {
    razaoSocial: v('cRazao'), nomeFantasia: v('cFantasia'), cnpj: v('cCnpj'), email: v('cEmail'),
    telefone: { tipoTelefone: ref('cTipoTel'), ddd: v('cDdd'), numero: v('cNumTel') },
    endereco: {
      tipoLogradouro: ref('cTipoLog'), logradouro: v('cLogradouro'), numero: v('cNumero'),
      complemento: v('cComplemento'), bairro: v('cBairro'), cep: v('cCep'),
      cidade: v('cCidade'), estado: ref('cEstado'), pais: ref('cPais')
    }
  };
  const novo = modo === 'novo';
  try {
    const f = await api(novo ? '/api/fornecedores' : '/api/fornecedores/' + selecionado,
      { method: novo ? 'POST' : 'PUT', body: JSON.stringify(corpo) });
    $('#dlgCadastro').close();
    aviso(novo ? 'Fornecedor cadastrado. Código: ' + f.codigo : 'Fornecedor atualizado.');   // P8.1
    await buscar();                                                                          // P8.4
  } catch (e) {
    mostrarErros('#erroCad', e);   // E1 / E2: mantém os dados digitados
  }
}

/* ---------- A4 / A5: inativar e ativar ---------- */
function abrirStatus(acao) {
  acaoStatus = acao;
  const inativar = acao === 'inativar';
  const f = fornecedores.find((x) => x.id === selecionado);
  $('#tituloStatus').textContent = inativar ? 'Inativar fornecedor' : 'Ativar fornecedor';
  $('#sFornecedor').textContent = f.codigo + ' · ' + f.razaoSocial;
  opcoes($('#sCategoria'), inativar ? dominios.categoriasInativacao : dominios.categoriasAtivacao, (c) => c.descricao, 'Selecione');
  $('#sJustificativa').value = '';
  $('#erroStatus').hidden = true;
  $('#dlgStatus').showModal();
}

async function confirmarStatus() {
  const categoria = $('#sCategoria').value;
  try {
    await api(`/api/fornecedores/${selecionado}/${acaoStatus}`, {
      method: 'POST',
      body: JSON.stringify({ categoriaId: categoria ? Number(categoria) : null, justificativa: $('#sJustificativa').value })
    });
    $('#dlgStatus').close();
    aviso(acaoStatus === 'inativar' ? 'Fornecedor inativado.' : 'Fornecedor ativado.');
    await buscar();
  } catch (e) {
    mostrarErros('#erroStatus', e);   // E4
  }
}

/* ---------- inicialização ---------- */
async function iniciar() {
  try {
    const [d, u] = await Promise.all([api('/api/dominios'), api('/api/usuario')]);
    dominios = d;
    $('#usuario').textContent = u.nome;                                        // P3
    document.querySelectorAll('.nomeUsuario').forEach((el) => { el.textContent = u.nome; });
    const estado = (e) => e.sigla + ' – ' + e.nome;
    opcoes($('#bEstado'), d.estados, estado, 'Todos');
    opcoes($('#cEstado'), d.estados, estado, 'Selecione');
    opcoes($('#cTipoTel'), d.tiposTelefone, (t) => t.descricao, 'Selecione');
    opcoes($('#cTipoLog'), d.tiposLogradouro, (t) => t.descricao, 'Selecione');
    opcoes($('#cPais'), d.paises, (p) => p.nome, 'Selecione');
  } catch (e) {
    aviso('Não foi possível carregar os dados iniciais: ' + e.message, true);
  }
  atualizarBotoes();
}

$('#formBusca').addEventListener('submit', (ev) => { ev.preventDefault(); buscar(); });
// Alterou os parâmetros: exige nova busca antes de permitir "Novo" (P1.3 / CA05)
$('#formBusca').addEventListener('input', () => { consultou = false; atualizarBotoes(); });
$('#corpo').addEventListener('click', (ev) => {
  const tr = ev.target.closest('tr');
  if (tr) selecionar(Number(tr.dataset.id));
});
$('#corpo').addEventListener('keydown', (ev) => {
  const tr = ev.target.closest('tr');
  if (tr && (ev.key === 'Enter' || ev.key === ' ')) { ev.preventDefault(); selecionar(Number(tr.dataset.id)); }
});
$('#btnNovo').addEventListener('click', () => abrirCadastro('novo'));
$('#btnVisualizar').addEventListener('click', () => abrirCadastro('ver'));
$('#btnAlterar').addEventListener('click', () => abrirCadastro('alterar'));
$('#btnInativar').addEventListener('click', () => abrirStatus('inativar'));
$('#btnAtivar').addEventListener('click', () => abrirStatus('ativar'));
$('#btnSalvar').addEventListener('click', salvar);
$('#btnCancelarCad').addEventListener('click', () => $('#dlgCadastro').close());   // P5 b
$('#btnConfirmar').addEventListener('click', confirmarStatus);
$('#btnCancelarStatus').addEventListener('click', () => $('#dlgStatus').close());
$('#formCad').addEventListener('submit', (ev) => ev.preventDefault());
$('#formStatus').addEventListener('submit', (ev) => ev.preventDefault());

iniciar();
