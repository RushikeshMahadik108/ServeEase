/* ServeEase - shared front-end behaviour (no backend changes needed) */
(function () {
  "use strict";
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var $$ = function (s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); };

  /* ---------------- Toasts ---------------- */
  var TITLES = { success: "Success", error: "Something went wrong", info: "Heads up", warning: "Please check" };
  var ICONS = { success: "\u2713", error: "!", info: "i", warning: "!" };
  function region() {
    var r = $("#toast-region");
    if (!r) {
      r = document.createElement("div"); r.id = "toast-region"; r.className = "toast-region";
      r.setAttribute("aria-live", "polite"); document.body.appendChild(r);
    }
    return r;
  }
  function toast(type, message, title, ms) {
    type = TITLES[type] ? type : "info";
    ms = ms || (type === "error" ? 7000 : 5000);
    var seen = $$(".toast-msg", region()).some(function (m) { return m.textContent === message; });
    if (seen) return;
    var t = document.createElement("div");
    t.className = "toast " + type; t.setAttribute("role", type === "error" ? "alert" : "status");
    var ic = document.createElement("div"); ic.className = "toast-ico"; ic.textContent = ICONS[type];
    var body = document.createElement("div");
    var ti = document.createElement("div"); ti.className = "toast-title"; ti.textContent = title || TITLES[type];
    var m = document.createElement("div"); m.className = "toast-msg"; m.textContent = message;
    body.appendChild(ti); body.appendChild(m);
    var x = document.createElement("button"); x.type = "button"; x.className = "toast-close"; x.setAttribute("aria-label", "Dismiss"); x.innerHTML = "&times;";
    var bar = document.createElement("div"); bar.className = "toast-bar"; bar.style.animationDuration = ms + "ms";
    t.appendChild(ic); t.appendChild(body); t.appendChild(x); t.appendChild(bar);
    var timer;
    function close() { clearTimeout(timer); t.classList.add("leaving"); setTimeout(function () { t.remove(); }, 250); }
    x.addEventListener("click", close);
    t.addEventListener("mouseenter", function () { clearTimeout(timer); bar.style.animationPlayState = "paused"; });
    t.addEventListener("mouseleave", function () { bar.style.animationPlayState = "running"; timer = setTimeout(close, 1800); });
    region().appendChild(t);
    timer = setTimeout(close, ms);
  }
  window.SE = { toast: toast };

  // Messages rendered by the server (see fragments/toasts.jspf)
  $$(".se-flash").forEach(function (el) {
    var type = el.getAttribute("data-type"), msg = el.getAttribute("data-message");
    if (!msg) return;
    if (type === "auto") type = /^(unable|invalid|error|failed)/i.test(msg) ? "error" : "success";
    toast(type, msg);
  });

  // Logout confirmation on the login page (server sends no message on logout)
  try {
    if (sessionStorage.getItem("se-logged-out") === "1") {
      sessionStorage.removeItem("se-logged-out");
      if ($("body.page-login")) toast("info", "You have been logged out safely.", "See you soon");
    }
  } catch (e) { /* storage unavailable */ }
  $$("form[data-logout]").forEach(function (f) {
    f.addEventListener("submit", function () { try { sessionStorage.setItem("se-logged-out", "1"); } catch (e) {} });
  });

  /* ---------------- Confirm modal ---------------- */
  function confirmDialog(opts) {
    return new Promise(function (resolve) {
      var back = document.createElement("div"); back.className = "modal-back";
      back.innerHTML = '<div class="modal" role="dialog" aria-modal="true" aria-labelledby="m-title">' +
        '<div class="ico">' + (opts.icon || "\u26A0\uFE0F") + '</div><h3 id="m-title"></h3><p class="muted"></p>' +
        '<div class="modal-actions"><button type="button" class="btn btn-ghost" data-no></button>' +
        '<button type="button" class="btn btn-danger" data-yes></button></div></div>';
      $("h3", back).textContent = opts.title; $("p", back).textContent = opts.text;
      $("[data-no]", back).textContent = opts.no || "Keep it"; $("[data-yes]", back).textContent = opts.yes || "Yes, continue";
      var prev = document.activeElement;
      function done(v) { document.removeEventListener("keydown", key); back.remove(); if (prev && prev.focus) prev.focus(); resolve(v); }
      function key(e) { if (e.key === "Escape") done(false); }
      back.addEventListener("click", function (e) { if (e.target === back) done(false); });
      $("[data-no]", back).addEventListener("click", function () { done(false); });
      $("[data-yes]", back).addEventListener("click", function () { done(true); });
      document.addEventListener("keydown", key);
      document.body.appendChild(back); $("[data-no]", back).focus();
    });
  }
  $$("form[data-confirm]").forEach(function (f) {
    f.addEventListener("submit", function (e) {
      if (f.dataset.confirmed === "1") return;
      e.preventDefault();
      confirmDialog({ title: f.getAttribute("data-confirm-title") || "Are you sure?", text: f.getAttribute("data-confirm"),
        yes: f.getAttribute("data-confirm-yes"), no: f.getAttribute("data-confirm-no") }).then(function (ok) {
        if (ok) { f.dataset.confirmed = "1"; if (f.requestSubmit) f.requestSubmit(); else f.submit(); }
      });
    });
  });

  /* ---------------- Navbar ---------------- */
  var tg = $(".nav-toggle");
  if (tg) tg.addEventListener("click", function () {
    var open = $(".nav-links").classList.toggle("open"); tg.setAttribute("aria-expanded", open);
  });

  /* ---------------- Profile menu ---------------- */
  var prof = $("#profile");
  if (prof) {
    var pbtn = $(".profile-btn", prof), pmenu = $(".profile-menu", prof);
    function setMenu(open) { pmenu.hidden = !open; pbtn.setAttribute("aria-expanded", open ? "true" : "false"); }
    pbtn.addEventListener("click", function (e) { e.stopPropagation(); setMenu(pmenu.hidden); });
    document.addEventListener("click", function (e) { if (!prof.contains(e.target)) setMenu(false); });
    document.addEventListener("keydown", function (e) { if (e.key === "Escape" && !pmenu.hidden) { setMenu(false); pbtn.focus(); } });
  }

  // Category tiles on the landing page open the services page with that category selected
  $$("a[data-cat]").forEach(function (a) {
    a.href = a.href.replace(/#.*$/, "") + "#" + encodeURIComponent(a.getAttribute("data-cat"));
  });

  /* ---------------- Forms ---------------- */
  $$("input, textarea, select").forEach(function (el) {
    el.addEventListener("blur", function () { el.classList.add("touched"); });
    el.addEventListener("invalid", function () { el.classList.add("touched"); });
  });
  $$("form").forEach(function (f) {
    f.addEventListener("submit", function () {
      if (f.hasAttribute("data-confirm") && f.dataset.confirmed !== "1") return;
      if (!f.checkValidity()) return;
      var b = $("button[type=submit]", f);
      if (b) { b.classList.add("is-loading"); b.setAttribute("aria-busy", "true"); setTimeout(function () { b.disabled = true; }, 0); }
    });
  });
  window.addEventListener("pageshow", function (e) {   // restore buttons after Back navigation
    if (e.persisted) $$("button.is-loading").forEach(function (b) { b.classList.remove("is-loading"); b.disabled = false; });
  });
  $$(".pw-toggle").forEach(function (b) {
    b.addEventListener("click", function () {
      var i = $("input", b.parentNode), show = i.type === "password";
      i.type = show ? "text" : "password"; b.textContent = show ? "Hide" : "Show";
    });
  });
  $$("[data-counter]").forEach(function (ta) {
    var out = $(ta.getAttribute("data-counter")), max = ta.maxLength;
    function upd() { out.textContent = ta.value.length + " / " + max; }
    ta.addEventListener("input", upd); upd();
  });

  // Register: strength + match
  var pw = $("#password"), cpw = $("#confirmPassword");
  if (pw) {
    var bar = $("#strength i"), label = $("#strength-label");
    pw.addEventListener("input", function () {
      var v = pw.value, s = 0;
      if (v.length >= 8) s++; if (/[A-Z]/.test(v) && /[a-z]/.test(v)) s++; if (/\d/.test(v)) s++; if (/[^A-Za-z0-9]/.test(v)) s++;
      var cols = ["#f04438", "#f79009", "#2e6bff", "#12b76a"], names = ["Weak", "Fair", "Good", "Strong"];
      bar.style.width = v ? (s / 4 * 100) + "%" : "0"; bar.style.background = cols[Math.max(s - 1, 0)];
      label.textContent = v ? names[Math.max(s - 1, 0)] : "";
    });
  }
  if (pw && cpw) {
    var mm = $("#match-hint");
    function chk() {
      if (!cpw.value) { mm.textContent = ""; mm.className = "hint"; cpw.setCustomValidity(""); return; }
      var ok = pw.value === cpw.value;
      cpw.setCustomValidity(ok ? "" : "Passwords do not match");
      mm.textContent = ok ? "Passwords match" : "Passwords do not match"; mm.className = ok ? "hint" : "hint bad";
    }
    pw.addEventListener("input", chk); cpw.addEventListener("input", chk);
  }

  // Booking: friendly date/time message instead of the browser's default bubble
  var when = $("input[name=scheduledAt]");
  if (when) {
    when.form.addEventListener("submit", function (e) {
      var min = when.getAttribute("min");
      if (when.value && min && when.value < min) {
        e.preventDefault(); when.classList.add("touched");
        toast("error", "Please choose a time at least 30 minutes from now.", "Time too soon");
        setTimeout(function () { var b = $("button[type=submit]", when.form); if (b) { b.disabled = false; b.classList.remove("is-loading"); } }, 10);
      }
    });
  }

  /* ---------------- Service icons ---------------- */
  var RULES = [[/\bac\b|air.?con|cooling|refrigerat|appliance|washing/i, "\u2744\uFE0F"], [/clean|sanit|maid|sweep|deep/i, "\uD83E\uDDF9"],
    [/plumb|pipe|tap|leak|drain|bath/i, "\uD83D\uDEB0"], [/electric|wiring|fan|light|switch|inverter/i, "\uD83D\uDCA1"],
    [/carpent|furniture|wood|door|lock/i, "\uD83E\uDE9A"], [/paint|wall|polish/i, "\uD83C\uDFA8"], [/pest|termite|cockroach|rodent/i, "\uD83D\uDC1C"],
    [/salon|beauty|hair|spa|massage|makeup|facial/i, "\uD83D\uDC87"], [/garden|lawn|plant/i, "\uD83C\uDF3F"], [/laundry|iron|cloth/i, "\uD83E\uDDFA"],
    [/cook|chef|kitchen/i, "\uD83C\uDF73"], [/repair|fix|install|mainten/i, "\uD83D\uDD27"]];
  window.SE.iconFor = function (t) { for (var i = 0; i < RULES.length; i++) if (RULES[i][0].test(t || "")) return RULES[i][1]; return "\uD83C\uDFE0"; };
  $$("[data-icon-for]").forEach(function (el) {
    el.textContent = window.SE.iconFor(el.getAttribute("data-icon-for"));
  });

  /* ---------------- Services: search + category chips ---------------- */
  var cards = $$(".svc[data-category]"), chipBox = $("#category-chips");
  if (cards.length && chipBox) {
    var cats = {}, active = "all", q = "";
    cards.forEach(function (c) { var k = c.getAttribute("data-category"); cats[k] = (cats[k] || 0) + 1; });
    function chip(label, key, count) {
      var b = document.createElement("button"); b.type = "button"; b.className = "chip" + (key === active ? " active" : ""); b.setAttribute("data-key", key);
      b.innerHTML = (key === "all" ? "" : window.SE.iconFor(label) + " ") + "";
      b.appendChild(document.createTextNode(label)); var s = document.createElement("span"); s.className = "count"; s.textContent = count; b.appendChild(s);
      b.addEventListener("click", function () { active = key; $$(".chip", chipBox).forEach(function (x) { x.classList.toggle("active", x === b); }); apply(); });
      chipBox.appendChild(b);
    }
    chip("All services", "all", cards.length);
    Object.keys(cats).sort().forEach(function (k) { chip(k, k, cats[k]); });
    if (location.hash.length > 1) {
      var want = decodeURIComponent(location.hash.slice(1));
      if (cats[want]) { active = want; $$(".chip", chipBox).forEach(function (x) { x.classList.toggle("active", x.getAttribute("data-key") === want); }); }
    }
    var box = $("#service-search"), none = $("#no-results"), count = $("#result-count");
    if (box && box.value) q = box.value.trim().toLowerCase();
    function apply() {
      var n = 0;
      cards.forEach(function (c) {
        var ok = (active === "all" || c.getAttribute("data-category") === active) && (!q || c.getAttribute("data-search").indexOf(q) > -1);
        c.hidden = !ok; if (ok) n++;
      });
      if (none) none.hidden = n > 0; if (count) count.textContent = n + (n === 1 ? " service" : " services");
    }
    if (box) box.addEventListener("input", function () { q = box.value.trim().toLowerCase(); apply(); });
    apply();
  }

  /* ---------------- Booking: mark stale professionals if schedule/address changes ---------------- */
  var staleInputs = $$("[data-stale-watch]");
  var prosSection = $("#pros-section");
  if (staleInputs.length && prosSection) {
    var confirmBtn = $("#confirm-booking-btn");
    var staleWarning = $("#stale-warning");
    var findBtn = $("#find-pros-btn");
    staleInputs.forEach(function (el) {
      el.addEventListener("change", function () {
        if (staleWarning) staleWarning.hidden = false;
        if (confirmBtn) confirmBtn.disabled = true;
        if (findBtn) {
          findBtn.classList.remove("btn-ghost");
          findBtn.classList.add("btn-primary");
        }
      });
    });
  }

  /* ---------------- Admin Dashboard: tab switching ---------------- */
  var adminTabs = $$("[data-admin-tab]");
  var adminPanels = $$("[data-admin-panel]");
  if (adminTabs.length && adminPanels.length) {
    adminTabs.forEach(function (btn) {
      btn.addEventListener("click", function () {
        var key = btn.getAttribute("data-admin-tab");
        adminTabs.forEach(function (t) { t.classList.toggle("active", t === btn); });
        adminPanels.forEach(function (p) { p.hidden = p.getAttribute("data-admin-panel") !== key; });
        $$(".nav-links a[href*='tab=']").forEach(function (a) {
          a.classList.toggle("active", a.getAttribute("href").indexOf("tab=" + key) > -1);
        });
        if (history.replaceState) {
          history.replaceState(null, "", "?tab=" + encodeURIComponent(key));
        }
      });
    });
  }

  /* ---------------- My bookings: status tabs ---------------- */
  var items = $$(".booking[data-status]"), tabs = $("#status-tabs");
  if (items.length && tabs) {
    var counts = { all: items.length }; items.forEach(function (i) { var s = i.getAttribute("data-status"); counts[s] = (counts[s] || 0) + 1; });
    var order = ["all"].concat(Object.keys(counts).filter(function (k) { return k !== "all"; }).sort());
    var cur = "all", emptyMsg = $("#no-tab-results");
    order.forEach(function (k) {
      var b = document.createElement("button"); b.type = "button"; b.className = "chip" + (k === cur ? " active" : "");
      b.appendChild(document.createTextNode(k === "all" ? "All" : k.charAt(0) + k.slice(1).toLowerCase().replace(/_/g, " ")));
      var s = document.createElement("span"); s.className = "count"; s.textContent = counts[k]; b.appendChild(s);
      b.addEventListener("click", function () {
        cur = k; $$(".chip", tabs).forEach(function (x) { x.classList.toggle("active", x === b); });
        items.forEach(function (i) { i.hidden = !(k === "all" || i.getAttribute("data-status") === k); });
      });
      tabs.appendChild(b);
    });
  }
})();
