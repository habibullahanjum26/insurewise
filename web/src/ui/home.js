import { CHAPTERS, chapterById, tipForToday } from "../data/chapters.js";
import { countryByCode, formatMoney, profileTypeByKey } from "../data/countries.js";
import { annualEquivalent, monthlyEquivalent } from "../domain/calculators.js";
import { getState } from "../storage/store.js";
import { Icons } from "../utils/icons.js";
import { badge, banner, esc, formatShortDate } from "./components.js";

export function renderHome(container, nav) {
  const s = getState();
  const country = countryByCode(s.userProfile.selectedCountryCode);
  const profileType = profileTypeByKey(s.userProfile.insuranceProfileType);
  const completedCount = CHAPTERS.filter((c) => s.chapterProgress[c.id]?.isCompleted).length;
  const totalChapters = CHAPTERS.length;
  const progressPct = totalChapters > 0 ? (completedCount / totalChapters) * 100 : 0;
  const continueChapter = chapterById(s.settings.lastReadChapterId);

  const upcomingReminders = (s.reminders || [])
    .filter((r) => r.status !== "COMPLETED")
    .sort((a, b) => a.triggerAtMillis - b.triggerAtMillis);
  const nextReminder = upcomingReminders[0] || null;

  const recentPolicies = (s.policies || []).slice(0, 3);
  const isNewUser = completedCount === 0 && (s.policies || []).length === 0 && (s.reminders || []).length === 0;

  const vehicleSummary = [s.userProfile.vehicleYear, s.userProfile.vehicleLabel].filter(Boolean).join(" ");
  const dedLabel = `${country.deductibleTerm.split(" ")[0]} Calc`;

  container.innerHTML = `
    <div class="container">
      <div class="row-between">
        <div>
          <h1 class="headline">InsureWise</h1>
          <div class="body-sm">Understand Your Coverage. Protect Your Money.</div>
        </div>
        ${badge(`${country.code} • ${country.currencyCode}`, "info")}
      </div>

      ${banner(`Educational & organizational tool only — not an insurer, broker, or legal adviser. ${country.regionalWarning}`, "info")}

      ${isNewUser ? `
        <div class="card">
          <div class="row" style="gap: 14px;">
            <img class="thumb-img" src="./assets/img_empty_policies.jpg" alt="Start organizing policies and learning car insurance" />
            <div>
              <div class="title-md">Start Your Protection Plan</div>
              <div class="body-sm" style="margin-top:4px;">Begin with Chapter 1 or add two competing quotes to compare side by side.</div>
            </div>
          </div>
        </div>
      ` : ""}

      <div class="card card-clickable" id="home-continue-reading">
        <div class="row-between">
          <div class="row" style="gap: 8px;">
            <span class="text-primary" style="display:inline-flex;">${Icons.book}</span>
            <span class="title-md">Learning Progress</span>
          </div>
          ${badge(`${completedCount}/${totalChapters} Done`, completedCount === totalChapters ? "success" : "info")}
        </div>
        <div class="progress-track"><div class="progress-fill" style="width:${progressPct}%"></div></div>
        <div>
          <div class="title-sm text-primary">Continue: ${esc(continueChapter.numberLabel)} — ${esc(continueChapter.title)}</div>
          <div class="body-sm">${esc(continueChapter.subtitle)}</div>
        </div>
      </div>

      <div class="grid-2">
        <div class="card card-clickable" id="home-profile-card">
          <span class="text-primary" style="display:inline-flex;">${Icons.shield}</span>
          <div class="title-sm">My Profile</div>
          <div class="body-sm">${esc(profileType.label)}</div>
          ${vehicleSummary ? `<div class="label-sm text-primary">${esc(vehicleSummary)}</div>` : ""}
        </div>
        <div class="card card-clickable" id="home-reminder-card">
          <span class="text-primary" style="display:inline-flex;">${Icons.alarm}</span>
          <div class="title-sm">Next Reminder</div>
          ${nextReminder ? `
            <div class="body-sm" style="color:var(--text); white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">${esc(nextReminder.title)}</div>
            <div class="label-sm text-primary">${esc(formatShortDate(nextReminder.triggerAtMillis))}</div>
          ` : `
            <div class="body-sm">No upcoming alerts</div>
            <div class="label-sm text-primary">Tap to set renewal alert</div>
          `}
        </div>
      </div>

      <div>
        <div class="title-lg">Quick Tools</div>
        <div class="body-sm">Offline calculators, policy tools, and organizers</div>
      </div>

      <div class="grid-2">
        ${quickToolCard("qt-compare", Icons.balance, "Compare Policies", "Side-by-side gaps")}
        ${quickToolCard("qt-premium", Icons.calc, "Premium Calc", "True total cost")}
        ${quickToolCard("qt-deductible", Icons.shield, dedLabel, "Payout estimate")}
        ${quickToolCard("qt-budget", Icons.wallet, "Budget Planner", "Vehicle cost share")}
        ${quickToolCard("qt-claims", Icons.warning, "Claim Prep", "Accident checklist")}
        ${quickToolCard("qt-docs", Icons.doc, "Documents", "Offline vault")}
      </div>

      <div class="row-between">
        <div class="title-lg">Recently Saved Policies</div>
        <button type="button" class="btn btn-outline btn-sm" id="home-open-compare">Open</button>
      </div>

      ${recentPolicies.length === 0 ? `
        <div class="card">
          <div class="body-sm">No saved policies yet. Add 2 or more quotes in Compare to inspect differences, missing terms, and trade-offs.</div>
          <div>
            <button type="button" class="btn btn-primary" id="home-compare-cta">
              <span>Compare Quotes</span>
              ${Icons.arrowRight}
            </button>
          </div>
        </div>
      ` : recentPolicies.map((p) => `
        <div class="card card-clickable" data-home-policy>
          <div class="row-between">
            <div>
              <div class="title-md">${esc(p.insurerName)}</div>
              <div class="body-sm">${esc(p.policyName)} • ${esc(p.durationMonths)} mo</div>
            </div>
            <div style="text-align:right;">
              <div class="title-sm text-primary">${esc(formatMoney(annualEquivalent(p), p.currencySymbol))}/yr</div>
              <div class="body-sm">${esc(formatMoney(monthlyEquivalent(p), p.currencySymbol))}/mo</div>
            </div>
          </div>
        </div>
      `).join("")}

      <div class="card">
        <div class="row" style="align-items:flex-start; gap: 10px;">
          <span class="text-primary" style="display:inline-flex; margin-top:2px;">${Icons.bulb}</span>
          <div>
            <div class="title-sm">Daily Insurance Tip</div>
            <div class="body-md text-muted" style="margin-top:4px;">${esc(tipForToday())}</div>
          </div>
        </div>
      </div>
    </div>
  `;

  container.querySelector("#home-continue-reading")?.addEventListener("click", () => {
    nav.openChapter(continueChapter.id);
  });
  container.querySelector("#home-profile-card")?.addEventListener("click", () => nav.goTab("PROFILE"));
  container.querySelector("#home-reminder-card")?.addEventListener("click", () => nav.openTool("reminders"));
  container.querySelector("#qt-compare")?.addEventListener("click", () => nav.goTab("COMPARE"));
  container.querySelector("#qt-premium")?.addEventListener("click", () => nav.openTool("premium"));
  container.querySelector("#qt-deductible")?.addEventListener("click", () => nav.openTool("deductible"));
  container.querySelector("#qt-budget")?.addEventListener("click", () => nav.openTool("budget"));
  container.querySelector("#qt-claims")?.addEventListener("click", () => nav.openTool("claims"));
  container.querySelector("#qt-docs")?.addEventListener("click", () => nav.openTool("documents"));
  container.querySelector("#home-open-compare")?.addEventListener("click", () => nav.goTab("COMPARE"));
  container.querySelector("#home-compare-cta")?.addEventListener("click", () => nav.goTab("COMPARE"));
  container.querySelectorAll("[data-home-policy]").forEach((el) => {
    el.addEventListener("click", () => nav.goTab("COMPARE"));
  });
}

function quickToolCard(id, icon, title, subtitle) {
  return `
    <div class="card card-clickable" id="${id}" style="gap: 4px;">
      <span class="text-primary" style="display:inline-flex;">${icon}</span>
      <div class="title-sm" style="margin-top:4px;">${esc(title)}</div>
      <div class="body-sm">${esc(subtitle)}</div>
    </div>
  `;
}
