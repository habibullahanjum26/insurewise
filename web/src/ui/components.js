import { Icons } from "../utils/icons.js";

export function esc(str) {
  return String(str ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

export function badge(label, tone = "info") {
  const icon = tone === "success" ? Icons.checkCircle
    : tone === "warning" ? Icons.warning
    : tone === "danger" ? Icons.error
    : Icons.info;
  return `<span class="badge badge-${tone}">${icon}<span>${esc(label)}</span></span>`;
}

export function banner(text, tone = "info") {
  const icon = tone === "success" ? Icons.checkCircle
    : tone === "warning" ? Icons.warning
    : tone === "danger" ? Icons.error
    : Icons.info;
  return `<div class="banner banner-${tone}">${icon}<div>${esc(text)}</div></div>`;
}

export function emptyState({ icon, title, description, actionHtml = "" }) {
  return `
    <div class="card">
      <div class="empty-state">
        <div class="empty-icon-box">${icon}</div>
        <div class="title-md">${esc(title)}</div>
        <div class="body-sm" style="max-width: 440px;">${esc(description)}</div>
        ${actionHtml ? `<div style="margin-top:6px;">${actionHtml}</div>` : ""}
      </div>
    </div>
  `;
}

export function showToast(message) {
  const root = document.getElementById("toast-root");
  if (!root) return;
  const el = document.createElement("div");
  el.className = "toast";
  el.textContent = message;
  root.appendChild(el);
  setTimeout(() => el.remove(), 3200);
}

export function openModal({ title, bodyHtml, footerHtml = "", onMount }) {
  const root = document.getElementById("modal-root");
  if (!root) return;
  root.innerHTML = `
    <div class="modal-backdrop" data-modal-backdrop>
      <div class="modal-card" role="dialog" aria-modal="true">
        <div class="modal-header">
          <div class="title-lg">${esc(title)}</div>
          <button class="icon-btn" type="button" data-modal-close aria-label="Close">✕</button>
        </div>
        <div class="modal-body">${bodyHtml}</div>
        ${footerHtml ? `<div class="modal-footer">${footerHtml}</div>` : ""}
      </div>
    </div>
  `;
  const close = () => {
    root.innerHTML = "";
  };
  root.querySelector("[data-modal-backdrop]")?.addEventListener("click", (e) => {
    if (e.target.hasAttribute("data-modal-backdrop")) close();
  });
  root.querySelectorAll("[data-modal-close]").forEach((btn) => btn.addEventListener("click", close));
  if (onMount) onMount(root, close);
  return close;
}

export function formatShortDate(ts) {
  if (!ts) return "";
  return new Date(ts).toLocaleDateString("en-US", { month: "short", day: "numeric", year: "numeric" });
}

export function formatDateTimeLabel(ts) {
  if (!ts) return "";
  const d = new Date(ts);
  const dateStr = d.toLocaleDateString("en-US", { month: "short", day: "numeric", year: "numeric" });
  const timeStr = d.toLocaleTimeString("en-US", { hour: "2-digit", minute: "2-digit", hour12: false });
  return `${dateStr} • ${timeStr}`;
}
