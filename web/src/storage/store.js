const STORAGE_KEY = "insurewise_web_state_v1";

export function defaultState() {
  return {
    settings: {
      themeMode: "DARK", // DARK | LIGHT | SYSTEM
      readerTextScale: 1.0,
      analyticsConsent: false,
      crashlyticsConsent: false,
      onboardingCompleted: false,
      lastReadChapterId: 1
    },
    userProfile: {
      selectedCountryCode: "US",
      insuranceProfileType: "EXISTING_POLICYHOLDER",
      vehicleLabel: "",
      vehicleYear: "",
      annualMileageBand: ""
    },
    chapterProgress: {}, // { [chapterId]: { isCompleted, quizScorePercent, checklistChecked: {} } }
    bookmarks: [], // [{ id, chapterId, sectionTitle, createdAtMillis }]
    glossaryBookmarks: [], // [termId]
    policies: [], // PolicyInput[]
    savedComparisons: [], // SavedComparison[]
    premiumHistory: [], // PremiumCalculationResult[]
    deductibleHistory: [], // DeductibleCalculationResult[]
    savedBudget: null, // BudgetInput | null
    claims: [], // ClaimDraft[]
    documents: [], // DocumentRecord[]
    reminders: [] // ReminderRecord[]
  };
}

function loadInitial() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultState();
    const parsed = JSON.parse(raw);
    const base = defaultState();
    return {
      ...base,
      ...parsed,
      settings: { ...base.settings, ...(parsed.settings || {}) },
      userProfile: { ...base.userProfile, ...(parsed.userProfile || {}) }
    };
  } catch {
    return defaultState();
  }
}

let state = loadInitial();
const listeners = new Set();

function persist() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (err) {
    console.warn("Unable to save to localStorage:", err);
  }
}

export function getState() {
  return state;
}

export function setState(updater) {
  state = typeof updater === "function" ? updater(state) : updater;
  persist();
  listeners.forEach((fn) => fn(state));
}

export function subscribe(fn) {
  listeners.add(fn);
  return () => listeners.delete(fn);
}

export function wipeAllLocalData() {
  state = defaultState();
  persist();
  listeners.forEach((fn) => fn(state));
}

export function nextId(list) {
  const max = (list || []).reduce((acc, item) => Math.max(acc, Number(item.id) || 0), 0);
  return max + 1;
}

export function applyTheme(themeMode) {
  let effective = "dark";
  if (themeMode === "LIGHT") {
    effective = "light";
  } else if (themeMode === "SYSTEM") {
    effective = window.matchMedia && window.matchMedia("(prefers-color-scheme: light)").matches ? "light" : "dark";
  }
  document.documentElement.setAttribute("data-theme", effective);
  const meta = document.querySelector('meta[name="theme-color"]');
  if (meta) {
    meta.setAttribute("content", effective === "light" ? "#F4F7FB" : "#071321");
  }
}
