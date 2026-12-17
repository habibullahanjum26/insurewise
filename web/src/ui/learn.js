import { CHAPTERS, chapterById } from "../data/chapters.js";
import { GLOSSARY_TERMS } from "../data/glossary.js";
import { getState, nextId, setState } from "../storage/store.js";
import { Icons } from "../utils/icons.js";
import { badge, emptyState, esc, openModal, showToast } from "./components.js";

let chapterSearchQuery = "";
let showBookmarksTab = false;

let glossaryQuery = "";
let selectedGlossaryCategory = "All";
let showBookmarkedGlossaryOnly = false;

let inChapterSearch = "";
let showInChapterSearchBar = false;
const quizAnswersByChapter = {};
const quizSubmittedByChapter = {};

export function renderLearnIndex(container, nav) {
  const s = getState();
  const completedCount = CHAPTERS.filter((c) => s.chapterProgress[c.id]?.isCompleted).length;
  const pct = CHAPTERS.length ? (completedCount / CHAPTERS.length) * 100 : 0;
  const q = chapterSearchQuery.trim().toLowerCase();

  const filteredChapters = !q
    ? CHAPTERS
    : CHAPTERS.filter((ch) =>
        ch.title.toLowerCase().includes(q) ||
        ch.subtitle.toLowerCase().includes(q) ||
        ch.introduction.toLowerCase().includes(q) ||
        ch.mainSections.some((sec) => sec.title.toLowerCase().includes(q) || sec.body.toLowerCase().includes(q)) ||
        ch.terminology.some(([t, d]) => t.toLowerCase().includes(q) || d.toLowerCase().includes(q))
      );

  container.innerHTML = `
    <div class="container">
      <div class="row-between">
        <div>
          <h1 class="headline">Car Insurance Guide</h1>
          <div class="body-sm">${completedCount} of ${CHAPTERS.length} chapters completed</div>
        </div>
        <button type="button" class="btn btn-outline btn-sm" id="learn-open-glossary">Glossary</button>
      </div>

      <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>

      <div class="field">
        <label for="book-search">Search chapters &amp; topics</label>
        <input id="book-search" class="input" type="search" placeholder="Search deductible, collision, claims, renewal..." value="${esc(chapterSearchQuery)}" />
      </div>

      <div class="chip-row">
        <button type="button" class="chip ${!showBookmarksTab ? "selected" : ""}" id="learn-tab-all">All Chapters (${filteredChapters.length})</button>
        <button type="button" class="chip ${showBookmarksTab ? "selected" : ""}" id="learn-tab-bm">Bookmarks (${s.bookmarks.length})</button>
        <button type="button" class="btn btn-primary btn-sm" id="learn-resume-btn">Resume Ch. ${s.settings.lastReadChapterId}</button>
      </div>

      ${showBookmarksTab ? (
        s.bookmarks.length === 0
          ? emptyState({
              icon: Icons.bookmark,
              title: "No Chapter Bookmarks Yet",
              description: "Tap the bookmark icon next to any section inside a chapter to save it here."
            })
          : s.bookmarks.map((bm) => `
              <div class="card card-clickable" data-open-chapter="${bm.chapterId}">
                <div class="label-sm text-primary">Chapter ${bm.chapterId}</div>
                <div class="title-md">${esc(bm.sectionTitle)}</div>
              </div>
            `).join("")
      ) : (
        filteredChapters.length === 0
          ? emptyState({
              icon: Icons.book,
              title: "No Matching Chapters",
              description: "Try a different keyword such as deductible, collision, claims, or renewal."
            })
          : filteredChapters.map((ch) => {
              const prog = s.chapterProgress[ch.id];
              const isDone = prog?.isCompleted === true;
              return `
                <div class="card card-clickable" data-open-chapter="${ch.id}">
                  <div class="row-between">
                    <span class="label-sm text-primary">${esc(ch.numberLabel)} • ${ch.estimatedMinutes} min read</span>
                    ${isDone ? badge("Completed", "success") : (prog?.started ? badge("In Progress", "info") : "")}
                  </div>
                  <div class="title-lg">${esc(ch.title)}</div>
                  <div class="body-sm">${esc(ch.subtitle)}</div>
                  ${prog?.quizScorePercent > 0 ? `<div class="label-sm text-primary">Best quiz score: ${prog.quizScorePercent}%</div>` : ""}
                </div>
              `;
            }).join("")
      )}
    </div>
  `;

  container.querySelector("#learn-open-glossary")?.addEventListener("click", () => nav.openGlossary());
  container.querySelector("#book-search")?.addEventListener("input", (e) => {
    chapterSearchQuery = e.target.value;
    renderLearnIndex(container, nav);
    const input = container.querySelector("#book-search");
    if (input) {
      input.focus();
      input.setSelectionRange(input.value.length, input.value.length);
    }
  });
  container.querySelector("#learn-tab-all")?.addEventListener("click", () => {
    showBookmarksTab = false;
    renderLearnIndex(container, nav);
  });
  container.querySelector("#learn-tab-bm")?.addEventListener("click", () => {
    showBookmarksTab = true;
    renderLearnIndex(container, nav);
  });
  container.querySelector("#learn-resume-btn")?.addEventListener("click", () => {
    nav.openChapter(s.settings.lastReadChapterId);
  });
  container.querySelectorAll("[data-open-chapter]").forEach((el) => {
    el.addEventListener("click", () => nav.openChapter(Number(el.getAttribute("data-open-chapter"))));
  });
}

export function renderChapterReader(container, chapterId, nav) {
  const chapter = chapterById(chapterId);
  const s = getState();

  // Save last read chapter
  if (s.settings.lastReadChapterId !== chapter.id || !s.chapterProgress[chapter.id]?.started) {
    setState((prev) => ({
      ...prev,
      settings: { ...prev.settings, lastReadChapterId: chapter.id },
      chapterProgress: {
        ...prev.chapterProgress,
        [chapter.id]: {
          isCompleted: false,
          quizScorePercent: 0,
          checklistChecked: {},
          ...(prev.chapterProgress[chapter.id] || {}),
          started: true
        }
      }
    }));
  }

  const stateNow = getState();
  const prog = stateNow.chapterProgress[chapter.id] || { isCompleted: false, quizScorePercent: 0, checklistChecked: {} };
  const scale = stateNow.settings.readerTextScale || 1.0;
  const bodyFontPx = (15.5 * scale).toFixed(1);
  const bodyLinePx = (23.5 * scale).toFixed(1);
  const bodyStyle = `font-size:${bodyFontPx}px; line-height:${bodyLinePx}px;`;

  const bookmarkedTitles = new Set(
    stateNow.bookmarks.filter((b) => b.chapterId === chapter.id).map((b) => b.sectionTitle)
  );

  const q = inChapterSearch.trim().toLowerCase();
  const sections = !q
    ? chapter.mainSections
    : chapter.mainSections.filter((sec) => sec.title.toLowerCase().includes(q) || sec.body.toLowerCase().includes(q));

  const answers = quizAnswersByChapter[chapter.id] || {};
  const submitted = Boolean(quizSubmittedByChapter[chapter.id]);
  const chIndex = CHAPTERS.findIndex((c) => c.id === chapter.id);

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="reader-back" aria-label="Back to Book Index">${Icons.arrowLeft}</button>
        <div style="min-width:0;">
          <div class="topbar-title">${esc(chapter.numberLabel)}</div>
          <div class="topbar-subtitle">${esc(chapter.title)}</div>
        </div>
      </div>
      <div class="topbar-actions">
        <button type="button" class="icon-btn" id="reader-toggle-search" aria-label="Search inside chapter">${Icons.search}</button>
        <button type="button" class="btn btn-text btn-sm" id="reader-font-dec">A-</button>
        <button type="button" class="btn btn-text btn-sm" id="reader-font-inc">A+</button>
        <button type="button" class="icon-btn" id="reader-index" aria-label="Chapter Index">${Icons.list}</button>
      </div>
    </div>
    <div class="progress-track" style="border-radius:0; height:4px;">
      <div class="progress-fill" style="width:${((chIndex + 1) / CHAPTERS.length) * 100}%"></div>
    </div>

    <div class="container">
      ${showInChapterSearchBar ? `
        <div class="field">
          <label for="reader-search-input">Filter sections in ${esc(chapter.numberLabel)}</label>
          <input id="reader-search-input" class="input" type="search" value="${esc(inChapterSearch)}" placeholder="Keyword..." />
        </div>
      ` : ""}

      <div>
        <div class="row-between">
          <span class="label-sm text-primary">${esc(chapter.numberLabel)} • ${chapter.estimatedMinutes} min read</span>
          ${prog.isCompleted ? badge("Completed", "success") : ""}
        </div>
        <h1 class="headline" style="margin-top:6px;">${esc(chapter.title)}</h1>
        <p class="body-md text-muted" style="margin-top:4px;">${esc(chapter.subtitle)}</p>
      </div>

      <div class="card">
        <div class="title-md">Introduction</div>
        <p style="${bodyStyle}">${esc(chapter.introduction)}</p>
      </div>

      <div class="card">
        <div class="title-md">Learning Objectives</div>
        <div style="display:flex; flex-direction:column; gap:4px; ${bodyStyle}">
          ${chapter.learningObjectives.map((obj) => `<div>• ${esc(obj)}</div>`).join("")}
        </div>
      </div>

      ${sections.map((sec) => {
        const isBm = bookmarkedTitles.has(sec.title);
        return `
          <div class="card">
            <div class="row-between">
              <div class="title-md">${esc(sec.title)}</div>
              <button type="button" class="icon-btn ${isBm ? "text-primary" : "text-muted"}" data-bm-section="${esc(sec.title)}" aria-label="Bookmark section">
                ${isBm ? Icons.bookmarkFilled : Icons.bookmark}
              </button>
            </div>
            <p style="${bodyStyle}">${esc(sec.body)}</p>
          </div>
        `;
      }).join("")}

      <div class="card">
        <div class="title-md">Practical Examples</div>
        <div style="display:flex; flex-direction:column; gap:8px; ${bodyStyle}">
          ${chapter.practicalExamples.map((ex) => `<div>${esc(ex)}</div>`).join("")}
        </div>
      </div>

      <div class="card">
        <div class="title-md">Key Terminology</div>
        <div style="display:flex; flex-direction:column; gap:8px;">
          ${chapter.terminology.map(([term, def]) => `
            <div>
              <div class="title-sm text-primary">${esc(term)}</div>
              <div style="${bodyStyle}">${esc(def)}</div>
            </div>
          `).join("")}
        </div>
      </div>

      <div class="card">
        <div class="row">
          ${badge("Watch Out", "warning")}
          <div class="title-md">Common Mistakes</div>
        </div>
        <div style="display:flex; flex-direction:column; gap:4px; ${bodyStyle}">
          ${chapter.commonMistakes.map((m) => `<div>• ${esc(m)}</div>`).join("")}
        </div>
      </div>

      <div class="card">
        <div class="title-md">Action Checklist</div>
        <div style="display:flex; flex-direction:column; gap:4px;">
          ${chapter.checklist.map((item, idx) => {
            const checked = Boolean((prog.checklistChecked || {})[idx]);
            return `
              <label class="check-row" style="${bodyStyle}">
                <input type="checkbox" data-checklist-idx="${idx}" ${checked ? "checked" : ""} />
                <span>${esc(item)}</span>
              </label>
            `;
          }).join("")}
        </div>
      </div>

      <div class="card">
        <div class="title-md">Key Takeaways</div>
        <div style="display:flex; flex-direction:column; gap:4px; ${bodyStyle}">
          ${chapter.keyTakeaways.map((t) => `<div>✓ ${esc(t)}</div>`).join("")}
        </div>
      </div>

      <div class="card">
        <div class="title-md">Chapter Quick Check</div>
        ${chapter.quiz.map((qq, qIdx) => {
          const picked = answers[qIdx];
          const isCorrect = picked === qq.correctOptionIndex;
          return `
            <div style="margin-top:8px; padding-bottom:8px; border-bottom:1px solid var(--border);">
              <div class="title-sm">${qIdx + 1}. ${esc(qq.question)}</div>
              <div style="margin-top:6px;">
                ${qq.options.map((opt, oIdx) => `
                  <label class="check-row">
                    <input type="radio" name="quiz_q_${chapter.id}_${qIdx}" value="${oIdx}" data-quiz-q="${qIdx}" data-quiz-o="${oIdx}" ${picked === oIdx ? "checked" : ""} />
                    <span class="body-md">${esc(opt)}</span>
                  </label>
                `).join("")}
              </div>
              ${submitted ? `
                <div style="margin-top:6px;">
                  ${badge(isCorrect ? "Correct" : "Review Answer", isCorrect ? "success" : "warning")}
                  <div class="body-sm" style="margin-top:4px;">${esc(qq.explanation)}</div>
                </div>
              ` : ""}
            </div>
          `;
        }).join("")}
        <div class="row" style="gap:10px; margin-top:8px;">
          <button type="button" class="btn btn-outline" style="flex:1;" id="reader-check-quiz">Check Answers</button>
          <button type="button" class="btn btn-primary" style="flex:1;" id="reader-complete-chapter">
            ${Icons.checkCircle}
            <span>${prog.isCompleted ? "Completed" : "Complete"}</span>
          </button>
        </div>
      </div>

      <div class="row" style="gap:12px;">
        <button type="button" class="btn btn-outline" style="flex:1;" id="reader-prev-ch" ${chIndex <= 0 ? "disabled" : ""}>
          ${Icons.arrowLeft}
          <span>Previous</span>
        </button>
        <button type="button" class="btn btn-primary" style="flex:1;" id="reader-next-ch" ${chIndex >= CHAPTERS.length - 1 ? "disabled" : ""}>
          <span>Next Chapter</span>
          ${Icons.arrowRight}
        </button>
      </div>
    </div>
  `;

  container.querySelector("#reader-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#reader-toggle-search")?.addEventListener("click", () => {
    showInChapterSearchBar = !showInChapterSearchBar;
    renderChapterReader(container, chapter.id, nav);
  });
  container.querySelector("#reader-search-input")?.addEventListener("input", (e) => {
    inChapterSearch = e.target.value;
    renderChapterReader(container, chapter.id, nav);
    const inp = container.querySelector("#reader-search-input");
    if (inp) {
      inp.focus();
      inp.setSelectionRange(inp.value.length, inp.value.length);
    }
  });
  container.querySelector("#reader-font-dec")?.addEventListener("click", () => adjustScale(-0.1, container, chapter.id, nav));
  container.querySelector("#reader-font-inc")?.addEventListener("click", () => adjustScale(0.1, container, chapter.id, nav));
  container.querySelector("#reader-index")?.addEventListener("click", () => {
    const curState = getState();
    openModal({
      title: "Chapters",
      bodyHtml: CHAPTERS.map((ch) => {
        const done = curState.chapterProgress[ch.id]?.isCompleted === true;
        return `
          <div class="card card-clickable" data-jump-ch="${ch.id}">
            <div class="row-between">
              <span class="title-sm">${esc(ch.numberLabel)}: ${esc(ch.title)}</span>
              ${done ? badge("Done", "success") : ""}
            </div>
          </div>
        `;
      }).join(""),
      onMount: (root, close) => {
        root.querySelectorAll("[data-jump-ch]").forEach((el) => {
          el.addEventListener("click", () => {
            const id = Number(el.getAttribute("data-jump-ch"));
            close();
            inChapterSearch = "";
            window.scrollTo({ top: 0, behavior: "smooth" });
            nav.openChapter(id, true);
          });
        });
      }
    });
  });

  container.querySelectorAll("[data-bm-section]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const title = btn.getAttribute("data-bm-section");
      setState((prev) => {
        const exists = prev.bookmarks.some((b) => b.chapterId === chapter.id && b.sectionTitle === title);
        const bookmarks = exists
          ? prev.bookmarks.filter((b) => !(b.chapterId === chapter.id && b.sectionTitle === title))
          : [...prev.bookmarks, { id: nextId(prev.bookmarks), chapterId: chapter.id, sectionTitle: title, createdAtMillis: Date.now() }];
        return { ...prev, bookmarks };
      });
      renderChapterReader(container, chapter.id, nav);
    });
  });

  container.querySelectorAll("[data-checklist-idx]").forEach((cb) => {
    cb.addEventListener("change", () => {
      const idx = cb.getAttribute("data-checklist-idx");
      setState((prev) => {
        const cur = prev.chapterProgress[chapter.id] || { isCompleted: false, quizScorePercent: 0, checklistChecked: {} };
        return {
          ...prev,
          chapterProgress: {
            ...prev.chapterProgress,
            [chapter.id]: {
              ...cur,
              checklistChecked: { ...(cur.checklistChecked || {}), [idx]: cb.checked }
            }
          }
        };
      });
    });
  });

  container.querySelectorAll("[data-quiz-q]").forEach((radio) => {
    radio.addEventListener("change", () => {
      const qIdx = Number(radio.getAttribute("data-quiz-q"));
      const oIdx = Number(radio.getAttribute("data-quiz-o"));
      quizAnswersByChapter[chapter.id] = { ...(quizAnswersByChapter[chapter.id] || {}), [qIdx]: oIdx };
    });
  });

  container.querySelector("#reader-check-quiz")?.addEventListener("click", () => {
    quizSubmittedByChapter[chapter.id] = true;
    renderChapterReader(container, chapter.id, nav);
  });

  container.querySelector("#reader-complete-chapter")?.addEventListener("click", () => {
    quizSubmittedByChapter[chapter.id] = true;
    const ans = quizAnswersByChapter[chapter.id] || {};
    const correctCount = chapter.quiz.filter((qq, idx) => ans[idx] === qq.correctOptionIndex).length;
    const pctScore = chapter.quiz.length ? Math.round((correctCount * 100) / chapter.quiz.length) : 100;

    setState((prev) => {
      const cur = prev.chapterProgress[chapter.id] || { checklistChecked: {}, quizScorePercent: 0 };
      return {
        ...prev,
        chapterProgress: {
          ...prev.chapterProgress,
          [chapter.id]: {
            ...cur,
            started: true,
            isCompleted: true,
            quizScorePercent: Math.max(cur.quizScorePercent || 0, pctScore)
          }
        }
      };
    });
    showToast(`${chapter.numberLabel} marked completed (${pctScore}% quiz score).`);
    renderChapterReader(container, chapter.id, nav);
  });

  container.querySelector("#reader-prev-ch")?.addEventListener("click", () => {
    if (chIndex > 0) {
      inChapterSearch = "";
      window.scrollTo({ top: 0, behavior: "smooth" });
      nav.openChapter(CHAPTERS[chIndex - 1].id, true);
    }
  });

  container.querySelector("#reader-next-ch")?.addEventListener("click", () => {
    if (chIndex < CHAPTERS.length - 1) {
      inChapterSearch = "";
      window.scrollTo({ top: 0, behavior: "smooth" });
      nav.openChapter(CHAPTERS[chIndex + 1].id, true);
    }
  });
}

function adjustScale(delta, container, chapterId, nav) {
  setState((prev) => {
    const next = Math.min(1.45, Math.max(0.85, Number(((prev.settings.readerTextScale || 1.0) + delta).toFixed(2))));
    return { ...prev, settings: { ...prev.settings, readerTextScale: next } };
  });
  renderChapterReader(container, chapterId, nav);
}

export function renderGlossary(container, nav) {
  const s = getState();
  const bookmarkedIds = new Set(s.glossaryBookmarks || []);
  const categories = ["All", ...Array.from(new Set(GLOSSARY_TERMS.map((t) => t.category)))];
  const q = glossaryQuery.trim().toLowerCase();

  const filtered = GLOSSARY_TERMS.filter((term) => {
    const matchesBookmark = !showBookmarkedGlossaryOnly || bookmarkedIds.has(term.id);
    const matchesCategory = selectedGlossaryCategory === "All" || term.category === selectedGlossaryCategory;
    const matchesQuery = !q ||
      term.term.toLowerCase().includes(q) ||
      term.simpleDefinition.toLowerCase().includes(q) ||
      term.countryVariations.toLowerCase().includes(q);
    return matchesBookmark && matchesCategory && matchesQuery;
  });

  container.innerHTML = `
    <div class="topbar">
      <div class="topbar-left">
        <button type="button" class="icon-btn" id="glossary-back" aria-label="Back">${Icons.arrowLeft}</button>
        <div class="topbar-title">Insurance Glossary</div>
      </div>
    </div>

    <div class="container">
      <div class="field">
        <label for="glossary-search">Search terms, examples, or country names</label>
        <input id="glossary-search" class="input" type="search" value="${esc(glossaryQuery)}" placeholder="Search deductible, excess, NCB, ACV..." />
      </div>

      <div class="chip-scroll">
        <button type="button" class="chip ${showBookmarkedGlossaryOnly ? "selected" : ""}" id="glossary-bm-filter">
          Bookmarked (${bookmarkedIds.size})
        </button>
        ${categories.map((cat) => `
          <button type="button" class="chip ${selectedGlossaryCategory === cat ? "selected" : ""}" data-glossary-cat="${esc(cat)}">
            ${esc(cat)}
          </button>
        `).join("")}
      </div>

      ${filtered.length === 0 ? emptyState({
        icon: Icons.search,
        title: "No Glossary Terms Match",
        description: "Try clearing your search or category filter."
      }) : filtered.map((item) => {
        const isBm = bookmarkedIds.has(item.id);
        return `
          <div class="card">
            <div class="row-between" style="align-items:flex-start;">
              <div>
                ${badge(item.category, "info")}
                <div class="title-lg" style="margin-top:6px;">${esc(item.term)}</div>
              </div>
              <button type="button" class="icon-btn ${isBm ? "text-primary" : "text-muted"}" data-glossary-bm="${esc(item.id)}" aria-label="Bookmark term">
                ${isBm ? Icons.bookmarkFilled : Icons.bookmark}
              </button>
            </div>
            <div class="body-md">${esc(item.simpleDefinition)}</div>
            <div class="body-sm"><strong>Example:</strong> ${esc(item.example)}</div>
            <div class="body-sm"><strong>Why it matters:</strong> ${esc(item.whyItMatters)}</div>
            <div class="body-sm text-primary"><strong>Country variations:</strong> ${esc(item.countryVariations)}</div>
          </div>
        `;
      }).join("")}
    </div>
  `;

  container.querySelector("#glossary-back")?.addEventListener("click", () => nav.back());
  container.querySelector("#glossary-search")?.addEventListener("input", (e) => {
    glossaryQuery = e.target.value;
    renderGlossary(container, nav);
    const inp = container.querySelector("#glossary-search");
    if (inp) {
      inp.focus();
      inp.setSelectionRange(inp.value.length, inp.value.length);
    }
  });
  container.querySelector("#glossary-bm-filter")?.addEventListener("click", () => {
    showBookmarkedGlossaryOnly = !showBookmarkedGlossaryOnly;
    renderGlossary(container, nav);
  });
  container.querySelectorAll("[data-glossary-cat]").forEach((btn) => {
    btn.addEventListener("click", () => {
      selectedGlossaryCategory = btn.getAttribute("data-glossary-cat");
      renderGlossary(container, nav);
    });
  });
  container.querySelectorAll("[data-glossary-bm]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const id = btn.getAttribute("data-glossary-bm");
      setState((prev) => {
        const cur = prev.glossaryBookmarks || [];
        const next = cur.includes(id) ? cur.filter((x) => x !== id) : [...cur, id];
        return { ...prev, glossaryBookmarks: next };
      });
      renderGlossary(container, nav);
    });
  });
}
