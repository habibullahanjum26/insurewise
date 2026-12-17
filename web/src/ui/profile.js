import { COUNTRIES, countryByCode, INSURANCE_PROFILE_TYPES } from "../data/countries.js";
import { applyTheme, getState, setState, wipeAllLocalData } from "../storage/store.js";
import { banner, esc, openModal, showToast } from "./components.js";

export function renderProfile(container, onReplayOnboarding) {
  const s = getState();
  const profile = s.userProfile;
  const settings = s.settings;
  const country = countryByCode(profile.selectedCountryCode);

  container.innerHTML = `
    <div class="container">
      <div>
        <h1 class="headline">Profile &amp; Privacy</h1>
        <div class="body-sm">Local-first configuration, regional terminology, and privacy controls</div>
      </div>

      <div class="card">
        <div>
          <div class="title-lg">Country &amp; Currency</div>
          <div class="body-sm">${esc(country.name)} (${esc(country.currencyCode)}) • ${esc(country.deductibleTerm)}</div>
        </div>
        <div class="chip-scroll">
          ${COUNTRIES.map((c) => `
            <button type="button" class="chip ${profile.selectedCountryCode === c.code ? "selected" : ""}" data-set-country="${esc(c.code)}">
              ${esc(c.code)} (${esc(c.currencySymbol.trim())})
            </button>
          `).join("")}
        </div>
        ${banner(country.regionalWarning, "warning")}
      </div>

      <div class="card">
        <div class="title-md">My Insurance Focus</div>
        <div class="chip-scroll">
          ${INSURANCE_PROFILE_TYPES.map((t) => `
            <button type="button" class="chip ${profile.insuranceProfileType === t.key ? "selected" : ""}" data-set-focus="${esc(t.key)}">
              ${esc(t.label)}
            </button>
          `).join("")}
        </div>
        <div class="field" style="margin-top:6px;">
          <label for="prof-vehicle">Vehicle Make &amp; Model (optional)</label>
          <input id="prof-vehicle" class="input" type="text" value="${esc(profile.vehicleLabel)}" placeholder="e.g., Toyota Corolla Hybrid" />
        </div>
        <div class="grid-2">
          <div class="field">
            <label for="prof-year">Year</label>
            <input id="prof-year" class="input" type="text" inputmode="numeric" maxlength="4" value="${esc(profile.vehicleYear)}" />
          </div>
          <div class="field">
            <label for="prof-mileage">Annual Distance</label>
            <input id="prof-mileage" class="input" type="text" value="${esc(profile.annualMileageBand)}" />
          </div>
        </div>
        <button type="button" class="btn btn-outline btn-full" id="prof-save-vehicle">Save Vehicle Info</button>
      </div>

      <div class="card">
        <div class="title-md">Appearance &amp; Reading Comfort</div>
        <div class="chip-row">
          ${[["DARK", "Dark"], ["LIGHT", "Light"], ["SYSTEM", "System"]].map(([mode, lbl]) => `
            <button type="button" class="chip ${settings.themeMode === mode ? "selected" : ""}" data-set-theme="${mode}">
              ${lbl}
            </button>
          `).join("")}
        </div>
        <div class="row-between" style="margin-top:6px;">
          <span class="body-md">Reader Text Size (${Math.round((settings.readerTextScale || 1.0) * 100)}%)</span>
          <div class="row" style="gap:8px;">
            <button type="button" class="btn btn-outline btn-sm" id="prof-scale-dec">A-</button>
            <button type="button" class="btn btn-outline btn-sm" id="prof-scale-inc">A+</button>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="title-md">Privacy &amp; Consent</div>
        <div class="body-sm">
          No account required. No bank or payment card access. Your policies, budget figures, claims, and documents remain stored locally in your browser on this device.
        </div>
        <div class="row-between" style="padding:6px 0;">
          <div>
            <div class="title-sm">Anonymous Usage Analytics</div>
            <div class="body-sm">Helps improve educational chapters (off by default)</div>
          </div>
          <label class="switch">
            <input type="checkbox" id="prof-analytics" ${settings.analyticsConsent ? "checked" : ""} />
            <span class="switch-track"></span>
          </label>
        </div>
        <div class="row-between" style="padding:6px 0;">
          <div>
            <div class="title-sm">Crash Diagnostics</div>
            <div class="body-sm">Send technical crash logs without personal data</div>
          </div>
          <label class="switch">
            <input type="checkbox" id="prof-crash" ${settings.crashlyticsConsent ? "checked" : ""} />
            <span class="switch-track"></span>
          </label>
        </div>
      </div>

      <div class="card">
        <div class="title-md">Legal &amp; Educational Notice</div>
        <div class="body-sm">
          InsureWise is an independent educational and organizational tool. It does not underwrite, broker, or sell insurance, provide legal advice, or guarantee claim outcomes or savings.
        </div>
        <div class="grid-2" style="margin-top:4px;">
          <button type="button" class="btn btn-outline" id="prof-replay">Setup Guide</button>
          <button type="button" class="btn btn-danger" id="prof-wipe">Delete Local Data</button>
        </div>
      </div>
    </div>
  `;

  container.querySelectorAll("[data-set-country]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const code = btn.getAttribute("data-set-country");
      setState((prev) => ({
        ...prev,
        userProfile: { ...prev.userProfile, selectedCountryCode: code }
      }));
      showToast(`Updated country to ${countryByCode(code).name}.`);
      renderProfile(container, onReplayOnboarding);
    });
  });

  container.querySelectorAll("[data-set-focus]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const type = btn.getAttribute("data-set-focus");
      setState((prev) => ({
        ...prev,
        userProfile: { ...prev.userProfile, insuranceProfileType: type }
      }));
      renderProfile(container, onReplayOnboarding);
    });
  });

  container.querySelector("#prof-year")?.addEventListener("input", (e) => {
    e.target.value = e.target.value.replace(/\D/g, "").slice(0, 4);
  });

  container.querySelector("#prof-save-vehicle")?.addEventListener("click", () => {
    const label = container.querySelector("#prof-vehicle")?.value?.trim() || "";
    const year = (container.querySelector("#prof-year")?.value || "").replace(/\D/g, "").slice(0, 4);
    const mileage = container.querySelector("#prof-mileage")?.value?.trim() || "";
    setState((prev) => ({
      ...prev,
      userProfile: {
        ...prev.userProfile,
        vehicleLabel: label,
        vehicleYear: year,
        annualMileageBand: mileage
      }
    }));
    showToast("Vehicle profile saved locally.");
  });

  container.querySelectorAll("[data-set-theme]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const mode = btn.getAttribute("data-set-theme");
      setState((prev) => ({
        ...prev,
        settings: { ...prev.settings, themeMode: mode }
      }));
      applyTheme(mode);
      renderProfile(container, onReplayOnboarding);
    });
  });

  const adjustText = (delta) => {
    setState((prev) => {
      const next = Math.min(1.45, Math.max(0.85, Number(((prev.settings.readerTextScale || 1.0) + delta).toFixed(2))));
      return { ...prev, settings: { ...prev.settings, readerTextScale: next } };
    });
    renderProfile(container, onReplayOnboarding);
  };
  container.querySelector("#prof-scale-dec")?.addEventListener("click", () => adjustText(-0.1));
  container.querySelector("#prof-scale-inc")?.addEventListener("click", () => adjustText(0.1));

  container.querySelector("#prof-analytics")?.addEventListener("change", (e) => {
    setState((prev) => ({ ...prev, settings: { ...prev.settings, analyticsConsent: e.target.checked } }));
  });
  container.querySelector("#prof-crash")?.addEventListener("change", (e) => {
    setState((prev) => ({ ...prev, settings: { ...prev.settings, crashlyticsConsent: e.target.checked } }));
  });

  container.querySelector("#prof-replay")?.addEventListener("click", onReplayOnboarding);

  container.querySelector("#prof-wipe")?.addEventListener("click", () => {
    openModal({
      title: "Delete All Local Data?",
      bodyHtml: `<div class="body-md">This permanently deletes all saved policies, calculations, claims, documents, reminders, and progress from this browser.</div>`,
      footerHtml: `
        <button type="button" class="btn btn-text" data-modal-close>Cancel</button>
        <button type="button" class="btn btn-danger" id="confirm-wipe-all">Delete Everything</button>
      `,
      onMount: (root, close) => {
        root.querySelector("#confirm-wipe-all")?.addEventListener("click", () => {
          wipeAllLocalData();
          applyTheme("DARK");
          close();
          showToast("All local data has been erased from this device.");
          onReplayOnboarding();
        });
      }
    });
  });
}
