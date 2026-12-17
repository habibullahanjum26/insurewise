import {
  CLAIM_STATUS_LABELS,
  countryByCode,
  DOCUMENT_TYPES,
  documentTypeLabel,
  formatMoney,
  REMINDER_STATUS_LABELS,
  REMINDER_TYPES,
  reminderTypeLabel
} from "../data/countries.js";
import { analyzeBudget, calculateDeductible, calculatePremium } from "../domain/calculators.js";
import { getState, nextId, setState } from "../storage/store.js";
import { Icons } from "../utils/icons.js";
import { exportClaimSummaryPdf, exportDocumentsSummaryPdf } from "../utils/pdf.js";
import { badge, banner, emptyState, esc, formatDateTimeLabel, formatShortDate, openModal, showToast } from "./components.js";

// Local calculator UI state
let premForm = { label: "", baseAmount: "1200", isAnnual: true, durationMonths: "12", fees: "35", taxPercent: "8", discountPercent: "5" };
let premResult = null;
let premError = null;

let dedForm = { label: "", repairCost: "3200", coverageLimit: "25000", deductible: "500" };
let dedResult = null;
let dedError = null;

let budgetForm = null;
let budgetResult = null;
let budgetError = null;

let activeClaimDraft = null;
let docTypeFilter = null;

export function renderToolsHub(container, nav) {
  const tools = [
    { id: "tool-prem", title: "Premium Calculator", sub: "Convert monthly/annual quotes with fees, taxes & discounts into true cost.", icon: Icons.calc, act: () => nav.openTool("premium") },
    { id: "tool-ded", title: "Deductible / Excess Simulator", sub: "Estimate insurer vs out-of-pocket split with worked examples.", icon: Icons.shield, act: () => nav.openTool("deductible") },
    { id: "tool-bud", title: "Insurance Budget Planner", sub: "Compare insurance against total monthly vehicle costs privately.", icon: Icons.wallet, act: () => nav.openTool("budget") },
    { id: "tool-clm", title: "Claim Preparation Assistant", sub: "Step-by-step accident checklist, photo organizer & PDF export.", icon: Icons.warning, act: () => nav.openTool("claims") },
    { id: "tool-doc", title: "Document Organizer", sub: "Offline vault for policies, renewal notices, receipts & notes.", icon: Icons.doc, act: () => nav.openTool("documents") },
    { id: "tool-rem", title: "Reminders & Alerts", sub: "Schedule renewals, payments, policy reviews & claim follow-ups.", icon: Icons.alarm, act: () => nav.openTool("reminders") },
    { id: "tool-glo", title: "Insurance Glossary", sub: "Searchable plain-English definitions with country variations.", icon: Icons.book, act: () => nav.openGlossary() }
  ];

  container.innerHTML = `
    <div class="container">
      <div>
        <h1 class="headline">Planning &amp; Protection Tools</h1>
        <div class="body-sm">Offline calculators, claim prep, vault, and reminders — zero ads shown inside tools.</div>
      </div>

      ${banner("All calculations are educational estimates only—not binding insurer quotes or claim payout guarantees.", "info")}

      ${tools.map((t) => `
        <div class="card card-clickable" id="${t.id}">
          <div class="row-between">
            <div class="row" style="gap: 12px; flex:1;">
              <span class="text-primary" style="display:inline-flex;">${t.icon}</span>
              <div>
                <div class="title-md">${esc(t.title)}</div>
                <div class="body-sm">${esc(t.sub)}</div>
              </div>
            </div>
            <span class="text-muted" style="display:inline-flex;">${Icons.arrowRight}</span>
          </div>
        </div>
      `).join("")}
    </div>
  `;

  tools.forEach((t) => {
    container.querySelector(`#${t.id}`)?.addEventListener("click", t.act);
  });
}

export function renderPremiumCalculator(container, nav) {
  const s = getState();
  const country = countryByCode(s.userProfile.selectedCountryCode);
  const sym = country.currencySymbol;
  const history = s.premiumHistory || [];

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="pc-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">Premium Calculator</div>
      </div>
    </div>

    <div class="container">
      ${banner("Estimate only — not an official insurer quote. Confirm exact taxes, surcharges, and installment fees with the provider.", "warning")}

      <div class="card">
        <div class="field">
          <label for="pc-label">Scenario Label (optional)</label>
          <input id="pc-label" class="input" type="text" placeholder="e.g., Renewal Quote A" value="${esc(premForm.label)}" />
        </div>
        <div class="chip-row">
          <button type="button" class="chip ${premForm.isAnnual ? "selected" : ""}" id="pc-annual">Annual Input</button>
          <button type="button" class="chip ${!premForm.isAnnual ? "selected" : ""}" id="pc-monthly">Monthly Input</button>
        </div>
        <div class="grid-2">
          <div class="field">
            <label for="pc-base">Base Amount (${esc(sym.trim())})</label>
            <input id="pc-base" class="input" type="number" step="0.01" min="0" value="${esc(premForm.baseAmount)}" />
          </div>
          <div class="field">
            <label for="pc-dur">Duration (mo)</label>
            <input id="pc-dur" class="input" type="number" min="1" max="60" value="${esc(premForm.durationMonths)}" />
          </div>
        </div>
        <div class="grid-3">
          <div class="field">
            <label for="pc-fees">Fees (${esc(sym.trim())})</label>
            <input id="pc-fees" class="input" type="number" step="0.01" min="0" value="${esc(premForm.fees)}" />
          </div>
          <div class="field">
            <label for="pc-tax">Tax %</label>
            <input id="pc-tax" class="input" type="number" step="0.1" min="0" max="100" value="${esc(premForm.taxPercent)}" />
          </div>
          <div class="field">
            <label for="pc-disc">Discount %</label>
            <input id="pc-disc" class="input" type="number" step="0.1" min="0" max="100" value="${esc(premForm.discountPercent)}" />
          </div>
        </div>
        ${premError ? `<div class="body-sm text-danger">${esc(premError)}</div>` : ""}
        <button type="button" class="btn btn-primary btn-full" id="pc-calc">Calculate &amp; Save Estimate</button>
      </div>

      ${premResult ? `
        <div class="card">
          <div class="title-md">Estimated Cost Breakdown</div>
          ${metricRow(`Total Cost (${premResult.input.durationMonths} mo)`, formatMoney(premResult.totalCost, premResult.input.currencySymbol))}
          ${metricRow("Monthly Equivalent", formatMoney(premResult.monthlyEquivalent, premResult.input.currencySymbol))}
          ${metricRow("Annual Equivalent", formatMoney(premResult.annualEquivalent, premResult.input.currencySymbol))}
          ${metricRow("Discount Applied", "-" + formatMoney(premResult.discountAmount, premResult.input.currencySymbol))}
          ${metricRow("Taxes Applied", formatMoney(premResult.taxAmount, premResult.input.currencySymbol))}
        </div>
      ` : ""}

      ${history.length > 0 ? `
        <div class="title-lg">Saved Estimates</div>
        ${history.map((item) => `
          <div class="card">
            <div class="row-between">
              <div>
                <div class="title-sm">${esc(item.input.label || "Premium Estimate")}</div>
                <div class="body-sm">Total: ${esc(formatMoney(item.totalCost, item.input.currencySymbol))} (${esc(formatMoney(item.monthlyEquivalent, item.input.currencySymbol))}/mo)</div>
              </div>
              <button type="button" class="icon-btn" data-del-prem="${item.id}" aria-label="Delete estimate">${Icons.trash}</button>
            </div>
          </div>
        `).join("")}
      ` : ""}
    </div>
  `;

  container.querySelector("#pc-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#pc-label")?.addEventListener("input", (e) => { premForm.label = e.target.value; });
  container.querySelector("#pc-annual")?.addEventListener("click", () => { premForm.isAnnual = true; renderPremiumCalculator(container, nav); });
  container.querySelector("#pc-monthly")?.addEventListener("click", () => { premForm.isAnnual = false; renderPremiumCalculator(container, nav); });
  container.querySelector("#pc-base")?.addEventListener("input", (e) => { premForm.baseAmount = e.target.value; });
  container.querySelector("#pc-dur")?.addEventListener("input", (e) => { premForm.durationMonths = e.target.value; });
  container.querySelector("#pc-fees")?.addEventListener("input", (e) => { premForm.fees = e.target.value; });
  container.querySelector("#pc-tax")?.addEventListener("input", (e) => { premForm.taxPercent = e.target.value; });
  container.querySelector("#pc-disc")?.addEventListener("input", (e) => { premForm.discountPercent = e.target.value; });

  container.querySelector("#pc-calc")?.addEventListener("click", () => {
    const outcome = calculatePremium({
      label: premForm.label.trim() || "Premium Estimate",
      baseAmount: premForm.baseAmount === "" ? -1 : premForm.baseAmount,
      isAnnualInput: premForm.isAnnual,
      durationMonths: premForm.durationMonths || 0,
      feesAmount: premForm.fees || 0,
      taxPercent: premForm.taxPercent || 0,
      discountPercent: premForm.discountPercent || 0,
      currencySymbol: sym
    });
    if (!outcome.ok) {
      premError = outcome.error;
    } else {
      premError = null;
      premResult = outcome.value;
      setState((prev) => ({
        ...prev,
        premiumHistory: [outcome.value, ...(prev.premiumHistory || [])].slice(0, 20)
      }));
    }
    renderPremiumCalculator(container, nav);
  });

  container.querySelectorAll("[data-del-prem]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const id = Number(btn.getAttribute("data-del-prem"));
      setState((prev) => ({
        ...prev,
        premiumHistory: prev.premiumHistory.filter((x) => x.id !== id)
      }));
      renderPremiumCalculator(container, nav);
    });
  });
}

export function renderDeductibleCalculator(container, nav) {
  const s = getState();
  const country = countryByCode(s.userProfile.selectedCountryCode);
  const sym = country.currencySymbol;
  const dedShort = country.deductibleTerm.split(" ")[0];
  const history = s.deductibleHistory || [];

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="dc-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">${esc(dedShort)} Calculator</div>
      </div>
    </div>

    <div class="container">
      ${banner("Educational payout simulation: real claim payouts depend on your policy wording, exclusions, depreciation, and local claim rules.", "warning")}

      <div class="card">
        <div class="title-sm">Worked Examples</div>
        <div class="grid-3">
          <button type="button" class="btn btn-outline btn-sm" id="dc-ex-below">Below Ded.</button>
          <button type="button" class="btn btn-outline btn-sm" id="dc-ex-std">Standard</button>
          <button type="button" class="btn btn-outline btn-sm" id="dc-ex-cap">Cap Hit</button>
        </div>
      </div>

      <div class="card">
        <div class="field">
          <label for="dc-label">Scenario Name (optional)</label>
          <input id="dc-label" class="input" type="text" value="${esc(dedForm.label)}" />
        </div>
        <div class="field">
          <label for="dc-repair">Total Repair Cost (${esc(sym.trim())})</label>
          <input id="dc-repair" class="input" type="number" step="0.01" min="0" value="${esc(dedForm.repairCost)}" />
        </div>
        <div class="field">
          <label for="dc-limit">Coverage Limit (${esc(sym.trim())})</label>
          <input id="dc-limit" class="input" type="number" step="0.01" min="0" value="${esc(dedForm.coverageLimit)}" />
        </div>
        <div class="field">
          <label for="dc-ded">${esc(country.deductibleTerm)} (${esc(sym.trim())})</label>
          <input id="dc-ded" class="input" type="number" step="0.01" min="0" value="${esc(dedForm.deductible)}" />
        </div>
        ${dedError ? `<div class="body-sm text-danger">${esc(dedError)}</div>` : ""}
        <button type="button" class="btn btn-primary btn-full" id="dc-calc">Calculate Payout Split</button>
      </div>

      ${dedResult ? `
        <div class="card">
          <div class="title-md">Estimated Split</div>
          ${metricRow("Eligible Loss = min(repair, limit)", formatMoney(dedResult.eligibleAmount, dedResult.input.currencySymbol))}
          ${metricRow("Estimated Insurer Payment", formatMoney(dedResult.insurerPayment, dedResult.input.currencySymbol))}
          ${metricRow("Your Out-of-Pocket Share", formatMoney(dedResult.customerPayment, dedResult.input.currencySymbol))}
          ${dedResult.uncoveredAboveLimit > 0 ? metricRow("Uncovered Above Limit", formatMoney(dedResult.uncoveredAboveLimit, dedResult.input.currencySymbol)) : ""}
        </div>
      ` : ""}

      ${history.length > 0 ? `
        <div class="title-lg">Saved Simulations</div>
        ${history.map((item) => `
          <div class="card">
            <div class="row-between">
              <div>
                <div class="title-sm">${esc(item.input.label || "Simulation")}</div>
                <div class="body-sm">Insurer: ${esc(formatMoney(item.insurerPayment, item.input.currencySymbol))} • You: ${esc(formatMoney(item.customerPayment, item.input.currencySymbol))}</div>
              </div>
              <button type="button" class="icon-btn" data-del-ded="${item.id}" aria-label="Delete simulation">${Icons.trash}</button>
            </div>
          </div>
        `).join("")}
      ` : ""}
    </div>
  `;

  container.querySelector("#dc-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#dc-ex-below")?.addEventListener("click", () => {
    dedForm = { label: "Minor Scratch", repairCost: "420", coverageLimit: "20000", deductible: "500" };
    renderDeductibleCalculator(container, nav);
  });
  container.querySelector("#dc-ex-std")?.addEventListener("click", () => {
    dedForm = { label: "Moderate Crash", repairCost: "3200", coverageLimit: "25000", deductible: "500" };
    renderDeductibleCalculator(container, nav);
  });
  container.querySelector("#dc-ex-cap")?.addEventListener("click", () => {
    dedForm = { label: "Over Limit", repairCost: "18000", coverageLimit: "15000", deductible: "1000" };
    renderDeductibleCalculator(container, nav);
  });

  container.querySelector("#dc-label")?.addEventListener("input", (e) => { dedForm.label = e.target.value; });
  container.querySelector("#dc-repair")?.addEventListener("input", (e) => { dedForm.repairCost = e.target.value; });
  container.querySelector("#dc-limit")?.addEventListener("input", (e) => { dedForm.coverageLimit = e.target.value; });
  container.querySelector("#dc-ded")?.addEventListener("input", (e) => { dedForm.deductible = e.target.value; });

  container.querySelector("#dc-calc")?.addEventListener("click", () => {
    const outcome = calculateDeductible({
      label: dedForm.label.trim() || "Claim Simulation",
      repairCost: dedForm.repairCost === "" ? -1 : dedForm.repairCost,
      coverageLimit: dedForm.coverageLimit === "" ? -1 : dedForm.coverageLimit,
      deductibleAmount: dedForm.deductible === "" ? -1 : dedForm.deductible,
      currencySymbol: sym
    });
    if (!outcome.ok) {
      dedError = outcome.error;
    } else {
      dedError = null;
      dedResult = outcome.value;
      setState((prev) => ({
        ...prev,
        deductibleHistory: [outcome.value, ...(prev.deductibleHistory || [])].slice(0, 20)
      }));
    }
    renderDeductibleCalculator(container, nav);
  });

  container.querySelectorAll("[data-del-ded]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const id = Number(btn.getAttribute("data-del-ded"));
      setState((prev) => ({
        ...prev,
        deductibleHistory: prev.deductibleHistory.filter((x) => x.id !== id)
      }));
      renderDeductibleCalculator(container, nav);
    });
  });
}

export function renderBudgetPlanner(container, nav) {
  const s = getState();
  const sym = countryByCode(s.userProfile.selectedCountryCode).currencySymbol;
  if (!budgetForm) {
    const saved = s.savedBudget;
    budgetForm = saved ? {
      monthlyIncome: saved.monthlyIncome !== null && saved.monthlyIncome !== undefined ? String(saved.monthlyIncome) : "",
      monthlyPremium: String(saved.monthlyPremium ?? "120"),
      fuelCost: String(saved.monthlyFuelCost ?? "160"),
      maintenanceCost: String(saved.monthlyMaintenanceCost ?? "75"),
      parkingCost: String(saved.monthlyParkingTollsCost ?? "40"),
      targetBudget: String(saved.targetInsuranceBudget ?? "140")
    } : {
      monthlyIncome: "",
      monthlyPremium: "120",
      fuelCost: "160",
      maintenanceCost: "75",
      parkingCost: "40",
      targetBudget: "140"
    };
    if (saved) {
      const res = analyzeBudget(saved);
      if (res.ok) budgetResult = res.value;
    }
  }

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="bp-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">Insurance Budget Planner</div>
      </div>
    </div>

    <div class="container">
      ${banner("Private on-device organizer. Optional income is stored locally in your browser and never shared. Figures show arithmetic comparisons only, not financial advice.", "info")}

      <div class="card">
        <div class="field">
          <label for="bp-income">Optional Monthly Income (${esc(sym.trim())})</label>
          <input id="bp-income" class="input" type="number" step="0.01" min="0" value="${esc(budgetForm.monthlyIncome)}" />
        </div>
        <div class="grid-2">
          <div class="field">
            <label for="bp-prem">Monthly Premium</label>
            <input id="bp-prem" class="input" type="number" step="0.01" min="0" value="${esc(budgetForm.monthlyPremium)}" />
          </div>
          <div class="field">
            <label for="bp-target">Target Ins. Budget</label>
            <input id="bp-target" class="input" type="number" step="0.01" min="0" value="${esc(budgetForm.targetBudget)}" />
          </div>
        </div>
        <div class="grid-2">
          <div class="field">
            <label for="bp-fuel">Monthly Fuel</label>
            <input id="bp-fuel" class="input" type="number" step="0.01" min="0" value="${esc(budgetForm.fuelCost)}" />
          </div>
          <div class="field">
            <label for="bp-maint">Maintenance</label>
            <input id="bp-maint" class="input" type="number" step="0.01" min="0" value="${esc(budgetForm.maintenanceCost)}" />
          </div>
        </div>
        <div class="field">
          <label for="bp-park">Parking &amp; Tolls</label>
          <input id="bp-park" class="input" type="number" step="0.01" min="0" value="${esc(budgetForm.parkingCost)}" />
        </div>
        ${budgetError ? `<div class="body-sm text-danger">${esc(budgetError)}</div>` : ""}
        <button type="button" class="btn btn-primary btn-full" id="bp-calc">Analyze &amp; Save Locally</button>
      </div>

      ${budgetResult ? `
        <div class="card">
          <div class="row-between">
            <div class="title-md">Monthly Summary</div>
            ${badge(budgetResult.isWithinBudget ? "Within Target" : "Over Target", budgetResult.isWithinBudget ? "success" : "warning")}
          </div>
          ${metricRow("Total Monthly Vehicle Cost", formatMoney(budgetResult.totalMonthlyVehicleCost, budgetResult.input.currencySymbol))}
          ${metricRow("Annual Insurance Spend", formatMoney(budgetResult.annualInsuranceCost, budgetResult.input.currencySymbol))}
          ${metricRow("Annual Total Vehicle Spend", formatMoney(budgetResult.annualTotalVehicleCost, budgetResult.input.currencySymbol))}
          ${metricRow("Budget Variance", formatMoney(budgetResult.budgetVariance, budgetResult.input.currencySymbol))}
          ${metricRow("Insurance Share of Vehicle Spend", `${budgetResult.insuranceShareOfVehicleCostPercent.toFixed(1)}%`)}
          ${budgetResult.insuranceShareOfIncomePercent !== null ? metricRow("Insurance Share of Income", `${budgetResult.insuranceShareOfIncomePercent.toFixed(1)}%`) : ""}
          ${budgetResult.vehicleShareOfIncomePercent !== null ? metricRow("Total Vehicle Share of Income", `${budgetResult.vehicleShareOfIncomePercent.toFixed(1)}%`) : ""}
        </div>
      ` : ""}
    </div>
  `;

  container.querySelector("#bp-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#bp-income")?.addEventListener("input", (e) => { budgetForm.monthlyIncome = e.target.value; });
  container.querySelector("#bp-prem")?.addEventListener("input", (e) => { budgetForm.monthlyPremium = e.target.value; });
  container.querySelector("#bp-target")?.addEventListener("input", (e) => { budgetForm.targetBudget = e.target.value; });
  container.querySelector("#bp-fuel")?.addEventListener("input", (e) => { budgetForm.fuelCost = e.target.value; });
  container.querySelector("#bp-maint")?.addEventListener("input", (e) => { budgetForm.maintenanceCost = e.target.value; });
  container.querySelector("#bp-park")?.addEventListener("input", (e) => { budgetForm.parkingCost = e.target.value; });

  container.querySelector("#bp-calc")?.addEventListener("click", () => {
    const input = {
      monthlyIncome: budgetForm.monthlyIncome.trim() === "" ? null : budgetForm.monthlyIncome,
      monthlyPremium: budgetForm.monthlyPremium === "" ? -1 : budgetForm.monthlyPremium,
      monthlyFuelCost: budgetForm.fuelCost || 0,
      monthlyMaintenanceCost: budgetForm.maintenanceCost || 0,
      monthlyParkingTollsCost: budgetForm.parkingCost || 0,
      targetInsuranceBudget: budgetForm.targetBudget || 0,
      currencySymbol: sym
    };
    const outcome = analyzeBudget(input);
    if (!outcome.ok) {
      budgetError = outcome.error;
    } else {
      budgetError = null;
      budgetResult = outcome.value;
      setState((prev) => ({ ...prev, savedBudget: outcome.value.input }));
      showToast("Budget analysis saved locally.");
    }
    renderBudgetPlanner(container, nav);
  });
}

// ==================== CLAIMS ====================
function newClaimDraft() {
  return {
    id: 0,
    title: "Incident Draft",
    everyoneSafe: false,
    emergencyServicesContacted: false,
    movedToSafeArea: false,
    incidentDateText: "",
    locationText: "",
    vehiclesInvolved: "",
    description: "",
    damageSummary: "",
    witnesses: "",
    policeReportRef: "",
    insurerContact: "",
    hasPolicyCopy: false,
    hasPhotos: false,
    hasPoliceReport: false,
    hasRepairEstimate: false,
    attachments: [],
    currentStepIndex: 0,
    status: "DRAFT",
    updatedAtMillis: Date.now()
  };
}

export function renderClaimsList(container, nav) {
  const claims = getState().claims || [];

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="cl-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">Claim Preparation</div>
      </div>
    </div>

    <div class="container">
      ${banner("Organizational checklist & PDF summary only. InsureWise never submits claims to insurers. Always report directly via your insurer's official channel.", "warning")}

      <button type="button" class="btn btn-primary btn-full" id="cl-new">
        ${Icons.plus}
        <span>Start New Claim Preparation</span>
      </button>

      ${claims.length === 0 ? emptyState({
        icon: Icons.warning,
        title: "No Saved Claim Checklists",
        description: "Prepare accident facts, scene photos, witness details, and police references calmly in one offline checklist."
      }) : claims.map((c) => `
        <div class="card card-clickable" data-open-claim="${c.id}">
          <div class="row-between">
            <div style="min-width:0; flex:1;">
              <div class="title-md">${esc(c.title || "Incident Draft")}</div>
              <div class="body-sm">Step ${(c.currentStepIndex || 0) + 1}/6 • ${esc(c.locationText || "Location not added")}</div>
            </div>
            <div class="row" style="gap:6px;">
              ${badge(CLAIM_STATUS_LABELS[c.status] || "In Preparation", c.status === "READY" ? "success" : "info")}
              <button type="button" class="icon-btn" data-del-claim="${c.id}" aria-label="Delete claim draft">${Icons.trash}</button>
            </div>
          </div>
        </div>
      `).join("")}
    </div>
  `;

  container.querySelector("#cl-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#cl-new")?.addEventListener("click", () => {
    activeClaimDraft = newClaimDraft();
    nav.openClaimWizard(null);
  });
  container.querySelectorAll("[data-open-claim]").forEach((el) => {
    el.addEventListener("click", (e) => {
      if (e.target.closest("[data-del-claim]")) return;
      const id = Number(el.getAttribute("data-open-claim"));
      const found = (getState().claims || []).find((c) => c.id === id);
      activeClaimDraft = found ? JSON.parse(JSON.stringify(found)) : newClaimDraft();
      nav.openClaimWizard(id);
    });
  });
  container.querySelectorAll("[data-del-claim]").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation();
      const id = Number(btn.getAttribute("data-del-claim"));
      setState((prev) => ({ ...prev, claims: prev.claims.filter((c) => c.id !== id) }));
      showToast("Claim draft deleted.");
      renderClaimsList(container, nav);
    });
  });
}

export function renderClaimWizard(container, claimId, nav) {
  if (!activeClaimDraft || (claimId && activeClaimDraft.id !== Number(claimId))) {
    const found = claimId ? (getState().claims || []).find((c) => c.id === Number(claimId)) : null;
    activeClaimDraft = found ? JSON.parse(JSON.stringify(found)) : newClaimDraft();
  }
  const d = activeClaimDraft;
  const stepTitles = [
    "1. Roadside Safety",
    "2. Accident Info",
    "3. Description & Damage",
    "4. Scene Photos",
    "5. Witnesses & References",
    "6. Checklist & Export"
  ];
  const stepIdx = Math.min(5, Math.max(0, d.currentStepIndex || 0));

  let stepHtml = "";
  if (stepIdx === 0) {
    stepHtml = `
      <div class="card">
        <div class="title-md">Immediate Safety First</div>
        <label class="check-row"><input type="checkbox" id="cw-safe" ${d.everyoneSafe ? "checked" : ""} /><span>Checked all occupants &amp; bystanders for injuries</span></label>
        <label class="check-row"><input type="checkbox" id="cw-moved" ${d.movedToSafeArea ? "checked" : ""} /><span>Moved to a safe shoulder/area if safe &amp; permitted</span></label>
        <label class="check-row"><input type="checkbox" id="cw-emerg" ${d.emergencyServicesContacted ? "checked" : ""} /><span>Contacted emergency or police services if required</span></label>
      </div>
    `;
  } else if (stepIdx === 1) {
    stepHtml = `
      <div class="card">
        <div class="field"><label for="cw-title">Incident Title</label><input id="cw-title" class="input" type="text" value="${esc(d.title)}" /></div>
        <div class="field"><label for="cw-date">Date &amp; Time</label><input id="cw-date" class="input" type="text" placeholder="e.g., 2026-12-08 14:30" value="${esc(d.incidentDateText)}" /></div>
        <div class="field"><label for="cw-loc">Location / Intersection</label><input id="cw-loc" class="input" type="text" value="${esc(d.locationText)}" /></div>
        <div class="field"><label for="cw-veh">Vehicles &amp; Plates Involved</label><textarea id="cw-veh" class="textarea">${esc(d.vehiclesInvolved)}</textarea></div>
      </div>
    `;
  } else if (stepIdx === 2) {
    stepHtml = `
      <div class="card">
        <div class="field"><label for="cw-desc">Factual Description (stored locally on device)</label><textarea id="cw-desc" class="textarea" style="min-height:95px;">${esc(d.description)}</textarea></div>
        <div class="field"><label for="cw-dmg">Visible Damage Summary</label><textarea id="cw-dmg" class="textarea">${esc(d.damageSummary)}</textarea></div>
      </div>
    `;
  } else if (stepIdx === 3) {
    const photos = d.attachments || [];
    stepHtml = `
      <div class="card">
        <div class="title-md">Evidence &amp; Damage Photos</div>
        <div class="body-sm">Include wide shots of lanes/signage plus close-ups of each vehicle corner. Photos are stored locally in your browser.</div>
        <input id="cw-photo-input" type="file" accept="image/*" multiple style="display:none;" />
        <button type="button" class="btn btn-outline btn-full" id="cw-pick-photos">
          ${Icons.photo}
          <span>Attach Photos (${photos.length} attached)</span>
        </button>
        ${photos.length > 0 ? `
          <div class="photo-grid" style="margin-top:8px;">
            ${photos.map((ph, idx) => `
              <div class="photo-thumb">
                <img src="${esc(ph.dataUrl)}" alt="${esc(ph.name || "Scene photo")}" />
                <button type="button" data-rm-photo="${idx}" aria-label="Remove photo">✕</button>
              </div>
            `).join("")}
          </div>
        ` : ""}
      </div>
    `;
  } else if (stepIdx === 4) {
    stepHtml = `
      <div class="card">
        <div class="field"><label for="cw-wit">Witness Names &amp; Contacts</label><textarea id="cw-wit" class="textarea">${esc(d.witnesses)}</textarea></div>
        <div class="field"><label for="cw-pol">Police / Official Report Reference</label><input id="cw-pol" class="input" type="text" value="${esc(d.policeReportRef)}" /></div>
        <div class="field"><label for="cw-ins">Insurer Claims Line / Reference</label><input id="cw-ins" class="input" type="text" value="${esc(d.insurerContact)}" /></div>
      </div>
    `;
  } else {
    stepHtml = `
      <div class="card">
        <div class="title-md">Document Checklist &amp; Summary</div>
        <label class="check-row"><input type="checkbox" id="cw-chk-policy" ${d.hasPolicyCopy ? "checked" : ""} /><span>Copy of Policy / Certificate ready</span></label>
        <label class="check-row"><input type="checkbox" id="cw-chk-photos" ${d.hasPhotos ? "checked" : ""} /><span>Scene &amp; vehicle damage photos captured</span></label>
        <label class="check-row"><input type="checkbox" id="cw-chk-police" ${d.hasPoliceReport ? "checked" : ""} /><span>Police / incident report reference recorded</span></label>
        <label class="check-row"><input type="checkbox" id="cw-chk-est" ${d.hasRepairEstimate ? "checked" : ""} /><span>Independent repair estimate obtained</span></label>
        ${banner("Reminder: InsureWise does NOT submit claims. Export this PDF for your own records and contact your insurer directly.", "warning")}
        <button type="button" class="btn btn-primary btn-full" id="cw-export-pdf">
          ${Icons.pdf}
          <span>Export Claim Summary PDF</span>
        </button>
      </div>
    `;
  }

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="cw-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">${esc(stepTitles[stepIdx])}</div>
      </div>
    </div>

    <div class="container">
      <div class="progress-track"><div class="progress-fill" style="width:${((stepIdx + 1) / 6) * 100}%"></div></div>
      ${stepHtml}
      <div class="row" style="gap: 10px;">
        ${stepIdx > 0 ? `<button type="button" class="btn btn-outline" style="flex:1;" id="cw-prev">Back</button>` : ""}
        <button type="button" class="btn btn-outline" style="flex:1;" id="cw-save">Save Draft</button>
        ${stepIdx < 5 ? `<button type="button" class="btn btn-primary" style="flex:1;" id="cw-next">Next</button>` : ""}
      </div>
    </div>
  `;

  const saveDraft = (markReady = false) => {
    d.status = markReady ? "READY" : d.status;
    d.updatedAtMillis = Date.now();
    setState((prev) => {
      const list = prev.claims || [];
      if (d.id > 0) {
        return { ...prev, claims: list.map((c) => c.id === d.id ? { ...d } : c) };
      } else {
        d.id = nextId(list);
        return { ...prev, claims: [{ ...d }, ...list] };
      }
    });
    showToast(markReady ? "Claim preparation summary marked ready locally." : "Progress saved locally on your device.");
  };

  container.querySelector("#cw-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#cw-prev")?.addEventListener("click", () => { d.currentStepIndex = Math.max(0, stepIdx - 1); renderClaimWizard(container, claimId, nav); });
  container.querySelector("#cw-save")?.addEventListener("click", () => saveDraft(false));
  container.querySelector("#cw-next")?.addEventListener("click", () => {
    saveDraft(false);
    d.currentStepIndex = Math.min(5, stepIdx + 1);
    renderClaimWizard(container, claimId, nav);
  });

  // Step bindings
  container.querySelector("#cw-safe")?.addEventListener("change", (e) => { d.everyoneSafe = e.target.checked; });
  container.querySelector("#cw-moved")?.addEventListener("change", (e) => { d.movedToSafeArea = e.target.checked; });
  container.querySelector("#cw-emerg")?.addEventListener("change", (e) => { d.emergencyServicesContacted = e.target.checked; });

  container.querySelector("#cw-title")?.addEventListener("input", (e) => { d.title = e.target.value; });
  container.querySelector("#cw-date")?.addEventListener("input", (e) => { d.incidentDateText = e.target.value; });
  container.querySelector("#cw-loc")?.addEventListener("input", (e) => { d.locationText = e.target.value; });
  container.querySelector("#cw-veh")?.addEventListener("input", (e) => { d.vehiclesInvolved = e.target.value; });

  container.querySelector("#cw-desc")?.addEventListener("input", (e) => { d.description = e.target.value; });
  container.querySelector("#cw-dmg")?.addEventListener("input", (e) => { d.damageSummary = e.target.value; });

  container.querySelector("#cw-pick-photos")?.addEventListener("click", () => {
    container.querySelector("#cw-photo-input")?.click();
  });
  container.querySelector("#cw-photo-input")?.addEventListener("change", async (e) => {
    const files = Array.from(e.target.files || []).slice(0, 8);
    if (!files.length) return;
    const loaded = await Promise.all(files.map((f) => readFileAsDataUrl(f)));
    d.attachments = [...(d.attachments || []), ...loaded].slice(0, 12);
    d.hasPhotos = true;
    renderClaimWizard(container, claimId, nav);
  });
  container.querySelectorAll("[data-rm-photo]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const idx = Number(btn.getAttribute("data-rm-photo"));
      d.attachments = (d.attachments || []).filter((_, i) => i !== idx);
      renderClaimWizard(container, claimId, nav);
    });
  });

  container.querySelector("#cw-wit")?.addEventListener("input", (e) => { d.witnesses = e.target.value; });
  container.querySelector("#cw-pol")?.addEventListener("input", (e) => { d.policeReportRef = e.target.value; });
  container.querySelector("#cw-ins")?.addEventListener("input", (e) => { d.insurerContact = e.target.value; });

  container.querySelector("#cw-chk-policy")?.addEventListener("change", (e) => { d.hasPolicyCopy = e.target.checked; });
  container.querySelector("#cw-chk-photos")?.addEventListener("change", (e) => { d.hasPhotos = e.target.checked; });
  container.querySelector("#cw-chk-police")?.addEventListener("change", (e) => { d.hasPoliceReport = e.target.checked; });
  container.querySelector("#cw-chk-est")?.addEventListener("change", (e) => { d.hasRepairEstimate = e.target.checked; });

  container.querySelector("#cw-export-pdf")?.addEventListener("click", () => {
    saveDraft(true);
    exportClaimSummaryPdf(d);
    showToast("Claim summary PDF downloaded.");
  });
}

// ==================== DOCUMENTS ====================
export function renderDocuments(container, nav) {
  const s = getState();
  const country = countryByCode(s.userProfile.selectedCountryCode);
  const docs = s.documents || [];
  const filtered = docTypeFilter ? docs.filter((d) => d.type === docTypeFilter) : docs;

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="doc-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">Document Organizer</div>
      </div>
      <div class="topbar-actions">
        <button type="button" class="icon-btn" id="doc-export-pdf" aria-label="Export PDF inventory">${Icons.pdf}</button>
      </div>
    </div>

    <div class="container">
      ${banner(`Local vault only — documents are never uploaded anywhere without your action. Common local docs: ${country.documentTerms.join(", ")}.`, "info")}

      <button type="button" class="btn btn-primary btn-full" id="doc-add-btn">
        ${Icons.plus}
        <span>Add Policy Document</span>
      </button>

      <div class="chip-scroll">
        <button type="button" class="chip ${docTypeFilter === null ? "selected" : ""}" data-doc-filter="ALL">All (${docs.length})</button>
        ${DOCUMENT_TYPES.map((dt) => `
          <button type="button" class="chip ${docTypeFilter === dt.key ? "selected" : ""}" data-doc-filter="${dt.key}">${esc(dt.label)}</button>
        `).join("")}
      </div>

      ${filtered.length === 0 ? emptyState({
        icon: Icons.doc,
        title: "No Documents Stored",
        description: "Save your Policy Schedule, Renewal Notice, Payment Receipts, and Claim Correspondence locally for offline access."
      }) : filtered.map((doc) => `
        <div class="card card-clickable" data-edit-doc="${doc.id}">
          <div class="row-between" style="align-items:flex-start;">
            <div style="flex:1; min-width:0; display:flex; flex-direction:column; gap:4px;">
              ${badge(documentTypeLabel(doc.type), "info")}
              <div class="title-md" style="margin-top:2px;">${esc(doc.title)}</div>
              ${doc.insurerName ? `<div class="body-sm">${esc(doc.insurerName)}</div>` : ""}
              ${doc.policyNumber ? `<div class="label-sm text-primary">Ref: ${esc(doc.policyNumber)}</div>` : ""}
              ${doc.expiryDateMillis ? `<div class="body-sm">Expires: ${esc(formatShortDate(doc.expiryDateMillis))}</div>` : ""}
              ${doc.attachmentName ? `<div class="body-sm">Attachment: ${esc(doc.attachmentName)}</div>` : ""}
            </div>
            <div class="row" style="gap:4px;">
              ${doc.attachmentDataUrl ? `<a class="btn btn-outline btn-sm" href="${esc(doc.attachmentDataUrl)}" download="${esc(doc.attachmentName || "document")}" data-doc-dl>View</a>` : ""}
              <button type="button" class="icon-btn" data-del-doc="${doc.id}" aria-label="Delete document">${Icons.trash}</button>
            </div>
          </div>
        </div>
      `).join("")}
    </div>
  `;

  container.querySelector("#doc-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#doc-export-pdf")?.addEventListener("click", () => {
    exportDocumentsSummaryPdf(docs);
    showToast("Local PDF inventory downloaded.");
  });
  container.querySelector("#doc-add-btn")?.addEventListener("click", () => openDocumentModal(null, () => renderDocuments(container, nav)));
  container.querySelectorAll("[data-doc-filter]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const f = btn.getAttribute("data-doc-filter");
      docTypeFilter = f === "ALL" ? null : f;
      renderDocuments(container, nav);
    });
  });
  container.querySelectorAll("[data-doc-dl]").forEach((a) => a.addEventListener("click", (e) => e.stopPropagation()));
  container.querySelectorAll("[data-edit-doc]").forEach((el) => {
    el.addEventListener("click", (e) => {
      if (e.target.closest("[data-del-doc]") || e.target.closest("[data-doc-dl]")) return;
      const id = Number(el.getAttribute("data-edit-doc"));
      const doc = docs.find((d) => d.id === id);
      if (doc) openDocumentModal(doc, () => renderDocuments(container, nav));
    });
  });
  container.querySelectorAll("[data-del-doc]").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation();
      const id = Number(btn.getAttribute("data-del-doc"));
      const doc = docs.find((d) => d.id === id);
      setState((prev) => ({
        ...prev,
        documents: prev.documents.filter((d) => d.id !== id),
        reminders: doc?.reminderId ? prev.reminders.filter((r) => r.id !== doc.reminderId) : prev.reminders
      }));
      showToast("Document deleted from device.");
      renderDocuments(container, nav);
    });
  });
}

function openDocumentModal(initial, onSaved) {
  let type = initial?.type || "POLICY";
  let title = initial?.title || "";
  let insurer = initial?.insurerName || "";
  let policyNum = initial?.policyNumber || "";
  let daysUntilExpiry = initial?.expiryDateMillis
    ? String(Math.max(1, Math.floor((initial.expiryDateMillis - Date.now()) / 86400000)))
    : "";
  let reminderEnabled = Boolean(initial?.reminderEnabled);
  let attachmentName = initial?.attachmentName || "";
  let attachmentDataUrl = initial?.attachmentDataUrl || "";
  let notes = initial?.notes || "";

  openModal({
    title: initial ? "Edit Document" : "Add Document",
    bodyHtml: `
      <div class="chip-scroll" id="dm-types">
        ${DOCUMENT_TYPES.map((dt) => `
          <button type="button" class="chip ${type === dt.key ? "selected" : ""}" data-dm-type="${dt.key}">${esc(dt.label)}</button>
        `).join("")}
      </div>
      <div class="field"><label for="dm-title">Document Title *</label><input id="dm-title" class="input" type="text" value="${esc(title)}" /></div>
      <div class="field"><label for="dm-insurer">Insurer Name</label><input id="dm-insurer" class="input" type="text" value="${esc(insurer)}" /></div>
      <div class="field"><label for="dm-polnum">Policy Number</label><input id="dm-polnum" class="input" type="text" value="${esc(policyNum)}" /></div>
      <div class="field"><label for="dm-exp">Days until expiry (optional)</label><input id="dm-exp" class="input" type="number" min="1" value="${esc(daysUntilExpiry)}" /></div>
      <div class="row-between">
        <span class="body-sm" style="color:var(--text);">Set expiry reminder (14d prior)</span>
        <label class="switch">
          <input type="checkbox" id="dm-rem" ${reminderEnabled ? "checked" : ""} />
          <span class="switch-track"></span>
        </label>
      </div>
      <input id="dm-file" type="file" accept="application/pdf,image/*" style="display:none;" />
      <button type="button" class="btn btn-outline btn-full" id="dm-attach-btn">
        ${Icons.attach}
        <span id="dm-attach-label">${esc(attachmentName || "Attach File (PDF / Image)")}</span>
      </button>
      <div class="field"><label for="dm-notes">Private Notes</label><textarea id="dm-notes" class="textarea">${esc(notes)}</textarea></div>
      <div id="dm-err" class="body-sm text-danger" style="display:none;"></div>
    `,
    footerHtml: `
      <button type="button" class="btn btn-text" data-modal-close>Cancel</button>
      <button type="button" class="btn btn-primary" id="dm-save">Save</button>
    `,
    onMount: (root, close) => {
      root.querySelectorAll("[data-dm-type]").forEach((btn) => {
        btn.addEventListener("click", () => {
          type = btn.getAttribute("data-dm-type");
          root.querySelectorAll("[data-dm-type]").forEach((b) => b.classList.toggle("selected", b === btn));
        });
      });
      root.querySelector("#dm-attach-btn")?.addEventListener("click", () => root.querySelector("#dm-file")?.click());
      root.querySelector("#dm-file")?.addEventListener("change", async (e) => {
        const f = e.target.files?.[0];
        if (!f) return;
        const loaded = await readFileAsDataUrl(f);
        attachmentName = loaded.name;
        attachmentDataUrl = loaded.dataUrl;
        const lbl = root.querySelector("#dm-attach-label");
        if (lbl) lbl.textContent = attachmentName;
      });

      root.querySelector("#dm-save")?.addEventListener("click", () => {
        const cleanTitle = root.querySelector("#dm-title")?.value?.trim() || "";
        if (!cleanTitle) {
          const err = root.querySelector("#dm-err");
          err.textContent = "Document title is required.";
          err.style.display = "block";
          return;
        }
        const ins = root.querySelector("#dm-insurer")?.value?.trim() || "";
        const pol = root.querySelector("#dm-polnum")?.value?.trim() || "";
        const daysStr = root.querySelector("#dm-exp")?.value?.trim() || "";
        const remChecked = Boolean(root.querySelector("#dm-rem")?.checked);
        const nts = root.querySelector("#dm-notes")?.value || "";
        const expiryMs = daysStr && !Number.isNaN(Number(daysStr))
          ? Date.now() + Number(daysStr) * 86400000
          : null;

        setState((prev) => {
          const docs = prev.documents || [];
          const rems = prev.reminders || [];
          const docId = initial?.id || nextId(docs);
          let reminderId = initial?.reminderId || null;
          let updatedRems = rems;

          if (remChecked && expiryMs) {
            const triggerAt = Math.max(Date.now() + 300000, expiryMs - 14 * 86400000);
            if (reminderId && rems.some((r) => r.id === reminderId)) {
              updatedRems = rems.map((r) => r.id === reminderId ? {
                ...r,
                title: `Review expiring document: ${cleanTitle}`,
                notes: `Insurer: ${ins || "Saved document"}`,
                triggerAtMillis: triggerAt,
                status: "ACTIVE"
              } : r);
            } else {
              reminderId = nextId(rems);
              updatedRems = [{
                id: reminderId,
                type: "RENEWAL",
                title: `Review expiring document: ${cleanTitle}`,
                notes: `Insurer: ${ins || "Saved document"}`,
                triggerAtMillis: triggerAt,
                recurrenceIntervalDays: null,
                status: "ACTIVE",
                linkedDocumentId: docId
              }, ...rems];
            }
          }

          const record = {
            id: docId,
            type,
            title: cleanTitle,
            insurerName: ins,
            policyNumber: pol,
            issueDateMillis: initial?.issueDateMillis || Date.now(),
            expiryDateMillis: expiryMs,
            reminderEnabled: remChecked,
            reminderId,
            attachmentName,
            attachmentDataUrl,
            notes: nts,
            createdAtMillis: initial?.createdAtMillis || Date.now()
          };

          const updatedDocs = initial?.id
            ? docs.map((d) => d.id === docId ? record : d)
            : [record, ...docs];

          return { ...prev, documents: updatedDocs, reminders: updatedRems };
        });

        close();
        showToast("Document saved privately on device.");
        onSaved();
      });
    }
  });
}

// ==================== REMINDERS ====================
export function renderReminders(container, nav) {
  const reminders = getState().reminders || [];
  const notifSupported = typeof Notification !== "undefined";
  const notifPermission = notifSupported ? Notification.permission : "denied";

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="rem-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">Reminders &amp; Alerts</div>
      </div>
    </div>

    <div class="container">
      ${notifSupported && notifPermission !== "granted" ? `
        <div class="card">
          <div class="title-sm">Enable Browser Notifications</div>
          <div class="body-sm">Allow notifications so InsureWise can alert you locally for renewals, payments, and claim follow-ups while open.</div>
          <div>
            <button type="button" class="btn btn-outline btn-sm" id="rem-req-perm">Allow Notifications</button>
          </div>
        </div>
      ` : ""}

      <button type="button" class="btn btn-primary btn-full" id="rem-add-btn">
        ${Icons.plus}
        <span>Schedule Reminder</span>
      </button>

      ${reminders.length === 0 ? emptyState({
        icon: Icons.alarm,
        title: "No Reminders Scheduled",
        description: "Set a 30-day renewal checkup, monthly payment alert, annual review, or claim follow-up."
      }) : reminders.map((r) => {
        const statusTone = r.status === "ACTIVE" ? "success" : r.status === "SNOOZED" ? "warning" : "info";
        const recurLabel = r.recurrenceIntervalDays ? ` • Repeats every ${r.recurrenceIntervalDays}d` : " • One-time";
        return `
          <div class="card card-clickable" data-edit-rem="${r.id}">
            <div class="row-between">
              ${badge(reminderTypeLabel(r.type), "info")}
              ${badge(REMINDER_STATUS_LABELS[r.status] || "Active", statusTone)}
            </div>
            <div class="title-md">${esc(r.title)}</div>
            <div class="body-sm">Scheduled: ${esc(formatDateTimeLabel(r.triggerAtMillis))}${esc(recurLabel)}</div>
            ${r.notes ? `<div class="body-sm" style="color:var(--text);">${esc(r.notes)}</div>` : ""}
            <div class="row" style="flex-wrap:wrap; gap:8px; margin-top:4px;">
              ${r.status !== "COMPLETED" ? `
                <button type="button" class="btn btn-outline btn-sm" data-snooze-rem="${r.id}">${Icons.snooze}<span>Snooze 24h</span></button>
                <button type="button" class="btn btn-outline btn-sm" data-done-rem="${r.id}">${Icons.checkCircle}<span>Done</span></button>
              ` : ""}
              <button type="button" class="icon-btn" data-del-rem="${r.id}" aria-label="Delete reminder">${Icons.trash}</button>
            </div>
          </div>
        `;
      }).join("")}
    </div>
  `;

  container.querySelector("#rem-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#rem-req-perm")?.addEventListener("click", async () => {
    try {
      await Notification.requestPermission();
      renderReminders(container, nav);
    } catch {}
  });
  container.querySelector("#rem-add-btn")?.addEventListener("click", () => {
    openReminderModal(null, () => renderReminders(container, nav));
  });

  container.querySelectorAll("[data-edit-rem]").forEach((el) => {
    el.addEventListener("click", (e) => {
      if (e.target.closest("button")) return;
      const id = Number(el.getAttribute("data-edit-rem"));
      const rec = reminders.find((r) => r.id === id);
      if (rec) openReminderModal(rec, () => renderReminders(container, nav));
    });
  });

  container.querySelectorAll("[data-snooze-rem]").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation();
      const id = Number(btn.getAttribute("data-snooze-rem"));
      setState((prev) => ({
        ...prev,
        reminders: prev.reminders.map((r) => r.id === id
          ? { ...r, status: "SNOOZED", triggerAtMillis: Math.max(Date.now(), r.triggerAtMillis) + 86400000 }
          : r)
      }));
      showToast("Snoozed for 24 hours.");
      renderReminders(container, nav);
    });
  });

  container.querySelectorAll("[data-done-rem]").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation();
      const id = Number(btn.getAttribute("data-done-rem"));
      setState((prev) => ({
        ...prev,
        reminders: prev.reminders.map((r) => r.id === id ? { ...r, status: "COMPLETED" } : r)
      }));
      showToast("Reminder marked completed.");
      renderReminders(container, nav);
    });
  });

  container.querySelectorAll("[data-del-rem]").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation();
      const id = Number(btn.getAttribute("data-del-rem"));
      setState((prev) => ({
        ...prev,
        reminders: prev.reminders.filter((r) => r.id !== id)
      }));
      showToast("Reminder deleted.");
      renderReminders(container, nav);
    });
  });
}

function openReminderModal(initial, onSaved) {
  let type = initial?.type || "RENEWAL";
  let title = initial?.title || "Policy Renewal Checkup";
  let daysFromNow = initial
    ? String(Math.max(1, Math.floor((initial.triggerAtMillis - Date.now()) / 86400000)))
    : "30";
  let recurrenceDays = initial?.recurrenceIntervalDays ?? null;
  let notes = initial?.notes || "";

  openModal({
    title: initial ? "Edit Reminder" : "New Reminder",
    bodyHtml: `
      <div class="chip-scroll">
        ${REMINDER_TYPES.map((rt) => `
          <button type="button" class="chip ${type === rt.key ? "selected" : ""}" data-rm-type="${rt.key}">${esc(rt.label)}</button>
        `).join("")}
      </div>
      <div class="field"><label for="rm-title">Title *</label><input id="rm-title" class="input" type="text" value="${esc(title)}" /></div>
      <div class="field"><label for="rm-days">Remind in how many days?</label><input id="rm-days" class="input" type="number" min="0" value="${esc(daysFromNow)}" /></div>
      <div class="label-sm">Recurrence</div>
      <div class="chip-row">
        ${[[null, "One-time"], [30, "30d"], [90, "90d"], [365, "Annual"]].map(([dVal, lbl]) => `
          <button type="button" class="chip ${recurrenceDays === dVal ? "selected" : ""}" data-rm-rec="${dVal === null ? "null" : dVal}">${lbl}</button>
        `).join("")}
      </div>
      <div class="field"><label for="rm-notes">Notes (optional)</label><textarea id="rm-notes" class="textarea">${esc(notes)}</textarea></div>
      <div id="rm-err" class="body-sm text-danger" style="display:none;"></div>
    `,
    footerHtml: `
      <button type="button" class="btn btn-text" data-modal-close>Cancel</button>
      <button type="button" class="btn btn-primary" id="rm-save">Save</button>
    `,
    onMount: (root, close) => {
      root.querySelectorAll("[data-rm-type]").forEach((btn) => {
        btn.addEventListener("click", () => {
          type = btn.getAttribute("data-rm-type");
          root.querySelectorAll("[data-rm-type]").forEach((b) => b.classList.toggle("selected", b === btn));
        });
      });
      root.querySelectorAll("[data-rm-rec]").forEach((btn) => {
        btn.addEventListener("click", () => {
          const raw = btn.getAttribute("data-rm-rec");
          recurrenceDays = raw === "null" ? null : Number(raw);
          root.querySelectorAll("[data-rm-rec]").forEach((b) => b.classList.toggle("selected", b === btn));
        });
      });

      root.querySelector("#rm-save")?.addEventListener("click", () => {
        const cleanTitle = root.querySelector("#rm-title")?.value?.trim() || "";
        if (!cleanTitle) {
          const err = root.querySelector("#rm-err");
          err.textContent = "Reminder title is required.";
          err.style.display = "block";
          return;
        }
        const d = Math.max(0, Number(root.querySelector("#rm-days")?.value || 1));
        const trigger = Date.now() + (d === 0 ? 60000 : d * 86400000);
        const nts = root.querySelector("#rm-notes")?.value || "";

        setState((prev) => {
          const list = prev.reminders || [];
          const id = initial?.id || nextId(list);
          const rec = {
            id,
            type,
            title: cleanTitle,
            notes: nts,
            triggerAtMillis: trigger,
            recurrenceIntervalDays: recurrenceDays,
            status: "ACTIVE",
            linkedDocumentId: initial?.linkedDocumentId || null
          };
          return {
            ...prev,
            reminders: initial?.id ? list.map((r) => r.id === id ? rec : r) : [rec, ...list]
          };
        });
        close();
        showToast("Reminder scheduled.");
        onSaved();
      });
    }
  });
}

function metricRow(label, value) {
  return `
    <div class="metric-row">
      <span class="body-sm" style="color:var(--text-muted);">${esc(label)}</span>
      <span class="title-sm text-primary">${esc(value)}</span>
    </div>
  `;
}

function readFileAsDataUrl(file) {
  return new Promise((resolve) => {
    const reader = new FileReader();
    reader.onload = () => resolve({ name: file.name, dataUrl: reader.result });
    reader.onerror = () => resolve({ name: file.name, dataUrl: "" });
    reader.readAsDataURL(file);
  });
}
