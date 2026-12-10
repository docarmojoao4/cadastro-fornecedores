'use strict';

const $ = (seletor) => document.querySelector(seletor);
const esc = (v) => String(v ?? '').replace(/[&<>"']/g,
  (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

/* Máscaras de digitação (só visual: o backend remove tudo com regex antes de validar e gravar) */
const mascaras = {
  cnpj: (v) => v.toUpperCase().replace(/[^0-9A-Z]/g, '').slice(0, 14)
    .replace(/^(.{2})(.{0,3})(.{0,3})(.{0,4})(.{0,2}).*/, (m, a, b, c, d, e) =>
      a + (b ? '.' + b : '') + (c ? '.' + c : '') + (d ? '/' + d : '') + (e ? '-' + e : '')),
  cep: (v) => v.replace(/\D/g, '').slice(0, 8).replace(/^(\d{5})(\d+)/, '$1-$2'),
  telefone: (v) => {
    const d = v.replace(/\D/g, '').slice(0, 9);
    return d.length > 8 ? d.replace(/^(\d{5})(\d+)/, '$1-$2') : d.replace(/^(\d{4})(\d+)/, '$1-$2');
  },
  ddd: (v) => v.replace(/\D/g, '').slice(0, 2)
};
const fmtCnpj = (c) => mascaras.cnpj(c || '');

let dominios = {};
let fornecedores = [];
let selecionado = null;      // id do fornecedor selecionado na tabela
let consultou = false;       // "Novo" só habilita depois de uma consulta (CA05)
let cnpjConsulta = '';       // CNPJ usado na busca, recuperado no novo cadastro (P1.3)
let modo = 'novo';           // novo | alterar | ver
let acaoStatus = 'inativar'; // inativar | ativar
let permissoes = new Set();  // FORNECEDOR_* do usuário autenticado
const pode = (p) => permissoes.has(p);

class ApiError extends Error {
  constructor(erros) { super(erros.join(' ')); this.erros = erros; }
}

async function api(url, opcoes = {}) {
  const resp = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...opcoes });
  if (resp.status === 401) { location.href = '/login.html'; throw new ApiError(['Sessão expirada.']); }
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
  $('#formBusca button[type=submit]').disabled = !pode('FORNECEDOR_CONSULTAR');
  $('#btnNovo').disabled = !(consultou && pode('FORNECEDOR_INCLUIR'));
  $('#btnVisualizar').disabled = !(f && pode('FORNECEDOR_CONSULTAR'));
  $('#btnAlterar').disabled = !(f && pode('FORNECEDOR_ALTERAR'));
  $('#btnInativar').disabled = !(f && f.status === 'ATIVO' && pode('FORNECEDOR_INATIVAR'));
  $('#btnAtivar').disabled = !(f && f.status === 'INATIVO' && pode('FORNECEDOR_ATIVAR'));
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

function limparBusca() {
  $('#formBusca').reset();
  fornecedores = [];
  selecionado = null;
  consultou = false;
  cnpjConsulta = '';
  $('#corpo').innerHTML = '';
  $('#msgBusca').textContent = 'Faça uma busca para habilitar o cadastro de um novo fornecedor.';
  atualizarBotoes();
  $('#bCodigo').focus();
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
  $('#cNumTel').value = mascaras.telefone(f.telefone.numero);
  const e = f.endereco;
  $('#cTipoLog').value = e.tipoLogradouro.id;
  $('#cLogradouro').value = e.logradouro;
  $('#cNumero').value = e.numero;
  $('#cComplemento').value = e.complemento || '';
  $('#cBairro').value = e.bairro;
  $('#cCep').value = mascaras.cep(e.cep);
  $('#cCidade').value = e.cidade;
  $('#cEstado').value = e.estado.id;
  $('#cPais').value = e.pais.id;
  $('#cStatus').textContent = f.status === 'ATIVO' ? 'Ativo' : 'Inativo';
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
    permissoes = new Set(u.permissoes);
    const identificacao = u.nome + ' (' + u.perfil + ')';                      // P3
    $('#usuario').textContent = identificacao;
    document.querySelectorAll('.nomeUsuario').forEach((el) => { el.textContent = identificacao; });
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

[['bCnpj', 'cnpj'], ['cCnpj', 'cnpj'], ['cCep', 'cep'], ['cNumTel', 'telefone'], ['cDdd', 'ddd']].forEach(([id, tipo]) =>
  $('#' + id).addEventListener('input', (ev) => { ev.target.value = mascaras[tipo](ev.target.value); }));

$('#formBusca').addEventListener('submit', (ev) => { ev.preventDefault(); buscar(); });
// Alterou os parâmetros: exige nova busca antes de permitir "Novo" (P1.3 / CA05)
const invalidarConsulta = () => { consultou = false; atualizarBotoes(); };
$('#formBusca').addEventListener('input', invalidarConsulta);
$('#formBusca').addEventListener('change', invalidarConsulta);
$('#btnLimpar').addEventListener('click', limparBusca);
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

$('#btnSair').addEventListener('click', () => {
  fetch('/logout', { method: 'POST' }).finally(() => { location.href = '/login.html'; });
});

iniciar();
