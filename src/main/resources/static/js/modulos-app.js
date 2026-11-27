/**
 * CESMAC — Apoio à aprendizagem
 * Integração front-end dos Lotes 2–4 com os endpoints reais da API REST (/api/**).
 * Diretrizes:
 * - Renderização segura via textContent / createElement (OWASP A03 / XSS).
 * - Envio do token CSRF (X-XSRF-TOKEN) em todas as requisições de escrita.
 * - Zero métricas/notas/rankings (RNF02) e zero exclusão física (ADR 0004).
 */
(function () {
  "use strict";

  function lerCookie(nome) {
    var partes = document.cookie ? document.cookie.split(";") : [];
    for (var i = 0; i < partes.length; i += 1) {
      var par = partes[i].trim();
      if (par.indexOf(nome + "=") === 0) {
        return decodeURIComponent(par.substring(nome.length + 1));
      }
    }
    return "";
  }

  function headersJson() {
    var headers = {
      Accept: "application/json",
      "Content-Type": "application/json",
    };
    var csrf = lerCookie("XSRF-TOKEN");
    if (csrf) headers["X-XSRF-TOKEN"] = csrf;
    return headers;
  }

  function headersMultipart() {
    var headers = { Accept: "application/json" };
    var csrf = lerCookie("XSRF-TOKEN");
    if (csrf) headers["X-XSRF-TOKEN"] = csrf;
    return headers;
  }

  function formatarDataHora(iso) {
    if (!iso) return "—";
    var d = new Date(iso);
    if (isNaN(d.getTime())) return String(iso);
    return (
      d.toLocaleDateString("pt-BR") +
      " · " +
      d.toLocaleTimeString("pt-BR", { hour: "2-digit", minute: "2-digit" })
    );
  }

  function garantirFeedback(container, id) {
    var el = document.getElementById(id);
    if (!el && container) {
      el = document.createElement("div");
      el.id = id;
      el.className = "form-feedback";
      el.setAttribute("role", "status");
      el.setAttribute("aria-live", "polite");
      el.hidden = true;
      container.insertBefore(el, container.firstChild);
    }
    return el;
  }

  function mostrarFeedback(el, tipo, texto) {
    if (!el) return;
    el.hidden = false;
    el.className = "form-feedback is-" + tipo;
    el.textContent = texto;
  }

  function criarPill(texto, classe) {
    var span = document.createElement("span");
    span.className = "status-pill " + (classe || "is-analysis");
    span.textContent = texto;
    return span;
  }

  function paginaAtual() {
    var path = window.location.pathname || "";
    var partes = path.split("/");
    return (partes[partes.length - 1] || "").toLowerCase();
  }

  // =========================================================================
  // 1. ALUNO — INÍCIO / CATÁLOGO DE MATERIAIS ADAPTADOS (RF005 / RNF02)
  // =========================================================================
  function initAlunoInicio() {
    var grid = document.querySelector(".material-grid");
    if (!grid) return;

    var buscaInput = document.getElementById("aluno-busca-material");
    var midiaSelect = document.getElementById("aluno-filtro-midia");
    var focoSelect = document.getElementById("aluno-filtro-foco");
    var todos = [];

    function renderizar() {
      var q = buscaInput ? buscaInput.value.trim().toLowerCase() : "";
      var midia = midiaSelect ? midiaSelect.value : "";
      var foco = focoSelect ? focoSelect.value : "";

      var filtrados = todos.filter(function (item) {
        var okQ = !q || (item.titulo || "").toLowerCase().indexOf(q) !== -1;
        var okM = !midia || midia === "ALL" || String(item.tipoMidia) === String(midia);
        var okF = !foco || foco === "ALL" || String(item.focoConteudo) === String(foco);
        return okQ && okM && okF;
      });

      grid.textContent = "";
      if (!filtrados.length) {
        var vazio = document.createElement("p");
        vazio.className = "field-hint";
        vazio.textContent = "Nenhum material adaptado encontrado para o filtro selecionado.";
        grid.appendChild(vazio);
        return;
      }

      filtrados.forEach(function (m) {
        var card = document.createElement("article");
        card.className = "material-card";

        var meta = document.createElement("div");
        meta.className = "material-card-meta";
        meta.appendChild(criarPill(m.tipoMidiaRotulo || "Material", "is-analysis"));
        meta.appendChild(criarPill(m.focoConteudoRotulo || "Geral", "is-active"));
        card.appendChild(meta);

        var h3 = document.createElement("h3");
        h3.className = "material-card-title";
        h3.textContent = m.titulo;
        card.appendChild(h3);

        if (m.componenteAssistivoVinculado) {
          var assist = document.createElement("p");
          assist.className = "field-hint";
          assist.textContent = "Apoio assistivo: " + m.componenteAssistivoVinculado;
          card.appendChild(assist);
        }

        var link = document.createElement("a");
        link.className = "btn-secondary btn-secondary--link";
        link.href = "aluno-material-video.html?id=" + encodeURIComponent(String(m.id));
        link.textContent = "Abrir material →";
        card.appendChild(link);

        grid.appendChild(card);
      });
    }

    fetch("/api/materiais", { credentials: "same-origin", headers: { Accept: "application/json" } })
      .then(function (r) {
        if (!r.ok) return null;
        return r.json();
      })
      .then(function (lista) {
        if (!Array.isArray(lista)) return;
        todos = lista;
        renderizar();
      })
      .catch(function () {});

    [buscaInput, midiaSelect, focoSelect].forEach(function (el) {
      if (el) {
        el.addEventListener("input", renderizar);
        el.addEventListener("change", renderizar);
      }
    });
  }

  // =========================================================================
  // 2. EQUIPE — CATÁLOGO E EDIÇÃO DE MATERIAIS ADAPTADOS (RF005)
  // =========================================================================
  function initEquipeCatalogo() {
    var tbody = document.querySelector("main tbody");
    if (!tbody) return;

    var fTitulo = document.getElementById("cat-titulo");
    var fMidia = document.getElementById("cat-midia");
    var fFoco = document.getElementById("cat-foco");
    var fStatus = document.getElementById("cat-status");
    var todos = [];

    function renderizar() {
      var q = fTitulo ? fTitulo.value.trim().toLowerCase() : "";
      var m = fMidia ? fMidia.value : "";
      var f = fFoco ? fFoco.value : "";
      var s = fStatus ? fStatus.value : "";

      var lista = todos.filter(function (item) {
        var okQ = !q || (item.titulo || "").toLowerCase().indexOf(q) !== -1;
        var okM = !m || m === "ALL" || String(item.tipoMidia) === String(m);
        var okF = !f || f === "ALL" || String(item.focoConteudo) === String(f);
        var okS = !s || s === "ALL" || String(item.status) === String(s);
        return okQ && okM && okF && okS;
      });

      tbody.textContent = "";
      if (!lista.length) {
        var tr = document.createElement("tr");
        var td = document.createElement("td");
        td.colSpan = 5;
        td.textContent = "Nenhum material encontrado no catálogo.";
        tr.appendChild(td);
        tbody.appendChild(tr);
        return;
      }

      lista.forEach(function (item) {
        var tr = document.createElement("tr");

        var tdT = document.createElement("td");
        var strong = document.createElement("strong");
        strong.textContent = item.titulo;
        tdT.appendChild(strong);
        tr.appendChild(tdT);

        var tdM = document.createElement("td");
        tdM.textContent = item.tipoMidiaRotulo;
        tr.appendChild(tdM);

        var tdF = document.createElement("td");
        tdF.textContent = item.focoConteudoRotulo;
        tr.appendChild(tdF);

        var tdS = document.createElement("td");
        tdS.appendChild(criarPill(item.statusRotulo, item.status === 1 ? "is-active" : "is-archived"));
        tr.appendChild(tdS);

        var tdA = document.createElement("td");
        var link = document.createElement("a");
        link.className = "table-row-action";
        link.href = "equipe-editar-material.html?id=" + encodeURIComponent(String(item.id));
        link.textContent = "Editar →";
        tdA.appendChild(link);
        tr.appendChild(tdA);

        tbody.appendChild(tr);
      });
    }

    fetch("/api/equipe/materiais", { credentials: "same-origin", headers: { Accept: "application/json" } })
      .then(function (r) {
        return r.ok ? r.json() : null;
      })
      .then(function (lista) {
        if (!Array.isArray(lista)) return;
        todos = lista;
        renderizar();
      })
      .catch(function () {});

    [fTitulo, fMidia, fFoco, fStatus].forEach(function (el) {
      if (el) {
        el.addEventListener("input", renderizar);
        el.addEventListener("change", renderizar);
      }
    });
  }

  function initEquipeEditarMaterial() {
    var form = document.querySelector("main form");
    if (!form) return;

    var feedback = garantirFeedback(form, "material-feedback");
    var params = new URLSearchParams(window.location.search);
    var materialId = params.get("id");

    var tituloEl = document.getElementById("mat-titulo");
    var tipoEl = document.getElementById("mat-tipo");
    var focoEl = document.getElementById("mat-foco");
    var recursoEl = document.getElementById("mat-recurso");
    var assistivoEl = document.getElementById("mat-assistivo");
    var statusEl = document.getElementById("mat-status");

    if (materialId) {
      fetch("/api/equipe/materiais/" + encodeURIComponent(materialId), {
        credentials: "same-origin",
        headers: { Accept: "application/json" },
      })
        .then(function (r) {
          return r.ok ? r.json() : null;
        })
        .then(function (m) {
          if (!m) return;
          if (tituloEl) tituloEl.value = m.titulo || "";
          if (tipoEl) tipoEl.value = String(m.tipoMidia || 1);
          if (focoEl) focoEl.value = String(m.focoConteudo || 1);
          if (recursoEl) recursoEl.value = m.recursoReproducao || "";
          if (assistivoEl) assistivoEl.value = m.componenteAssistivoVinculado || "";
          if (statusEl) statusEl.value = String(m.status || 1);
        })
        .catch(function () {});
    }

    form.addEventListener("submit", function (e) {
      e.preventDefault();
      var payload = {
        titulo: tituloEl ? tituloEl.value.trim() : "",
        tipoMidia: tipoEl ? Number(tipoEl.value) : 1,
        focoConteudo: focoEl ? Number(focoEl.value) : 1,
        recursoReproducao: recursoEl ? recursoEl.value.trim() : "",
        componenteAssistivoVinculado: assistivoEl ? assistivoEl.value.trim() : "",
        status: statusEl ? Number(statusEl.value) : 1,
      };

      var url = materialId
        ? "/api/equipe/materiais/" + encodeURIComponent(materialId)
        : "/api/equipe/materiais";

      fetch(url, {
        method: "POST",
        credentials: "same-origin",
        headers: headersJson(),
        body: JSON.stringify(payload),
      })
        .then(function (res) {
          return res.json().catch(function () { return {}; }).then(function (body) {
            if (!res.ok) throw new Error(body.message || "Não foi possível salvar o material.");
            return body;
          });
        })
        .then(function (body) {
          mostrarFeedback(feedback, "success", body.message || "Material salvo com sucesso.");
          if (!materialId && body.material && body.material.id) {
            materialId = String(body.material.id);
          }
        })
        .catch(function (err) {
          mostrarFeedback(feedback, "error", err.message);
        });
    });
  }

  // =========================================================================
  // 3. ACESSIBILIDADE / PREFERÊNCIAS ASSISTIVAS (RF006)
  // =========================================================================
  function initAcessibilidade() {
    var form = document.getElementById("preferencias-assistivas-form");
    if (!form) return;

    var feedback = garantirFeedback(form, "assistiva-feedback");
    var cbContraste = form.querySelector('input[name="altoContraste"]');
    var selFonte = form.querySelector('select[name="fonteEspacamento"]');
    var cbLeitor = form.querySelector('input[name="leitorTextoVoz"]');
    var cbCalc = form.querySelector('input[name="suporteVisualCalculadora"]');

    function aplicarVisual(pref) {
      document.documentElement.setAttribute("data-contrast", pref.altoContraste ? "high" : "normal");
      document.documentElement.setAttribute(
        "data-font-size",
        Number(pref.fonteEspacamento) >= 2 ? "large" : "normal"
      );
    }

    fetch("/api/assistiva/preferencias", { credentials: "same-origin", headers: { Accept: "application/json" } })
      .then(function (r) {
        return r.ok ? r.json() : null;
      })
      .then(function (pref) {
        if (!pref) return;
        if (cbContraste) cbContraste.checked = Boolean(pref.altoContraste);
        if (selFonte) selFonte.value = String(pref.fonteEspacamento || 1);
        if (cbLeitor) cbLeitor.checked = Boolean(pref.leitorTextoVoz);
        if (cbCalc) cbCalc.checked = Boolean(pref.suporteVisualCalculadora);
        aplicarVisual(pref);
      })
      .catch(function () {});

    form.addEventListener("submit", function (e) {
      e.preventDefault();
      var payload = {
        altoContraste: cbContraste ? cbContraste.checked : false,
        fonteEspacamento: selFonte ? Number(selFonte.value) : 1,
        leitorTextoVoz: cbLeitor ? cbLeitor.checked : false,
        suporteVisualCalculadora: cbCalc ? cbCalc.checked : false,
      };
      aplicarVisual(payload);

      fetch("/api/assistiva/preferencias", {
        method: "POST",
        credentials: "same-origin",
        headers: headersJson(),
        body: JSON.stringify(payload),
      })
        .then(function (res) {
          return res.json().catch(function () { return {}; }).then(function (body) {
            if (!res.ok) throw new Error(body.message || "Faça login como aluno ou responsável para salvar.");
            return body;
          });
        })
        .then(function (body) {
          mostrarFeedback(feedback, "success", body.message || "Preferências assistivas salvas.");
        })
        .catch(function (err) {
          mostrarFeedback(feedback, "error", err.message);
        });
    });
  }

  // =========================================================================
  // 4. GUIAS PARA PAIS E EQUIPE (RF010)
  // =========================================================================
  function initResponsavelGuias() {
    var grid = document.querySelector(".guide-grid");
    if (!grid) return;

    var buscaEl = document.getElementById("guia-busca-pais");
    var catEl = document.getElementById("guia-cat-pais");
    var autorEl = document.getElementById("guia-autor-pais");
    var todos = [];

    function renderizar() {
      var q = buscaEl ? buscaEl.value.trim().toLowerCase() : "";
      var cat = catEl ? catEl.value : "";
      var autor = autorEl ? autorEl.value.trim().toLowerCase() : "";

      var lista = todos.filter(function (g) {
        var okQ = !q || (g.titulo || "").toLowerCase().indexOf(q) !== -1;
        var okC = !cat || cat === "ALL" || String(g.categoriaTema) === String(cat);
        var okA = !autor || (g.autorNome || "").toLowerCase().indexOf(autor) !== -1;
        return okQ && okC && okA;
      });

      grid.textContent = "";
      if (!lista.length) {
        var p = document.createElement("p");
        p.className = "field-hint";
        p.textContent = "Nenhum guia publicado encontrado para o filtro selecionado.";
        grid.appendChild(p);
        return;
      }

      lista.forEach(function (g) {
        var card = document.createElement("article");
        card.className = "guide-card";

        card.appendChild(criarPill(g.categoriaRotulo || "Guia", "is-published"));

        var h3 = document.createElement("h3");
        h3.className = "guide-card-title";
        h3.textContent = g.titulo;
        card.appendChild(h3);

        var meta = document.createElement("p");
        meta.className = "field-hint";
        meta.textContent = (g.codigoExibicao || "") + " • Autoria: " + (g.autorNome || "Equipe");
        card.appendChild(meta);

        var link = document.createElement("a");
        link.className = "btn-secondary btn-secondary--link";
        link.href = "responsavel-leitura-guia.html?id=" + encodeURIComponent(String(g.id));
        link.textContent = "Ler guia →";
        card.appendChild(link);

        grid.appendChild(card);
      });
    }

    fetch("/api/guias", { credentials: "same-origin", headers: { Accept: "application/json" } })
      .then(function (r) {
        return r.ok ? r.json() : null;
      })
      .then(function (lista) {
        if (!Array.isArray(lista)) return;
        todos = lista;
        renderizar();
      })
      .catch(function () {});

    [buscaEl, catEl, autorEl].forEach(function (el) {
      if (el) {
        el.addEventListener("input", renderizar);
        el.addEventListener("change", renderizar);
      }
    });
  }

  function initResponsavelLeituraGuia() {
    var main = document.getElementById("conteudo-principal");
    if (!main) return;
    var params = new URLSearchParams(window.location.search);
    var idParam = params.get("id");

    fetch("/api/guias", { credentials: "same-origin", headers: { Accept: "application/json" } })
      .then(function (r) {
        return r.ok ? r.json() : null;
      })
      .then(function (lista) {
        if (!Array.isArray(lista) || !lista.length) return;
        var guia = lista[0];
        if (idParam) {
          var encontrado = lista.find(function (g) { return String(g.id) === String(idParam); });
          if (encontrado) guia = encontrado;
        }
        var h1 = main.querySelector(".page-title");
        if (h1) h1.textContent = guia.titulo;
        var subtitle = main.querySelector(".page-subtitle");
        if (subtitle) {
          subtitle.textContent =
            (guia.categoriaRotulo || "Guia orientativo") +
            " • Autoria: " +
            (guia.autorNome || "Equipe Multidisciplinar") +
            " • " +
            (guia.codigoExibicao || "");
        }
        var artigo = main.querySelector(".article-body, .reading-body, article");
        if (artigo && guia.conteudoTextual) {
          artigo.textContent = "";
          String(guia.conteudoTextual).split(/\n+/).forEach(function (linha) {
            if (!linha.trim()) return;
            var p = document.createElement("p");
            p.textContent = linha.trim();
            artigo.appendChild(p);
          });
        }
        var pdfLink = main.querySelector('a[href*="/arquivos/guias"]');
        if (pdfLink) {
          pdfLink.href = "/arquivos/guias/" + encodeURIComponent(String(guia.id)) + "/anexo";
        }
      })
      .catch(function () {});
  }

  function initEquipeGuias() {
    var tbody = document.querySelector("main tbody");
    if (!tbody) return;

    var fTitulo = document.getElementById("eq-guia-titulo");
    var fCat = document.getElementById("eq-guia-cat");
    var fStatus = document.getElementById("eq-guia-status");
    var todos = [];

    function renderizar() {
      var q = fTitulo ? fTitulo.value.trim().toLowerCase() : "";
      var cat = fCat ? fCat.value : "";
      var st = fStatus ? fStatus.value : "";

      var lista = todos.filter(function (g) {
        var okQ = !q || (g.titulo || "").toLowerCase().indexOf(q) !== -1;
        var okC = !cat || cat === "ALL" || String(g.categoriaTema) === String(cat);
        var okS = !st || st === "ALL" || String(g.statusPublicacao) === String(st);
        return okQ && okC && okS;
      });

      tbody.textContent = "";
      if (!lista.length) {
        var tr = document.createElement("tr");
        var td = document.createElement("td");
        td.colSpan = 5;
        td.textContent = "Nenhum guia encontrado.";
        tr.appendChild(td);
        tbody.appendChild(tr);
        return;
      }

      lista.forEach(function (g) {
        var tr = document.createElement("tr");

        var tdT = document.createElement("td");
        var strong = document.createElement("strong");
        strong.textContent = g.titulo;
        tdT.appendChild(strong);
        tr.appendChild(tdT);

        var tdC = document.createElement("td");
        tdC.textContent = g.categoriaRotulo;
        tr.appendChild(tdC);

        var tdA = document.createElement("td");
        tdA.textContent = g.autorNome;
        tr.appendChild(tdA);

        var tdS = document.createElement("td");
        var cls = g.statusPublicacao === 2 ? "is-published" : g.statusPublicacao === 3 ? "is-archived" : "is-draft";
        tdS.appendChild(criarPill(g.statusRotulo, cls));
        tr.appendChild(tdS);

        var tdAct = document.createElement("td");
        var link = document.createElement("a");
        link.className = "table-row-action";
        link.href = "equipe-editar-guia.html?id=" + encodeURIComponent(String(g.id));
        link.textContent = "Editar →";
        tdAct.appendChild(link);
        tr.appendChild(tdAct);

        tbody.appendChild(tr);
      });
    }

    fetch("/api/equipe/guias", { credentials: "same-origin", headers: { Accept: "application/json" } })
      .then(function (r) {
        return r.ok ? r.json() : null;
      })
      .then(function (lista) {
        if (!Array.isArray(lista)) return;
        todos = lista;
        renderizar();
      })
      .catch(function () {});

    [fTitulo, fCat, fStatus].forEach(function (el) {
      if (el) {
        el.addEventListener("input", renderizar);
        el.addEventListener("change", renderizar);
      }
    });
  }

  // =========================================================================
  // 5. SUPORTE CONFIDENCIAL (RF007 / RS003)
  // =========================================================================
  function initResponsavelSuporte() {
    var tbody = document.querySelector("main tbody");
    if (!tbody) return;

    fetch("/api/suporte/chamados", { credentials: "same-origin", headers: { Accept: "application/json" } })
      .then(function (r) {
        return r.ok ? r.json() : null;
      })
      .then(function (lista) {
        if (!Array.isArray(lista)) return;
        tbody.textContent = "";
        if (!lista.length) {
          var trV = document.createElement("tr");
          var tdV = document.createElement("td");
          tdV.colSpan = 5;
          tdV.textContent = "Nenhum pedido de orientação aberto no momento.";
          trV.appendChild(tdV);
          tbody.appendChild(trV);
          return;
        }
        lista.forEach(function (c) {
          var tr = document.createElement("tr");
          [c.codigoExibicao, c.assunto, c.especialidadeRotulo, formatarDataHora(c.atualizadoEm)].forEach(function (txt) {
            var td = document.createElement("td");
            td.textContent = txt;
            tr.appendChild(td);
          });
          var tdS = document.createElement("td");
          var cls = c.status === 3 ? "is-active" : c.status === 2 ? "is-analysis" : "is-pending";
          tdS.appendChild(criarPill(c.statusRotulo, cls));
          tr.appendChild(tdS);
          tbody.appendChild(tr);
        });
      })
      .catch(function () {});
  }

  function initResponsavelNovoPedido() {
    var form = document.querySelector("main form");
    if (!form) return;

    var feedback = garantirFeedback(form, "novo-pedido-feedback");
    var espEl = document.getElementById("sup-especialidade");
    var assuntoEl = document.getElementById("sup-assunto");
    var msgEl = document.getElementById("sup-mensagem");

    form.addEventListener("submit", function (e) {
      e.preventDefault();
      var payload = {
        especialidadeAlvo: espEl ? Number(espEl.value) : 1,
        assunto: assuntoEl ? assuntoEl.value.trim() : "",
        mensagemInicial: msgEl ? msgEl.value.trim() : "",
      };

      fetch("/api/suporte/chamados", {
        method: "POST",
        credentials: "same-origin",
        headers: headersJson(),
        body: JSON.stringify(payload),
      })
        .then(function (res) {
          return res.json().catch(function () { return {}; }).then(function (body) {
            if (!res.ok) throw new Error(body.message || "Não foi possível enviar o pedido.");
            return body;
          });
        })
        .then(function (body) {
          mostrarFeedback(feedback, "success", body.message || "Pedido enviado com sucesso.");
          form.reset();
        })
        .catch(function (err) {
          mostrarFeedback(feedback, "error", err.message);
        });
    });
  }

  function initEquipeAtendimentos() {
    var thread = document.querySelector(".chat-thread");
    var form = document.querySelector("main form");
    if (!thread || !form) return;

    var feedback = garantirFeedback(form, "atendimentos-feedback");
    var respostaEl = document.getElementById("atend-resposta");
    var statusEl = document.getElementById("atend-status");
    var chamadoAtualId = null;

    function carregarMensagens(chamadoId) {
      chamadoAtualId = chamadoId;
      fetch("/api/suporte/chamados/" + encodeURIComponent(String(chamadoId)) + "/mensagens", {
        credentials: "same-origin",
        headers: { Accept: "application/json" },
      })
        .then(function (r) {
          return r.ok ? r.json() : null;
        })
        .then(function (mensagens) {
          if (!Array.isArray(mensagens)) return;
          thread.textContent = "";
          mensagens.forEach(function (m) {
            var bubble = document.createElement("div");
            bubble.className =
              "chat-message " +
              (m.autorPerfil === "EQUIPE_MULTIDISCIPLINAR" || m.autorPerfil === "ADMIN"
                ? "is-team"
                : "is-family");
            var p = document.createElement("p");
            p.textContent = m.mensagem;
            bubble.appendChild(p);

            var meta = document.createElement("span");
            meta.className = "field-hint";
            meta.textContent = m.autorPerfil + " • " + formatarDataHora(m.criadoEm);
            bubble.appendChild(meta);

            if (m.possuiAnexo && m.anexoUrl) {
              var a = document.createElement("a");
              a.href = m.anexoUrl;
              a.className = "attachment-link";
              a.textContent = "Baixar anexo PDF";
              bubble.appendChild(a);
            }
            thread.appendChild(bubble);
          });
        })
        .catch(function () {});
    }

    fetch("/api/suporte/chamados", { credentials: "same-origin", headers: { Accept: "application/json" } })
      .then(function (r) {
        return r.ok ? r.json() : null;
      })
      .then(function (lista) {
        if (!Array.isArray(lista) || !lista.length) return;
        carregarMensagens(lista[0].id);
        if (statusEl) statusEl.value = String(lista[0].status || 1);
      })
      .catch(function () {});

    form.addEventListener("submit", function (e) {
      e.preventDefault();
      if (!chamadoAtualId) {
        mostrarFeedback(feedback, "warning", "Nenhum chamado selecionado para responder.");
        return;
      }

      var texto = respostaEl ? respostaEl.value.trim() : "";
      var novoStatus = statusEl ? Number(statusEl.value) : null;
      var tarefas = [];

      if (texto) {
        var fd = new FormData();
        fd.append("mensagem", texto);
        tarefas.push(
          fetch("/api/suporte/chamados/" + encodeURIComponent(String(chamadoAtualId)) + "/mensagens", {
            method: "POST",
            credentials: "same-origin",
            headers: headersMultipart(),
            body: fd,
          })
        );
      }

      if (novoStatus) {
        tarefas.push(
          fetch("/api/suporte/chamados/" + encodeURIComponent(String(chamadoAtualId)) + "/status", {
            method: "POST",
            credentials: "same-origin",
            headers: headersJson(),
            body: JSON.stringify({ status: novoStatus }),
          })
        );
      }

      Promise.all(tarefas)
        .then(function (respostas) {
          var falhou = respostas.find(function (r) { return !r.ok; });
          if (falhou) throw new Error("Não foi possível registrar a atualização do atendimento.");
          if (respostaEl) respostaEl.value = "";
          mostrarFeedback(feedback, "success", "Atendimento atualizado com sucesso.");
          carregarMensagens(chamadoAtualId);
        })
        .catch(function (err) {
          mostrarFeedback(feedback, "error", err.message);
        });
    });
  }

  // =========================================================================
  // 6. AGENDAMENTOS DE SESSÕES VIRTUAIS (RF008 / REGRA 24H)
  // =========================================================================
  function initResponsavelAgendamentos() {
    var tbody = document.querySelector("main tbody");
    var main = document.getElementById("conteudo-principal");
    if (!tbody) return;
    var feedback = garantirFeedback(main, "agendamentos-feedback");

    function carregar() {
      fetch("/api/agendamentos", { credentials: "same-origin", headers: { Accept: "application/json" } })
        .then(function (r) {
          return r.ok ? r.json() : null;
        })
        .then(function (lista) {
          if (!Array.isArray(lista)) return;
          tbody.textContent = "";
          if (!lista.length) {
            var trV = document.createElement("tr");
            var tdV = document.createElement("td");
            tdV.colSpan = 5;
            tdV.textContent = "Nenhuma sessão virtual agendada no momento.";
            trV.appendChild(tdV);
            tbody.appendChild(trV);
            return;
          }

          lista.forEach(function (ag) {
            var tr = document.createElement("tr");
            [formatarDataHora(ag.dataHoraSessao), ag.profissionalNome, ag.especialidadeRotulo].forEach(function (txt) {
              var td = document.createElement("td");
              td.textContent = txt;
              tr.appendChild(td);
            });

            var tdS = document.createElement("td");
            var cls = ag.status === 2 ? "is-active" : ag.status === 4 ? "is-danger" : "is-pending";
            tdS.appendChild(criarPill(ag.statusRotulo, cls));
            tr.appendChild(tdS);

            var tdA = document.createElement("td");
            if (ag.status === 1 || ag.status === 2) {
              var btn = document.createElement("button");
              btn.type = "button";
              btn.className = "table-row-action";
              btn.textContent = ag.podeAlterarOuCancelar ? "Cancelar" : "Bloqueado (<24h)";
              btn.disabled = !ag.podeAlterarOuCancelar;
              btn.addEventListener("click", function () {
                fetch("/api/agendamentos/" + encodeURIComponent(String(ag.id)) + "/status", {
                  method: "POST",
                  credentials: "same-origin",
                  headers: headersJson(),
                  body: JSON.stringify({ status: 4 }),
                })
                  .then(function (res) {
                    return res.json().catch(function () { return {}; }).then(function (body) {
                      if (!res.ok) throw new Error(body.message || "Não foi possível cancelar.");
                      return body;
                    });
                  })
                  .then(function (body) {
                    mostrarFeedback(feedback, "success", body.message || "Sessão cancelada.");
                    carregar();
                  })
                  .catch(function (err) {
                    mostrarFeedback(feedback, "error", err.message);
                  });
              });
              tdA.appendChild(btn);
            } else {
              tdA.textContent = "—";
            }
            tr.appendChild(tdA);
            tbody.appendChild(tr);
          });
        })
        .catch(function () {});
    }

    carregar();
  }

  function initSolicitarSessao() {
    var form = document.querySelector("main form");
    if (!form) return;

    var feedback = garantirFeedback(form, "solicitar-sessao-feedback");
    var profSelect = document.getElementById("ag-profissional");
    var dataInput = document.getElementById("ag-data");

    if (profSelect) {
      fetch("/api/agendamentos/profissionais", {
        credentials: "same-origin",
        headers: { Accept: "application/json" },
      })
        .then(function (r) {
          return r.ok ? r.json() : null;
        })
        .then(function (profs) {
          if (!Array.isArray(profs) || !profs.length) return;
          profSelect.textContent = "";
          var opt0 = document.createElement("option");
          opt0.value = "";
          opt0.disabled = true;
          opt0.selected = true;
          opt0.textContent = "Selecione um profissional ativo...";
          profSelect.appendChild(opt0);

          profs.forEach(function (p) {
            var opt = document.createElement("option");
            opt.value = String(p.id);
            opt.textContent = p.nomeCompleto + " · " + p.especialidadeRotulo + " (" + p.registroProfissional + ")";
            profSelect.appendChild(opt);
          });
        })
        .catch(function () {});
    }

    form.addEventListener("submit", function (e) {
      e.preventDefault();
      var payload = {
        profissionalId: profSelect ? Number(profSelect.value) : null,
        dataHoraSessao: dataInput ? dataInput.value : null,
      };

      fetch("/api/agendamentos", {
        method: "POST",
        credentials: "same-origin",
        headers: headersJson(),
        body: JSON.stringify(payload),
      })
        .then(function (res) {
          return res.json().catch(function () { return {}; }).then(function (body) {
            if (!res.ok) throw new Error(body.message || "Não foi possível solicitar a sessão.");
            return body;
          });
        })
        .then(function (body) {
          var id = body.agendamento && body.agendamento.id ? body.agendamento.id : "";
          window.location.href = "responsavel-sessao-confirmada.html" + (id ? "?id=" + encodeURIComponent(String(id)) : "");
        })
        .catch(function (err) {
          mostrarFeedback(feedback, "error", err.message);
        });
    });
  }

  function initEquipeAgendamentos() {
    var grid = document.querySelector(".slot-grid");
    var main = document.getElementById("conteudo-principal");
    if (!grid) return;

    var feedback = garantirFeedback(main, "eq-agendamentos-feedback");

    function carregar() {
      fetch("/api/agendamentos", { credentials: "same-origin", headers: { Accept: "application/json" } })
        .then(function (r) {
          return r.ok ? r.json() : null;
        })
        .then(function (lista) {
          if (!Array.isArray(lista)) return;
          grid.textContent = "";
          if (!lista.length) {
            var p = document.createElement("p");
            p.className = "field-hint";
            p.textContent = "Nenhuma sessão agendada na sua agenda.";
            grid.appendChild(p);
            return;
          }

          lista.forEach(function (ag) {
            var card = document.createElement("article");
            card.className = "slot-card";

            var h3 = document.createElement("h3");
            h3.textContent = ag.alunoNome + " · " + formatarDataHora(ag.dataHoraSessao);
            card.appendChild(h3);

            var cls = ag.status === 2 ? "is-active" : ag.status === 4 ? "is-danger" : "is-pending";
            card.appendChild(criarPill(ag.statusRotulo, cls));

            var acoes = document.createElement("div");
            acoes.className = "slot-actions";
            if (ag.status === 1) {
              var btnConf = document.createElement("button");
              btnConf.type = "button";
              btnConf.className = "btn-primary btn-primary--compact";
              btnConf.textContent = "Confirmar";
              btnConf.addEventListener("click", function () { alterarStatus(ag.id, 2); });
              acoes.appendChild(btnConf);
            }
            if (ag.status === 2) {
              var btnReal = document.createElement("button");
              btnReal.type = "button";
              btnReal.className = "btn-secondary";
              btnReal.textContent = "Marcar realizada";
              btnReal.addEventListener("click", function () { alterarStatus(ag.id, 3); });
              acoes.appendChild(btnReal);
            }
            card.appendChild(acoes);
            grid.appendChild(card);
          });
        })
        .catch(function () {});
    }

    function alterarStatus(id, status) {
      fetch("/api/agendamentos/" + encodeURIComponent(String(id)) + "/status", {
        method: "POST",
        credentials: "same-origin",
        headers: headersJson(),
        body: JSON.stringify({ status: status }),
      })
        .then(function (res) {
          return res.json().catch(function () { return {}; }).then(function (body) {
            if (!res.ok) throw new Error(body.message || "Falha ao atualizar sessão.");
            return body;
          });
        })
        .then(function (body) {
          mostrarFeedback(feedback, "success", body.message || "Sessão atualizada.");
          carregar();
        })
        .catch(function (err) {
          mostrarFeedback(feedback, "error", err.message);
        });
    }

    carregar();
  }

  // =========================================================================
  // 7. NOTIFICAÇÕES ADAPTADAS (RF009 — SEM EXCLUSÃO FÍSICA)
  // =========================================================================
  function initNotificacoes() {
    var listaEl = document.querySelector(".notification-list");
    var main = document.getElementById("conteudo-principal");
    if (!listaEl) return;

    var feedback = garantirFeedback(main, "notificacoes-feedback");
    var catEl = document.getElementById("not-cat");
    var leituraEl = document.getElementById("not-leitura");
    var todas = [];

    function renderizar() {
      var cat = catEl ? catEl.value : "";
      var lei = leituraEl ? leituraEl.value : "";

      var filtradas = todas.filter(function (n) {
        var okC = !cat || cat === "ALL" || String(n.categoria) === String(cat);
        var okL =
          !lei ||
          lei === "ALL" ||
          (lei === "UNREAD" && !n.statusLeitura) ||
          (lei === "READ" && n.statusLeitura);
        return okC && okL;
      });

      listaEl.textContent = "";
      if (!filtradas.length) {
        var p = document.createElement("p");
        p.className = "field-hint";
        p.textContent = "Nenhuma notificação pendente.";
        listaEl.appendChild(p);
        return;
      }

      filtradas.forEach(function (n) {
        var item = document.createElement("article");
        item.className = "notification-item" + (n.statusLeitura ? " is-read" : " is-unread");

        item.appendChild(criarPill(n.categoriaRotulo, n.statusLeitura ? "is-archived" : "is-analysis"));

        var h3 = document.createElement("h3");
        h3.textContent = n.titulo;
        item.appendChild(h3);

        var msg = document.createElement("p");
        msg.textContent = n.mensagemCurta;
        item.appendChild(msg);

        var meta = document.createElement("p");
        meta.className = "field-hint";
        meta.textContent = formatarDataHora(n.enviadoEm);
        item.appendChild(meta);

        if (!n.statusLeitura) {
          var btn = document.createElement("button");
          btn.type = "button";
          btn.className = "btn-secondary";
          btn.textContent = "Marcar como lida";
          btn.addEventListener("click", function () {
            fetch("/api/notificacoes/" + encodeURIComponent(String(n.id)) + "/lida", {
              method: "POST",
              credentials: "same-origin",
              headers: headersJson(),
            })
              .then(function (r) {
                if (r.ok) carregar();
              })
              .catch(function () {});
          });
          item.appendChild(btn);
        }

        listaEl.appendChild(item);
      });
    }

    function carregar() {
      fetch("/api/notificacoes", { credentials: "same-origin", headers: { Accept: "application/json" } })
        .then(function (r) {
          return r.ok ? r.json() : null;
        })
        .then(function (lista) {
          if (!Array.isArray(lista)) return;
          todas = lista;
          renderizar();
        })
        .catch(function () {});
    }

    var btnOcultar = Array.prototype.slice
      .call(document.querySelectorAll("main button"))
      .find(function (b) {
        return /ocultar/i.test(b.textContent || "");
      });

    if (btnOcultar) {
      btnOcultar.addEventListener("click", function () {
        fetch("/api/notificacoes/ocultar-antigas", {
          method: "POST",
          credentials: "same-origin",
          headers: headersJson(),
        })
          .then(function (r) {
            return r.json().catch(function () { return {}; });
          })
          .then(function (body) {
            mostrarFeedback(feedback, "success", body.message || "Notificações lidas ocultadas.");
            carregar();
          })
          .catch(function () {});
      });
    }

    [catEl, leituraEl].forEach(function (el) {
      if (el) el.addEventListener("change", renderizar);
    });

    carregar();
  }

  // =========================================================================
  // DISPATCH POR PÁGINA
  // =========================================================================
  document.addEventListener("DOMContentLoaded", function () {
    var pag = paginaAtual();
    if (pag === "aluno-inicio.html") initAlunoInicio();
    else if (pag === "equipe-catalogo.html") initEquipeCatalogo();
    else if (pag === "equipe-editar-material.html") initEquipeEditarMaterial();
    else if (pag === "acessibilidade.html") initAcessibilidade();
    else if (pag === "responsavel-guias.html") initResponsavelGuias();
    else if (pag === "responsavel-leitura-guia.html") initResponsavelLeituraGuia();
    else if (pag === "equipe-guias.html") initEquipeGuias();
    else if (pag === "responsavel-suporte.html") initResponsavelSuporte();
    else if (pag === "responsavel-novo-pedido.html") initResponsavelNovoPedido();
    else if (pag === "equipe-atendimentos.html") initEquipeAtendimentos();
    else if (pag === "responsavel-agendamentos.html") initResponsavelAgendamentos();
    else if (pag === "responsavel-solicitar-sessao.html") initSolicitarSessao();
    else if (pag === "equipe-agendamentos.html") initEquipeAgendamentos();
    else if (pag === "aluno-notificacoes.html" || pag === "responsavel-notificacoes.html") initNotificacoes();
  });
})();
