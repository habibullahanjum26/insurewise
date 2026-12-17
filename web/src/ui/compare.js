import { COVERAGE_KEYS, countryByCode, formatMoney } from "../data/countries.js";
import { annualEquivalent, comparePolicies } from "../domain/calculators.js";
import { getState, nextId, setState } from "../storage/store.js";
import { Icons } from "../utils/icons.js";
import { badge, banner, emptyState, esc, openModal, showToast } from "./components.js";

let selectedPolicyIds = new Set();
let weights = { costWeight: 3, liabilityWeight: 4, deductibleWeight: 3, extrasWeight: 2 };
let editorDraft = null;

function effectiveSelection(policies) {
  if (selectedPolicyIds.size === 0 && policies.length >= 2) {
    selectedPolicyIds = new Set(policies.slice(0, 3).map((p) => p.id));
  } else {
    selectedPolicyIds = new Set([...selectedPolicyIds].filter((id) => policies.some((p) => p.id === id)));
  }
  return selectedPolicyIds;
}

export function renderComparison(container, nav) {
  const s = getState();
  const policies = s.policies || [];
  const chosenIds = effectiveSelection(policies);
  const chosenPolicies = policies.filter((p) => chosenIds.has(p.id));
  const compOutcome = chosenPolicies.length >= 2 ? comparePolicies(chosenPolicies, weights) : null;
  const result = compOutcome?.ok ? compOutcome.value : null;
  const savedComparisons = s.savedComparisons || [];

  container.innerHTML = `
    <div class="container container-wide">
      <div class="row-between">
        <div>
          <h1 class="headline">Policy Comparison</h1>
          <div class="body-sm">Side-by-side differences, missing info &amp; trade-offs</div>
        </div>
        <button type="button" class="btn btn-primary btn-sm" id="cmp-add-btn">
          ${Icons.plus}
          <span>Add Quote</span>
        </button>
      </div>

      ${policies.length === 0 ? emptyState({
        icon: Icons.balance,
        title: "Enter Quotes to Compare",
        description: "Add 2 or more car insurance quotes manually to spot coverage gaps, exclusions, and real trade-offs—or load sample quotes to explore.",
        actionHtml: `
          <div style="display:flex; flex-direction:column; gap:8px; align-items:center;">
            <button type="button" class="btn btn-primary" id="cmp-empty-add">Enter First Policy Quote</button>
            <button type="button" class="btn btn-outline" id="cmp-load-samples">Load 2 Example Quotes</button>
          </div>
        `
      }) : `
        <div>
          <div class="title-lg">Saved Policies (${policies.length})</div>
          <div class="body-sm">Select 2 or more policies to compare side by side</div>
        </div>

        ${policies.map((p) => {
          const checked = chosenIds.has(p.id);
          const dedText = p.deductibleAmount !== null && p.deductibleAmount !== undefined
            ? formatMoney(p.deductibleAmount, p.currencySymbol)
            : "Not entered";
          return `
            <div class="card card-clickable" data-toggle-policy="${p.id}" style="${checked ? "border-color: var(--primary);" : ""}">
              <div class="row-between">
                <div class="row" style="flex:1; min-width:0;">
                  <input type="checkbox" ${checked ? "checked" : ""} aria-label="Select ${esc(p.insurerName)}" style="width:18px; height:18px; accent-color:var(--primary);" />
                  <div style="min-width:0;">
                    <div class="title-md">${esc(p.insurerName)} — ${esc(p.policyName)}</div>
                    <div class="body-sm">${esc(formatMoney(annualEquivalent(p), p.currencySymbol))}/yr • Deductible: ${esc(dedText)}</div>
                  </div>
                </div>
                <div class="row" style="gap:4px;">
                  <button type="button" class="icon-btn" data-edit-policy="${p.id}" aria-label="Edit policy">${Icons.edit}</button>
                  <button type="button" class="icon-btn" data-delete-policy="${p.id}" aria-label="Delete policy">${Icons.trash}</button>
                </div>
              </div>
            </div>
          `;
        }).join("")}

        <div class="card">
          <div class="title-md">Your Priority Weights</div>
          <div class="body-sm">Adjust how much each factor matters to you (1 = Low, 5 = High)</div>
          ${weightSlider("w-cost", "Annual Cost", weights.costWeight)}
          ${weightSlider("w-liab", "Liability Protection", weights.liabilityWeight)}
          ${weightSlider("w-ded", "Lower Deductible", weights.deductibleWeight)}
          ${weightSlider("w-ext", "Extra Protections", weights.extrasWeight)}
        </div>

        ${!result ? banner("Select at least 2 saved policies above to generate a side-by-side comparison.", "info") : `
          <div class="row-between">
            <div>
              <div class="title-lg">Side-by-Side Analysis</div>
              <div class="body-sm">${result.policies.length} policies compared</div>
            </div>
            <button type="button" class="btn btn-outline btn-sm" id="cmp-save-btn">Save</button>
          </div>

          ${banner(result.guidanceNote, "info")}

          ${result.evaluations.map((ev) => `
            <div class="card">
              <div class="row-between">
                <div class="title-md">${esc(ev.policyTitle)}</div>
                ${badge(`Priority Fit: ${ev.weightedAlignmentScore}%`, ev.weightedAlignmentScore >= 70 ? "success" : "info")}
              </div>
              <div>
                <div class="label-sm text-primary">Strengths:</div>
                ${ev.strengths.map((st) => `<div class="body-sm" style="color:var(--text);">• ${esc(st)}</div>`).join("")}
              </div>
              <div>
                <div class="label-sm text-danger">Trade-Offs to Weigh:</div>
                ${ev.tradeOffs.map((tr) => `<div class="body-sm" style="color:var(--text);">• ${esc(tr)}</div>`).join("")}
              </div>
              ${ev.missingFields.length > 0 ? `
                <div style="margin-top:4px; display:flex; flex-direction:column; gap:4px;">
                  ${badge(`${ev.missingFields.length} Missing Detail(s)`, "warning")}
                  <div class="body-sm">Missing: ${esc(ev.missingFields.join(", "))}</div>
                </div>
              ` : ""}
            </div>
          `).join("")}

          <div>
            <div class="title-lg">Highlighted Differences</div>
            <div class="body-sm">Rows where compared policies differ</div>
          </div>

          ${result.differences.length === 0 ? `
            <div class="card">
              <div class="body-sm" style="color:var(--text);">All entered terms match across the selected policies. Compare exclusions and insurer service wording next.</div>
            </div>
          ` : result.differences.map((diff) => `
            <div class="card">
              <div class="row">
                <span class="text-primary" style="display:inline-flex;">${Icons.compare}</span>
                <div class="title-sm">${esc(diff.attribute)}</div>
                ${badge("Differs", "warning")}
              </div>
              <div class="diff-grid">
                ${result.policies.map((p) => `
                  <div class="diff-cell">
                    <div class="label-sm text-primary">${esc(p.insurerName)}</div>
                    <div class="body-sm" style="color:var(--text); margin-top:4px;">${esc(diff.valuesByPolicyId[p.id] || "N/A")}</div>
                  </div>
                `).join("")}
              </div>
              <div class="body-sm">${esc(diff.note)}</div>
            </div>
          `).join("")}

          <div class="card">
            <div class="row">
              <span class="text-danger" style="display:inline-flex;">${Icons.warning}</span>
              <div class="title-md">Exclusions to Review</div>
            </div>
            ${result.policies.map((p) => `
              <div style="margin-top:6px;">
                <div class="title-sm text-primary">${esc(p.insurerName)} (${esc(p.policyName)})</div>
                ${(result.exclusionsToReview[p.id] || []).map((item) => `<div class="body-sm" style="color:var(--text);">• ${esc(item)}</div>`).join("")}
              </div>
            `).join("")}
          </div>
        `}

        ${savedComparisons.length > 0 ? `
          <div>
            <div class="title-lg">Saved Comparisons</div>
            <div class="body-sm">Tap to reload a saved comparison</div>
          </div>
          ${savedComparisons.map((sc) => `
            <div class="card card-clickable" data-load-comp="${sc.id}">
              <div class="row-between">
                <div>
                  <div class="title-sm">${esc(sc.title)}</div>
                  <div class="body-sm">${esc(sc.summaryNotes)}</div>
                </div>
                <button type="button" class="icon-btn" data-delete-comp="${sc.id}" aria-label="Delete saved comparison">${Icons.trash}</button>
              </div>
            </div>
          `).join("")}
        ` : ""}
      `}
    </div>
  `;

  container.querySelector("#cmp-add-btn")?.addEventListener("click", () => nav.openPolicyEditor(null));
  container.querySelector("#cmp-empty-add")?.addEventListener("click", () => nav.openPolicyEditor(null));
  container.querySelector("#cmp-load-samples")?.addEventListener("click", () => {
    const symbol = countryByCode(getState().userProfile.selectedCountryCode).currencySymbol;
    setState((prev) => {
      const id1 = nextId(prev.policies);
      const id2 = id1 + 1;
      const p1 = {
        id: id1,
        insurerName: "Atlas Motor",
        policyName: "Essential Value",
        premiumAmount: 1080,
        isAnnualPremium: true,
        deductibleAmount: 1000,
        durationMonths: 12,
        currencySymbol: symbol,
        exclusionsText: "Commercial delivery; Unlisted household drivers; Track use",
        notes: "Sample entry — replace with your actual insurer quote.",
        coverages: [
          { key: "LIABILITY", isIncluded: true, limitAmount: 50000 },
          { key: "COLLISION", isIncluded: true, limitAmount: 25000 },
          { key: "COMPREHENSIVE", isIncluded: true, limitAmount: 25000 },
          { key: "PERSONAL_INJURY", isIncluded: true, limitAmount: 5000 },
          { key: "UNINSURED_MOTORIST", isIncluded: false, limitAmount: null },
          { key: "ROADSIDE", isIncluded: false, limitAmount: null },
          { key: "RENTAL", isIncluded: false, limitAmount: null },
          { key: "GLASS", isIncluded: true, limitAmount: null }
        ],
        updatedAtMillis: Date.now()
      };
      const p2 = {
        id: id2,
        insurerName: "Harbor Shield",
        policyName: "Balanced Guard",
        premiumAmount: 1290,
        isAnnualPremium: true,
        deductibleAmount: 500,
        durationMonths: 12,
        currencySymbol: symbol,
        exclusionsText: "Paid rideshare without endorsement; Intentional acts",
        notes: "Sample entry — replace with your actual insurer quote.",
        coverages: [
          { key: "LIABILITY", isIncluded: true, limitAmount: 150000 },
          { key: "COLLISION", isIncluded: true, limitAmount: 35000 },
          { key: "COMPREHENSIVE", isIncluded: true, limitAmount: 35000 },
          { key: "PERSONAL_INJURY", isIncluded: true, limitAmount: 15000 },
          { key: "UNINSURED_MOTORIST", isIncluded: true, limitAmount: 50000 },
          { key: "ROADSIDE", isIncluded: true, limitAmount: null },
          { key: "RENTAL", isIncluded: true, limitAmount: 900 },
          { key: "GLASS", isIncluded: true, limitAmount: null }
        ],
        updatedAtMillis: Date.now()
      };
      selectedPolicyIds = new Set([id1, id2]);
      return { ...prev, policies: [p1, p2, ...(prev.policies || [])] };
    });
    showToast("Added 2 example policies to explore side-by-side comparison.");
    renderComparison(container, nav);
  });

  container.querySelectorAll("[data-toggle-policy]").forEach((el) => {
    el.addEventListener("click", (e) => {
      if (e.target.closest("[data-edit-policy]") || e.target.closest("[data-delete-policy]")) return;
      const id = Number(el.getAttribute("data-toggle-policy"));
      if (selectedPolicyIds.has(id)) selectedPolicyIds.delete(id);
      else selectedPolicyIds.add(id);
      renderComparison(container, nav);
    });
  });

  container.querySelectorAll("[data-edit-policy]").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation();
      nav.openPolicyEditor(Number(btn.getAttribute("data-edit-policy")));
    });
  });

  container.querySelectorAll("[data-delete-policy]").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation();
      const id = Number(btn.getAttribute("data-delete-policy"));
      selectedPolicyIds.delete(id);
      setState((prev) => ({
        ...prev,
        policies: prev.policies.filter((p) => p.id !== id)
      }));
      showToast("Policy removed.");
      renderComparison(container, nav);
    });
  });

  bindWeightSlider(container, "#w-cost", (v) => { weights.costWeight = v; }, () => renderComparison(container, nav));
  bindWeightSlider(container, "#w-liab", (v) => { weights.liabilityWeight = v; }, () => renderComparison(container, nav));
  bindWeightSlider(container, "#w-ded", (v) => { weights.deductibleWeight = v; }, () => renderComparison(container, nav));
  bindWeightSlider(container, "#w-ext", (v) => { weights.extrasWeight = v; }, () => renderComparison(container, nav));

  container.querySelector("#cmp-save-btn")?.addEventListener("click", () => {
    if (!result) return;
    openModal({
      title: "Save Comparison",
      bodyHtml: `
        <div class="field">
          <label for="save-comp-title">Comparison label (optional)</label>
          <input id="save-comp-title" class="input" type="text" placeholder="e.g., Renewal Quotes 2026" />
        </div>
      `,
      footerHtml: `
        <button type="button" class="btn btn-text" data-modal-close>Cancel</button>
        <button type="button" class="btn btn-primary" id="confirm-save-comp">Save</button>
      `,
      onMount: (root, close) => {
        root.querySelector("#confirm-save-comp")?.addEventListener("click", () => {
          const raw = root.querySelector("#save-comp-title")?.value?.trim() || "";
          const title = raw || result.policies.map((p) => p.insurerName).join(" vs ").slice(0, 48);
          setState((prev) => ({
            ...prev,
            savedComparisons: [
              {
                id: nextId(prev.savedComparisons),
                title,
                policyIds: result.policies.map((p) => p.id),
                weights: { ...result.weights },
                summaryNotes: `${result.policies.length} policies compared`,
                createdAtMillis: Date.now()
              },
              ...(prev.savedComparisons || [])
            ]
          }));
          close();
          showToast("Comparison saved for later review.");
          renderComparison(container, nav);
        });
      }
    });
  });

  container.querySelectorAll("[data-load-comp]").forEach((el) => {
    el.addEventListener("click", (e) => {
      if (e.target.closest("[data-delete-comp]")) return;
      const id = Number(el.getAttribute("data-load-comp"));
      const sc = savedComparisons.find((x) => x.id === id);
      if (!sc) return;
      selectedPolicyIds = new Set(sc.policyIds);
      weights = { ...sc.weights };
      showToast(`Loaded comparison: ${sc.title}`);
      renderComparison(container, nav);
    });
  });

  container.querySelectorAll("[data-delete-comp]").forEach((btn) => {
    btn.addEventListener("click", (e) => {
      e.stopPropagation();
      const id = Number(btn.getAttribute("data-delete-comp"));
      setState((prev) => ({
        ...prev,
        savedComparisons: prev.savedComparisons.filter((c) => c.id !== id)
      }));
      renderComparison(container, nav);
    });
  });
}

function weightSlider(id, label, value) {
  return `
    <div class="slider-wrap">
      <div class="row-between">
        <span class="body-sm" style="color:var(--text);">${esc(label)}</span>
        <span class="label-sm text-primary">${value} / 5</span>
      </div>
      <input id="${id}" class="slider" type="range" min="1" max="5" step="1" value="${value}" />
    </div>
  `;
}

function bindWeightSlider(container, selector, setter, rerender) {
  container.querySelector(selector)?.addEventListener("change", (e) => {
    setter(Number(e.target.value));
    rerender();
  });
}

export function resetPolicyEditor(policyId) {
  const s = getState();
  const existing = policyId ? (s.policies || []).find((p) => p.id === Number(policyId)) : null;
  const currencySymbol = countryByCode(s.userProfile.selectedCountryCode).currencySymbol;
  if (existing) {
    const covMap = {};
    (existing.coverages || []).forEach((c) => {
      covMap[c.key] = { isIncluded: c.isIncluded, limitAmount: c.limitAmount !== null && c.limitAmount !== undefined ? String(c.limitAmount) : "" };
    });
    editorDraft = {
      id: existing.id,
      insurerName: existing.insurerName || "",
      policyName: existing.policyName || "",
      premiumText: String(existing.premiumAmount ?? ""),
      isAnnualPremium: existing.isAnnualPremium !== false,
      deductibleText: existing.deductibleAmount !== null && existing.deductibleAmount !== undefined ? String(existing.deductibleAmount) : "",
      durationText: String(existing.durationMonths || 12),
      exclusionsText: existing.exclusionsText || "",
      notes: existing.notes || "",
      currencySymbol: existing.currencySymbol || currencySymbol,
      coverages: covMap
    };
  } else {
    const covMap = {};
    COVERAGE_KEYS.forEach(({ key }) => {
      covMap[key] = { isIncluded: null, limitAmount: "" };
    });
    editorDraft = {
      id: 0,
      insurerName: "",
      policyName: "",
      premiumText: "",
      isAnnualPremium: true,
      deductibleText: "",
      durationText: "12",
      exclusionsText: "",
      notes: "",
      currencySymbol,
      coverages: covMap
    };
  }
}

export function renderPolicyEditor(container, policyId, nav) {
  if (!editorDraft || (policyId && editorDraft.id !== Number(policyId)) || (!policyId && editorDraft.id !== 0)) {
    resetPolicyEditor(policyId);
  }
  const d = editorDraft;
  const sym = d.currencySymbol.trim();

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="pe-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">${d.id ? "Edit Policy Quote" : "Add Policy Quote"}</div>
      </div>
    </div>

    <div class="container">
      <div class="card">
        <div class="title-md">Basic Quote Details</div>
        <div class="field">
          <label for="pe-insurer">Insurer Name *</label>
          <input id="pe-insurer" class="input" type="text" value="${esc(d.insurerName)}" placeholder="e.g., Atlas Motor" />
        </div>
        <div class="field">
          <label for="pe-policy">Policy / Plan Name *</label>
          <input id="pe-policy" class="input" type="text" value="${esc(d.policyName)}" placeholder="e.g., Balanced Guard" />
        </div>
        <div class="chip-row">
          <button type="button" class="chip ${d.isAnnualPremium ? "selected" : ""}" id="pe-annual">Annual Premium</button>
          <button type="button" class="chip ${!d.isAnnualPremium ? "selected" : ""}" id="pe-monthly">Monthly Premium</button>
        </div>
        <div class="grid-2">
          <div class="field">
            <label for="pe-premium">Premium (${esc(sym)}) *</label>
            <input id="pe-premium" class="input" type="number" step="0.01" min="0" value="${esc(d.premiumText)}" />
          </div>
          <div class="field">
            <label for="pe-duration">Term (months)</label>
            <input id="pe-duration" class="input" type="number" min="1" max="60" value="${esc(d.durationText)}" />
          </div>
        </div>
        <div class="field">
          <label for="pe-deductible">Deductible / Excess (leave blank if unknown)</label>
          <input id="pe-deductible" class="input" type="number" step="0.01" min="0" value="${esc(d.deductibleText)}" />
        </div>
      </div>

      <div>
        <div class="title-md">Coverage Lines</div>
        <div class="body-sm">Mark each item Included, Excluded, or Unknown—unconfirmed fields will be flagged in comparison.</div>
      </div>

      ${COVERAGE_KEYS.map(({ key, defaultLabel }) => {
        const item = d.coverages[key] || { isIncluded: null, limitAmount: "" };
        return `
          <div class="card">
            <div class="title-sm">${esc(defaultLabel)}</div>
            <div class="chip-row">
              <button type="button" class="chip ${item.isIncluded === true ? "selected" : ""}" data-cov-key="${key}" data-cov-val="true">Included</button>
              <button type="button" class="chip ${item.isIncluded === false ? "selected" : ""}" data-cov-key="${key}" data-cov-val="false">Excluded</button>
              <button type="button" class="chip ${item.isIncluded === null ? "selected" : ""}" data-cov-key="${key}" data-cov-val="null">Unknown</button>
            </div>
            ${item.isIncluded === true ? `
              <div class="field" style="margin-top:4px;">
                <label>Coverage Limit (${esc(sym)}, optional)</label>
                <input class="input" type="number" step="0.01" min="0" data-cov-limit="${key}" value="${esc(item.limitAmount)}" />
              </div>
            ` : ""}
          </div>
        `;
      }).join("")}

      <div class="card">
        <div class="field">
          <label for="pe-exclusions">Exclusions to Watch (comma or line separated)</label>
          <textarea id="pe-exclusions" class="textarea">${esc(d.exclusionsText)}</textarea>
        </div>
        <div class="field">
          <label for="pe-notes">Personal Notes</label>
          <textarea id="pe-notes" class="textarea">${esc(d.notes)}</textarea>
        </div>
      </div>

      <div id="pe-error" class="body-sm text-danger" style="display:none;"></div>

      <button type="button" class="btn btn-primary btn-full" id="pe-save">Save Policy Quote</button>
    </div>
  `;

  container.querySelector("#pe-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#pe-insurer")?.addEventListener("input", (e) => { d.insurerName = e.target.value; });
  container.querySelector("#pe-policy")?.addEventListener("input", (e) => { d.policyName = e.target.value; });
  container.querySelector("#pe-annual")?.addEventListener("click", () => { d.isAnnualPremium = true; renderPolicyEditor(container, policyId, nav); });
  container.querySelector("#pe-monthly")?.addEventListener("click", () => { d.isAnnualPremium = false; renderPolicyEditor(container, policyId, nav); });
  container.querySelector("#pe-premium")?.addEventListener("input", (e) => { d.premiumText = e.target.value; });
  container.querySelector("#pe-duration")?.addEventListener("input", (e) => { d.durationText = e.target.value; });
  container.querySelector("#pe-deductible")?.addEventListener("input", (e) => { d.deductibleText = e.target.value; });
  container.querySelector("#pe-exclusions")?.addEventListener("input", (e) => { d.exclusionsText = e.target.value; });
  container.querySelector("#pe-notes")?.addEventListener("input", (e) => { d.notes = e.target.value; });

  container.querySelectorAll("[data-cov-key]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const key = btn.getAttribute("data-cov-key");
      const raw = btn.getAttribute("data-cov-val");
      const val = raw === "true" ? true : raw === "false" ? false : null;
      d.coverages[key] = { ...(d.coverages[key] || { limitAmount: "" }), isIncluded: val };
      renderPolicyEditor(container, policyId, nav);
    });
  });

  container.querySelectorAll("[data-cov-limit]").forEach((inp) => {
    inp.addEventListener("input", (e) => {
      const key = inp.getAttribute("data-cov-limit");
      d.coverages[key] = { ...(d.coverages[key] || { isIncluded: true }), limitAmount: e.target.value };
    });
  });

  container.querySelector("#pe-save")?.addEventListener("click", () => {
    const errEl = container.querySelector("#pe-error");
    const prem = Number(d.premiumText);
    const dur = parseInt(d.durationText || "12", 10);

    const showErr = (msg) => {
      errEl.textContent = msg;
      errEl.style.display = "block";
    };

    if (!d.insurerName.trim() || !d.policyName.trim()) {
      return showErr("Please enter both Insurer Name and Policy Name.");
    }
    if (d.premiumText.trim() === "" || Number.isNaN(prem) || prem < 0) {
      return showErr("Please enter a valid non-negative premium amount.");
    }
    if (Number.isNaN(dur) || dur < 1 || dur > 60) {
      return showErr("Term duration must be between 1 and 60 months.");
    }

    const dedVal = d.deductibleText.trim() === "" ? null : Number(d.deductibleText);
    const finalDed = dedVal !== null && !Number.isNaN(dedVal) ? dedVal : null;

    const coverages = COVERAGE_KEYS.map(({ key }) => {
      const item = d.coverages[key] || { isIncluded: null, limitAmount: "" };
      const lim = item.limitAmount && !Number.isNaN(Number(item.limitAmount)) ? Number(item.limitAmount) : null;
      return { key, isIncluded: item.isIncluded, limitAmount: item.isIncluded === true ? lim : null };
    });

    let savedId = d.id;
    setState((prev) => {
      const list = prev.policies || [];
      if (d.id > 0) {
        const updated = list.map((p) => p.id === d.id ? {
          ...p,
          insurerName: d.insurerName.trim(),
          policyName: d.policyName.trim(),
          premiumAmount: prem,
          isAnnualPremium: d.isAnnualPremium,
          deductibleAmount: finalDed,
          durationMonths: dur,
          currencySymbol: d.currencySymbol,
          exclusionsText: d.exclusionsText,
          notes: d.notes,
          coverages,
          updatedAtMillis: Date.now()
        } : p);
        return { ...prev, policies: updated };
      } else {
        savedId = nextId(list);
        const created = {
          id: savedId,
          insurerName: d.insurerName.trim(),
          policyName: d.policyName.trim(),
          premiumAmount: prem,
          isAnnualPremium: d.isAnnualPremium,
          deductibleAmount: finalDed,
          durationMonths: dur,
          currencySymbol: d.currencySymbol,
          exclusionsText: d.exclusionsText,
          notes: d.notes,
          coverages,
          updatedAtMillis: Date.now()
        };
        return { ...prev, policies: [created, ...list] };
      }
    });

    selectedPolicyIds.add(savedId);
    editorDraft = null;
    showToast("Policy saved locally.");
    nav.back();
  });
}
