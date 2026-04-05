const CACHE_NAME = "app-cache-v1";

// Install event
self.addEventListener("install", (event) => {
  console.log("Service Worker installing...");
  self.skipWaiting();
});

// Activate event
self.addEventListener("activate", (event) => {
  console.log("Service Worker activated");
});

// Fetch event
self.addEventListener("fetch", (event) => {

  const url = new URL(event.request.url);

  // Ignore backend server
  if (url.hostname !== self.location.hostname) {
    return;
  }

  if (event.request.method !== "GET") {
    return;
  }

  event.respondWith(
    caches.match(event.request).then((cached) => {
      return cached || fetch(event.request);
    })
  );
});