/**
 * CESMAC — Apoio à aprendizagem
 * Módulo de edição e publicação de guias orientativos (Equipe Multidisciplinar - RF010).
 * Alinhado a Spec 0005, ADR 0002 (apoio.guia_orientativo), ADR 0003 e ADR 0004.
 */

'use strict';

const GUIA_STATUS_MAP = {
  '1': { label: 'Rascunho', className: 'is-draft' },
  '2': { label: 'Publicado', className: 'is-published' },
  '3': { label: 'Arquivado', className: 'is-archived' },
};

const MAX_PDF_BYTES = 10 * 1024 * 1024; // 10 MB

/**
 * Obtém token CSRF de meta tag ou cookie (compatível com Spring Security).
 * @returns {{ headerName: string, token: string } | null}
 */
function getCsrfConfig() {
  const metaToken = document.querySelector('meta[name="_csrf"]')?.getAttribute('content');
  const metaHeader = document.querySelector('meta[name="_csrf_header"]')?.getAttribute('content');
  if (metaToken && metaHeader) {
    return { headerName: metaHeader, token: metaToken };
  }

  const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
  if (match) {
    return { headerName: 'X-XSRF-TOKEN', token: decodeURIComponent(match[1]) };
  }

  return null;
}

/**
 * Exibe feedback acessível no painel de publicação.
 * @param {HTMLElement} container
 * @param {'error' | 'warning' | 'success'} type
 * @param {string} message
 */
function setGuiaFeedback(container, type, message) {
  if (!container) return;
  container.className = `form-feedback is-${type}`;
  container.setAttribute('role', type === 'error' ? 'alert' : 'status');
  container.textContent = message;
  container.hidden = false;
}

/**
 * Limpa mensagens anteriores no painel de publicação.
 * @param {HTMLElement} container
 */
function resetGuiaFeedback(container) {
  if (!container) return;
  container.hidden = true;
  container.textContent = '';
  container.className = 'form-feedback';
}

/**
 * Sanitiza nós HTML do editor permitindo apenas tags estruturais seguras (sem scripts ou handlers).
 * Proteção contra XSS em conformidade com OWASP A05.
 * @param {HTMLElement} sourceElement
 * @returns {string}
 */
function serializeSafeEditorHtml(sourceElement) {
  const allowedTags = new Set(['H3', 'H4', 'P', 'UL', 'OL', 'LI', 'STRONG', 'B', 'EM', 'I', 'A', 'BR']);
  const cloneRoot = document.createElement('div');

  const sanitizeNode = (node) => {
    if (node.nodeType === Node.TEXT_NODE) {
      return document.createTextNode(node.textContent || '');
    }

    if (node.nodeType !== Node.ELEMENT_NODE) {
      return null;
    }

    const tag = node.tagName.toUpperCase();
    const targetTag = allowedTags.has(tag) ? tag.toLowerCase() : 'p';
    const cleanEl = document.createElement(targetTag);

    if (targetTag === 'a') {
      const href = (node.getAttribute('href') || '').trim();
      if (/^https?:\/\//i.test(href)) {
        cleanEl.setAttribute('href', href);
        cleanEl.setAttribute('rel', 'noopener noreferrer');
        cleanEl.setAttribute('target', '_blank');
      } else {
        cleanEl.setAttribute('href', '#');
      }
    }

    node.childNodes.forEach((child) => {
      const sanitizedChild = sanitizeNode(child);
      if (sanitizedChild) {
        cleanEl.appendChild(sanitizedChild);
      }
    });

    return cleanEl;
  };

  sourceElement.childNodes.forEach((child) => {
    const sanitized = sanitizeNode(child);
    if (sanitized) {
      cloneRoot.appendChild(sanitized);
    }
  });

  return cloneRoot.innerHTML.trim();
}

/**
 * Inicializa menu de perfil no cabeçalho e menu lateral responsivo.
 */
function initHeaderAndSidebarMenus() {
  const profileBtn = document.getElementById('profile-menu-toggle');
  const profileMenu = document.getElementById('profile-menu');
  const sidebarBtn = document.getElementById('sidebar-toggle');
  const sidebar = document.getElementById('app-sidebar');

  if (profileBtn && profileMenu) {
    const setProfileOpen = (open) => {
      profileMenu.hidden = !open;
      profileBtn.setAttribute('aria-expanded', String(open));
    };

    profileBtn.addEventListener('click', (event) => {
      event.stopPropagation();
      setProfileOpen(profileMenu.hidden);
    });

    document.addEventListener('click', (event) => {
      if (!profileMenu.hidden && !profileMenu.contains(event.target) && !profileBtn.contains(event.target)) {
        setProfileOpen(false);
      }
    });

    document.addEventListener('keydown', (event) => {
      if (event.key === 'Escape' && !profileMenu.hidden) {
        setProfileOpen(false);
        profileBtn.focus();
      }
    });
  }

  if (sidebarBtn && sidebar) {
    sidebarBtn.addEventListener('click', () => {
      const nextOpen = !sidebar.classList.contains('is-open');
      sidebar.classList.toggle('is-open', nextOpen);
      sidebarBtn.setAttribute('aria-expanded', String(nextOpen));
    });
  }
}

/**
 * Inicializa a barra de formatação e sincroniza o editor com o campo oculto do formulário.
 * @param {() => void} onDirty
 */
function initRichTextEditor(onDirty) {
  const editor = document.getElementById('guia-conteudo-editor');
  const hiddenTextarea = document.getElementById('guia-conteudo-textual');
  const toolbarButtons = document.querySelectorAll('.editor-toolbar [data-format]');

  if (!editor || !hiddenTextarea) return () => {};

  const syncEditorValue = () => {
    hiddenTextarea.value = serializeSafeEditorHtml(editor);
  };

  syncEditorValue();

  editor.addEventListener('input', () => {
    editor.removeAttribute('aria-invalid');
    syncEditorValue();
    onDirty();
  });

  toolbarButtons.forEach((button) => {
    button.addEventListener('click', () => {
      const format = button.dataset.format;
      editor.focus();

      if (format === 'bold') {
        document.execCommand('bold', false);
      } else if (format === 'italic') {
        document.execCommand('italic', false);
      } else if (format === 'heading') {
        document.execCommand('formatBlock', false, 'h4');
      } else if (format === 'list') {
        document.execCommand('insertUnorderedList', false);
      } else if (format === 'link') {
        const url = window.prompt('Informe a URL completa (começando com https://):', 'https://');
        if (url && /^https?:\/\//i.test(url.trim())) {
          document.execCommand('createLink', false, url.trim());
        }
      }

      syncEditorValue();
      onDirty();
    });
  });

  return syncEditorValue;
}

/**
 * Inicializa substituição segura de PDF opcional (validação de extensão, MIME e tamanho).
 * @param {HTMLElement} feedbackBox
 * @param {() => void} onDirty
 */
function initPdfAttachment(feedbackBox, onDirty) {
  const triggerBtn = document.getElementById('btn-substituir-pdf');
  const fileInput = document.getElementById('guia-pdf-input');
  const currentLink = document.getElementById('guia-pdf-atual');
  const hint = document.getElementById('guia-pdf-hint');

  if (!triggerBtn || !fileInput || !currentLink) return;

  triggerBtn.addEventListener('click', () => {
    fileInput.click();
  });

  fileInput.addEventListener('change', () => {
    resetGuiaFeedback(feedbackBox);
    const file = fileInput.files?.[0];
    if (!file) return;

    const isPdfExtension = file.name.toLowerCase().endsWith('.pdf');
    const isPdfMime = file.type === 'application/pdf' || file.type === '';

    if (!isPdfExtension || !isPdfMime) {
      fileInput.value = '';
      setGuiaFeedback(feedbackBox, 'error', 'Selecione apenas arquivos no formato PDF (.pdf).');
      return;
    }

    if (file.size > MAX_PDF_BYTES) {
      fileInput.value = '';
      setGuiaFeedback(feedbackBox, 'error', 'O arquivo PDF deve ter no máximo 10 MB.');
      return;
    }

    const sizeKb = Math.max(1, Math.round(file.size / 1024));
    currentLink.textContent = `${file.name} • ${sizeKb} KB (pronto para envio)`;
    if (hint) {
      hint.textContent = 'Novo PDF selecionado para envio ao salvar.';
    }
    onDirty();
  });
}

/**
 * Sincroniza o badge de status editorial e configura o modal de pré-visualização.
 * @param {() => void} onDirty
 */
function initStatusAndPreview(onDirty) {
  const statusSelect = document.getElementById('guia-status');
  const statusBadge = document.getElementById('guia-status-badge');
  const previewBtn = document.getElementById('btn-visualizar-guia');
  const previewDialog = document.getElementById('guia-preview-dialog');
  const closePreviewBtn = document.getElementById('btn-fechar-preview');

  const updateStatusBadge = (value) => {
    if (!statusBadge) return;
    const info = GUIA_STATUS_MAP[value] || GUIA_STATUS_MAP['1'];
    statusBadge.textContent = info.label;
    statusBadge.className = `status-pill ${info.className}`;
  };

  if (statusSelect) {
    updateStatusBadge(statusSelect.value);
    statusSelect.addEventListener('change', () => {
      updateStatusBadge(statusSelect.value);
      onDirty();
    });
  }

  if (previewBtn && previewDialog) {
    previewBtn.addEventListener('click', () => {
      const titleInput = document.getElementById('guia-titulo');
      const categorySelect = document.getElementById('guia-categoria');
      const authorInput = document.getElementById('guia-autor');
      const editor = document.getElementById('guia-conteudo-editor');

      const previewTitle = document.getElementById('preview-dialog-title');
      const previewCategory = document.getElementById('preview-category');
      const previewAuthor = document.getElementById('preview-author');
      const previewStatus = document.getElementById('preview-status-pill');
      const previewContent = document.getElementById('preview-content');

      const statusInfo = GUIA_STATUS_MAP[statusSelect?.value || '1'] || GUIA_STATUS_MAP['1'];

      if (previewTitle) previewTitle.textContent = titleInput?.value.trim() || 'Sem título';
      if (previewCategory) {
        previewCategory.textContent = categorySelect?.selectedOptions?.[0]?.textContent || '';
      }
      if (previewAuthor) previewAuthor.textContent = `Autora: ${authorInput?.value || ''}`;
      if (previewStatus) {
        previewStatus.textContent = statusInfo.label;
        previewStatus.className = `status-pill ${statusInfo.className}`;
      }

      if (previewContent && editor) {
        // Renderiza apenas nós sanitizados no modal (sem script/handlers)
        const safeHtml = serializeSafeEditorHtml(editor);
        const parser = new DOMParser();
        const parsedDoc = parser.parseFromString(safeHtml, 'text/html');
        previewContent.replaceChildren(...parsedDoc.body.childNodes);
      }

      if (typeof previewDialog.showModal === 'function') {
        previewDialog.showModal();
      }
    });
  }

  if (closePreviewBtn && previewDialog) {
    closePreviewBtn.addEventListener('click', () => {
      previewDialog.close();
    });
  }

  return updateStatusBadge;
}

/**
 * Inicializa envio do formulário, arquivamento lógico (sem exclusão física - ADR 0004)
 * e proteção contra saída com alterações não salvas.
 */
function initGuiaFormActions() {
  const form = document.getElementById('editar-guia-form');
  const titleInput = document.getElementById('guia-titulo');
  const categorySelect = document.getElementById('guia-categoria');
  const statusSelect = document.getElementById('guia-status');
  const editor = document.getElementById('guia-conteudo-editor');
  const saveButton = document.getElementById('btn-salvar-guia');
  const archiveButton = document.getElementById('btn-arquivar-guia');
  const backLink = document.getElementById('btn-voltar-guia');
  const feedbackBox = document.getElementById('guia-feedback');

  if (!form) return;

  let isDirty = false;
  const markDirty = () => {
    isDirty = true;
  };

  const syncEditorValue = initRichTextEditor(markDirty);
  initPdfAttachment(feedbackBox, markDirty);
  const updateStatusBadge = initStatusAndPreview(markDirty);

  titleInput?.addEventListener('input', () => {
    titleInput.removeAttribute('aria-invalid');
    markDirty();
  });

  categorySelect?.addEventListener('change', markDirty);

  const submitGuia = async ({ overrideStatus } = {}) => {
    resetGuiaFeedback(feedbackBox);
    syncEditorValue();

    const titulo = titleInput?.value.trim() || '';
    const textoLimpo = editor?.textContent.trim() || '';

    if (!titulo) {
      titleInput?.setAttribute('aria-invalid', 'true');
      setGuiaFeedback(feedbackBox, 'error', 'Informe o título do guia antes de salvar.');
      titleInput?.focus();
      return;
    }

    if (!textoLimpo) {
      editor?.setAttribute('aria-invalid', 'true');
      setGuiaFeedback(feedbackBox, 'error', 'O conteúdo textual do guia não pode ficar vazio.');
      editor?.focus();
      return;
    }

    if (overrideStatus && statusSelect) {
      statusSelect.value = overrideStatus;
      updateStatusBadge(overrideStatus);
    }

    const formData = new FormData(form);
    const csrf = getCsrfConfig();
    const headers = { Accept: 'application/json' };
    if (csrf) {
      headers[csrf.headerName] = csrf.token;
    }

    const saveLabel = saveButton?.querySelector('.btn-label');
    if (saveButton) saveButton.disabled = true;
    if (archiveButton) archiveButton.disabled = true;
    if (saveLabel) saveLabel.textContent = 'Salvando...';

    try {
      const response = await fetch(form.getAttribute('action') || '/api/equipe/guias/1', {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: formData,
      });

      let payload = null;
      try {
        payload = await response.json();
      } catch {
        payload = null;
      }

      if (response.ok) {
        isDirty = false;
        setGuiaFeedback(
          feedbackBox,
          'success',
          payload?.message || 'Alterações salvas e registradas na trilha de auditoria.'
        );
        return;
      }

      if (response.status === 401 || response.status === 403) {
        setGuiaFeedback(
          feedbackBox,
          'error',
          payload?.message || 'Acesso restrito a profissionais ativos da Equipe Multidisciplinar.'
        );
        return;
      }

      setGuiaFeedback(
        feedbackBox,
        'error',
        payload?.message || 'Não foi possível salvar o guia. Verifique os campos e tente novamente.'
      );
    } catch {
      setGuiaFeedback(
        feedbackBox,
        'error',
        'Não foi possível conectar ao servidor Spring Boot para salvar o guia.'
      );
    } finally {
      if (saveButton) saveButton.disabled = false;
      if (archiveButton) archiveButton.disabled = false;
      if (saveLabel) saveLabel.textContent = 'Salvar alterações';
    }
  };

  // Carrega dados reais do guia no PostgreSQL via GET /api/equipe/guias/{id}
  const params = new URLSearchParams(window.location.search);
  const guiaId = params.get('id') || form.querySelector('input[name="guiaId"]')?.value || '1';
  form.setAttribute('action', `/api/equipe/guias/${encodeURIComponent(guiaId)}`);

  fetch(`/api/equipe/guias/${encodeURIComponent(guiaId)}`, {
    headers: { Accept: 'application/json' },
    credentials: 'same-origin',
  })
    .then((res) => (res.ok ? res.json() : null))
    .then((guia) => {
      if (!guia) return;
      if (titleInput && guia.titulo) titleInput.value = guia.titulo;
      if (categorySelect && guia.categoriaTema) categorySelect.value = String(guia.categoriaTema);
      if (statusSelect && guia.statusPublicacao) {
        statusSelect.value = String(guia.statusPublicacao);
        updateStatusBadge(statusSelect.value);
      }
      const autorInput = document.getElementById('guia-autor');
      if (autorInput && guia.autorNome) autorInput.value = guia.autorNome;
      if (editor && guia.conteudoTextual) {
        const parser = new DOMParser();
        const parsed = parser.parseFromString(guia.conteudoTextual, 'text/html');
        editor.replaceChildren(...parsed.body.childNodes);
        syncEditorValue();
      }
    })
    .catch(() => {
      // Mantém estado atual caso não autenticado
    });

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    submitGuia();
  });

  // Arquivamento lógico (ADR 0004: sem DELETE físico, altera status para 3 - Arquivado)
  archiveButton?.addEventListener('click', () => {
    const confirmed = window.confirm(
      'Deseja arquivar este guia? Ele será ocultado na central dos pais, preservando o artigo e a autoria.'
    );
    if (!confirmed) return;
    submitGuia({ overrideStatus: '3' });
  });

  backLink?.addEventListener('click', (event) => {
    if (isDirty) {
      const leave = window.confirm('Existem alterações não salvas. Deseja voltar sem salvar?');
      if (!leave) {
        event.preventDefault();
      }
    }
  });
}

document.addEventListener('DOMContentLoaded', () => {
  initHeaderAndSidebarMenus();
  initGuiaFormActions();
});
