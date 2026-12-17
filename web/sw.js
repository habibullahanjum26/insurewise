const CACHE_NAME = "insurewise-web-v1";
const ASSETS = [
  "./",
  "./index.html",
  "./styles.css",
  "./manifest.webmanifest",
  "./assets/ic_insurewise_fg.jpg",
  "./assets/img_empty_policies.jpg",
  "./assets/img_hero_shield.jpg",
  "./assets/inter.ttf",
  "./src/app.js",
  "./src/data/countries.js",
  "./src/data/chapters.js",
  "./src/data/glossary.js",
  "./src/domain/calculators.js",
  "./src/storage/store.js",
  "./src/utils/icons.js",
  "./src/utils/pdf.js",
  "./src/ui/components.js",
  "./src/ui/onboarding.js",
  "./src/ui/home.js",
  "./src/ui/learn.js",
  "./src/ui/compare.js",
  "./src/ui/tools.js",
  "./src/ui/profile.js"
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS)).then(() => self.skipWaiting())
  );
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    ).then(() => self.clients.claim())
  );
});

self.addEventListener("fetch", (event) => {
  if (event.request.method !== "GET") return;
  event.respondWith(
    caches.match(event.request).then((cached) => {
      if (cached) return cached;
      return fetch(event.request).then((resp) => {
        const clone = resp.clone();
        caches.open(CACHE_NAME).then((cache) => cache.put(event.request, clone));
        return resp;
      }).catch(() => caches.match("./index.html"));
    })
  );
});
