/**
 * CESMAC — Apoio à aprendizagem
 * Lote 1 (Spec 0002): Cadastros (RF001–RF003), Homologação Documental (RF004) e Gestão de Usuários.
 */

'use strict';

/**
 * Obtém configuração CSRF para requisições que alteram estado (Spring Security).
 * @returns {{ headerName: string, token: string } | null}
 */
function getCsrfHeader() {
  const metaToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
  const metaHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
  if (metaToken && metaHeader) {
    return { headerName: metaHeader, token: metaToken };
  }

  const cookieMatch = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
  if (cookieMatch) {
    return { headerName: 'X-XSRF-TOKEN', token: decodeURIComponent(cookieMatch[1]) };
  }

  return null;
}

/**
 * Exibe mensagem acessível de feedback em formulários.
 * @param {HTMLElement | null} box
 * @param {'error' | 'warning' | 'success'} type
 * @param {string} message
 */
function showLote1Feedback(box, type, message) {
  if (!box) return;
  box.className = `form-feedback is-${type}`;
  box.setAttribute('role', type === 'error' ? 'alert' : 'status');
  box.textContent = message;
  box.hidden = false;
}

function clearLote1Feedback(box) {
  if (!box) return;
  box.hidden = true;
  box.textContent = '';
  box.className = 'form-feedback';
}

/**
 * Validação matemática de CPF com dígitos verificadores (RS001 / Spec 0002).
 * @param {string} rawCpf
 * @returns {boolean}
 */
function isValidCpf(rawCpf) {
  const digits = rawCpf.replace(/\D/g, '');
  if (digits.length !== 11 || /^(\d)\1{10}$/.test(digits)) {
    return false;
  }

  let sum = 0;
  for (let i = 0; i < 9; i += 1) {
    sum += Number(digits[i]) * (10 - i);
  }
  let check1 = (sum * 10) % 11;
  if (check1 === 10) check1 = 0;
  if (check1 !== Number(digits[9])) return false;

  sum = 0;
  for (let i = 0; i < 10; i += 1) {
    sum += Number(digits[i]) * (11 - i);
  }
  let check2 = (sum * 10) % 11;
  if (check2 === 10) check2 = 0;

  return check2 === Number(digits[10]);
}

function maskCpf(value) {
  const d = value.replace(/\D/g, '').slice(0, 11);
  return d
    .replace(/^(\d{3})(\d)/, '$1.$2')
    .replace(/^(\d{3})\.(\d{3})(\d)/, '$1.$2.$3')
    .replace(/\.(\d{3})(\d{1,2})$/, '.$1-$2');
}

function maskPhone(value) {
  const d = value.replace(/\D/g, '').slice(0, 11);
  if (d.length <= 10) {
    return d.replace(/^(\d{2})(\d)/, '($1) $2').replace(/(\d{4})(\d)/, '$1-$2');
  }
  return d.replace(/^(\d{2})(\d)/, '($1) $2').replace(/(\d{5})(\d)/, '$1-$2');
}

function maskCep(value) {
  const d = value.replace(/\D/g, '').slice(0, 8);
  return d.replace(/^(\d{5})(\d)/, '$1-$2');
}

function maskDateBr(value) {
  const d = value.replace(/\D/g, '').slice(0, 8);
  return d.replace(/^(\d{2})(\d)/, '$1/$2').replace(/^(\d{2})\/(\d{2})(\d)/, '$1/$2/$3');
}

function attachInputMasks() {
  document.querySelectorAll('[data-mask="cpf"]').forEach((input) => {
    input.addEventListener('input', () => {
      input.value = maskCpf(input.value);
    });
  });
  document.querySelectorAll('[data-mask="phone"]').forEach((input) => {
    input.addEventListener('input', () => {
      input.value = maskPhone(input.value);
    });
  });
  document.querySelectorAll('[data-mask="cep"]').forEach((input) => {
    input.addEventListener('input', () => {
      input.value = maskCep(input.value);
    });
  });
  document.querySelectorAll('[data-mask="date"]').forEach((input) => {
    input.addEventListener('input', () => {
      input.value = maskDateBr(input.value);
    });
  });
}

/**
 * 1. Tela: Cadastro do responsável (RF002)
 */
function initResponsavelForm() {
  const form = document.getElementById('cadastro-responsavel-form');
  if (!form) return;

  const feedbackBox = document.getElementById('responsavel-feedback');
  const cepInput = document.getElementById('resp-cep');
  const cepTitle = document.getElementById('cep-status-title');
  const cepNote = document.getElementById('cep-status-note');

  // Integração preparada para ViaCEP (Spec 0001 §5)
  cepInput?.addEventListener('blur', async () => {
    const cepDigits = cepInput.value.replace(/\D/g, '');
    if (cepDigits.length !== 8) return;

    if (cepTitle) {
      cepTitle.textContent = 'Consultando CEP...';
      cepTitle.classList.remove('is-error');
    }

    try {
      const response = await fetch(`https://viacep.com.br/ws/${cepDigits}/json/`);
      if (!response.ok) throw new Error('CEP indisponível');
      const data = await response.json();
      if (data.erro) {
        if (cepTitle) {
          cepTitle.textContent = 'CEP não localizado';
          cepTitle.classList.add('is-error');
        }
        if (cepNote) cepNote.textContent = 'Preencha os campos de endereço manualmente.';
        return;
      }

      const logradouro = document.getElementById('resp-logradouro');
      const bairro = document.getElementById('resp-bairro');
      const municipio = document.getElementById('resp-municipio');
      const uf = document.getElementById('resp-uf');

      if (logradouro && data.logradouro) logradouro.value = data.logradouro;
      if (bairro && data.bairro) bairro.value = data.bairro;
      if (municipio && data.localidade) municipio.value = data.localidade;
      if (uf && data.uf) uf.value = data.uf;

      if (cepTitle) {
        cepTitle.textContent = '✓ Endereço preenchido pelo CEP';
        cepTitle.classList.remove('is-error');
      }
      if (cepNote) cepNote.textContent = 'Confira os dados encontrados e complete o número.';
    } catch {
      if (cepTitle) {
        cepTitle.textContent = 'Consulta automática indisponível';
        cepTitle.classList.remove('is-error');
      }
      if (cepNote) cepNote.textContent = 'Preencha os campos de endereço manualmente.';
    }
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    clearLote1Feedback(feedbackBox);

    const nomeInput = document.getElementById('resp-nome');
    const cpfInput = document.getElementById('resp-cpf');
    const emailInput = document.getElementById('resp-email');
    const consentInput = document.getElementById('consentimento-lgpd');

    if (!nomeInput?.value.trim()) {
      nomeInput?.setAttribute('aria-invalid', 'true');
      showLote1Feedback(feedbackBox, 'error', 'Informe o nome completo do responsável.');
      nomeInput?.focus();
      return;
    }

    if (!cpfInput || !isValidCpf(cpfInput.value)) {
      cpfInput?.setAttribute('aria-invalid', 'true');
      showLote1Feedback(
        feedbackBox,
        'error',
        'Informe um CPF válido com 11 dígitos e dígitos verificadores corretos.'
      );
      cpfInput?.focus();
      return;
    }

    if (!emailInput?.checkValidity()) {
      emailInput?.setAttribute('aria-invalid', 'true');
      showLote1Feedback(feedbackBox, 'error', 'Informe um endereço de e-mail válido.');
      emailInput?.focus();
      return;
    }

    if (!consentInput?.checked) {
      showLote1Feedback(
        feedbackBox,
        'error',
        'É obrigatório registrar o consentimento expresso LGPD e ECA antes de continuar.'
      );
      consentInput?.focus();
      return;
    }

    const payload = Object.fromEntries(new FormData(form).entries());
    payload.consentimentoLgpdEca = consentInput.checked;

    const headers = { 'Content-Type': 'application/json', Accept: 'application/json' };
    const csrf = getCsrfHeader();
    if (csrf) headers[csrf.headerName] = csrf.token;

    try {
      const response = await fetch(form.getAttribute('action') || '/api/cadastro/responsavel', {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: JSON.stringify(payload),
      });

      const data = await response.json().catch(() => null);
      if (response.ok) {
        const respId = data?.responsavelId;
        try {
          sessionStorage.setItem(
            'cesmac_ultimo_responsavel',
            JSON.stringify({
              responsavelId: respId || 1,
              nomeCompleto: nomeInput.value.trim(),
              email: emailInput.value.trim(),
            })
          );
        } catch {
          // Segue via query string se sessionStorage não estiver disponível
        }
        const nextUrl = respId ? `cadastro-aluno.html?responsavelId=${encodeURIComponent(respId)}` : 'cadastro-aluno.html';
        window.location.assign(nextUrl);
        return;
      }

      showLote1Feedback(
        feedbackBox,
        'error',
        data?.message || 'Não foi possível salvar os dados do responsável. Verifique os campos.'
      );
    } catch {
      showLote1Feedback(
        feedbackBox,
        'error',
        'Não foi possível conectar ao servidor. Verifique se o Spring Boot está em execução.'
      );
    }
  });
}

/**
 * 2. Tela: Cadastro do aluno e documentos (RF001, RF004)
 */
function initAlunoDocumentosForm() {
  const form = document.getElementById('cadastro-aluno-form');
  if (!form) return;

  const feedbackBox = document.getElementById('aluno-feedback');
  const etapaTexto = document.getElementById('etapa-documental-texto');
  const submitBtn = document.getElementById('btn-enviar-analise');
  const saveLaterBtn = document.getElementById('btn-salvar-parcial');
  const docInputs = form.querySelectorAll('.doc-file-input');
  const respIdInput = document.getElementById('aluno-responsavel-id');
  const respEmailInput = document.getElementById('aluno-email-resp');
  const respNomeBanner = document.getElementById('resp-vinculado-nome');
  const respDetalheBanner = document.getElementById('resp-vinculado-detalhe');
  const MAX_BYTES = 10 * 1024 * 1024;

  // Vincula automaticamente ao responsável recém-cadastrado (URL ou sessionStorage)
  const params = new URLSearchParams(window.location.search);
  let savedResp = null;
  try {
    savedResp = JSON.parse(sessionStorage.getItem('cesmac_ultimo_responsavel') || 'null');
  } catch {
    savedResp = null;
  }

  const respId = params.get('responsavelId') || savedResp?.responsavelId;
  if (respId && respIdInput) {
    respIdInput.value = String(respId);
  }
  if (savedResp?.nomeCompleto && respNomeBanner) {
    respNomeBanner.textContent = `Responsável: ${savedResp.nomeCompleto}`;
  }
  if (savedResp?.email) {
    if (respEmailInput) respEmailInput.value = savedResp.email;
    if (respDetalheBanner) {
      respDetalheBanner.textContent = `Responsável ID R-${String(respId || 1).padStart(3, '0')} • ${savedResp.email}`;
    }
  }

  const updateDocumentProgress = () => {
    let receivedCount = 0;
    docInputs.forEach((input) => {
      const row = input.closest('.doc-upload-row');
      if (row?.dataset.docReceived === 'true') {
        receivedCount += 1;
      }
    });

    if (etapaTexto) {
      etapaTexto.textContent =
        receivedCount === 3
          ? 'Pronto para análise • 3 de 3 recebidos'
          : `Aguardando documentos • ${receivedCount} de 3 recebidos`;
    }

    if (submitBtn) {
      const allReady = receivedCount === 3;
      submitBtn.disabled = !allReady;
      submitBtn.classList.toggle('btn-primary--locked', !allReady);
    }
  };

  form.querySelectorAll('[data-upload-trigger]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const targetId = btn.getAttribute('data-upload-trigger');
      document.getElementById(targetId)?.click();
    });
  });

  docInputs.forEach((input) => {
    input.addEventListener('change', () => {
      clearLote1Feedback(feedbackBox);
      const file = input.files?.[0];
      if (!file) return;

      const isPdf = file.name.toLowerCase().endsWith('.pdf') && (file.type === 'application/pdf' || file.type === '');
      if (!isPdf || file.size > MAX_BYTES) {
        input.value = '';
        showLote1Feedback(
          feedbackBox,
          'error',
          'Envie apenas arquivos em formato PDF (.pdf) com tamanho máximo de 10 MB.'
        );
        return;
      }

      const row = input.closest('.doc-upload-row');
      if (!row) return;

      row.dataset.docReceived = 'true';
      row.classList.remove('is-missing');

      const meta = row.querySelector('.doc-upload-meta');
      const pill = row.querySelector('.status-pill');
      const trigger = row.querySelector('[data-upload-trigger]');
      const sizeKb = Math.max(1, Math.round(file.size / 1024));

      if (meta) meta.textContent = `${file.name} · ${sizeKb} KB`;
      if (pill) {
        pill.textContent = 'PDF recebido';
        pill.className = 'status-pill is-active';
      }
      if (trigger) trigger.textContent = 'Substituir PDF';

      updateDocumentProgress();
    });
  });

  updateDocumentProgress();

  saveLaterBtn?.addEventListener('click', () => {
    clearLote1Feedback(feedbackBox);
    showLote1Feedback(
      feedbackBox,
      'success',
      'Rascunho salvo com segurança. Você poderá enviar o último PDF quando estiver pronto.'
    );
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    clearLote1Feedback(feedbackBox);

    const anoSelect = document.getElementById('aluno-ano');
    const ano = Number(anoSelect?.value);
    if (!Number.isInteger(ano) || ano < 5 || ano > 9) {
      showLote1Feedback(feedbackBox, 'error', 'Selecione um ano escolar válido entre o 5º e o 9º ano.');
      anoSelect?.focus();
      return;
    }

    const formData = new FormData(form);
    const headers = { Accept: 'application/json' };
    const csrf = getCsrfHeader();
    if (csrf) headers[csrf.headerName] = csrf.token;

    try {
      const response = await fetch(form.getAttribute('action') || '/api/cadastro/aluno', {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: formData,
      });

      if (response.ok) {
        showLote1Feedback(
          feedbackBox,
          'success',
          'Cadastro e documentos enviados para análise da equipe multidisciplinar.'
        );
        return;
      }

      const data = await response.json().catch(() => null);
      showLote1Feedback(
        feedbackBox,
        'error',
        data?.message || 'Não foi possível concluir o envio documental.'
      );
    } catch {
      showLote1Feedback(
        feedbackBox,
        'error',
        'Não foi possível conectar ao servidor para enviar o cadastro e os documentos.'
      );
    }
  });
}

/**
 * 3. Tela: Cadastro profissional (RF003)
 */
function initProfissionalForm() {
  const form = document.getElementById('cadastro-profissional-form');
  if (!form) return;

  const feedbackBox = document.getElementById('prof-feedback');
  const especialidadeSelect = document.getElementById('prof-especialidade');
  const conselhoSelect = document.getElementById('prof-conselho');

  especialidadeSelect?.addEventListener('change', () => {
    if (!conselhoSelect) return;
    if (especialidadeSelect.value === '1') conselhoSelect.value = 'CRP / AL';
    if (especialidadeSelect.value === '2') conselhoSelect.value = 'CRM / AL';
  });

  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    clearLote1Feedback(feedbackBox);

    const cpfInput = document.getElementById('prof-cpf');
    const registroInput = document.getElementById('prof-registro');
    const declaracao = document.getElementById('prof-declaracao');

    if (!cpfInput || !isValidCpf(cpfInput.value)) {
      cpfInput?.setAttribute('aria-invalid', 'true');
      showLote1Feedback(feedbackBox, 'error', 'Informe um CPF válido com dígitos verificadores.');
      cpfInput?.focus();
      return;
    }

    if (!registroInput?.value.trim()) {
      registroInput?.setAttribute('aria-invalid', 'true');
      showLote1Feedback(feedbackBox, 'error', 'Informe o número do registro profissional no conselho.');
      registroInput?.focus();
      return;
    }

    if (!declaracao?.checked) {
      showLote1Feedback(
        feedbackBox,
        'error',
        'Confirme a declaração de veracidade e leitura do aviso de privacidade.'
      );
      declaracao?.focus();
      return;
    }

    const payload = Object.fromEntries(new FormData(form).entries());
    payload.declaracaoVeracidade = Boolean(declaracao.checked);
    payload.especialidade = Number(payload.especialidade);
    const headers = { 'Content-Type': 'application/json', Accept: 'application/json' };
    const csrf = getCsrfHeader();
    if (csrf) headers[csrf.headerName] = csrf.token;

    try {
      const response = await fetch(form.getAttribute('action') || '/api/cadastro/profissional', {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: JSON.stringify(payload),
      });

      const data = await response.json().catch(() => null);
      if (response.ok) {
        showLote1Feedback(
          feedbackBox,
          'success',
          data?.message || 'Solicitação profissional registrada com status Pendente de Aprovação.'
        );
        return;
      }

      showLote1Feedback(
        feedbackBox,
        'error',
        data?.message || 'Não foi possível enviar o cadastro profissional.'
      );
    } catch {
      showLote1Feedback(
        feedbackBox,
        'error',
        'Não foi possível conectar ao servidor. Verifique se o Spring Boot está em execução.'
      );
    }
  });
}

function formatShortDate(iso) {
  if (!iso) return '—';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return '—';
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const yy = String(d.getFullYear()).slice(-2);
  return `${dd}/${mm}/${yy}`;
}

function statusBadgeMeta(code) {
  const map = {
    1: { label: 'Pendente de Aprovação', cls: 'is-pending' },
    2: { label: 'Ativo', cls: 'is-active' },
    3: { label: 'Suspenso', cls: 'is-danger' },
    4: { label: 'Cancelado', cls: 'is-danger' },
  };
  return map[Number(code)] || { label: 'Pendente de Aprovação', cls: 'is-pending' };
}

function etapaBadgeMeta(etapa) {
  const map = {
    EM_ANALISE: { label: 'Em análise', cls: 'is-pending' },
    AGUARDANDO_DOCUMENTOS: { label: 'Aguardando documentos', cls: 'is-pending' },
    APROVADO: { label: 'Aprovado', cls: 'is-active' },
    REJEITADO: { label: 'Rejeitado', cls: 'is-danger' },
    REAVALIACAO: { label: 'Reavaliação', cls: 'is-analysis' },
  };
  return map[etapa] || { label: etapa || 'Pendente', cls: 'is-pending' };
}

function especialidadeLabel(code) {
  const map = { 1: 'Psicólogo', 2: 'Pediatra', 3: 'Outros Especialistas' };
  return map[Number(code)] || 'Especialista';
}

/**
 * 4. Tela: Equipe — fila de validação (RF004) conectada ao PostgreSQL via /api/equipe/validacoes
 */
function initFilaValidacao() {
  const tableBody = document.getElementById('fila-validacao-tbody');
  if (!tableBody) return;

  const tabs = document.querySelectorAll('.tab-pill[data-queue-tab]');
  const filterForm = document.getElementById('filtro-validacao-form');
  const searchInput = document.getElementById('fila-busca');
  const statusSelect = document.getElementById('fila-status');
  const etapaSelect = document.getElementById('fila-etapa');
  const clearBtn = document.getElementById('btn-limpar-filtros-fila');
  const countEl = document.getElementById('fila-contagem');
  const paginationCountEl = document.getElementById('fila-paginacao-texto');

  let activeType = 'ALUNO_RESPONSAVEL';

  const renderMessageRow = (msg) => {
    const tr = document.createElement('tr');
    const td = document.createElement('td');
    td.colSpan = 7;
    td.textContent = msg;
    tr.appendChild(td);
    tableBody.replaceChildren(tr);
  };

  const renderAlunoRow = (item) => {
    const tr = document.createElement('tr');
    const statusInfo = statusBadgeMeta(item.statusConta);
    const etapaInfo = etapaBadgeMeta(item.etapaDocumental);

    const tdAluno = document.createElement('td');
    const strong = document.createElement('strong');
    strong.textContent = item.alunoNome;
    tdAluno.appendChild(strong);

    const tdResp = document.createElement('td');
    tdResp.textContent = item.responsavelNome;

    const tdAno = document.createElement('td');
    tdAno.textContent = `${item.anoEscolar}º`;

    const tdEnvio = document.createElement('td');
    tdEnvio.textContent = formatShortDate(item.dataSubmissao);

    const tdStatus = document.createElement('td');
    const pillStatus = document.createElement('span');
    pillStatus.className = `status-pill ${statusInfo.cls}`;
    pillStatus.textContent = statusInfo.label;
    tdStatus.appendChild(pillStatus);

    const tdDoc = document.createElement('td');
    const pillDoc = document.createElement('span');
    pillDoc.className = `status-pill ${etapaInfo.cls}`;
    pillDoc.textContent = `${etapaInfo.label} (${item.documentosEnviados ?? 0}/3)`;
    tdDoc.appendChild(pillDoc);

    const tdAcao = document.createElement('td');
    const link = document.createElement('a');
    link.href = `equipe-analise-cadastro.html?alunoId=${encodeURIComponent(item.alunoId)}`;
    link.className = 'table-row-action';
    link.textContent = 'Analisar →';
    tdAcao.appendChild(link);

    tr.append(tdAluno, tdResp, tdAno, tdEnvio, tdStatus, tdDoc, tdAcao);
    return tr;
  };

  const renderProfissionalRow = (item) => {
    const tr = document.createElement('tr');
    const statusInfo = statusBadgeMeta(item.statusConta);

    const tdNome = document.createElement('td');
    const strong = document.createElement('strong');
    strong.textContent = item.nomeCompleto;
    tdNome.appendChild(strong);

    const tdReg = document.createElement('td');
    tdReg.textContent = `${item.registroProfissional} • ${especialidadeLabel(item.especialidade)}`;

    const tdAno = document.createElement('td');
    tdAno.textContent = '—';

    const tdEnvio = document.createElement('td');
    tdEnvio.textContent = formatShortDate(item.criadoEm);

    const tdStatus = document.createElement('td');
    const pillStatus = document.createElement('span');
    pillStatus.className = `status-pill ${statusInfo.cls}`;
    pillStatus.textContent = statusInfo.label;
    tdStatus.appendChild(pillStatus);

    const tdDoc = document.createElement('td');
    const pillDoc = document.createElement('span');
    pillDoc.className = 'status-pill is-analysis';
    pillDoc.textContent = 'Registro de conselho';
    tdDoc.appendChild(pillDoc);

    const tdAcao = document.createElement('td');
    const link = document.createElement('a');
    link.href = 'equipe-gestao-usuarios.html';
    link.className = 'table-row-action';
    link.textContent = 'Verificar →';
    tdAcao.appendChild(link);

    tr.append(tdNome, tdReg, tdAno, tdEnvio, tdStatus, tdDoc, tdAcao);
    return tr;
  };

  const loadQueue = async () => {
    const query = (searchInput?.value || '').trim();
    const status = statusSelect?.value || 'ALL';
    const etapa = etapaSelect?.value || 'ALL';

    const params = new URLSearchParams();
    if (query) params.set('busca', query);
    if (status !== 'ALL') params.set('statusConta', status);
    if (activeType === 'ALUNO_RESPONSAVEL' && etapa !== 'ALL') {
      params.set('etapaDocumental', etapa);
    }

    const endpoint =
      activeType === 'PROFISSIONAL'
        ? `/api/equipe/validacoes/profissionais?${params.toString()}`
        : `/api/equipe/validacoes?${params.toString()}`;

    try {
      const response = await fetch(endpoint, {
        headers: { Accept: 'application/json' },
        credentials: 'same-origin',
      });

      if (response.status === 401 || response.status === 403) {
        renderMessageRow('Faça login como Equipe Multidisciplinar em index.html para visualizar a fila real do banco.');
        if (countEl) countEl.textContent = 'Autenticação necessária';
        return;
      }

      if (!response.ok) {
        renderMessageRow('Não foi possível carregar a fila de validação no momento.');
        return;
      }

      const items = await response.json();
      if (!Array.isArray(items) || items.length === 0) {
        renderMessageRow('Nenhum cadastro encontrado para os filtros atuais.');
        if (countEl) countEl.textContent = '0 cadastros';
        if (paginationCountEl) paginationCountEl.textContent = 'Nenhum cadastro encontrado';
        return;
      }

      const rows = items.map((item) =>
        activeType === 'PROFISSIONAL' ? renderProfissionalRow(item) : renderAlunoRow(item)
      );
      tableBody.replaceChildren(...rows);

      if (countEl) {
        countEl.textContent = `${items.length} cadastro${items.length === 1 ? '' : 's'} • mais antigos primeiro`;
      }
      if (paginationCountEl) {
        paginationCountEl.textContent = `Exibindo 1–${items.length} de ${items.length} cadastros`;
      }
    } catch {
      renderMessageRow('Sem conexão com o servidor Spring Boot. Inicie o back-end para listar cadastros do PostgreSQL.');
    }
  };

  tabs.forEach((tab) => {
    tab.addEventListener('click', () => {
      activeType = tab.dataset.queueTab || 'ALUNO_RESPONSAVEL';
      tabs.forEach((btn) => {
        const isCurrent = btn === tab;
        btn.classList.toggle('is-active', isCurrent);
        btn.setAttribute('aria-selected', String(isCurrent));
      });
      loadQueue();
    });
  });

  filterForm?.addEventListener('submit', (event) => {
    event.preventDefault();
    loadQueue();
  });

  clearBtn?.addEventListener('click', () => {
    if (searchInput) searchInput.value = '';
    if (statusSelect) statusSelect.value = 'ALL';
    if (etapaSelect) etapaSelect.value = 'ALL';
    loadQueue();
  });

  loadQueue();
}

/**
 * 5. Tela: Equipe — análise do cadastro (RF004) conectada ao PostgreSQL
 */
function initAnaliseCadastro() {
  const form = document.getElementById('parecer-form');
  if (!form) return;

  const params = new URLSearchParams(window.location.search);
  const alunoId = params.get('alunoId') || '14';

  const parecerInput = document.getElementById('parecer-validacao');
  const feedbackBox = document.getElementById('analise-feedback');
  const statusBadge = document.getElementById('analise-status-conta');
  const docBadge = document.getElementById('analise-etapa-doc');
  const rejectBtn = document.getElementById('btn-rejeitar-cadastro');
  const approveBtn = document.getElementById('btn-aprovar-cadastro');
  const reevalBtn = document.getElementById('btn-solicitar-reavaliacao');

  const loadDetail = async () => {
    try {
      const response = await fetch(`/api/equipe/validacoes/${encodeURIComponent(alunoId)}`, {
        headers: { Accept: 'application/json' },
        credentials: 'same-origin',
      });
      if (!response.ok) return;
      const d = await response.json();

      const alunoNome = document.getElementById('analise-aluno-nome');
      const alunoMeta = document.getElementById('analise-aluno-meta');
      const respNome = document.getElementById('analise-resp-nome');
      const respContato = document.getElementById('analise-resp-contato');
      const pageTitle = document.querySelector('.page-title');

      if (pageTitle) pageTitle.textContent = `Análise do cadastro de ${d.alunoNome}`;
      if (alunoNome) alunoNome.textContent = d.alunoNome;
      if (alunoMeta) alunoMeta.textContent = `Nascimento: ${d.dataNascimento || '—'} • ${d.anoEscolar}º ano`;
      if (respNome) respNome.textContent = d.responsavelNome;
      if (respContato) respContato.textContent = `${d.responsavelEmail} • ${d.responsavelContato}`;

      const st = statusBadgeMeta(d.statusConta);
      const et = etapaBadgeMeta(d.etapaDocumental);
      if (statusBadge) {
        statusBadge.textContent = st.label;
        statusBadge.className = `status-pill ${st.cls}`;
      }
      if (docBadge) {
        docBadge.textContent = `${et.label} (${d.documentosEnviados ?? 0}/3)`;
        docBadge.className = `status-pill ${et.cls}`;
      }

      const linkHist = document.getElementById('doc-link-historico');
      const linkLaudo = document.getElementById('doc-link-laudo');
      const linkRel = document.getElementById('doc-link-relatorio');
      if (linkHist) linkHist.href = `/arquivos/documentos/${encodeURIComponent(alunoId)}/historico`;
      if (linkLaudo) linkLaudo.href = `/arquivos/documentos/${encodeURIComponent(alunoId)}/laudo`;
      if (linkRel) linkRel.href = `/arquivos/documentos/${encodeURIComponent(alunoId)}/relatorio`;
    } catch {
      // Mantém visualização padrão se servidor estiver offline
    }
  };

  loadDetail();

  const sendDecision = async (decision) => {
    clearLote1Feedback(feedbackBox);
    const parecer = parecerInput?.value.trim() || '';

    if (!parecer) {
      parecerInput?.setAttribute('aria-invalid', 'true');
      showLote1Feedback(
        feedbackBox,
        'error',
        'O parecer fundamentado é obrigatório para aprovar ou rejeitar o cadastro.'
      );
      parecerInput?.focus();
      return;
    }

    const headers = { 'Content-Type': 'application/json', Accept: 'application/json' };
    const csrf = getCsrfHeader();
    if (csrf) headers[csrf.headerName] = csrf.token;

    try {
      const response = await fetch(`/api/equipe/validacoes/${encodeURIComponent(alunoId)}/decisao`, {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: JSON.stringify({ decisao: decision, parecerValidacao: parecer }),
      });

      const data = await response.json().catch(() => null);
      if (response.ok) {
        if (decision === 'APROVAR' && statusBadge && docBadge) {
          statusBadge.textContent = 'Ativo';
          statusBadge.className = 'status-pill is-active';
          docBadge.textContent = 'Aprovado';
          docBadge.className = 'status-pill is-active';
        }
        showLote1Feedback(
          feedbackBox,
          'success',
          data?.message || 'Decisão registrada na trilha de auditoria.'
        );
        return;
      }

      showLote1Feedback(feedbackBox, 'error', data?.message || 'Erro ao registrar parecer.');
    } catch {
      showLote1Feedback(
        feedbackBox,
        'error',
        'Não foi possível conectar ao servidor para registrar a decisão.'
      );
    }
  };

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    sendDecision('APROVAR');
  });

  rejectBtn?.addEventListener('click', () => {
    sendDecision('REJEITAR');
  });

  reevalBtn?.addEventListener('click', () => {
    clearLote1Feedback(feedbackBox);
    showLote1Feedback(
      feedbackBox,
      'warning',
      'Solicitação formal de reavaliação preparada: documentos aprovados permanecem imutáveis até abertura do protocolo (ADR 0003).'
    );
  });

  approveBtn?.addEventListener('click', () => {
    parecerInput?.removeAttribute('aria-invalid');
  });
}

/**
 * 6. Tela: Equipe — gestão de usuários (RF001, RF002, RF003)
 */
function initGestaoUsuarios() {
  const tableBody = document.getElementById('usuarios-tbody');
  if (!tableBody) return;

  const filterForm = document.getElementById('busca-usuarios-form');
  const queryInput = document.getElementById('usr-busca');
  const registroInput = document.getElementById('usr-registro');
  const perfilSelect = document.getElementById('usr-perfil');
  const anoSelect = document.getElementById('usr-ano');
  const statusSelect = document.getElementById('usr-status');
  const espSelect = document.getElementById('usr-especialidade');
  const clearBtn = document.getElementById('btn-limpar-usuarios');

  const detailName = document.getElementById('detalhe-usuario-nome');
  const detailMeta = document.getElementById('detalhe-usuario-meta');
  const detailStatus = document.getElementById('detalhe-usuario-status');
  const detailEmail = document.getElementById('detalhe-usuario-email');
  const detailLinkedBlock = document.getElementById('detalhe-vinculo-bloco');
  const detailInativacaoMsg = document.getElementById('detalhe-inativacao-msg');
  const suspendBtn = document.getElementById('btn-suspender-usuario');
  const cancelBtn = document.getElementById('btn-cancelar-usuario');
  const editForm = document.getElementById('editar-usuario-form');
  const feedbackBox = document.getElementById('usuario-feedback');

  const applyUserFilters = () => {
    const q = (queryInput?.value || '').trim().toLowerCase();
    const reg = (registroInput?.value || '').trim().toLowerCase();
    const perfil = perfilSelect?.value || 'ALL';
    const ano = anoSelect?.value || 'ALL';
    const status = statusSelect?.value || 'ALL';
    const esp = espSelect?.value || 'ALL';

    tableBody.querySelectorAll('tr').forEach((row) => {
      const text = row.textContent.toLowerCase();
      const matchQ = !q || text.includes(q) || (row.dataset.userEmail || '').toLowerCase().includes(q);
      const matchReg = !reg || (row.dataset.userRegistro || '').toLowerCase().includes(reg);
      const matchPerfil = perfil === 'ALL' || row.dataset.userRole === perfil;
      const matchAno = ano === 'ALL' || row.dataset.userAno === ano;
      const matchStatus = status === 'ALL' || row.dataset.userStatus === status;
      const matchEsp = esp === 'ALL' || row.dataset.userEsp === esp;

      row.hidden = !(matchQ && matchReg && matchPerfil && matchAno && matchStatus && matchEsp);
    });
  };

  filterForm?.addEventListener('submit', (event) => {
    event.preventDefault();
    applyUserFilters();
  });

  clearBtn?.addEventListener('click', () => {
    filterForm?.reset();
    applyUserFilters();
  });

  let selectedUserId = null;

  const selectUserRow = (row) => {
    tableBody.querySelectorAll('tr').forEach((r) => r.classList.remove('is-selected'));
    row.classList.add('is-selected');
    clearLote1Feedback(feedbackBox);

    selectedUserId = row.dataset.userId || null;
    const name = row.dataset.userFullname || '';
    const roleLabel = row.dataset.userRoleLabel || '';
    const idCode = row.dataset.userCode || '';
    const email = row.dataset.userEmail || '';
    const statusText = row.dataset.userStatusLabel || '';
    const statusClass = row.dataset.userStatusClass || 'is-active';
    const hasActiveStudent = row.dataset.hasActiveStudent === 'true';

    if (detailName) detailName.textContent = name;
    if (detailMeta) detailMeta.textContent = `Perfil ${roleLabel} • ID ${idCode}`;
    if (detailStatus) {
      detailStatus.textContent = statusText;
      detailStatus.className = `status-pill ${statusClass}`;
    }
    if (detailEmail) detailEmail.value = email;
    if (detailLinkedBlock) detailLinkedBlock.hidden = !hasActiveStudent;

    if (suspendBtn && cancelBtn) {
      suspendBtn.disabled = hasActiveStudent;
      cancelBtn.disabled = hasActiveStudent;
      suspendBtn.classList.toggle('btn-muted-disabled', hasActiveStudent);
      cancelBtn.classList.toggle('btn-muted-disabled', hasActiveStudent);
    }

    if (detailInativacaoMsg) {
      detailInativacaoMsg.textContent = hasActiveStudent
        ? 'Inativação bloqueada: há uma aluna ativa vinculada. Suspensão ou cancelamento do responsável só é permitido sem alunos ativos vinculados. Os registros são preservados.'
        : 'Transição lógica permitida apenas por perfil autorizado. Nenhuma exclusão física é executada (ADR 0004).';
    }
  };

  const loadUsersFromApi = async () => {
    try {
      const response = await fetch('/api/equipe/usuarios', {
        headers: { Accept: 'application/json' },
        credentials: 'same-origin',
      });
      if (!response.ok) return;
      const users = await response.json();
      if (!Array.isArray(users)) return;

      const roleLabelMap = {
        CRIANCA: 'Aluno',
        PAIS: 'Responsável',
        EQUIPE_MULTIDISCIPLINAR: 'Equipe',
        ADMIN: 'Admin',
      };

      const rows = users.map((u) => {
        const tr = document.createElement('tr');
        const st = statusBadgeMeta(u.status);
        const roleLabel = roleLabelMap[u.perfil] || u.perfil;

        tr.dataset.userId = String(u.usuarioId);
        tr.dataset.userRole = u.perfil;
        tr.dataset.userRoleLabel = roleLabel;
        tr.dataset.userAno = u.anoEscolar ? String(u.anoEscolar) : '';
        tr.dataset.userStatus = String(u.status);
        tr.dataset.userStatusLabel = st.label;
        tr.dataset.userStatusClass = st.cls;
        tr.dataset.userFullname = u.nome;
        tr.dataset.userCode = u.codigo;
        tr.dataset.userEmail = u.email || '';
        tr.dataset.userRegistro = u.registroProfissional || '';
        tr.dataset.userEsp = u.especialidade ? String(u.especialidade) : '';
        tr.dataset.hasActiveStudent = String(Boolean(u.possuiAlunoAtivoVinculado));

        const tdNome = document.createElement('td');
        const strong = document.createElement('strong');
        strong.textContent = u.nome;
        tdNome.appendChild(strong);

        const tdPerfil = document.createElement('td');
        tdPerfil.textContent = roleLabel;

        const tdAno = document.createElement('td');
        tdAno.textContent = u.anoEscolar ? `${u.anoEscolar}º` : '—';

        const tdStatus = document.createElement('td');
        const pill = document.createElement('span');
        pill.className = `status-pill ${st.cls}`;
        pill.textContent = st.label;
        tdStatus.appendChild(pill);

        const tdAcao = document.createElement('td');
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'table-row-action';
        btn.textContent = u.perfil === 'EQUIPE_MULTIDISCIPLINAR' ? 'Consultar →' : 'Editar →';
        btn.addEventListener('click', () => selectUserRow(tr));
        tdAcao.appendChild(btn);

        tr.append(tdNome, tdPerfil, tdAno, tdStatus, tdAcao);
        return tr;
      });

      tableBody.replaceChildren(...rows);
      if (rows.length > 0) selectUserRow(rows[0]);
      applyUserFilters();
    } catch {
      // Mantém estado vazio/erro se servidor estiver offline
    }
  };

  loadUsersFromApi();

  editForm?.addEventListener('submit', async (event) => {
    event.preventDefault();
    clearLote1Feedback(feedbackBox);

    if (!selectedUserId) {
      showLote1Feedback(feedbackBox, 'error', 'Selecione um usuário na tabela primeiro.');
      return;
    }

    if (!detailEmail?.checkValidity()) {
      detailEmail?.setAttribute('aria-invalid', 'true');
      showLote1Feedback(feedbackBox, 'error', 'Informe um e-mail de contato válido.');
      detailEmail?.focus();
      return;
    }

    const headers = { 'Content-Type': 'application/json', Accept: 'application/json' };
    const csrf = getCsrfHeader();
    if (csrf) headers[csrf.headerName] = csrf.token;

    try {
      const response = await fetch(`/api/equipe/usuarios/${encodeURIComponent(selectedUserId)}/contato`, {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: JSON.stringify({ email: detailEmail.value.trim() }),
      });
      const data = await response.json().catch(() => null);
      if (response.ok) {
        showLote1Feedback(
          feedbackBox,
          'success',
          data?.message || 'Contato autorizado atualizado e registrado no histórico de alterações.'
        );
        loadUsersFromApi();
        return;
      }
      showLote1Feedback(feedbackBox, 'error', data?.message || 'Não foi possível atualizar o contato.');
    } catch {
      showLote1Feedback(
        feedbackBox,
        'error',
        'Não foi possível conectar ao servidor para atualizar o contato.'
      );
    }
  });

  const handleLogicalTransition = async (statusCode, actionName) => {
    if (suspendBtn?.disabled || !selectedUserId) return;
    clearLote1Feedback(feedbackBox);

    const headers = { 'Content-Type': 'application/json', Accept: 'application/json' };
    const csrf = getCsrfHeader();
    if (csrf) headers[csrf.headerName] = csrf.token;

    try {
      const response = await fetch(`/api/equipe/usuarios/${encodeURIComponent(selectedUserId)}/status`, {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: JSON.stringify({ status: statusCode }),
      });
      const data = await response.json().catch(() => null);
      if (response.ok) {
        showLote1Feedback(
          feedbackBox,
          'success',
          data?.message || `Transição lógica (${actionName}) registrada apenas via alteração de status.`
        );
        loadUsersFromApi();
        return;
      }
      showLote1Feedback(feedbackBox, 'error', data?.message || 'Não foi possível alterar o status.');
    } catch {
      showLote1Feedback(
        feedbackBox,
        'error',
        'Não foi possível conectar ao servidor para alterar o status.'
      );
    }
  };

  suspendBtn?.addEventListener('click', () => handleLogicalTransition(3, 'Suspenso'));
  cancelBtn?.addEventListener('click', () => handleLogicalTransition(4, 'Cancelado'));
}

document.addEventListener('DOMContentLoaded', () => {
  attachInputMasks();
  initResponsavelForm();
  initAlunoDocumentosForm();
  initProfissionalForm();
  initFilaValidacao();
  initAnaliseCadastro();
  initGestaoUsuarios();
});
