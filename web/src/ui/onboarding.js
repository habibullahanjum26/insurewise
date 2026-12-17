import { COUNTRIES, countryByCode, INSURANCE_PROFILE_TYPES } from "../data/countries.js";
import { getState, setState } from "../storage/store.js";
import { Icons } from "../utils/icons.js";
import { banner, esc } from "./components.js";

let draft = null;
let step = 0;

function ensureDraft() {
  if (!draft) {
    const p = getState().userProfile;
    draft = {
      selectedCountryCode: p.selectedCountryCode || "US",
      vehicleLabel: p.vehicleLabel || "",
      vehicleYear: p.vehicleYear || "",
      annualMileageBand: p.annualMileageBand || "",
      insuranceProfileType: p.insuranceProfileType || "FIRST_TIME_BUYER"
    };
  }
}

export function resetOnboardingWizard() {
  draft = null;
  step = 0;
}

export function renderOnboarding(container, onFinished) {
  ensureDraft();
  const country = countryByCode(draft.selectedCountryCode);

  const mileageOptions = ["Under 5,000/yr", "5,000–12,000/yr", "12,000–20,000/yr", "20,000+/yr"];

  let pageHtml = "";
  if (step === 0) {
    pageHtml = `
      <img class="hero-img" src="./assets/img_hero_shield.jpg" alt="InsureWise protective shield and vehicle financial planning illustration" />
      <h1 class="headline">Welcome to InsureWise</h1>
      <div class="title-md text-primary">Understand Your Coverage. Protect Your Money.</div>
      <p class="body-md text-muted" style="line-height: 1.6;">
        Learn how car insurance works in plain language, compare competing quotes side by side, estimate true costs, prepare claim checklists, and keep your documents organized offline on your own device.
      </p>
      ${banner("Independent educational & organizational app. InsureWise is not an insurer, broker, legal adviser, or claims authority. No account required.", "info")}
    `;
  } else if (step === 1) {
    const benefits = [
      [Icons.book, "8-Chapter Interactive Guide", "Practical lessons, real examples, common mistakes, checklists, and quizzes."],
      [Icons.balance, "Side-by-Side Policy Comparison", "Spot coverage gaps, exclusions, and trade-offs without price-only bias."],
      [Icons.calc, "Transparent Financial Tools", "True cost calculator, deductible math, and private vehicle budgeting."],
      [Icons.folder, "Offline Vault & Claim Prep", "Store policy records locally, export PDFs, and track renewal reminders."]
    ];
    pageHtml = `
      <h1 class="headline">Built for Clarity &amp; Privacy</h1>
      <p class="body-md text-muted">Everything works offline in your browser without mandatory sign-up.</p>
      ${benefits.map(([icon, title, body]) => `
        <div class="card">
          <div class="row" style="align-items: flex-start; gap: 12px;">
            <span class="text-primary" style="display:inline-flex; flex-shrink:0; margin-top:2px;">${icon}</span>
            <div>
              <div class="title-md">${esc(title)}</div>
              <div class="body-sm" style="margin-top:4px;">${esc(body)}</div>
            </div>
          </div>
        </div>
      `).join("")}
    `;
  } else if (step === 2) {
    pageHtml = `
      <div class="row">
        <span class="text-primary" style="display:inline-flex;">${Icons.globe}</span>
        <h1 class="headline">Choose Your Region</h1>
      </div>
      <p class="body-md text-muted">Sets local currency, insurance terminology (e.g., Deductible vs Excess), and document names.</p>
      <div style="display:flex; flex-direction:column; gap:10px;">
        ${COUNTRIES.map((c) => {
          const sel = c.code === draft.selectedCountryCode;
          return `
            <div class="card card-clickable" data-select-country="${esc(c.code)}" style="${sel ? "border-color: var(--primary); background: var(--elevated);" : ""}">
              <div class="row-between">
                <div>
                  <div class="title-md">${esc(c.name)}</div>
                  <div class="body-sm">${esc(c.currencyCode)} (${esc(c.currencySymbol.trim())}) • ${esc(c.deductibleTerm)}</div>
                </div>
                <input type="radio" name="onb_country" ${sel ? "checked" : ""} aria-label="${esc(c.name)}" />
              </div>
            </div>
          `;
        }).join("")}
      </div>
      ${banner(country.regionalWarning, "warning")}
    `;
  } else if (step === 3) {
    pageHtml = `
      <div class="row">
        <span class="text-primary" style="display:inline-flex;">${Icons.car}</span>
        <h1 class="headline">Optional Vehicle Info</h1>
      </div>
      <p class="body-md text-muted">Stored strictly on your device to personalize your dashboard. Leave blank if you prefer.</p>
      <div class="field">
        <label for="onb-vehicle">Make &amp; Model (optional)</label>
        <input id="onb-vehicle" class="input" type="text" placeholder="e.g., Toyota Corolla Hybrid" value="${esc(draft.vehicleLabel)}" />
      </div>
      <div class="field">
        <label for="onb-year">Model Year (optional)</label>
        <input id="onb-year" class="input" type="text" inputmode="numeric" maxlength="4" placeholder="e.g., 2022" value="${esc(draft.vehicleYear)}" />
      </div>
      <div class="title-sm">Estimated Annual Driving Distance</div>
      <div class="grid-2">
        ${mileageOptions.map((band) => `
          <button type="button" class="chip ${draft.annualMileageBand === band ? "selected" : ""}" style="justify-content:center; padding:10px;" data-mileage="${esc(band)}">
            ${esc(band)}
          </button>
        `).join("")}
      </div>
    `;
  } else {
    pageHtml = `
      <div class="row">
        <span class="text-primary" style="display:inline-flex;">${Icons.shield}</span>
        <h1 class="headline">Your Current Focus</h1>
      </div>
      <p class="body-md text-muted">Helps InsureWise highlight the most relevant guides and tools first.</p>
      <div style="display:flex; flex-direction:column; gap:10px;">
        ${INSURANCE_PROFILE_TYPES.map((t) => {
          const sel = draft.insuranceProfileType === t.key;
          return `
            <div class="card card-clickable" data-profile-type="${esc(t.key)}" style="${sel ? "border-color: var(--primary); background: var(--elevated);" : ""}">
              <div class="row-between">
                <div>
                  <div class="title-md">${esc(t.label)}</div>
                  <div class="body-sm">${esc(t.subtitle)}</div>
                </div>
                ${sel ? `<span class="text-primary" style="display:inline-flex;">${Icons.checkCircle}</span>` : ""}
              </div>
            </div>
          `;
        }).join("")}
      </div>
    `;
  }

  container.innerHTML = `
    <div class="onboarding-shell">
      <div class="row-between">
        <span class="label-sm text-muted">Step ${step + 1} of 5</span>
        <button type="button" class="btn btn-text" id="onb-skip">Skip</button>
      </div>
      <div class="progress-track">
        <div class="progress-fill" style="width: ${((step + 1) / 5) * 100}%"></div>
      </div>
      <div class="onboarding-body">${pageHtml}</div>
      <div class="row" style="gap: 12px; margin-top: 8px;">
        ${step > 0 ? `<button type="button" class="btn btn-outline" style="flex:1;" id="onb-back">Back</button>` : ""}
        <button type="button" class="btn btn-primary" style="flex:1;" id="onb-next">
          <span>${step < 4 ? "Continue" : "Get Started"}</span>
          ${Icons.arrowRight}
        </button>
      </div>
    </div>
  `;

  container.querySelector("#onb-skip")?.addEventListener("click", () => {
    setState((s) => ({
      ...s,
      settings: { ...s.settings, onboardingCompleted: true }
    }));
    resetOnboardingWizard();
    onFinished();
  });

  container.querySelector("#onb-back")?.addEventListener("click", () => {
    if (step > 0) {
      step -= 1;
      renderOnboarding(container, onFinished);
    }
  });

  container.querySelector("#onb-next")?.addEventListener("click", () => {
    if (step < 4) {
      step += 1;
      renderOnboarding(container, onFinished);
    } else {
      setState((s) => ({
        ...s,
        userProfile: {
          ...s.userProfile,
          selectedCountryCode: draft.selectedCountryCode,
          vehicleLabel: draft.vehicleLabel.trim(),
          vehicleYear: draft.vehicleYear.trim(),
          annualMileageBand: draft.annualMileageBand.trim(),
          insuranceProfileType: draft.insuranceProfileType
        },
        settings: { ...s.settings, onboardingCompleted: true }
      }));
      resetOnboardingWizard();
      onFinished();
    }
  });

  container.querySelectorAll("[data-select-country]").forEach((el) => {
    el.addEventListener("click", () => {
      draft.selectedCountryCode = el.getAttribute("data-select-country");
      renderOnboarding(container, onFinished);
    });
  });

  container.querySelector("#onb-vehicle")?.addEventListener("input", (e) => {
    draft.vehicleLabel = e.target.value;
  });

  container.querySelector("#onb-year")?.addEventListener("input", (e) => {
    const clean = e.target.value.replace(/\D/g, "").slice(0, 4);
    e.target.value = clean;
    draft.vehicleYear = clean;
  });

  container.querySelectorAll("[data-mileage]").forEach((el) => {
    el.addEventListener("click", () => {
      const val = el.getAttribute("data-mileage");
      draft.annualMileageBand = draft.annualMileageBand === val ? "" : val;
      renderOnboarding(container, onFinished);
    });
  });

  container.querySelectorAll("[data-profile-type]").forEach((el) => {
    el.addEventListener("click", () => {
      draft.insuranceProfileType = el.getAttribute("data-profile-type");
      renderOnboarding(container, onFinished);
    });
  });
}
