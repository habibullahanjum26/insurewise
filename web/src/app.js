import { applyTheme, getState, setState } from "./storage/store.js";
import { renderComparison, renderPolicyEditor, resetPolicyEditor } from "./ui/compare.js";
import { renderHome } from "./ui/home.js";
import { renderChapterReader, renderGlossary, renderLearnIndex } from "./ui/learn.js";
import { renderOnboarding, resetOnboardingWizard } from "./ui/onboarding.js";
import { renderProfile } from "./ui/profile.js";
import {
  renderBudgetPlanner,
  renderClaimsList,
  renderClaimWizard,
  renderDeductibleCalculator,
  renderDocuments,
  renderPremiumCalculator,
  renderReminders,
  renderToolsHub
} from "./ui/tools.js";
import { Icons } from "./utils/icons.js";

const TABS = [
  { key: "HOME", label: "Home", icon: Icons.home },
  { key: "LEARN", label: "Learn", icon: Icons.book },
  { key: "COMPARE", label: "Compare", icon: Icons.balance },
  { key: "TOOLS", label: "Tools", icon: Icons.tools },
  { key: "PROFILE", label: "Profile", icon: Icons.person }
];

let activeTab = "HOME";
let stacks = {
  HOME: [{ name: "home" }],
  LEARN: [{ name: "learn_index" }],
  COMPARE: [{ name: "compare_index" }],
  TOOLS: [{ name: "tools_hub" }],
  PROFILE: [{ name: "profile" }]
};
let forceOnboarding = false;

const nav = {
  goTab(tabKey) {
    activeTab = tabKey;
    renderApp();
  },
  openChapter(chapterId, replaceTop = false) {
    activeTab = "LEARN";
    const route = { name: "chapter", chapterId };
    if (replaceTop && stacks.LEARN[stacks.LEARN.length - 1]?.name === "chapter") {
      stacks.LEARN[stacks.LEARN.length - 1] = route;
    } else {
      stacks.LEARN = [{ name: "learn_index" }, route];
    }
    renderApp();
  },
  openGlossary() {
    stacks[activeTab].push({ name: "glossary" });
    renderApp();
  },
  openPolicyEditor(policyId) {
    resetPolicyEditor(policyId);
    stacks.COMPARE.push({ name: "policy_editor", policyId });
    renderApp();
  },
  openTool(toolName) {
    activeTab = "TOOLS";
    stacks.TOOLS = [{ name: "tools_hub" }, { name: toolName }];
    renderApp();
  },
  openClaimWizard(claimId) {
    stacks.TOOLS.push({ name: "claim_wizard", claimId });
    renderApp();
  },
  back() {
    if (stacks[activeTab].length > 1) {
      stacks[activeTab].pop();
    } else if (activeTab !== "HOME") {
      activeTab = "HOME";
    }
    renderApp();
  }
};

function renderApp() {
  const root = document.getElementById("app");
  if (!root) return;
  const s = getState();
  applyTheme(s.settings.themeMode);

  if (!s.settings.onboardingCompleted || forceOnboarding) {
    renderOnboarding(root, () => {
      forceOnboarding = false;
      renderApp();
    });
    return;
  }

  const navButtonsHtml = TABS.map((t) => `
    <button type="button" class="nav-item ${activeTab === t.key ? "active" : ""}" data-tab="${t.key}">
      ${t.icon}
      <span>${t.label}</span>
    </button>
  `).join("");

  root.innerHTML = `
    <div class="app-shell">
      <aside class="nav-rail" aria-label="Primary Navigation">
        <div class="nav-rail-brand">
          <img src="./assets/ic_insurewise_fg.jpg" alt="InsureWise logo" />
          <span>InsureWise</span>
        </div>
        ${navButtonsHtml}
      </aside>
      <main class="main-viewport" id="viewport"></main>
      <nav class="bottom-nav" aria-label="Primary Navigation">
        ${navButtonsHtml}
      </nav>
    </div>
  `;

  root.querySelectorAll("[data-tab]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const clicked = btn.getAttribute("data-tab");
      if (clicked === activeTab) {
        stacks[clicked] = [stacks[clicked][0]];
      } else {
        activeTab = clicked;
      }
      renderApp();
    });
  });

  const viewport = root.querySelector("#viewport");
  const current = stacks[activeTab][stacks[activeTab].length - 1];

  switch (current.name) {
    case "home":
      renderHome(viewport, nav);
      break;
    case "learn_index":
      renderLearnIndex(viewport, nav);
      break;
    case "chapter":
      renderChapterReader(viewport, current.chapterId, nav);
      break;
    case "glossary":
      renderGlossary(viewport, nav);
      break;
    case "compare_index":
      renderComparison(viewport, nav);
      break;
    case "policy_editor":
      renderPolicyEditor(viewport, current.policyId, nav);
      break;
    case "tools_hub":
      renderToolsHub(viewport, nav);
      break;
    case "premium":
      renderPremiumCalculator(viewport, nav);
      break;
    case "deductible":
      renderDeductibleCalculator(viewport, nav);
      break;
    case "budget":
      renderBudgetPlanner(viewport, nav);
      break;
    case "claims":
      renderClaimsList(viewport, nav);
      break;
    case "claim_wizard":
      renderClaimWizard(viewport, current.claimId, nav);
      break;
    case "documents":
      renderDocuments(viewport, nav);
      break;
    case "reminders":
      renderReminders(viewport, nav);
      break;
    case "profile":
      renderProfile(viewport, () => {
        resetOnboardingWizard();
        forceOnboarding = true;
        renderApp();
      });
      break;
    default:
      renderHome(viewport, nav);
  }
}

// Listen for system theme changes when ThemeMode is SYSTEM
if (window.matchMedia) {
  window.matchMedia("(prefers-color-scheme: light)").addEventListener("change", () => {
    if (getState().settings.themeMode === "SYSTEM") {
      applyTheme("SYSTEM");
    }
  });
}

// Register offline Service Worker if served over HTTP(S)
if ("serviceWorker" in navigator && (location.protocol === "http:" || location.protocol === "https:")) {
  navigator.serviceWorker.register("./sw.js").catch(() => {});
}

renderApp();
