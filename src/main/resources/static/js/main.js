/**
 * CESMAC — Apoio à aprendizagem
 * Script modular para interações de UI, acessibilidade e autenticação via API REST.
 */

'use strict';

const STORAGE_KEYS = {
  fontSize: 'cesmac_a11y_font_size',
  highContrast: 'cesmac_a11y_high_contrast',
};

const API_ENDPOINTS = {
  login: '/api/auth/login',
};

/**
 * Exibe mensagens de feedback acessíveis na área reservada do formulário de login.
 * @param {HTMLElement} container
 * @param {'error' | 'warning' | 'success'} type
 * @param {string} message
 */
function showFormFeedback(container, type, message) {
  if (!container) return;

  container.className = `form-feedback is-${type}`;
  container.setAttribute('role', type === 'error' ? 'alert' : 'status');
  container.textContent = message;
  container.hidden = false;
}

/**
 * Limpa a área de feedback do formulário.
 * @param {HTMLElement} container
 */
function clearFormFeedback(container) {
  if (!container) return;

  container.hidden = true;
  container.textContent = '';
  container.className = 'form-feedback';
}

/**
 * Alterna a visibilidade do campo de senha de forma acessível.
 */
function initPasswordToggle() {
  const passwordInput = document.getElementById('senha');
  const toggleButton = document.getElementById('toggle-password');
  const eyeShow = document.getElementById('eye-icon-show');
  const eyeHide = document.getElementById('eye-icon-hide');

  if (!passwordInput || !toggleButton) return;

  toggleButton.addEventListener('click', () => {
    const isPassword = passwordInput.type === 'password';
    passwordInput.type = isPassword ? 'text' : 'password';

    toggleButton.setAttribute('aria-pressed', String(isPassword));
    toggleButton.setAttribute('aria-label', isPassword ? 'Ocultar senha' : 'Mostrar senha');

    if (eyeShow && eyeHide) {
      eyeShow.hidden = isPassword;
      eyeHide.hidden = !isPassword;
    }
  });
}

/**
 * Inicializa o menu de acessibilidade (tamanho de fonte e alto contraste)
 * com persistência em localStorage e suporte a teclado.
 */
function initAccessibilityMenu() {
  const toggleBtn = document.getElementById('a11y-toggle');
  const menu = document.getElementById('a11y-menu');
  const fontButtons = document.querySelectorAll('[data-font-size]');
  const contrastSwitch = document.getElementById('high-contrast-toggle');
  const root = document.documentElement;

  if (!toggleBtn || !menu) return;

  const applyFontSize = (size) => {
    const isLarge = size === 'large';
    root.classList.toggle('font-large', isLarge);

    fontButtons.forEach((btn) => {
      const selected = btn.dataset.fontSize === (isLarge ? 'large' : 'normal');
      btn.setAttribute('aria-pressed', String(selected));
    });
  };

  const applyHighContrast = (enabled) => {
    root.classList.toggle('high-contrast', enabled);
    if (contrastSwitch) {
      contrastSwitch.setAttribute('aria-checked', String(enabled));
    }
  };

  // Restaura preferências salvas
  try {
    const savedFontSize = localStorage.getItem(STORAGE_KEYS.fontSize) || 'normal';
    const savedContrast = localStorage.getItem(STORAGE_KEYS.highContrast) === 'true';
    applyFontSize(savedFontSize);
    applyHighContrast(savedContrast);
  } catch {
    // Segue sem persistência se localStorage estiver bloqueado
  }

  const setMenuOpen = (open) => {
    menu.hidden = !open;
    toggleBtn.setAttribute('aria-expanded', String(open));
  };

  toggleBtn.addEventListener('click', (event) => {
    event.stopPropagation();
    const isOpen = toggleBtn.getAttribute('aria-expanded') === 'true';
    setMenuOpen(!isOpen);
  });

  fontButtons.forEach((button) => {
    button.addEventListener('click', () => {
      const size = button.dataset.fontSize === 'large' ? 'large' : 'normal';
      applyFontSize(size);
      try {
        localStorage.setItem(STORAGE_KEYS.fontSize, size);
      } catch {
        // Ignora erro de armazenamento
      }
    });
  });

  if (contrastSwitch) {
    contrastSwitch.addEventListener('click', () => {
      const nextState = contrastSwitch.getAttribute('aria-checked') !== 'true';
      applyHighContrast(nextState);
      try {
        localStorage.setItem(STORAGE_KEYS.highContrast, String(nextState));
      } catch {
        // Ignora erro de armazenamento
      }
    });
  }

  document.addEventListener('click', (event) => {
    if (!menu.hidden && !menu.contains(event.target) && !toggleBtn.contains(event.target)) {
      setMenuOpen(false);
    }
  });

  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && !menu.hidden) {
      setMenuOpen(false);
      toggleBtn.focus();
    }
  });
}

/**
 * Garante fallback visual limpo caso ./assets/hero-apoio.jpg ainda não exista.
 */
function initHeroImageFallback() {
  const mediaContainer = document.getElementById('hero-media-container');
  const heroImage = document.getElementById('hero-image');

  if (!mediaContainer || !heroImage) return;

  const activateFallback = () => {
    mediaContainer.classList.add('is-fallback');
  };

  heroImage.addEventListener('error', activateFallback);

  if (heroImage.complete && heroImage.naturalWidth === 0) {
    activateFallback();
  }
}

/**
 * Envia as credenciais de login para a API REST (back-end conectado ao PostgreSQL).
 * Trata os códigos HTTP esperados:
 *  - 200: Autenticação realizada com sucesso
 *  - 401: E-mail ou senha inválidos
 *  - 403: Cadastro ainda pendente de validação pela equipe
 *
 * @param {SubmitEvent} event
 */
async function handleLogin(event) {
  event.preventDefault();

  const form = event.currentTarget;
  const emailInput = form.querySelector('#email');
  const senhaInput = form.querySelector('#senha');
  const submitButton = form.querySelector('#login-submit');
  const submitLabel = submitButton?.querySelector('.btn-label');
  const feedbackBox = document.getElementById('login-feedback');

  clearFormFeedback(feedbackBox);
  emailInput.removeAttribute('aria-invalid');
  senhaInput.removeAttribute('aria-invalid');

  const email = emailInput.value.trim();
  const senha = senhaInput.value;

  // Validação acessível básica antes da chamada de rede
  if (!email || !emailInput.checkValidity()) {
    emailInput.setAttribute('aria-invalid', 'true');
    showFormFeedback(feedbackBox, 'error', 'Informe um endereço de e-mail válido.');
    emailInput.focus();
    return;
  }

  if (!senha) {
    senhaInput.setAttribute('aria-invalid', 'true');
    showFormFeedback(feedbackBox, 'error', 'Digite sua senha para continuar.');
    senhaInput.focus();
    return;
  }

  const endpoint = form.getAttribute('action') || API_ENDPOINTS.login;

  if (submitButton) submitButton.disabled = true;
  if (submitLabel) submitLabel.textContent = 'Entrando...';

  try {
    const response = await fetch(endpoint, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Accept: 'application/json',
      },
      credentials: 'same-origin',
      body: JSON.stringify({ email, senha }),
    });

    let payload = null;
    try {
      payload = await response.json();
    } catch {
      payload = null;
    }

    // 200 OK: Autenticação aprovada pelo servidor/PostgreSQL
    if (response.status === 200) {
      showFormFeedback(
        feedbackBox,
        'success',
        payload?.message || 'Acesso liberado! Redirecionando para o painel...'
      );

      if (payload?.redirectUrl) {
        window.location.assign(payload.redirectUrl);
      }
      return;
    }

    // 401 Unauthorized: Credenciais incorretas
    if (response.status === 401) {
      emailInput.setAttribute('aria-invalid', 'true');
      senhaInput.setAttribute('aria-invalid', 'true');
      showFormFeedback(
        feedbackBox,
        'error',
        payload?.message || 'E-mail ou senha inválidos. Verifique os dados e tente novamente.'
      );
      senhaInput.focus();
      return;
    }

    // 403 Forbidden: Cadastro aguardando validação pela equipe do Cesmac
    if (response.status === 403) {
      showFormFeedback(
        feedbackBox,
        'warning',
        payload?.message ||
          'Seu cadastro ainda está pendente de validação pela equipe do Cesmac. Aguarde a liberação ou procure nossa equipe.'
      );
      return;
    }

    // Outros códigos HTTP inesperados
    showFormFeedback(
      feedbackBox,
      'error',
      payload?.message || 'Não foi possível concluir o acesso agora. Tente novamente em instantes.'
    );
  } catch {
    // Falha de rede ou back-end ainda não conectado
    showFormFeedback(
      feedbackBox,
      'error',
      'Não foi possível conectar ao servidor de autenticação. Verifique sua conexão e tente novamente.'
    );
  } finally {
    if (submitButton) submitButton.disabled = false;
    if (submitLabel) submitLabel.textContent = 'Entrar na plataforma';
  }
}

/**
 * Inicializa o formulário de login e os pontos de extensão de cadastro/ajuda.
 */
function initLoginAndNavigation() {
  const loginForm = document.getElementById('login-form');
  const feedbackBox = document.getElementById('login-feedback');

  if (loginForm) {
    loginForm.addEventListener('submit', handleLogin);

    // Remove marcações de erro ao digitar novamente
    loginForm.querySelectorAll('input').forEach((input) => {
      input.addEventListener('input', () => {
        input.removeAttribute('aria-invalid');
        if (feedbackBox && !feedbackBox.hidden && feedbackBox.classList.contains('is-error')) {
          clearFormFeedback(feedbackBox);
        }
      });
    });
  }

  // Navegação dos perfis de primeiro acesso para as telas de cadastro
  const perfilRoutes = {
    RESPONSAVEL: '/cadastro-responsavel.html',
    ALUNO: '/cadastro-aluno.html',
    PROFISSIONAL: '/cadastro-profissional.html',
  };

  document.querySelectorAll('[data-perfil]').forEach((link) => {
    link.addEventListener('click', (event) => {
      const perfil = link.dataset.perfil;
      const customEvent = new CustomEvent('cesmac:selecionar-perfil', {
        detail: { perfil },
        cancelable: true,
      });

      document.dispatchEvent(customEvent);

      const href = link.getAttribute('href');
      if (!href || href.startsWith('#')) {
        const targetRoute = perfilRoutes[perfil];
        if (targetRoute) {
          event.preventDefault();
          window.location.assign(targetRoute);
        }
      }
    });
  });
}

document.addEventListener('DOMContentLoaded', () => {
  initPasswordToggle();
  initAccessibilityMenu();
  initHeroImageFallback();
  initLoginAndNavigation();
  initSecureLogoutAndSession();
});

/**
 * Intercepta formulários de logout para enviar o cabeçalho CSRF (X-XSRF-TOKEN)
 * e atualiza a identificação do usuário autenticado no cabeçalho via /api/auth/me.
 */
function initSecureLogoutAndSession() {
  const getCsrfToken = () => {
    const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
    return match ? decodeURIComponent(match[1]) : null;
  };

  document.querySelectorAll('form[action="/logout"]').forEach((logoutForm) => {
    logoutForm.addEventListener('submit', async (event) => {
      event.preventDefault();
      const headers = { Accept: 'application/json' };
      const token = getCsrfToken();
      if (token) {
        headers['X-XSRF-TOKEN'] = token;
      }
      try {
        await fetch('/logout', {
          method: 'POST',
          headers,
          credentials: 'same-origin',
        });
      } finally {
        window.location.assign('/index.html');
      }
    });
  });

  const profileNameEl = document.querySelector('.profile-name');
  const profileRoleEl = document.querySelector('.profile-role');
  if (profileNameEl || profileRoleEl) {
    fetch('/api/auth/me', { headers: { Accept: 'application/json' }, credentials: 'same-origin' })
      .then((res) => (res.ok ? res.json() : null))
      .then((user) => {
        if (!user) return;
        const roleLabels = {
          EQUIPE_MULTIDISCIPLINAR: 'Equipe',
          ADMIN: 'Administrador',
          PAIS: 'Responsável',
          CRIANCA: 'Aluno',
        };
        if (profileNameEl && user.email) profileNameEl.textContent = user.email.split('@')[0];
        if (profileRoleEl && user.perfil) profileRoleEl.textContent = roleLabels[user.perfil] || user.perfil;
      })
      .catch(() => {
        // Sem sessão ativa
      });
  }
}
