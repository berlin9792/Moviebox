/* ==========================================================================
   MovieFox — Production SPA Controller v2
   - Manual quality selection (no forced autoplay on click)
   - Horizontal quality/dub/subtitle strips
   - Native Android on-device stream resolver + Vercel fallback
   - Automatic IntersectionObserver infinite scroll across all feeds
   ========================================================================== */
(() => {
  "use strict";

  const STORE_KEYS = {
    USER_AID: "dh_user_aid_v1",
    USER_TOKEN: "dh_user_token_v1",
    USER_LANG: "dh_user_lang_v1",
    HOME_FEED: "moviefox_home_feed_v1",
    PREFS: "dh_user_prefs_v1",
    HISTORY: "dh_watch_history_v1",
    WATCHLIST: "dh_watchlist_v1",
    RECENT_SEARCH: "dh_recent_search_v1",
    WEB_DOWNLOADS: "dh_web_downloads_v1",
    WELCOME_ACKNOWLEDGED: "moviefox_welcome_acknowledged_v1",
  };

  const LOCALE_DIRS = {
    en: "ltr", hi: "ltr", ar: "rtl", fr: "ltr", id: "ltr", ur: "rtl", fil: "ltr",
  };
  const HOME_FEED_CACHE_TTL_MS = 15 * 60 * 1000;
  const HOME_FEED_CACHE_MAX_AGE_MS = 7 * 24 * 60 * 60 * 1000;

  const CHANNEL_CATEGORIES = {
    trending: ["All", "Action", "Romance", "Comedy", "Sci-Fi", "Thriller", "Horror", "Animation"],
    movie: ["All", "Action", "Romance", "Comedy", "Horror", "Thriller", "Crime", "Sci-Fi", "Fantasy"],
    tv: ["All", "Romance", "Fantasy", "Comedy", "Sci-Fi", "Horror", "Drama", "Mystery"],
    anime: ["All", "Japan", "United States", "India", "China", "Korea"],
    indian: ["All", "Action", "Romance", "Comedy", "Drama", "Thriller", "Crime"],
    hindi: ["All", "Action", "Drama", "Comedy", "Romance", "Thriller", "Animation"],
  };

  const SUB_PILL_PRESETS = {
    movies: [
      { label: "Cinema", genre: "", country: "", sort: "Hottest" },
      { label: "Top Movies", genre: "", country: "", sort: "Rating" },
      { label: "Bollywood", genre: "", country: "India", sort: "Hottest" },
      { label: "Hollywood", genre: "", country: "United States", sort: "Hottest" },
      { label: "Korean", genre: "", country: "Korea", sort: "Hottest" },
      { label: "Action", genre: "Action", country: "", sort: "Hottest" },
      { label: "New Release", genre: "", country: "", sort: "Latest" },
    ],
    tv: [
      { label: "Top Series", genre: "", country: "", sort: "Hottest" },
      { label: "Anime", genre: "Animation", country: "Japan", sort: "Hottest" },
      { label: "Asian Drama", genre: "Drama", country: "Korea", sort: "Hottest" },
      { label: "Indian Drama", genre: "", country: "India", sort: "Hottest" },
      { label: "Western TV", genre: "", country: "United States", sort: "Hottest" },
      { label: "New Release", genre: "", country: "", sort: "Latest" },
    ],
  };

  const state = {
    isAndroidApp: false,
    startupContentReady: false,
    userAid: "",
    userToken: "",
    lang: "en",
    prefs: {
      defaultQuality: "auto",
      autoPlay: false,          // Default FALSE: show all qualities first, user selects & plays
      autoSubDownload: true,
    },

    activeView: "home",
    viewHistory: ["home"],
    currentChannel: "trending",
    channelPage: 1,
    channelHasMore: true,
    loadingChannelMore: false,
    channelCache: new Map(),

    heroSlides: [],
    heroIndex: 0,
    heroTimer: null,
    heroTouchStartX: 0,

    filterChannel: "movie",
    filterPage: 1,
    filterHasMore: true,
    loadingFilterMore: false,
    filterOptionsLoaded: false,

    searchOpen: false,
    searchKeyword: "",
    searchPage: 1,
    searchHasMore: true,
    loadingSearchMore: false,
    searchSubjectType: 0,
    hotTab: "movies",
    hotKeywords: [],
    hotChartCache: {},
    suggestTimer: null,

    detailRequestId: 0,
    currentItem: null,
    currentDetailData: null,
    currentSeasons: [],
    currentSe: 0,
    currentEp: 0,
    currentOptions: [],
    currentSubtitles: [],
    selectedOptionIndex: 0,
    selectedSubUrl: "",
    currentTrailer: null,
    playingTrailer: false,
    savedResumeSec: 0,

    relatedPage: 1,
    relatedHasMore: true,
    loadingRelatedMore: false,

    reviewsPage: 1,
    reviewsPager: { hasMore: false, nextPage: "" },
    loadingReviewsMore: false,

    dashPlayer: null,
    hlsPlayer: null,
    currentDashStreamId: null,

    dlSheetOpen: false,
    dlBatchMode: false,
    dlSelectedEpisodes: [],
    dlSelectedQualityIdx: 0,
    dlIncludeSub: true,
    dlSelectedSubUrls: new Set(),

    downloadsFilter: "all",
    nativeDownloads: [],

    pendingNativeResolvers: new Map(),
    pendingApiRequests: new Map(),
  };

  const $ = (id) => document.getElementById(id);

  function escapeHtml(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function notifyStartupContentReady() {
    if (state.startupContentReady) return;
    state.startupContentReady = true;
    if (!hasBridge("onStartupContentReady")) return;
    try {
      window.DekhoHatkeBridge.onStartupContentReady();
    } catch (error) {
      console.warn("Unable to notify Android that startup content is ready", error);
    }
  }

  function generateUuid() {
    if (window.crypto && typeof window.crypto.randomUUID === "function") {
      return window.crypto.randomUUID();
    }
    return "xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx".replace(/[xy]/g, (c) => {
      const r = (Math.random() * 16) | 0;
      const v = c === "x" ? r : (r & 0x3) | 0x8;
      return v.toString(16);
    });
  }

  function readStorage(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (_) {
      return fallback;
    }
  }

  function writeStorage(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch (_) {}
  }

  function readHomeFeedCache() {
    const cached = readStorage(STORE_KEYS.HOME_FEED, null);
    if (!cached || cached.lang !== state.lang || !cached.payload) return null;
    const age = Date.now() - Number(cached.savedAt);
    if (!Number.isFinite(age) || age < 0 || age > HOME_FEED_CACHE_MAX_AGE_MS) return null;
    return { payload: cached.payload, fresh: age < HOME_FEED_CACHE_TTL_MS };
  }

  function saveHomeFeedCache(payload) {
    const cached = { lang: state.lang, savedAt: Date.now(), payload };
    const persist = () => writeStorage(STORE_KEYS.HOME_FEED, cached);
    if (typeof window.requestIdleCallback === "function") {
      window.requestIdleCallback(persist, { timeout: 1500 });
    } else {
      window.setTimeout(persist, 0);
    }
  }

  function showFirstRunDialog() {
    if (readStorage(STORE_KEYS.WELCOME_ACKNOWLEDGED, false)) return;
    const overlay = $("welcomeOverlay");
    const okButton = $("welcomeOkBtn");
    if (!overlay || !okButton) return;

    document.body.classList.add("dh-welcome-open");
    overlay.classList.add("open");
    okButton.focus();
    okButton.addEventListener("click", () => {
      writeStorage(STORE_KEYS.WELCOME_ACKNOWLEDGED, true);
      overlay.classList.remove("open");
      document.body.classList.remove("dh-welcome-open");
      if (hasBridge("requestNotificationPermission")) {
        window.DekhoHatkeBridge.requestNotificationPermission();
      }
    }, { once: true });
  }

  function showToast(message, duration = 2600) {
    if (hasBridge("showToast")) {
      try {
        window.DekhoHatkeBridge.showToast(String(message));
        return;
      } catch (_) {}
    }
    const stack = $("toastStack");
    if (!stack) return;
    const el = document.createElement("div");
    el.className = "dh-toast";
    el.textContent = message;
    stack.appendChild(el);
    setTimeout(() => {
      el.style.opacity = "0";
      el.style.transition = "opacity 0.25s ease";
      setTimeout(() => el.remove(), 260);
    }, duration);
  }

  function posterImgAttrs(url, { priority = false } = {}) {
    if (!url) return "";
    const safeUrl = escapeHtml(url);
    const proxyFallback = `/api/img?url=${encodeURIComponent(url)}`;
    const priorityAttrs = priority ? 'loading="eager" fetchpriority="high"' : 'loading="lazy"';
    return `src="${safeUrl}" referrerpolicy="no-referrer" decoding="async" ${priorityAttrs} onerror="if(!this.dataset.fb){this.dataset.fb='1';this.src='${escapeHtml(proxyFallback)}';}"`;
  }

  function normalizeOption(opt) {
    if (!opt || typeof opt !== "object") return null;
    const url = String(opt.direct_url || opt.directUrl || opt.url || opt.web_url || "").trim();
    if (!url) return null;
    const height = opt.height != null && opt.height !== "" ? Number(opt.height) : null;
    const sizeBytes = Number(opt.size_bytes || opt.sizeBytes || 0);
    const streamId = String(opt.stream_id || opt.streamId || generateUuid().slice(0, 10));
    const type = String(opt.type || "MP4").toUpperCase();
    const codec = String(opt.codec || type.toLowerCase());
    return {
      ...opt,
      type,
      stream_id: streamId,
      streamId,
      height,
      codec,
      size_bytes: sizeBytes,
      sizeBytes,
      url,
      direct_url: url,
      directUrl: url,
      web_url: opt.web_url || url,
      headers: opt.headers || {},
      label: opt.label || (height ? `${height}p ${type}` : `Auto ${type}`),
    };
  }

  /* -------------------- ANDROID NATIVE BRIDGE -------------------- */
  function hasBridge(methodName) {
    return (
      typeof window.DekhoHatkeBridge === "object" &&
      window.DekhoHatkeBridge !== null &&
      typeof window.DekhoHatkeBridge[methodName] === "function"
    );
  }

  function detectAndroidBridge() {
    const params = new URLSearchParams(window.location.search);
    const hasObj = typeof window.DekhoHatkeBridge === "object" && window.DekhoHatkeBridge !== null;
    state.isAndroidApp = hasObj || params.get("app") === "android";
    if (state.isAndroidApp) {
      document.body.classList.add("is-android-app");
      if (params.get("nativeNav") === "1") {
        document.body.classList.add("hide-web-bottom-nav");
      }
      if (params.get("hideWebToolbar") === "1") {
        document.body.classList.add("hide-web-toolbar");
      }
      syncNativeDownloads();
    }
  }

  function notifyNativeState() {
    if (!hasBridge("onPageStateChanged")) return;
    try {
      const canGoBack =
        state.dlSheetOpen ||
        state.searchOpen ||
        $("actorModal").classList.contains("open") ||
        $("urlModal").classList.contains("open") ||
        state.activeView !== "home";
      window.DekhoHatkeBridge.onPageStateChanged(
        JSON.stringify({
          activeView: state.activeView,
          canGoBack,
          title: state.currentItem ? state.currentItem.title : "MovieFox",
        })
      );
    } catch (_) {}
  }

  function syncNativeDownloads(renderOnChange = false) {
    if (!hasBridge("getDownloadsJson")) return;
    try {
      const raw = window.DekhoHatkeBridge.getDownloadsJson();
      if (raw) {
        const parsed = JSON.parse(raw);
        if (Array.isArray(parsed)) {
          const changed = JSON.stringify(parsed) !== JSON.stringify(state.nativeDownloads);
          state.nativeDownloads = parsed;
          updateDownloadBadge();
          if (changed && renderOnChange && state.activeView === "downloads") {
            renderDownloadsView(false);
          }
        }
      }
    } catch (_) {}
  }

  /**
   * Resolves streams directly from the user's Android device IP (identical to local Termux!)
   * so CDN URLs match the phone's IP and bypass Vercel datacenter blocks.
   */
  function resolveStreamsViaAndroid(subjectId, detailPath, se, ep) {
    if (!hasBridge("fetchStreamsNative")) return Promise.resolve(null);
    return new Promise((resolve) => {
      const callId = generateUuid().slice(0, 12);
      const timer = setTimeout(() => {
        state.pendingNativeResolvers.delete(callId);
        resolve(null);
      }, 4500);
      state.pendingNativeResolvers.set(callId, (res) => {
        clearTimeout(timer);
        resolve(res);
      });
      try {
        window.DekhoHatkeBridge.fetchStreamsNative(
          JSON.stringify({
            callId,
            subjectId: String(subjectId),
            detailPath: String(detailPath || ""),
            se: Number(se || 0),
            ep: Number(ep || 0),
            lang: state.lang,
            userAid: state.userAid,
            userToken: state.userToken,
          })
        );
      } catch (_) {
        clearTimeout(timer);
        state.pendingNativeResolvers.delete(callId);
        resolve(null);
      }
    });
  }

  function apiRequestViaAndroid(url, options, timeoutMs) {
    return new Promise((resolve, reject) => {
      const callId = generateUuid().slice(0, 12);
      const timer = setTimeout(() => {
        state.pendingApiRequests.delete(callId);
        reject(new Error("Request timed out"));
      }, timeoutMs);

      state.pendingApiRequests.set(callId, {
        resolve: (response) => {
          clearTimeout(timer);
          resolve(response);
        },
        reject: (error) => {
          clearTimeout(timer);
          reject(error);
        },
      });

      try {
        window.DekhoHatkeBridge.apiRequest(
          JSON.stringify({
            callId,
            url,
            method: options.method || "GET",
            headers: options.headers || {},
            body: options.body || "",
          })
        );
      } catch (error) {
        clearTimeout(timer);
        state.pendingApiRequests.delete(callId);
        reject(error);
      }
    });
  }

  /* -------------------- RESILIENT PER-USER API CLIENT -------------------- */
  async function apiFetch(url, options = {}, timeoutMs = 15000, retries = 1) {
    const headers = {
      Accept: "application/json",
      "X-User-Lang": state.lang,
      "X-User-Aid": state.userAid,
      ...(options.headers || {}),
    };
    if (state.userToken) headers["X-User-Token"] = state.userToken;

    let lastError = null;
    for (let attempt = 0; attempt <= retries; attempt++) {
      let timer = null;
      try {
        if (hasBridge("apiRequest")) {
          const response = await apiRequestViaAndroid(url, { ...options, headers }, timeoutMs);
          if (response.token && response.token !== state.userToken) {
            state.userToken = response.token;
            try { localStorage.setItem(STORE_KEYS.USER_TOKEN, response.token); } catch (_) {}
          }
          let data = {};
          try {
            data = response.body ? JSON.parse(response.body) : {};
          } catch (_) {
            throw new Error("Invalid JSON response");
          }
          if (response.status < 200 || response.status >= 300) {
            throw new Error(data.error || `HTTP ${response.status}`);
          }
          return data;
        }

        const controller = new AbortController();
        timer = setTimeout(() => controller.abort(), timeoutMs);
        const res = await fetch(url, { ...options, headers, signal: controller.signal });
        clearTimeout(timer);

        const nextToken = res.headers.get("X-User-Token");
        if (nextToken && nextToken !== state.userToken) {
          state.userToken = nextToken;
          try { localStorage.setItem(STORE_KEYS.USER_TOKEN, nextToken); } catch (_) {}
        }

        const data = await res.json().catch(() => ({}));
        if (!res.ok) throw new Error(data.error || `HTTP ${res.status}`);
        return data;
      } catch (err) {
        if (timer) clearTimeout(timer);
        lastError = err && err.name === "AbortError" ? new Error("Request timed out") : err;
        if (attempt < retries) await new Promise((r) => setTimeout(r, 350 * (attempt + 1)));
      }
    }
    throw lastError || new Error("Network error");
  }

  /* -------------------- INFINITE SCROLL ENGINE -------------------- */
  function setupInfiniteScroll() {
    if (typeof IntersectionObserver !== "function") return;
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (!entry.isIntersecting) return;
          const id = entry.target.id;
          if (id === "homeLoadMoreWrap" && state.activeView === "home") {
            loadMoreChannel();
          } else if (id === "filterLoadMoreWrap" && state.activeView === "filter") {
            applyFilters(null, true);
          } else if (id === "searchLoadMoreWrap" && state.searchOpen) {
            executeSearch(null, true);
          } else if (id === "moreRelatedBtn" && state.activeView === "detail") {
            loadMoreRelated();
          } else if (id === "moreReviewsBtn" && state.activeView === "detail") {
            loadMoreReviews();
          }
        });
      },
      { root: null, rootMargin: "360px 0px", threshold: 0.01 }
    );

    [
      "homeLoadMoreWrap",
      "filterLoadMoreWrap",
      "searchLoadMoreWrap",
      "moreRelatedBtn",
      "moreReviewsBtn",
    ].forEach((id) => {
      const el = $(id);
      if (el) observer.observe(el);
    });
  }

  /* -------------------- PER-USER INITIALIZATION -------------------- */
  function initUserIdentity() {
    let aid = "";
    try { aid = localStorage.getItem(STORE_KEYS.USER_AID) || ""; } catch (_) {}
    if (!aid) {
      aid = generateUuid();
      try { localStorage.setItem(STORE_KEYS.USER_AID, aid); } catch (_) {}
    }
    state.userAid = aid;

    try { state.userToken = localStorage.getItem(STORE_KEYS.USER_TOKEN) || ""; } catch (_) {}

    let savedLang = "en";
    try { savedLang = localStorage.getItem(STORE_KEYS.USER_LANG) || "en"; } catch (_) {}
    applyLocaleUI(savedLang);

    const savedPrefs = readStorage(STORE_KEYS.PREFS, {});
    state.prefs = { ...state.prefs, ...savedPrefs, autoPlay: false };
    if ($("prefDefaultQuality")) $("prefDefaultQuality").value = state.prefs.defaultQuality;
    if ($("prefAutoPlay")) $("prefAutoPlay").checked = Boolean(state.prefs.autoPlay);
    if ($("prefAutoSub")) $("prefAutoSub").checked = Boolean(state.prefs.autoSubDownload);
    if ($("userSessionIdLabel")) {
      $("userSessionIdLabel").textContent = `Private ID: ${aid.slice(0, 8)}… • Saved locally per device`;
    }
  }

  function applyLocaleUI(lang) {
    const safeLang = LOCALE_DIRS[lang] ? lang : "en";
    state.lang = safeLang;
    document.documentElement.lang = safeLang;
    document.documentElement.dir = LOCALE_DIRS[safeLang];
    if ($("localeSelect")) $("localeSelect").value = safeLang;
    if ($("meLocaleSelect")) $("meLocaleSelect").value = safeLang;
  }

  /* -------------------- NAVIGATION -------------------- */
  function setActiveView(viewName, pushHistory = true) {
    const viewMap = {
      home: "viewHome",
      filter: "viewFilter",
      detail: "viewDetail",
      downloads: "viewDownloads",
      me: "viewMe",
    };
    const targetId = viewMap[viewName] || "viewHome";

    if (state.activeView === "detail" && viewName !== "detail") {
      saveWatchProgress();
      resetWebPlayers();
    }

    document.querySelectorAll(".dh-view").forEach((el) => {
      el.classList.toggle("active", el.id === targetId);
    });

    $("topHeader").classList.toggle("hidden", viewName !== "home");
    document.querySelectorAll(".dh-bnav-item").forEach((btn) => {
      const isActive = btn.dataset.nav === viewName;
      btn.classList.toggle("active", isActive);
      if (isActive) btn.setAttribute("aria-current", "page");
      else btn.removeAttribute("aria-current");
    });
    if (window.MovieFoxGlassNav) window.MovieFoxGlassNav.setActive(viewName);

    if (pushHistory && state.activeView !== viewName) {
      state.viewHistory.push(viewName);
      if (state.viewHistory.length > 15) state.viewHistory.shift();
    }
    state.activeView = viewName;

    if (viewName === "home") {
      renderContinueWatching();
      startCarouselTimer();
    } else {
      stopCarouselTimer();
    }

    if (viewName === "me") renderMeLibrary();
    if (viewName === "downloads") renderDownloadsView();

    window.scrollTo({ top: 0, behavior: "instant" });
    notifyNativeState();
  }

  function initLiquidDock() {
    const dock = $("bottomNav");
    const base = dock && dock.querySelector(".lg-dock-base");
    const bubble = dock && dock.querySelector(".lg-dock-bubble");
    const track = dock && dock.querySelector(".lg-dock-lens-track");
    if (!dock || !base || !bubble || !track) return;

    const tabs = Array.from(base.querySelectorAll(".lg-dock-tab"));
    if (!tabs.length) return;
    const lensItems = tabs.map((tab) => {
      const item = document.createElement("div");
      item.className = "lg-dock-lens-item";
      Array.from(tab.children).forEach((child) => item.appendChild(child.cloneNode(true)));
      item.style.width = `${tab.offsetWidth}px`;
      track.appendChild(item);
      return item;
    });
    const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    let activeIndex = Math.max(0, tabs.findIndex((tab) => tab.classList.contains("active")));
    let x = tabs[activeIndex].offsetLeft + 5;
    let targetX = x;
    let bubbleWidth = tabs[activeIndex].offsetWidth;
    let velocity = 0;
    let frameId = 0;
    let lastFrameTime = 0;
    let pointerId = null;
    let pointerStartX = 0;
    let pointerStartTargetX = 0;
    let isDragging = false;
    let suppressPointerClick = false;
    let activeHeight = base.clientHeight - 10;

    function renderPosition() {
      const stretch = Math.min(Math.abs(velocity) * 0.00038, 0.28);
      const scaleX = 1 + stretch;
      const scaleY = 1 / Math.sqrt(scaleX);
      const drawnWidth = bubbleWidth * scaleX;
      const drawnHeight = activeHeight * scaleY;
      const bubbleX = x - (drawnWidth - bubbleWidth) / 2;
      const bubbleY = (activeHeight - drawnHeight) / 2;

      bubble.style.transform =
        `translate3d(${bubbleX.toFixed(2)}px, ${bubbleY.toFixed(2)}px, 0) ` +
        `scale(${scaleX.toFixed(3)}, ${scaleY.toFixed(3)})`;
      track.style.transformOrigin = `${(bubbleX + drawnWidth / 2).toFixed(2)}px center`;
      track.style.transform = `translate3d(${(5 - bubbleX).toFixed(2)}px, 0, 0) scale(1.115)`;
    }

    function animateFrame(now) {
      frameId = 0;
      const delta = Math.min((now - lastFrameTime) / 1000, 0.05);
      lastFrameTime = now;
      const acceleration = (targetX - x) * 340 - velocity * 26;
      velocity += acceleration * delta;
      x += velocity * delta;
      renderPosition();

      if (Math.abs(targetX - x) > 0.1 || Math.abs(velocity) > 0.2) {
        frameId = window.requestAnimationFrame(animateFrame);
      } else {
        x = targetX;
        velocity = 0;
        renderPosition();
      }
    }

    function selectTab(index, animate = true) {
      if (index < 0 || index >= tabs.length) return;
      activeIndex = index;
      tabs.forEach((tab, tabIndex) => {
        if (tabIndex === activeIndex) tab.setAttribute("aria-current", "page");
        else tab.removeAttribute("aria-current");
      });
      targetX = tabs[index].offsetLeft + 5;

      if (reduceMotion || !animate) {
        if (frameId) window.cancelAnimationFrame(frameId);
        frameId = 0;
        x = targetX;
        velocity = 0;
        renderPosition();
        return;
      }

      if (!frameId) {
        lastFrameTime = performance.now();
        frameId = window.requestAnimationFrame(animateFrame);
      }
    }

    track.style.width = `${base.scrollWidth}px`;
    bubble.style.width = `${bubbleWidth}px`;
    dock.addEventListener("pointerdown", (event) => {
      if (!event.isPrimary || (event.pointerType === "mouse" && event.button !== 0)) return;
      pointerId = event.pointerId;
      pointerStartX = event.clientX;
      pointerStartTargetX = targetX;
      isDragging = false;
    });
    dock.addEventListener("click", (event) => {
      if (!suppressPointerClick) return;
      event.preventDefault();
      event.stopImmediatePropagation();
    }, true);
    dock.addEventListener("pointermove", (event) => {
      if (event.pointerId !== pointerId) return;
      const distance = event.clientX - pointerStartX;
      if (!isDragging && Math.abs(distance) < 5) return;
      if (!isDragging) {
        isDragging = true;
        if (dock.setPointerCapture) dock.setPointerCapture(event.pointerId);
        dock.classList.add("is-dragging");
      }
      event.preventDefault();
      targetX = Math.max(
        5,
        Math.min(base.clientWidth - bubbleWidth + 5, pointerStartTargetX + distance)
      );
      if (!frameId) {
        lastFrameTime = performance.now();
        frameId = window.requestAnimationFrame(animateFrame);
      }
    });
    dock.addEventListener("pointerup", (event) => {
      if (event.pointerId !== pointerId) return;
      const didDrag = isDragging;
      pointerId = null;
      isDragging = false;
      dock.classList.remove("is-dragging");
      if (!didDrag) return;

      const center = targetX + bubbleWidth / 2;
      const nearestIndex = tabs.reduce((nearest, tab, index) => {
        const tabCenter = tab.offsetLeft + 5 + tab.offsetWidth / 2;
        const nearestCenter = tabs[nearest].offsetLeft + 5 + tabs[nearest].offsetWidth / 2;
        return Math.abs(tabCenter - center) < Math.abs(nearestCenter - center)
          ? index
          : nearest;
      }, 0);
      selectTab(nearestIndex);
      suppressPointerClick = true;
      window.setTimeout(() => {
        suppressPointerClick = false;
        tabs[nearestIndex].click();
      }, 0);
    });
    dock.addEventListener("pointercancel", () => {
      pointerId = null;
      isDragging = false;
      dock.classList.remove("is-dragging");
      selectTab(activeIndex);
    });
    window.MovieFoxGlassNav = {
      setActive(viewName) {
        const index = tabs.findIndex((tab) => tab.dataset.nav === viewName);
        if (index >= 0) selectTab(index);
      },
    };

    if (typeof ResizeObserver !== "undefined") {
      new ResizeObserver(() => {
        track.style.width = `${base.scrollWidth}px`;
        bubbleWidth = tabs[activeIndex].offsetWidth;
        activeHeight = base.clientHeight - 10;
        bubble.style.width = `${bubbleWidth}px`;
        lensItems.forEach((item, index) => {
          item.style.width = `${tabs[index].offsetWidth}px`;
        });
        selectTab(activeIndex, false);
      }).observe(base);
    } else {
      window.addEventListener("resize", () => {
        track.style.width = `${base.scrollWidth}px`;
        bubbleWidth = tabs[activeIndex].offsetWidth;
        activeHeight = base.clientHeight - 10;
        bubble.style.width = `${bubbleWidth}px`;
        lensItems.forEach((item, index) => {
          item.style.width = `${tabs[index].offsetWidth}px`;
        });
        selectTab(activeIndex, false);
      });
    }
    selectTab(activeIndex, false);
    document.body.classList.add("liquid-dock-ready");
    document.body.classList.add("no-webgl");
  }

  /* -------------------- HERO BANNER CAROUSEL -------------------- */
  function renderHeroCarousel(slides, isShortTv = false) {
    stopCarouselTimer();
    const wrap = $("heroCarouselWrap");
    const backdropTrack = $("heroBackdropTrack");
    const miniTrack = $("heroMiniTrack");
    const dotsEl = $("heroDots");

    state.heroSlides = (slides || []).slice(0, 8);
    state.heroIndex = 0;

    if (!state.heroSlides.length) {
      wrap.classList.add("hidden");
      return;
    }

    wrap.classList.remove("hidden");
    wrap.classList.toggle("is-shorttv", isShortTv);

    if (isShortTv) {
      miniTrack.innerHTML = "";
      dotsEl.innerHTML = "";
      backdropTrack.innerHTML = state.heroSlides
        .map(
          (item, idx) => `
          <div class="dh-short-hero-card" data-hidx="${idx}">
            <img ${posterImgAttrs(item.coverUrl, { priority: idx === 0 })} alt="${escapeHtml(item.title)}">
            <div class="dh-short-play" aria-hidden="true">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>
            </div>
          </div>`
        )
        .join("");
      backdropTrack.querySelectorAll(".dh-short-hero-card").forEach((card) => {
        card.onclick = () => openItem(state.heroSlides[Number(card.dataset.hidx)]);
      });
      return;
    }

    backdropTrack.innerHTML = state.heroSlides
      .map((item, idx) => {
        const typeLabel = item.subjectType === 2 ? "TV Series" : "Movie";
        return `
          <div class="dh-hero-slide ${idx === 0 ? "active" : ""}" data-hidx="${idx}">
            <img ${posterImgAttrs(item.backdropUrl || item.coverUrl, { priority: idx === 0 })} alt="${escapeHtml(item.title)}">
            <div class="dh-hero-slide-caption">
              <div class="dh-hero-tag-row">
                <span class="dh-hero-pill">${escapeHtml(typeLabel)}</span>
                ${item.corner ? `<span class="dh-hero-pill">${escapeHtml(item.corner)}</span>` : ""}
                ${item.rating ? `<span class="dh-hero-pill">★ ${escapeHtml(item.rating)}</span>` : ""}
              </div>
              <h2 class="dh-hero-big-title">${escapeHtml(item.title)}</h2>
            </div>
          </div>`;
      })
      .join("");

    miniTrack.innerHTML = state.heroSlides
      .map((item, idx) => {
        const year = item.releaseDate ? String(item.releaseDate).slice(0, 4) : "";
        const genre = (item.genre || "").split(",").slice(0, 2).join(" | ");
        const meta = [year, genre || (item.subjectType === 2 ? "Series" : "Movie")].filter(Boolean).join(" | ");
        return `
          <div class="dh-hero-mini-card ${idx === 0 ? "active" : ""}" data-hidx="${idx}">
            <img class="dh-hero-mini-poster" ${posterImgAttrs(item.coverUrl, { priority: idx === 0 })} alt="">
            <div class="dh-hero-mini-info">
              <div class="dh-hero-mini-title">${escapeHtml(item.title)}</div>
              <div class="dh-hero-mini-meta">${escapeHtml(meta)}</div>
            </div>
            <span class="dh-hero-mini-play" aria-label="Open">
              <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>
            </span>
          </div>`;
      })
      .join("");

    dotsEl.innerHTML = state.heroSlides
      .map(
        (_, idx) =>
          `<button type="button" class="dh-hero-dot ${idx === 0 ? "active" : ""}" data-hidx="${idx}" aria-label="Slide ${idx + 1}"></button>`
      )
      .join("");

    backdropTrack.querySelectorAll(".dh-hero-slide").forEach((slide) => {
      slide.onclick = () => openItem(state.heroSlides[Number(slide.dataset.hidx)]);
    });

    miniTrack.querySelectorAll(".dh-hero-mini-card").forEach((card) => {
      card.onclick = () => {
        const idx = Number(card.dataset.hidx);
        if (idx === state.heroIndex) openItem(state.heroSlides[idx]);
        else goToCarouselSlide(idx);
      };
    });

    dotsEl.querySelectorAll(".dh-hero-dot").forEach((dot) => {
      dot.onclick = () => goToCarouselSlide(Number(dot.dataset.hidx));
    });

    if (state.heroSlides[0] && $("toolbarSearchPlaceholder")) {
      $("toolbarSearchPlaceholder").textContent = state.heroSlides[0].title;
    }

    backdropTrack.ontouchstart = (e) => {
      state.heroTouchStartX = e.touches[0].clientX;
      stopCarouselTimer();
    };
    backdropTrack.ontouchend = (e) => {
      const dx = e.changedTouches[0].clientX - state.heroTouchStartX;
      if (Math.abs(dx) > 42) stepCarousel(dx < 0 ? 1 : -1);
      startCarouselTimer();
    };

    startCarouselTimer();
  }

  function goToCarouselSlide(idx) {
    if (!state.heroSlides.length) return;
    const total = state.heroSlides.length;
    state.heroIndex = ((idx % total) + total) % total;

    $("heroBackdropTrack").querySelectorAll(".dh-hero-slide").forEach((el, i) => {
      el.classList.toggle("active", i === state.heroIndex);
    });

    const miniCards = $("heroMiniTrack").querySelectorAll(".dh-hero-mini-card");
    miniCards.forEach((el, i) => el.classList.toggle("active", i === state.heroIndex));
    if (miniCards[state.heroIndex]) {
      const miniTrack = $("heroMiniTrack");
      const trackLeft = miniTrack.getBoundingClientRect().left;
      const cardLeft = miniCards[state.heroIndex].getBoundingClientRect().left;
      miniTrack.scrollTo({
        left: miniTrack.scrollLeft + cardLeft - trackLeft,
        behavior: "smooth",
      });
    }

    $("heroDots").querySelectorAll(".dh-hero-dot").forEach((el, i) => {
      el.classList.toggle("active", i === state.heroIndex);
    });

    if (state.heroSlides[state.heroIndex] && $("toolbarSearchPlaceholder")) {
      $("toolbarSearchPlaceholder").textContent = state.heroSlides[state.heroIndex].title;
    }
  }

  function stepCarousel(delta) { goToCarouselSlide(state.heroIndex + delta); }

  function startCarouselTimer() {
    stopCarouselTimer();
    if (state.heroSlides.length <= 1 || state.activeView !== "home") return;
    state.heroTimer = setInterval(() => {
      if (!document.hidden && state.activeView === "home") stepCarousel(1);
    }, 5200);
  }

  function stopCarouselTimer() {
    if (state.heroTimer) {
      clearInterval(state.heroTimer);
      state.heroTimer = null;
    }
  }

  /* -------------------- POSTER CARDS & SECTIONS -------------------- */
  function createPosterCard(item, opts = {}) {
    const card = document.createElement("div");
    card.className = "dh-card";
    card.onclick = () => {
      closeActorModal();
      closeSearchOverlay();
      openItem(item, item.lastSe || null, item.lastEp || null);
    };

    const year = item.releaseDate ? String(item.releaseDate).slice(0, 4) : "";
    const genres = (item.genre || "").split(",").slice(0, 2).join(", ");
    const subText = opts.showFullMeta
      ? [genres, item.countryName || year].filter(Boolean).join(" • ")
      : [year, genres].filter(Boolean).join(" • ");

    let pct = 0;
    if (item.currentTime && item.duration && item.duration > 30) {
      pct = Math.min(100, Math.round((item.currentTime / item.duration) * 100));
    }

    const epTag = item.lastSe > 0 ? `S${item.lastSe}E${item.lastEp}` : "";
    const langBadge = item.corner || (item.subjectType === 2 ? "TV" : "");

    card.innerHTML = `
      <div class="dh-poster-box">
        ${item.coverUrl ? `<img class="dh-poster-img" ${posterImgAttrs(item.coverUrl, { priority: opts.priorityPoster })} alt="${escapeHtml(item.title)}">` : ""}
        ${epTag ? `<span class="dh-badge-type">${escapeHtml(epTag)}</span>` : ""}
        ${langBadge ? `<span class="dh-badge-lang">${escapeHtml(langBadge)}</span>` : ""}
        ${opts.rankNum ? `<span class="dh-rank-watermark">${opts.rankNum}</span>` : item.rating ? `<span class="dh-badge-rating">${escapeHtml(item.rating)}</span>` : ""}
        ${pct > 0 ? `<div class="dh-card-progress"><div class="dh-card-progress-fill" style="width:${pct}%"></div></div>` : ""}
      </div>
      <div class="dh-card-body">
        <div class="dh-card-title">${escapeHtml(item.title || "Untitled")}</div>
        ${subText ? `<div class="dh-card-sub">${escapeHtml(subText)}</div>` : ""}
      </div>
    `;
    return card;
  }

  function renderVisualCategories(channel) {
    const list = CHANNEL_CATEGORIES[channel];
    const sec = $("visualCategoriesSection");
    const row = $("visualCategoriesRow");
    if (!list || !list.length) {
      sec.classList.add("hidden");
      return;
    }
    sec.classList.remove("hidden");
    row.innerHTML = "";
    list.forEach((cat, i) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "dh-cat-tile" + (i === 0 ? " active" : "");
      btn.textContent = cat;
      btn.onclick = () => {
        if (cat === "All") {
          openFilterView(channel === "trending" ? "movie" : channel);
          return;
        }
        const isCountry = ["Japan", "United States", "India", "China", "Korea"].includes(cat);
        openFilterView(channel === "trending" ? "movie" : channel, isCountry ? "" : cat, isCountry ? cat : "");
      };
      row.appendChild(btn);
    });
  }

  function renderContinueWatching() {
    const hist = readStorage(STORE_KEYS.HISTORY, []);
    const sec = $("continueWatchingSection");
    const row = $("continueWatchingRow");
    if (!hist.length || state.currentChannel !== "trending") {
      sec.classList.add("hidden");
      return;
    }
    sec.classList.remove("hidden");
    row.innerHTML = "";
    hist.slice(0, 12).forEach((item) => row.appendChild(createPosterCard(item)));
  }

  function buildCatalogSection(sec, secIdx) {
    const wrapper = document.createElement("section");
    wrapper.className = "dh-section";

    const head = document.createElement("div");
    head.className = "dh-section-head";
    head.innerHTML = `
      <h2 class="dh-section-title">${escapeHtml(sec.title)}</h2>
      <button type="button" class="dh-see-all">All &gt;</button>
    `;
    head.querySelector(".dh-see-all").onclick = () => {
      openFilterView(/series|tv|drama/i.test(sec.title) ? "tv" : "movie");
    };
    wrapper.appendChild(head);

    let presetKey = null;
    if (secIdx === 0 && /movie|cinema|trending/i.test(sec.title)) presetKey = "movies";
    if (secIdx === 1 && /tv|series|drama/i.test(sec.title)) presetKey = "tv";

    const row = document.createElement("div");
    row.className = "dh-hscroll-row";

    if (presetKey && SUB_PILL_PRESETS[presetKey]) {
      const pillsWrap = document.createElement("div");
      pillsWrap.className = "dh-sub-pills";
      SUB_PILL_PRESETS[presetKey].forEach((preset, pIdx) => {
        const pill = document.createElement("button");
        pill.type = "button";
        pill.className = "dh-sub-pill" + (pIdx === 0 ? " active" : "");
        pill.textContent = preset.label;
        pill.onclick = async () => {
          pillsWrap.querySelectorAll(".dh-sub-pill").forEach((b) => b.classList.remove("active"));
          pill.classList.add("active");
          if (pIdx === 0) {
            row.innerHTML = "";
            sec.items.forEach((it, idx) =>
              row.appendChild(createPosterCard(it, { rankNum: idx < 10 ? idx + 1 : null }))
            );
            return;
          }
          row.innerHTML = '<div class="dh-skel-card"></div><div class="dh-skel-card"></div><div class="dh-skel-card"></div>';
          try {
            const qs = new URLSearchParams({
              channel: presetKey === "tv" ? "tv" : "movie",
              genre: preset.genre,
              country: preset.country,
              sort: preset.sort,
              page: 1,
              perPage: 16,
            });
            const data = await apiFetch(`/api/browse?${qs.toString()}`);
            row.innerHTML = "";
            (data.items || []).forEach((it, idx) =>
              row.appendChild(createPosterCard(it, { rankNum: idx < 10 ? idx + 1 : null }))
            );
            if (!row.children.length) row.innerHTML = '<div class="dh-center-msg">No titles found.</div>';
          } catch (_) {
            row.innerHTML = '<div class="dh-center-msg">Failed to load category.</div>';
          }
        };
        pillsWrap.appendChild(pill);
      });
      wrapper.appendChild(pillsWrap);
    }

    const showRank = secIdx < 2 || /top|trending|rank/i.test(sec.title);
    sec.items.forEach((item, idx) => {
      row.appendChild(createPosterCard(item, {
        rankNum: showRank && idx < 10 ? idx + 1 : null,
        priorityPoster: secIdx === 0 && idx < 4,
      }));
    });
    wrapper.appendChild(row);
    return wrapper;
  }

  /* -------------------- CHANNELS & AUTOMATIC INFINITE SCROLL -------------------- */
  async function switchChannel(channel, forceRefresh = false) {
    state.currentChannel = channel;
    state.channelPage = channel === "trending" ? 0 : 1;
    state.channelHasMore = true;
    state.loadingChannelMore = false;

    document.querySelectorAll(".dh-channel-tab").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.channel === channel);
    });

    if (state.activeView !== "home") setActiveView("home");

    renderVisualCategories(channel);
    renderContinueWatching();
    $("homeLoadMoreWrap").classList.add("hidden");

    const cacheKey = `${state.lang}:${channel}`;
    const memoryPayload = state.channelCache.get(cacheKey);
    const persistentHomeCache = !memoryPayload && channel === "trending"
      ? readHomeFeedCache()
      : null;
    const cachedPayload = memoryPayload || persistentHomeCache?.payload;
    if (!forceRefresh && cachedPayload) {
      state.channelCache.set(cacheKey, cachedPayload);
      renderChannelPayload(channel, cachedPayload);
      notifyStartupContentReady();
      if (memoryPayload || persistentHomeCache?.fresh) return;
    }

    const container = $("homeSectionsContainer");
    if (!cachedPayload || forceRefresh) {
      container.innerHTML = `
        <div class="dh-section">
          <div class="dh-skel-title"></div>
          <div class="dh-hscroll-row">
            <div class="dh-skel-card"></div><div class="dh-skel-card"></div>
            <div class="dh-skel-card"></div><div class="dh-skel-card"></div>
            <div class="dh-skel-card"></div><div class="dh-skel-card"></div>
          </div>
        </div>`;
    }

    try {
      let payload;
      if (channel === "trending") {
        payload = await apiFetch("/api/home");
      } else if (channel === "ranking") {
        const d = await apiFetch("/api/ranking?page=1&perPage=24");
        payload = { banners: (d.items || []).slice(0, 6), sections: [], gridItems: d.items || [] };
      } else {
        const d = await apiFetch(`/api/browse?channel=${encodeURIComponent(channel)}&page=1&perPage=24`);
        const items = d.items || [];
        payload = { banners: items.slice(0, 6), sections: [], gridItems: items };
      }

      state.channelCache.set(cacheKey, payload);
      renderChannelPayload(channel, payload);
      if (channel === "trending") {
        saveHomeFeedCache(payload);
      }
    } catch (err) {
      if (!cachedPayload || forceRefresh) {
        container.innerHTML = `<div class="dh-center-msg">Could not load ${escapeHtml(channel)}: ${escapeHtml(err.message)}<br><br><button class="dh-btn dh-btn-surface" onclick="DekhoApp.switchChannel('${escapeHtml(channel)}', true)">Retry</button></div>`;
      }
    } finally {
      notifyStartupContentReady();
    }
  }

  function renderChannelPayload(channel, payload) {
    const container = $("homeSectionsContainer");
    container.innerHTML = "";

    const banners =
      payload.banners && payload.banners.length
        ? payload.banners
        : payload.sections && payload.sections[0]
          ? payload.sections[0].items.slice(0, 6)
          : (payload.gridItems || []).slice(0, 6);

    renderHeroCarousel(banners, channel === "shorttv");

    if (payload.sections && payload.sections.length) {
      payload.sections.forEach((sec, idx) => {
        if (sec.items && sec.items.length) container.appendChild(buildCatalogSection(sec, idx));
      });

      // Add infinite-scroll Discover More grid right below home rows
      const moreSec = document.createElement("section");
      moreSec.className = "dh-section";
      moreSec.innerHTML = `
        <div class="dh-section-head">
          <h2 class="dh-section-title">Discover More</h2>
        </div>
        <div id="channelMainGrid" class="dh-poster-grid" style="padding:0"></div>
      `;
      container.appendChild(moreSec);
      state.channelPage = 0;
      state.channelHasMore = true;
      $("homeLoadMoreWrap").classList.remove("hidden");
      $("homeLoadMoreBtn").textContent = "Loading more...";
      return;
    }

    const items = payload.gridItems || [];
    if (!items.length) {
      container.innerHTML = '<div class="dh-center-msg">No titles found in this channel.</div>';
      return;
    }

    const headingMap = {
      movie: "Trending Movies",
      tv: "Trending TV Series",
      anime: "Popular Anime",
      shorttv: "Trending ShortTV",
      kids: "Kids & Family",
      indian: "Indian Cinema & Shows",
      hindi: "Hindi Dubbed & Originals",
      ranking: "Most Watched Top Chart",
      midnight: "Midnight Collection",
    };

    const sec = document.createElement("section");
    sec.className = "dh-section";
    sec.innerHTML = `
      <div class="dh-section-head">
        <h2 class="dh-section-title">${escapeHtml(headingMap[channel] || "Browse")}</h2>
      </div>
      <div id="channelMainGrid" class="dh-poster-grid" style="padding:0"></div>
    `;
    container.appendChild(sec);

    const grid = $("channelMainGrid");
    const isRank = channel === "ranking";
    items.forEach((it, idx) => {
      grid.appendChild(createPosterCard(it, {
        rankNum: isRank ? idx + 1 : null,
        showFullMeta: true,
        priorityPoster: idx < 4,
      }));
    });

    state.channelHasMore = items.length >= 12;
    $("homeLoadMoreWrap").classList.toggle("hidden", !state.channelHasMore);
  }

  async function loadMoreChannel() {
    const grid = $("channelMainGrid");
    if (!grid || state.loadingChannelMore || !state.channelHasMore) return;

    state.loadingChannelMore = true;
    const btn = $("homeLoadMoreBtn");
    btn.disabled = true;
    btn.innerHTML = '<span class="dh-inf-spinner">Loading more videos...</span>';
    state.channelPage += 1;

    try {
      const endpoint =
        state.currentChannel === "trending" || state.currentChannel === "ranking"
          ? `/api/ranking?page=${state.channelPage}&perPage=24`
          : `/api/browse?channel=${encodeURIComponent(state.currentChannel)}&page=${state.channelPage}&perPage=24`;
      const data = await apiFetch(endpoint);
      const items = data.items || [];
      const offset = (state.channelPage - 1) * 24;
      items.forEach((it, idx) => {
        grid.appendChild(
          createPosterCard(it, {
            rankNum: state.currentChannel === "ranking" ? offset + idx + 1 : null,
            showFullMeta: true,
          })
        );
      });
      if (items.length < 12) {
        state.channelHasMore = false;
        $("homeLoadMoreWrap").classList.add("hidden");
      }
    } catch (_) {
      state.channelPage -= 1;
    } finally {
      state.loadingChannelMore = false;
      btn.disabled = false;
      btn.textContent = "Load More Titles";
    }
  }

  /* -------------------- FILTER VIEW -------------------- */
  async function ensureFilterOptions() {
    if (state.filterOptionsLoaded) return;
    try {
      const opts = await apiFetch("/api/filter-options");
      populateSelect($("filterGenre"), opts.genres || [], "Genre");
      populateSelect($("filterCountry"), opts.countries || [], "Country");
      populateSelect($("filterYear"), opts.years || [], "Year");
      const sortSel = $("filterSort");
      sortSel.innerHTML = "";
      (opts.sorts || []).forEach((s) => {
        const o = document.createElement("option");
        o.value = s.value;
        o.textContent = s.label;
        sortSel.appendChild(o);
      });
      state.filterOptionsLoaded = true;
    } catch (_) {}
  }

  function populateSelect(sel, arr, defaultLabel) {
    sel.innerHTML = "";
    arr.forEach((val) => {
      const o = document.createElement("option");
      o.value = val === "All" ? "" : val;
      o.textContent = val === "All" ? `${defaultLabel}: All` : val;
      sel.appendChild(o);
    });
  }

  async function openFilterView(channel = null, preGenre = "", preCountry = "") {
    setActiveView("filter");
    await ensureFilterOptions();
    if (channel && ["movie", "tv", "anime", "shorttv", "kids"].includes(channel)) {
      state.filterChannel = channel;
    }
    document.querySelectorAll("#filterTypeTabs .dh-utab").forEach((b) => {
      b.classList.toggle("active", b.dataset.ftype === state.filterChannel);
    });
    if (preGenre) $("filterGenre").value = preGenre;
    if (preCountry) $("filterCountry").value = preCountry;
    applyFilters(1);
  }

  function setFilterChannel(ftype) {
    state.filterChannel = ftype;
    document.querySelectorAll("#filterTypeTabs .dh-utab").forEach((b) => {
      b.classList.toggle("active", b.dataset.ftype === ftype);
    });
    applyFilters(1);
  }

  function resetFilters() {
    $("filterGenre").value = "";
    $("filterCountry").value = "";
    $("filterYear").value = "";
    $("filterSort").selectedIndex = 0;
    applyFilters(1);
  }

  async function applyFilters(page = 1, append = false) {
    if (append && (state.loadingFilterMore || !state.filterHasMore)) return;

    state.loadingFilterMore = true;
    if (append) state.filterPage += 1;
    else {
      state.filterPage = page || 1;
      state.filterHasMore = true;
    }

    const grid = $("filterGrid");
    const moreBtn = $("filterLoadMoreBtn");
    if (!append) {
      grid.innerHTML = '<div class="dh-center-msg">Filtering catalog...</div>';
      $("filterLoadMoreWrap").classList.add("hidden");
    } else if (moreBtn) {
      moreBtn.innerHTML = '<span class="dh-inf-spinner">Loading more...</span>';
    }

    const qs = new URLSearchParams({
      channel: state.filterChannel,
      genre: $("filterGenre").value || "",
      country: $("filterCountry").value || "",
      year: $("filterYear").value || "",
      sort: $("filterSort").value || "Hottest",
      page: state.filterPage,
      perPage: 24,
    });

    try {
      const data = await apiFetch(`/api/browse?${qs.toString()}`);
      const items = data.items || [];
      if (!append) grid.innerHTML = "";
      if (!items.length && !append) {
        grid.innerHTML = '<div class="dh-center-msg">No matching videos found. Try resetting filters.</div>';
        state.filterHasMore = false;
        return;
      }
      items.forEach((it) => grid.appendChild(createPosterCard(it, { showFullMeta: true })));
      state.filterHasMore = items.length >= 12;
      $("filterLoadMoreWrap").classList.toggle("hidden", !state.filterHasMore);
    } catch (err) {
      if (!append) grid.innerHTML = `<div class="dh-center-msg">Error: ${escapeHtml(err.message)}</div>`;
      else state.filterPage -= 1;
    } finally {
      state.loadingFilterMore = false;
      if (moreBtn) moreBtn.textContent = "Load More";
    }
  }

  /* -------------------- FULLSCREEN SEARCH OVERLAY -------------------- */
  function openSearchOverlay() {
    state.searchOpen = true;
    $("searchOverlay").classList.add("open");
    renderRecentSearches();
    loadHotSearchKeywords();
    switchHotChart(state.hotTab);
    setTimeout(() => $("searchInput").focus(), 120);
    notifyNativeState();
  }

  function closeSearchOverlay() {
    state.searchOpen = false;
    $("searchOverlay").classList.remove("open");
    $("searchSuggestBox").classList.add("hidden");
    notifyNativeState();
  }

  function clearSearchInput() {
    $("searchInput").value = "";
    $("searchClearBtn").classList.add("hidden");
    $("searchSuggestBox").classList.add("hidden");
    $("searchResultsState").classList.add("hidden");
    $("searchDiscoveryState").classList.remove("hidden");
    $("searchInput").focus();
  }

  function renderRecentSearches() {
    const recents = readStorage(STORE_KEYS.RECENT_SEARCH, []);
    const block = $("recentSearchBlock");
    const wrap = $("recentSearchChips");
    if (!recents.length) {
      block.classList.add("hidden");
      return;
    }
    block.classList.remove("hidden");
    wrap.innerHTML = "";
    recents.slice(0, 10).forEach((kw) => {
      const chip = document.createElement("button");
      chip.type = "button";
      chip.className = "dh-tag-chip";
      chip.textContent = kw;
      chip.onclick = () => {
        $("searchInput").value = kw;
        executeSearch(1);
      };
      wrap.appendChild(chip);
    });
  }

  function addRecentSearch(kw) {
    const clean = kw.trim();
    if (!clean) return;
    let recents = readStorage(STORE_KEYS.RECENT_SEARCH, []).filter(
      (x) => x.toLowerCase() !== clean.toLowerCase()
    );
    recents.unshift(clean);
    writeStorage(STORE_KEYS.RECENT_SEARCH, recents.slice(0, 12));
  }

  function clearRecentSearches() {
    writeStorage(STORE_KEYS.RECENT_SEARCH, []);
    renderRecentSearches();
  }

  async function loadHotSearchKeywords() {
    const wrap = $("everyoneSearchChips");
    if (state.hotKeywords.length) {
      renderHotKeywordChips();
      return;
    }
    wrap.innerHTML = '<span class="dh-tag-chip">Loading...</span>';
    try {
      const data = await apiFetch("/api/hot-search");
      state.hotKeywords = data.items || [];
      renderHotKeywordChips();
    } catch (_) {
      wrap.innerHTML = "";
    }
  }

  function renderHotKeywordChips() {
    const wrap = $("everyoneSearchChips");
    wrap.innerHTML = "";
    state.hotKeywords.slice(0, 12).forEach((kw) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "dh-tag-chip";
      btn.textContent = kw;
      btn.onclick = () => {
        $("searchInput").value = kw;
        executeSearch(1);
      };
      wrap.appendChild(btn);
    });
  }

  async function switchHotChart(tab) {
    state.hotTab = tab;
    document.querySelectorAll("[data-hottab]").forEach((b) => {
      b.classList.toggle("active", b.dataset.hottab === tab);
    });

    const grid = $("hotChartGrid");
    const cacheKey = `${state.lang}:${tab}`;
    if (state.hotChartCache[cacheKey]) {
      renderHotChartGrid(state.hotChartCache[cacheKey]);
      return;
    }

    grid.innerHTML = '<div class="dh-center-msg">Loading hot chart...</div>';
    try {
      let url = "/api/ranking?page=1&perPage=10&subjectType=1";
      if (tab === "series") url = "/api/ranking?page=1&perPage=10&subjectType=2";
      if (tab === "anime") url = "/api/browse?channel=anime&page=1&perPage=10&sort=Hottest";
      if (tab === "indian") url = "/api/browse?channel=indian&page=1&perPage=10&sort=Hottest";
      const data = await apiFetch(url);
      const items = (data.items || []).slice(0, 10);
      state.hotChartCache[cacheKey] = items;
      renderHotChartGrid(items);
    } catch (_) {
      grid.innerHTML = '<div class="dh-center-msg">Could not load rankings.</div>';
    }
  }

  function renderHotChartGrid(items) {
    const grid = $("hotChartGrid");
    grid.innerHTML = "";
    items.forEach((item, idx) => {
      const rank = idx + 1;
      const rankCls = rank <= 3 ? `r${rank}` : "";
      const year = item.releaseDate ? String(item.releaseDate).slice(0, 4) : "";
      const genre = (item.genre || "").split(",")[0] || "";
      const card = document.createElement("div");
      card.className = "dh-rank-card";
      card.onclick = () => {
        closeSearchOverlay();
        openItem(item);
      };
      card.innerHTML = `
        <div class="dh-rank-poster-wrap">
          ${item.coverUrl ? `<img ${posterImgAttrs(item.coverUrl)} alt="">` : ""}
          <span class="dh-rank-pill ${rankCls}">${rank}</span>
        </div>
        <div class="dh-rank-info">
          <div class="dh-rank-title">${escapeHtml(item.title)}</div>
          <div class="dh-rank-meta">
            ${item.rating ? `<span class="star">★ ${escapeHtml(item.rating)}</span> | ` : ""}
            ${escapeHtml([year, item.countryName, genre].filter(Boolean).join(" | "))}
          </div>
        </div>
      `;
      grid.appendChild(card);
    });
  }

  function onSearchInput(val) {
    const q = (val || "").trim();
    $("searchClearBtn").classList.toggle("hidden", !q);
    clearTimeout(state.suggestTimer);

    if (!q) {
      $("searchSuggestBox").classList.add("hidden");
      $("searchResultsState").classList.add("hidden");
      $("searchDiscoveryState").classList.remove("hidden");
      return;
    }

    state.suggestTimer = setTimeout(async () => {
      try {
        const data = await apiFetch(`/api/search-suggest?q=${encodeURIComponent(q)}`);
        const list = data.suggestions || [];
        const box = $("searchSuggestBox");
        if (!list.length) {
          box.classList.add("hidden");
          return;
        }
        box.innerHTML = "";
        list.forEach((s) => {
          const row = document.createElement("div");
          row.className = "dh-suggest-item";
          row.innerHTML = `
            <span>🔍 ${escapeHtml(s.title)}</span>
            <span style="font-size:11.5px;color:#9ca3af">${escapeHtml(s.meta || "")}</span>
          `;
          row.onclick = () => {
            if (s.item) {
              addRecentSearch(s.title);
              closeSearchOverlay();
              openItem(s.item);
            } else {
              $("searchInput").value = s.title;
              executeSearch(1);
            }
          };
          box.appendChild(row);
        });
        box.classList.remove("hidden");
      } catch (_) {}
    }, 240);
  }

  function filterSearchType(stype) {
    state.searchSubjectType = Number(stype);
    document.querySelectorAll("[data-stype]").forEach((b) => {
      b.classList.toggle("active", Number(b.dataset.stype) === state.searchSubjectType);
    });
    executeSearch(1);
  }

  async function executeSearch(page = 1, append = false) {
    const q = $("searchInput").value.trim();
    if (!q) return;
    if (append && (state.loadingSearchMore || !state.searchHasMore)) return;

    state.loadingSearchMore = true;
    state.searchKeyword = q;
    state.searchPage = append ? state.searchPage + 1 : page || 1;
    if (!append) state.searchHasMore = true;
    addRecentSearch(q);

    $("searchSuggestBox").classList.add("hidden");
    $("searchDiscoveryState").classList.add("hidden");
    $("searchResultsState").classList.remove("hidden");
    $("searchResultsHeading").textContent = `Results for "${q}"`;

    const grid = $("searchResultsGrid");
    const moreBtn = $("searchLoadMoreBtn");
    if (!append) {
      grid.innerHTML = '<div class="dh-center-msg">Searching MovieFox...</div>';
      $("searchLoadMoreWrap").classList.add("hidden");
    } else if (moreBtn) {
      moreBtn.innerHTML = '<span class="dh-inf-spinner">Loading more results...</span>';
    }

    try {
      const qs = new URLSearchParams({ q, page: state.searchPage, subjectType: state.searchSubjectType });
      const data = await apiFetch(`/api/search?${qs.toString()}`);
      const items = data.items || [];
      if (!append) grid.innerHTML = "";
      if (!items.length && !append) {
        grid.innerHTML = '<div class="dh-center-msg">No matches found. Try another keyword.</div>';
        state.searchHasMore = false;
        return;
      }
      items.forEach((it) => grid.appendChild(createPosterCard(it, { showFullMeta: true })));
      state.searchHasMore = items.length >= 12;
      $("searchLoadMoreWrap").classList.toggle("hidden", !state.searchHasMore);
    } catch (err) {
      if (!append) grid.innerHTML = `<div class="dh-center-msg">Search failed: ${escapeHtml(err.message)}</div>`;
      else state.searchPage -= 1;
    } finally {
      state.loadingSearchMore = false;
      if (moreBtn) moreBtn.textContent = "Load More Results";
    }
  }

  function triggerVoiceSearch() {
    if (hasBridge("startVoiceSearch")) {
      window.DekhoHatkeBridge.startVoiceSearch();
      return;
    }
    const SpeechRec = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SpeechRec) return showToast("Voice search not supported here.");
    const rec = new SpeechRec();
    rec.lang = state.lang === "hi" ? "hi-IN" : "en-US";
    rec.onresult = (e) => {
      const transcript = e.results[0] && e.results[0][0] ? e.results[0][0].transcript : "";
      if (transcript) {
        $("searchInput").value = transcript;
        executeSearch(1);
      }
    };
    rec.onerror = () => showToast("Voice search cancelled.");
    rec.start();
    showToast("Listening...");
  }

  /* -------------------- DETAIL VIEW & MANUAL QUALITY SELECTION -------------------- */
  async function openItem(item, explicitSe = null, explicitEp = null) {
    const reqId = ++state.detailRequestId;
    resetWebPlayers();

    state.currentItem = { ...item };
    state.currentDetailData = null;
    state.currentSeasons = [];
    state.currentOptions = [];
    state.currentSubtitles = [];
    state.currentTrailer = null;
    state.playingTrailer = false;
    state.selectedOptionIndex = 0;
    state.selectedSubUrl = "";
    state.relatedHasMore = true;
    state.loadingRelatedMore = false;
    state.loadingReviewsMore = false;

    setActiveView("detail");
    switchDetailTab("related");

    renderDetailHeader(state.currentItem);
    updateWatchlistButton();
    setStreamStatus("Loading video info & available qualities...");
    $("qualityList").innerHTML = '<div class="dh-inf-spinner">Fetching qualities...</div>';
    $("dubsSection").classList.add("hidden");
    $("subtitlesSection").classList.add("hidden");
    $("seriesSection").classList.add("hidden");
    $("actionTrailerBtn").classList.add("hidden");
    $("detailHeroStage").classList.remove("hidden");
    $("webPlayerContainer").classList.add("hidden");
    $("playerStageHint").textContent = "Select a quality below & tap Play";
    updatePlayButtonLabel();

    $("relatedGrid").innerHTML = '<div class="dh-center-msg">Loading related videos...</div>';
    $("castGrid").innerHTML = '<div class="dh-center-msg">Loading cast...</div>';
    $("reviewsList").innerHTML = '<div class="dh-center-msg">Loading reviews...</div>';
    $("castCountBadge").textContent = "";
    $("reviewsCountBadge").textContent = "";
    $("moreRelatedBtn").classList.add("hidden");
    $("moreReviewsBtn").classList.add("hidden");

    // Determine initial se/ep immediately so stream fetch starts in parallel with /api/detail
    let initialSe = 0;
    let initialEp = 0;
    if (explicitSe !== null && explicitEp !== null) {
      initialSe = Number(explicitSe);
      initialEp = Number(explicitEp);
    } else if (state.currentItem.subjectType === 2 || Number(state.currentItem.maxSe || 0) > 0) {
      const histItem = readStorage(STORE_KEYS.HISTORY, []).find(
        (x) => x.subjectId === state.currentItem.subjectId
      );
      initialSe = histItem && histItem.lastSe > 0 ? Number(histItem.lastSe) : 1;
      initialEp = histItem && histItem.lastEp > 0 ? Number(histItem.lastEp) : 1;
    }
    state.currentSe = initialSe;
    state.currentEp = initialEp;

    // Fire Related, Detail, and Streams ALL IN PARALLEL (cuts load time from ~10s to ~2-4s)
    state.relatedPage = 1;
    loadRelated(state.currentItem.subjectId, 1);

    const detailPromise = (async () => {
      try {
        const qs = new URLSearchParams({
          subjectId: state.currentItem.subjectId,
          detailPath: state.currentItem.detailPath || "",
        });
        const detail = await apiFetch(`/api/detail?${qs.toString()}`);
        if (reqId !== state.detailRequestId) return;
        state.currentDetailData = detail;
        if (detail.item) {
          state.currentItem = { ...state.currentItem, ...detail.item, ...(detail.extraMeta || {}) };
          renderDetailHeader(state.currentItem);
        }
        renderDetailExtras(detail);
        state.currentSeasons =
          detail.seasons && detail.seasons.length
            ? detail.seasons
            : buildFallbackSeasons(state.currentItem);
      } catch (_) {
        if (reqId !== state.detailRequestId) return;
        state.currentSeasons = buildFallbackSeasons(state.currentItem);
      }
      renderSeriesControls();
    })();

    const streamPromise = resolveEpisodeStreams(initialSe, initialEp, reqId);
    await Promise.all([detailPromise, streamPromise]);
  }

  function renderDetailHeader(item) {
    $("detailTopTitle").textContent = item.title || "MovieFox";
    $("detailTitle").textContent = item.title || "Untitled";

    const poster = item.coverUrl || "";
    const backdrop = item.backdropUrl || item.coverUrl || "";
    if (poster) {
      $("detailPosterThumb").src = poster;
      $("detailPosterThumb").referrerPolicy = "no-referrer";
    }
    if (backdrop) {
      $("detailBackdropImg").src = backdrop;
      $("detailBackdropImg").referrerPolicy = "no-referrer";
    }

    const badges = [];
    if (item.rating) {
      badges.push(`<span class="dh-meta-badge rating">★ ${escapeHtml(item.rating)}${item.imdbRatingCount ? ` (${item.imdbRatingCount})` : ""}</span>`);
    }
    badges.push(`<span class="dh-meta-badge">${item.subjectType === 2 ? "Series" : "Movie"}</span>`);
    if (item.corner) badges.push(`<span class="dh-meta-badge">${escapeHtml(item.corner)}</span>`);
    if (item.countryName) badges.push(`<span class="dh-meta-badge">${escapeHtml(item.countryName)}</span>`);
    $("detailBadges").innerHTML = badges.join("");

    const year = item.releaseDate ? String(item.releaseDate).slice(0, 4) : "";
    $("detailMetaLine").textContent = [year, item.duration, item.genre].filter(Boolean).join("  •  ");

    const descEl = $("detailDesc");
    descEl.textContent = item.description || "No synopsis available.";
    descEl.classList.add("clamped");
    const toggleBtn = $("toggleDescBtn");
    toggleBtn.classList.toggle("hidden", (item.description || "").length < 150);
    toggleBtn.textContent = "Read more";
  }

  function renderDetailExtras(detail) {
    state.currentTrailer = detail.trailer && detail.trailer.url ? detail.trailer : null;
    $("actionTrailerBtn").classList.toggle("hidden", !state.currentTrailer);
    $("trailerBtnLabel").textContent = "Trailer";

    const dubs = detail.dubs || [];
    const dubSec = $("dubsSection");
    const dubList = $("dubList");
    if (dubs.length > 1) {
      dubSec.classList.remove("hidden");
      dubList.innerHTML = "";
      dubs.forEach((d) => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "dh-chip" + (d.subjectId === state.currentItem.subjectId ? " active" : "");
        btn.textContent = d.lanName + (d.original ? " (Original)" : "");
        btn.onclick = () => {
          if (d.subjectId === state.currentItem.subjectId) return;
          openItem({
            ...state.currentItem,
            subjectId: d.subjectId,
            detailPath: d.detailPath || state.currentItem.detailPath,
            corner: d.lanName,
          });
        };
        dubList.appendChild(btn);
      });
    } else {
      dubSec.classList.add("hidden");
    }

    const rInfo = detail.resourceInfo || {};
    $("detailCredit").textContent = [
      rInfo.uploadBy ? `Uploader: ${rInfo.uploadBy}` : "",
      rInfo.source ? `Source: ${rInfo.source}` : "",
    ].filter(Boolean).join("  •  ");

    const stars = detail.stars || [];
    $("castCountBadge").textContent = stars.length ? `(${stars.length})` : "";
    const castGrid = $("castGrid");
    if (!stars.length) {
      castGrid.innerHTML = '<div class="dh-center-msg">No cast details available.</div>';
    } else {
      castGrid.innerHTML = "";
      stars.forEach((st) => {
        const card = document.createElement("div");
        card.className = "dh-cast-card";
        card.onclick = () => openActorModal(st);
        card.innerHTML = `
          ${st.avatarUrl ? `<img class="dh-cast-avatar" ${posterImgAttrs(st.avatarUrl)} alt="">` : `<div class="dh-cast-avatar"></div>`}
          <div class="dh-cast-name">${escapeHtml(st.name)}</div>
          <div class="dh-cast-role">${escapeHtml(st.character || "")}</div>
        `;
        castGrid.appendChild(card);
      });
    }

    state.reviewsPage = 1;
    state.reviewsPager = detail.reviewsPager || { hasMore: false, nextPage: "" };
    renderReviews(detail.reviews || [], false);
  }

  function buildFallbackSeasons(item) {
    if (item.subjectType !== 2 && !item.maxSe) return [];
    const maxSe = Math.max(1, Number(item.maxSe || 1));
    const maxEp = Math.max(1, Number(item.maxEp || 1));
    const out = [];
    for (let s = 1; s <= maxSe; s++) {
      out.push({ se: s, maxEp: s === maxSe ? maxEp : Math.max(maxEp, 10) });
    }
    return out;
  }

  function renderSeriesControls() {
    const hasSeries = state.currentSeasons.length > 0;
    $("seriesSection").classList.toggle("hidden", !hasSeries);
    $("prevEpBtn").classList.toggle("hidden", !hasSeries);
    $("nextEpBtn").classList.toggle("hidden", !hasSeries);
    $("autoNextWrap").classList.toggle("hidden", !hasSeries);

    if (!hasSeries) return;

    const seasonList = $("seasonList");
    seasonList.innerHTML = "";
    state.currentSeasons.forEach((sObj) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "dh-chip" + (sObj.se === state.currentSe ? " active" : "");
      const maxRes = sObj.resolutions && sObj.resolutions.length ? ` • ${Math.max(...sObj.resolutions)}p` : "";
      btn.textContent = `Season ${sObj.se}${maxRes}`;
      btn.onclick = () => {
        state.currentSe = sObj.se;
        state.currentEp = 1;
        renderSeriesControls();
        resolveEpisodeStreams(state.currentSe, state.currentEp, state.detailRequestId);
      };
      seasonList.appendChild(btn);
    });

    const activeSeason =
      state.currentSeasons.find((s) => s.se === state.currentSe) || state.currentSeasons[0];
    const totalEps = Math.max(1, Number(activeSeason.maxEp || 1));
    const epGrid = $("episodeGrid");
    epGrid.innerHTML = "";
    for (let ep = 1; ep <= totalEps; ep++) {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "dh-ep-btn" + (ep === state.currentEp ? " active" : "");
      btn.textContent = `E${ep}`;
      btn.onclick = () => {
        state.currentEp = ep;
        renderSeriesControls();
        resolveEpisodeStreams(state.currentSe, state.currentEp, state.detailRequestId);
      };
      epGrid.appendChild(btn);
    }
  }

  function setStreamStatus(msg) {
    $("streamStatusText").textContent = msg;
  }

  function updatePlayButtonLabel() {
    const span = $("actionPlayBtn") && $("actionPlayBtn").querySelector("span");
    if (!span) return;
    const opt = state.currentOptions[state.selectedOptionIndex];
    if (opt) {
      const tag = opt.height ? `${opt.height}p ${opt.type}` : opt.type;
      span.textContent = `Play ${tag}`;
    } else {
      span.textContent = "Play Now";
    }
  }

  async function resolveEpisodeStreams(se, ep, reqId) {
    resetWebPlayers();
    state.playingTrailer = false;
    state.currentOptions = [];
    state.currentSubtitles = [];
    $("qualityList").innerHTML = '<div class="dh-inf-spinner">Finding available qualities...</div>';
    $("subtitlesSection").classList.add("hidden");
    $("detailHeroStage").classList.remove("hidden");
    $("webPlayerContainer").classList.add("hidden");
    updatePlayButtonLabel();

    const epTag = se > 0 ? ` (S${se}E${ep})` : "";
    setStreamStatus(`Fetching available qualities${epTag}...`);

    state.savedResumeSec = getSavedProgress(state.currentItem.subjectId, se, ep);
    const rBtn = $("resumeBtn");
    if (state.savedResumeSec > 15) {
      const mins = Math.floor(state.savedResumeSec / 60);
      const secs = String(state.savedResumeSec % 60).padStart(2, "0");
      rBtn.textContent = `Resume ${mins}:${secs}`;
      rBtn.classList.remove("hidden");
    } else {
      rBtn.classList.add("hidden");
    }

    let rawOptions = [];
    let rawSubs = [];

    // 1. Inside Android App: prefer direct on-device stream resolution (uses phone's IP like Termux!)
    if (hasBridge("fetchStreamsNative")) {
      const nativeRes = await resolveStreamsViaAndroid(
        state.currentItem.subjectId,
        state.currentItem.detailPath || "",
        se,
        ep
      );
      if (reqId !== state.detailRequestId) return;
      if (nativeRes && Array.isArray(nativeRes.options) && nativeRes.options.length) {
        rawOptions = nativeRes.options;
        rawSubs = Array.isArray(nativeRes.subtitles) ? nativeRes.subtitles : [];
      }
    }

    // 2. Vercel Backend Fallback (used in browsers or if native resolver wasn't implemented/returned empty)
    if (!rawOptions.length) {
      const subPromise = apiFetch(
        `/api/subtitles?subjectId=${encodeURIComponent(state.currentItem.subjectId)}&detailPath=${encodeURIComponent(state.currentItem.detailPath || "")}&se=${se}&ep=${ep}`
      ).catch(() => ({ subtitles: [] }));

      const playPromise = apiFetch("/api/play", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          subjectId: state.currentItem.subjectId,
          detailPath: state.currentItem.detailPath || "",
          se,
          ep,
        }),
      }).catch(() => ({ options: [] }));

      const [playData, subData] = await Promise.all([playPromise, subPromise]);
      if (reqId !== state.detailRequestId) return;
      rawOptions = playData.options || [];
      if (!rawSubs.length) rawSubs = subData.subtitles || [];
    }

    state.currentOptions = rawOptions.map(normalizeOption).filter(Boolean);
    state.currentSubtitles = rawSubs;

    renderSubtitleChips();

    if (!state.currentOptions.length) {
      $("qualityList").innerHTML = "";
      setStreamStatus("No playable qualities returned. Tap Retry or try another language version.");
      $("playerStageHint").textContent = "Tap to retry loading streams";
      return;
    }

    state.selectedOptionIndex = pickDefaultOptionIndex(state.currentOptions);
    renderQualityChips();
    updatePlayButtonLabel();

    setStreamStatus(
      `${state.currentOptions.length} qualities ready${state.currentSubtitles.length ? ` • ${state.currentSubtitles.length} subtitles` : ""} — Pick quality & tap Play`
    );
    $("playerStageHint").textContent = `Ready • Tap Play (${state.currentOptions[state.selectedOptionIndex].label})`;
  }

  function pickDefaultOptionIndex(options) {
    const pref = state.prefs.defaultQuality || "auto";
    if (pref !== "auto") {
      const targetH = Number(pref);
      const exactMp4 = options.findIndex((o) => o.type === "MP4" && Number(o.height) === targetH);
      if (exactMp4 >= 0) return exactMp4;
      const exactAny = options.findIndex((o) => Number(o.height) === targetH);
      if (exactAny >= 0) return exactAny;
    }
    const firstMp4 = options.findIndex((o) => o.type === "MP4");
    return firstMp4 >= 0 ? firstMp4 : 0;
  }

  function renderQualityChips() {
    const list = $("qualityList");
    list.innerHTML = "";
    state.currentOptions.forEach((opt, idx) => {
      const card = document.createElement("button");
      card.type = "button";
      card.className = "dh-q-card" + (idx === state.selectedOptionIndex ? " active" : "");

      const resLabel = opt.height ? `${opt.height}p` : "Auto";
      const sizeStr = opt.size_bytes
        ? opt.size_bytes >= 1024 * 1024 * 1024
          ? `${(opt.size_bytes / (1024 * 1024 * 1024)).toFixed(2)} GB`
          : `${(opt.size_bytes / (1024 * 1024)).toFixed(0)} MB`
        : "Adaptive";

      card.innerHTML = `
        <div class="dh-q-top">
          <span class="dh-q-res">${escapeHtml(resLabel)}</span>
          <span class="dh-q-type">${escapeHtml(opt.type)}</span>
        </div>
        <div class="dh-q-meta">${escapeHtml(opt.codec)} • ${escapeHtml(sizeStr)}</div>
      `;

      // Selecting a quality highlights it (tap again or tap Play Now to launch player)
      card.onclick = () => {
        const alreadySelected = idx === state.selectedOptionIndex;
        state.selectedOptionIndex = idx;
        renderQualityChips();
        updatePlayButtonLabel();
        $("playerStageHint").textContent = `Selected ${opt.label} • Tap Play`;
        if (alreadySelected) {
          playCurrentVideo(true);
        }
      };
      list.appendChild(card);
    });
  }

  function renderSubtitleChips() {
    const sec = $("subtitlesSection");
    const list = $("subtitleList");
    if (!state.currentSubtitles.length) {
      sec.classList.add("hidden");
      return;
    }
    sec.classList.remove("hidden");
    list.innerHTML = "";

    const offBtn = document.createElement("button");
    offBtn.type = "button";
    offBtn.className = "dh-chip" + (!state.selectedSubUrl ? " sub-active" : "");
    offBtn.textContent = "Off";
    offBtn.onclick = () => selectWebSubtitle("", offBtn);
    list.appendChild(offBtn);

    state.currentSubtitles.forEach((sub) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "dh-chip" + (state.selectedSubUrl === sub.url ? " sub-active" : "");
      btn.textContent = sub.lanName || sub.lan || "Subtitle";
      btn.onclick = () => selectWebSubtitle(sub.url, btn, sub);
      list.appendChild(btn);
    });
  }

  /* -------------------- PLAYBACK EXECUTION -------------------- */
  function buildNativePlaybackPayload(selectedIdx) {
    const opt = state.currentOptions[selectedIdx] || state.currentOptions[0];
    const activeSeason = state.currentSeasons.find((s) => s.se === state.currentSe);
    return {
      subjectId: state.currentItem.subjectId,
      detailPath: state.currentItem.detailPath || "",
      title: state.currentItem.title || "MovieFox Video",
      posterUrl: state.currentItem.coverUrl || "",
      backdropUrl: state.currentItem.backdropUrl || state.currentItem.coverUrl || "",
      description: state.currentItem.description || "",
      subjectType: state.currentItem.subjectType || 1,
      se: state.currentSe,
      ep: state.currentEp,
      maxEp: activeSeason ? activeSeason.maxEp : 0,
      seasons: state.currentSeasons,
      resumePositionMs: Math.max(0, Math.floor((state.savedResumeSec || 0) * 1000)),
      startInPortrait: true,
      selectedStreamIndex: selectedIdx,
      selectedStream: opt,
      url: opt.url,
      direct_url: opt.direct_url,
      directUrl: opt.directUrl,
      headers: opt.headers || {},
      streams: state.currentOptions,
      subtitles: state.currentSubtitles,
      dubs: (state.currentDetailData && state.currentDetailData.dubs) || [],
      autoNext: Boolean($("autoNextChk") && $("autoNextChk").checked),
      userLang: state.lang,
      userAid: state.userAid,
      userToken: state.userToken,
      apiBaseUrl: window.location.origin,
    };
  }

  function playCurrentVideo(userInitiated = true) {
    if (!state.currentOptions.length) {
      if (userInitiated && state.currentItem) {
        resolveEpisodeStreams(state.currentSe, state.currentEp, state.detailRequestId);
      }
      return;
    }

    const opt = state.currentOptions[state.selectedOptionIndex] || state.currentOptions[0];
    saveWatchProgress();

    if (hasBridge("playVideo")) {
      try {
        const payload = buildNativePlaybackPayload(state.selectedOptionIndex);
        window.DekhoHatkeBridge.playVideo(JSON.stringify(payload));
        setStreamStatus(`Playing in Native Player • ${opt.label}`);
        return;
      } catch (err) {
        console.warn("Native playVideo bridge failed, falling back to web player:", err);
      }
    }

    startWebFallbackPlayer(opt);
  }

  function resetWebPlayers() {
    const video = $("videoPlayer");
    if (state.dashPlayer) {
      try { state.dashPlayer.reset(); } catch (_) {}
      state.dashPlayer = null;
    }
    if (state.hlsPlayer) {
      try { state.hlsPlayer.destroy(); } catch (_) {}
      state.hlsPlayer = null;
    }
    state.currentDashStreamId = null;
    if (video) {
      video.pause();
      video.querySelectorAll("track").forEach((t) => t.remove());
      video.removeAttribute("src");
      video.load();
    }
  }

  function startWebFallbackPlayer(opt) {
    const video = $("videoPlayer");
    $("detailHeroStage").classList.add("hidden");
    $("webPlayerContainer").classList.remove("hidden");

    const sourceUrl = opt.web_url || opt.direct_url;
    const speed = Number($("playbackSpeedSelect").value || 1);

    if (opt.type === "MP4") {
      resetWebPlayers();
      setStreamStatus(`Playing ${opt.label}`);
      video.src = sourceUrl;
      video.playbackRate = speed;
      video.play().catch(() => setStreamStatus(`${opt.label} ready — tap Play.`));
      return;
    }

    if (opt.type === "HLS") {
      resetWebPlayers();
      setStreamStatus(`Loading ${opt.label}...`);
      if (window.Hls && window.Hls.isSupported()) {
        state.hlsPlayer = new window.Hls();
        state.hlsPlayer.loadSource(sourceUrl);
        state.hlsPlayer.attachMedia(video);
        state.hlsPlayer.on(window.Hls.Events.MANIFEST_PARSED, () => {
          video.playbackRate = speed;
          video.play().catch(() => {});
          setStreamStatus(`Playing ${opt.label}`);
        });
      } else {
        video.src = sourceUrl;
        video.play().catch(() => {});
      }
      return;
    }

    if (opt.type === "DASH" && window.dashjs) {
      if (state.dashPlayer && state.currentDashStreamId === opt.stream_id) {
        applyWebDashHeight(opt.height);
        return;
      }
      resetWebPlayers();
      state.currentDashStreamId = opt.stream_id;
      setStreamStatus(`Loading ${opt.label}...`);
      state.dashPlayer = window.dashjs.MediaPlayer().create();
      state.dashPlayer.updateSettings({
        streaming: { abr: { autoSwitchBitrate: { video: !opt.height } }, fastSwitchEnabled: true },
      });
      state.dashPlayer.on(window.dashjs.MediaPlayer.events.STREAM_INITIALIZED, () => {
        applyWebDashHeight(opt.height);
        video.playbackRate = speed;
        video.play().catch(() => setStreamStatus(`${opt.label} ready — tap Play.`));
      });
      state.dashPlayer.on(window.dashjs.MediaPlayer.events.ERROR, () => {
        setStreamStatus("DASH playback blocked in browser. Pick MP4 or open in MovieFox.");
      });
      state.dashPlayer.initialize(video, sourceUrl, true);
    }
  }

  function applyWebDashHeight(targetHeight) {
    if (!state.dashPlayer) return;
    if (!targetHeight) {
      state.dashPlayer.updateSettings({ streaming: { abr: { autoSwitchBitrate: { video: true } } } });
      setStreamStatus("Playing DASH (Auto)");
      return;
    }
    const list = state.dashPlayer.getBitrateInfoListFor("video") || [];
    if (!list.length) return;
    const match =
      list.find((b) => b.height === targetHeight) ||
      list.reduce((p, c) => (Math.abs(c.height - targetHeight) < Math.abs(p.height - targetHeight) ? c : p));
    state.dashPlayer.updateSettings({ streaming: { abr: { autoSwitchBitrate: { video: false } } } });
    state.dashPlayer.setQualityFor("video", match.qualityIndex, true);
    setStreamStatus(`Playing DASH locked to ${match.height}p`);
  }

  function selectWebSubtitle(url, btn, subObj = null) {
    state.selectedSubUrl = url;
    document.querySelectorAll("#subtitleList .dh-chip").forEach((b) => b.classList.remove("sub-active"));
    if (btn) btn.classList.add("sub-active");

    const video = $("videoPlayer");
    video.querySelectorAll("track").forEach((t) => t.remove());
    for (let i = 0; i < video.textTracks.length; i++) video.textTracks[i].mode = "disabled";
    if (!url) return;

    const track = document.createElement("track");
    track.kind = "subtitles";
    track.label = (subObj && (subObj.lanName || subObj.lan)) || "Subtitle";
    track.srclang = (subObj && subObj.lan) || "en";
    track.src = `/api/sub-vtt?url=${encodeURIComponent(url)}`;
    track.default = true;
    video.appendChild(track);
    setTimeout(() => {
      if (video.textTracks.length) video.textTracks[video.textTracks.length - 1].mode = "showing";
    }, 150);
  }

  function toggleTrailer() {
    if (!state.currentTrailer || !state.currentTrailer.url) return;
    if (state.playingTrailer) {
      state.playingTrailer = false;
      $("trailerBtnLabel").textContent = "Trailer";
      resetWebPlayers();
      $("detailHeroStage").classList.remove("hidden");
      $("webPlayerContainer").classList.add("hidden");
      return;
    }
    state.playingTrailer = true;
    $("trailerBtnLabel").textContent = "Stop Trailer";

    const trOpt = normalizeOption({
      type: "MP4",
      label: "Official Trailer",
      direct_url: state.currentTrailer.url,
      headers: { Referer: "https://moviebox01.com/", Origin: "https://moviebox01.com" },
    });

    if (hasBridge("playVideo") && trOpt) {
      window.DekhoHatkeBridge.playVideo(
        JSON.stringify({
          subjectId: state.currentItem.subjectId + "_trailer",
          title: `${state.currentItem.title} — Trailer`,
          posterUrl: state.currentTrailer.coverUrl || state.currentItem.coverUrl || "",
          startInPortrait: true,
          url: trOpt.url,
          direct_url: trOpt.direct_url,
          directUrl: trOpt.directUrl,
          selectedStream: trOpt,
          streams: [trOpt],
          subtitles: [],
          dubs: [],
        })
      );
      return;
    }

    resetWebPlayers();
    $("detailHeroStage").classList.add("hidden");
    $("webPlayerContainer").classList.remove("hidden");
    const video = $("videoPlayer");
    video.src = state.currentTrailer.url;
    video.play().catch(() => {});
    setStreamStatus("Playing official trailer");
  }

  function stepEpisode(delta) {
    if (!state.currentSeasons.length) return;
    const activeSeason =
      state.currentSeasons.find((s) => s.se === state.currentSe) || state.currentSeasons[0];
    const maxEp = Math.max(1, Number(activeSeason.maxEp || 1));

    let nextSe = state.currentSe;
    let nextEp = state.currentEp + delta;
    if (nextEp > maxEp) {
      const nextS = state.currentSeasons.find((s) => s.se === state.currentSe + 1);
      if (!nextS) return showToast("Reached the last episode.");
      nextSe = nextS.se;
      nextEp = 1;
    } else if (nextEp < 1) {
      const prevS = state.currentSeasons.find((s) => s.se === state.currentSe - 1);
      if (!prevS) return showToast("Already at Episode 1.");
      nextSe = prevS.se;
      nextEp = Math.max(1, Number(prevS.maxEp || 1));
    }

    state.currentSe = nextSe;
    state.currentEp = nextEp;
    renderSeriesControls();
    resolveEpisodeStreams(state.currentSe, state.currentEp, state.detailRequestId);
  }

  function setPlaybackSpeed(val) { $("videoPlayer").playbackRate = Number(val) || 1; }

  function resumeSavedPosition() {
    if (hasBridge("playVideo")) {
      playCurrentVideo(true);
      return;
    }
    const video = $("videoPlayer");
    if (state.savedResumeSec > 0) {
      video.currentTime = state.savedResumeSec;
      $("resumeBtn").classList.add("hidden");
      video.play().catch(() => {});
    }
  }

  function toggleDescription() {
    const desc = $("detailDesc");
    const clamped = desc.classList.toggle("clamped");
    $("toggleDescBtn").textContent = clamped ? "Read more" : "Show less";
  }

  /* -------------------- DETAIL TABS -------------------- */
  function switchDetailTab(tabName) {
    document.querySelectorAll(".dh-detail-tabs .dh-utab").forEach((b) => {
      b.classList.toggle("active", b.dataset.dtab === tabName);
    });
    document.querySelectorAll("#viewDetail .dh-tab-pane").forEach((p) => {
      p.classList.toggle("active", p.id === `dtab-${tabName}`);
    });
  }

  async function loadRelated(subjectId, page = 1) {
    if (page > 1 && (state.loadingRelatedMore || !state.relatedHasMore)) return;
    state.loadingRelatedMore = true;
    const moreBtn = $("moreRelatedBtn");
    if (page > 1) moreBtn.innerHTML = '<span class="dh-inf-spinner">Loading more...</span>';

    try {
      const data = await apiFetch(`/api/related?subjectId=${encodeURIComponent(subjectId)}&page=${page}`);
      const items = data.items || [];
      const grid = $("relatedGrid");
      if (page === 1) grid.innerHTML = "";
      if (!items.length && page === 1) {
        grid.innerHTML = '<div class="dh-center-msg">No related videos found.</div>';
        state.relatedHasMore = false;
        moreBtn.classList.add("hidden");
        return;
      }
      items.forEach((it) => grid.appendChild(createPosterCard(it)));
      state.relatedHasMore = items.length >= 12;
      moreBtn.classList.toggle("hidden", !state.relatedHasMore);
    } catch (_) {
      if (page === 1) $("relatedGrid").innerHTML = '<div class="dh-center-msg">Failed to load related videos.</div>';
    } finally {
      state.loadingRelatedMore = false;
      moreBtn.textContent = "Load More Videos";
    }
  }

  function loadMoreRelated() {
    if (!state.currentItem || state.loadingRelatedMore || !state.relatedHasMore) return;
    state.relatedPage += 1;
    loadRelated(state.currentItem.subjectId, state.relatedPage);
  }

  function renderReviews(reviews, append = false) {
    const list = $("reviewsList");
    const moreBtn = $("moreReviewsBtn");
    if (!append) list.innerHTML = "";

    const valid = (reviews || []).filter((r) => r.content || r.title);
    if (!append) {
      $("reviewsCountBadge").textContent = valid.length
        ? `(${valid.length}${state.reviewsPager.hasMore ? "+" : ""})`
        : "";
    }
    if (!valid.length && !append) {
      list.innerHTML = '<div class="dh-center-msg">No community reviews yet.</div>';
      moreBtn.classList.add("hidden");
      return;
    }

    valid.forEach((r) => {
      const card = document.createElement("div");
      card.className = "dh-review-card";
      const dateStr = r.createdAt ? new Date(Number(r.createdAt)).toLocaleDateString() : "";
      card.innerHTML = `
        ${r.avatar ? `<img class="dh-review-avatar" ${posterImgAttrs(r.avatar)} alt="">` : `<div class="dh-review-avatar"></div>`}
        <div class="dh-review-body">
          <div class="dh-review-user">${escapeHtml(r.nickname || "User")}<span class="dh-review-time">${escapeHtml(dateStr)}</span></div>
          <div class="dh-review-text">${escapeHtml(r.content || r.title)}</div>
          <div class="dh-review-stats">
            <span>👍 ${Number(r.likeCount || 0)}</span>
            <span>💬 ${Number(r.commentCount || 0)}</span>
            <span>👁 ${Number(r.viewCount || 0)}</span>
          </div>
        </div>
      `;
      list.appendChild(card);
    });
    moreBtn.classList.toggle("hidden", !state.reviewsPager.hasMore);
  }

  async function loadMoreReviews() {
    if (!state.currentItem || state.loadingReviewsMore || !state.reviewsPager.hasMore) return;
    state.loadingReviewsMore = true;
    state.reviewsPage += 1;
    const moreBtn = $("moreReviewsBtn");
    moreBtn.innerHTML = '<span class="dh-inf-spinner">Loading reviews...</span>';
    try {
      const qs = new URLSearchParams({
        subjectId: state.currentItem.subjectId,
        page: state.reviewsPage,
        nextPage: state.reviewsPager.nextPage || "",
      });
      const data = await apiFetch(`/api/reviews?${qs.toString()}`);
      state.reviewsPager = data.pager || { hasMore: false, nextPage: "" };
      renderReviews(data.items || [], true);
    } catch (_) {
      moreBtn.classList.add("hidden");
    } finally {
      state.loadingReviewsMore = false;
      moreBtn.textContent = "Load More Reviews";
    }
  }

  /* -------------------- DOWNLOAD QUALITY & SUBTITLE SHEET -------------------- */
  function openDownloadSheet(batchMode = false) {
    if (!state.currentItem) return;
    if (!state.currentOptions.length) {
      showToast("Qualities are still loading. Please wait.");
      return;
    }

    state.dlSheetOpen = true;
    state.dlBatchMode = Boolean(batchMode && state.currentSeasons.length);
    state.dlSelectedEpisodes = state.currentSe > 0 ? [state.currentEp] : [0];
    state.dlSelectedQualityIdx = state.selectedOptionIndex || 0;
    state.dlIncludeSub = Boolean(state.prefs.autoSubDownload && state.currentSubtitles.length);
    state.dlSelectedSubUrls = new Set();

    if (state.dlIncludeSub && state.currentSubtitles.length) {
      const prefSub =
        state.currentSubtitles.find((s) => (s.lan || "").toLowerCase().startsWith(state.lang)) ||
        state.currentSubtitles.find((s) => (s.lan || "").toLowerCase().startsWith("en")) ||
        state.currentSubtitles[0];
      if (prefSub) state.dlSelectedSubUrls.add(prefSub.url);
    }

    const epTag = state.currentSe > 0 ? ` • S${state.currentSe}E${state.currentEp}` : "";
    $("dlSheetTitle").textContent = `Download: ${state.currentItem.title}${epTag}`;
    $("dlSheetSubtitle").textContent = state.isAndroidApp
      ? "Saves in MovieFox • Watch partial downloads offline"
      : "Direct CDN download";

    const seriesBox = $("dlSheetSeriesBox");
    if (state.dlBatchMode) {
      seriesBox.classList.remove("hidden");
      const activeSeason =
        state.currentSeasons.find((s) => s.se === state.currentSe) || state.currentSeasons[0];
      const maxEp = Math.max(1, Number(activeSeason.maxEp || 1));
      const epWrap = $("dlSheetEpisodes");
      epWrap.innerHTML = "";
      for (let ep = 1; ep <= maxEp; ep++) {
        const b = document.createElement("button");
        b.type = "button";
        b.className = "dh-ep-btn" + (state.dlSelectedEpisodes.includes(ep) ? " active" : "");
        b.textContent = `E${ep}`;
        b.onclick = () => {
          if (state.dlSelectedEpisodes.includes(ep)) {
            if (state.dlSelectedEpisodes.length > 1) {
              state.dlSelectedEpisodes = state.dlSelectedEpisodes.filter((x) => x !== ep);
            }
          } else {
            state.dlSelectedEpisodes.push(ep);
          }
          b.classList.toggle("active", state.dlSelectedEpisodes.includes(ep));
        };
        epWrap.appendChild(b);
      }
    } else {
      seriesBox.classList.add("hidden");
    }

    const qWrap = $("dlSheetQualities");
    qWrap.innerHTML = "";
    state.currentOptions.forEach((opt, idx) => {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "dh-dl-quality-item" + (idx === state.dlSelectedQualityIdx ? " active" : "");
      const sizeStr = opt.size_bytes
        ? `${(opt.size_bytes / (1024 * 1024)).toFixed(0)} MB`
        : "Adaptive Stream";
      btn.innerHTML = `
        <strong>${escapeHtml(opt.height ? `${opt.height}p ${opt.type}` : opt.label)}</strong>
        <span>${escapeHtml(opt.codec)} • ${escapeHtml(sizeStr)}</span>
      `;
      btn.onclick = () => {
        state.dlSelectedQualityIdx = idx;
        qWrap.querySelectorAll(".dh-dl-quality-item").forEach((el, i) => el.classList.toggle("active", i === idx));
      };
      qWrap.appendChild(btn);
    });

    const subBox = $("dlSheetSubBox");
    if (state.currentSubtitles.length) {
      subBox.classList.remove("hidden");
      $("dlIncludeSubChk").checked = state.dlIncludeSub;
      renderDownloadSubtitleChips();
    } else {
      subBox.classList.add("hidden");
    }

    $("downloadSheetOverlay").classList.add("open");
    notifyNativeState();
  }

  function renderDownloadSubtitleChips() {
    const wrap = $("dlSheetSubtitles");
    wrap.classList.toggle("hidden", !state.dlIncludeSub);
    wrap.innerHTML = "";
    state.currentSubtitles.forEach((sub) => {
      const b = document.createElement("button");
      b.type = "button";
      const active = state.dlSelectedSubUrls.has(sub.url);
      b.className = "dh-chip" + (active ? " sub-active" : "");
      b.textContent = sub.lanName || sub.lan || "Subtitle";
      b.onclick = () => {
        if (state.dlSelectedSubUrls.has(sub.url)) state.dlSelectedSubUrls.delete(sub.url);
        else state.dlSelectedSubUrls.add(sub.url);
        b.classList.toggle("sub-active", state.dlSelectedSubUrls.has(sub.url));
      };
      wrap.appendChild(b);
    });
  }

  function toggleDownloadSubPicker(checked) {
    state.dlIncludeSub = Boolean(checked);
    $("dlSheetSubtitles").classList.toggle("hidden", !state.dlIncludeSub);
  }

  function closeDownloadSheet() {
    state.dlSheetOpen = false;
    $("downloadSheetOverlay").classList.remove("open");
    notifyNativeState();
  }

  async function confirmDownload() {
    const chosenOpt = state.currentOptions[state.dlSelectedQualityIdx] || state.currentOptions[0];
    if (!chosenOpt) return;

    const chosenSubs = state.dlIncludeSub
      ? state.currentSubtitles.filter((s) => state.dlSelectedSubUrls.has(s.url))
      : [];

    const safeTitle = (state.currentItem.title || "MovieFox_Video").replace(/[\\/:*?"<>|]/g, "_").trim();

    if (hasBridge("startDownload")) {
      const episodesToQueue = state.dlBatchMode
        ? [...state.dlSelectedEpisodes].sort((a, b) => a - b)
        : [state.currentEp];

      closeDownloadSheet();
      showToast(
        episodesToQueue.length > 1
          ? `Queueing ${episodesToQueue.length} MovieFox downloads`
          : "Starting MovieFox download"
      );

      for (const epNum of episodesToQueue) {
        let epOpt = chosenOpt;
        let epSubs = chosenSubs;

        if (epNum !== state.currentEp && state.currentSe > 0) {
          let resolved = null;
          if (hasBridge("fetchStreamsNative")) {
            resolved = await resolveStreamsViaAndroid(
              state.currentItem.subjectId,
              state.currentItem.detailPath || "",
              state.currentSe,
              epNum
            );
          }
          if (!resolved || !(resolved.options || []).length) {
            try {
              const [pData, sData] = await Promise.all([
                apiFetch("/api/play", {
                  method: "POST",
                  headers: { "Content-Type": "application/json" },
                  body: JSON.stringify({
                    subjectId: state.currentItem.subjectId,
                    detailPath: state.currentItem.detailPath || "",
                    se: state.currentSe,
                    ep: epNum,
                  }),
                }),
                state.dlIncludeSub
                  ? apiFetch(
                      `/api/subtitles?subjectId=${encodeURIComponent(state.currentItem.subjectId)}&detailPath=${encodeURIComponent(state.currentItem.detailPath || "")}&se=${state.currentSe}&ep=${epNum}`
                    ).catch(() => ({ subtitles: [] }))
                  : Promise.resolve({ subtitles: [] }),
              ]);
              resolved = { options: pData.options || [], subtitles: sData.subtitles || [] };
            } catch (_) {
              continue;
            }
          }
          const opts = (resolved.options || []).map(normalizeOption).filter(Boolean);
          epOpt =
            opts.find((o) => o.type === chosenOpt.type && o.height === chosenOpt.height) ||
            opts.find((o) => o.type === "MP4") ||
            opts[0];
          if (state.dlIncludeSub && (resolved.subtitles || []).length) {
            const targetLans = new Set(chosenSubs.map((s) => s.lan));
            epSubs = resolved.subtitles.filter((s) => targetLans.has(s.lan));
            if (!epSubs.length) epSubs = [resolved.subtitles[0]];
          }
        }

        if (!epOpt) continue;
        const epSuffix =
          state.currentSe > 0
            ? `_S${String(state.currentSe).padStart(2, "0")}E${String(epNum).padStart(2, "0")}`
            : "";
        const qSuffix = epOpt.height ? `_${epOpt.height}p` : "";
        const payload = {
          downloadId: `${state.currentItem.subjectId}_${state.currentSe}_${epNum}_${epOpt.height || epOpt.type}`,
          subjectId: state.currentItem.subjectId,
          detailPath: state.currentItem.detailPath || "",
          title: state.currentItem.title || "Video",
          fileName: `${safeTitle}${epSuffix}${qSuffix}.mp4`,
          folderName: "MovieFox",
          posterUrl: state.currentItem.coverUrl || "",
          subjectType: state.currentItem.subjectType || 1,
          se: state.currentSe,
          ep: epNum,
          streamType: epOpt.type,
          qualityLabel: epOpt.label,
          height: epOpt.height || 0,
          sizeBytes: epOpt.size_bytes || 0,
          url: epOpt.url,
          direct_url: epOpt.direct_url,
          directUrl: epOpt.directUrl,
          headers: epOpt.headers || {},
          subtitles: epSubs,
          allStreams: state.currentOptions,
        };
        try {
          window.DekhoHatkeBridge.startDownload(JSON.stringify(payload));
        } catch (err) {
          showToast("Download bridge error: " + err.message);
        }
      }
      return;
    }

    closeDownloadSheet();
    const epTag = state.currentSe > 0 ? `_S${state.currentSe}E${state.currentEp}` : "";
    const fileName = `${safeTitle}${epTag}.mp4`;

    const webDls = readStorage(STORE_KEYS.WEB_DOWNLOADS, []);
    webDls.unshift({
      downloadId: `${state.currentItem.subjectId}_${Date.now()}`,
      title: `${state.currentItem.title}${epTag}`,
      posterUrl: state.currentItem.coverUrl || "",
      qualityLabel: chosenOpt.label,
      status: "completed",
      progress: 100,
      url: chosenOpt.direct_url,
      subtitles: chosenSubs,
      savedAt: Date.now(),
    });
    writeStorage(STORE_KEYS.WEB_DOWNLOADS, webDls.slice(0, 50));

    const a = document.createElement("a");
    a.href = chosenOpt.direct_url;
    a.download = fileName;
    a.target = "_blank";
    a.rel = "noopener noreferrer";
    document.body.appendChild(a);
    a.click();
    a.remove();

    chosenSubs.forEach((sub, idx) => {
      setTimeout(() => {
        const sa = document.createElement("a");
        sa.href = sub.url;
        sa.download = `${safeTitle}${epTag}.${sub.lan || "sub"}.srt`;
        sa.target = "_blank";
        document.body.appendChild(sa);
        sa.click();
        sa.remove();
      }, 400 * (idx + 1));
    });
    showToast(`Download triggered: ${chosenOpt.label}`);
  }

  /* -------------------- DOWNLOADS HUB, LIBRARY, MODALS -------------------- */
  function openDownloads() {
    closeDownloadSheet();
    if (hasBridge("openDownloadsActivity")) {
      try {
        window.DekhoHatkeBridge.openDownloadsActivity();
        return;
      } catch (_) {}
    }
    setActiveView("downloads");
  }

  function filterDownloads(mode) {
    state.downloadsFilter = mode;
    document.querySelectorAll(".dh-pill-tab[data-dfilter]").forEach((b) => {
      b.classList.toggle("active", b.dataset.dfilter === mode);
    });
    renderDownloadsView();
  }

  function updateDownloadBadge() {
    const activeCount = state.nativeDownloads.filter(
      (d) => d.status === "downloading" || d.status === "queued"
    ).length;
    const badge = $("activeDownloadBadge");
    if (!badge) return;
    badge.textContent = String(activeCount);
    badge.classList.toggle("hidden", activeCount <= 0);
  }

  function renderDownloadsView(refreshRecommendations = true) {
    if (state.isAndroidApp) syncNativeDownloads();
    const list = state.isAndroidApp
      ? state.nativeDownloads
      : readStorage(STORE_KEYS.WEB_DOWNLOADS, []);

    const filtered = list.filter((d) => {
      if (state.downloadsFilter === "active") {
        return d.status === "downloading" || d.status === "queued" || d.status === "paused";
      }
      if (state.downloadsFilter === "completed") return d.status === "completed";
      return true;
    });

    const container = $("downloadsListContainer");
    if (!filtered.length) {
      container.innerHTML = `
        <div class="dh-empty-box">
          <p class="dh-empty-title">Your downloads will show up here</p>
          <p class="dh-empty-sub">Downloaded videos &amp; subtitles are saved in MovieFox for offline playback.</p>
          <button type="button" class="dh-btn dh-btn-surface" onclick="DekhoApp.navigate('home')">Find more free sources</button>
        </div>`;
    } else {
      container.innerHTML = "";
      filtered.forEach((dl) => {
        const el = document.createElement("div");
        el.className = "dh-dl-item";
        const pct = Math.min(100, Math.max(0, Number(dl.progress || 0)));
        const isNativeDownload = dl.managedBy === "moviefox";
        const isSystemDownload = dl.managedBy === "system";
        const canPlay = dl.status === "completed";
        const actions = [];
        if (canPlay || !state.isAndroidApp) {
          actions.push(`
            <button type="button" class="dh-chip dh-chip-accent"
              data-download-action="play" ${canPlay ? "" : "disabled"}>
              ▶ ${canPlay ? "Play Offline" : "Downloading"}
            </button>
          `);
        }
        if (isNativeDownload) {
          if (dl.status === "downloading" || dl.status === "queued") {
            actions.push('<button type="button" class="dh-chip" data-download-action="pause">Ⅱ Pause</button>');
          } else if (dl.status === "paused" || dl.status === "failed") {
            actions.push(`<button type="button" class="dh-chip" data-download-action="resume">${dl.status === "failed" ? "↻ Retry" : "▶ Resume"}</button>`);
          }
          if (dl.status !== "cancelling") {
            actions.push(`<button type="button" class="dh-chip" data-download-action="cancel">${canPlay ? "Remove" : "Cancel"}</button>`);
          }
        } else if (isSystemDownload && dl.status !== "cancelling") {
          actions.push(`<button type="button" class="dh-chip" data-download-action="cancel">${canPlay ? "Remove" : "Cancel"}</button>`);
        }
        el.innerHTML = `
          <img class="dh-dl-thumb" ${posterImgAttrs(dl.posterUrl)} alt="">
          <div class="dh-dl-info">
            <div class="dh-dl-title">${escapeHtml(dl.title)}</div>
            <div class="dh-dl-meta">${escapeHtml(dl.qualityLabel || "HD")} • ${escapeHtml(dl.status || "ready")} ${pct < 100 ? `(${pct}%)` : ""}</div>
            <div class="dh-dl-progress"><div class="dh-dl-progress-fill" style="width:${pct}%"></div></div>
            ${dl.error ? `<div class="dh-dl-meta">${escapeHtml(dl.error)}</div>` : ""}
            <div class="dh-dl-actions">${actions.join("")}</div>
          </div>
        `;
        el.querySelectorAll("[data-download-action]").forEach((button) => {
          button.onclick = () => {
            const action = button.dataset.downloadAction;
            if (action === "play") {
              if (!canPlay) return;
              if (state.isAndroidApp && hasBridge("playDownloadedVideo")) {
                window.DekhoHatkeBridge.playDownloadedVideo(String(dl.downloadId));
              } else if (dl.url) {
                window.open(dl.url, "_blank");
              }
              return;
            }

            const bridgeMethod = {
              pause: "pauseDownload",
              resume: "resumeDownload",
              cancel: "cancelDownload",
            }[action];
            if (bridgeMethod && hasBridge(bridgeMethod)) {
              button.disabled = true;
              window.DekhoHatkeBridge[bridgeMethod](String(dl.downloadId));
            }
          };
        });
        container.appendChild(el);
      });
    }

    if (refreshRecommendations && !$("downloadsForYouGrid").children.length) refreshForYou();
  }

  async function refreshForYou() {
    const grid = $("downloadsForYouGrid");
    grid.innerHTML = '<div class="dh-center-msg">Loading recommendations...</div>';
    try {
      const randPage = Math.floor(Math.random() * 4) + 1;
      const data = await apiFetch(`/api/ranking?page=${randPage}&perPage=12`);
      grid.innerHTML = "";
      (data.items || []).forEach((it) => grid.appendChild(createPosterCard(it)));
    } catch (_) {
      grid.innerHTML = '<div class="dh-center-msg">Could not load recommendations.</div>';
    }
  }

  function saveWatchProgress(explicitTime = null, explicitDur = null) {
    if (!state.currentItem || !state.currentItem.subjectId || state.playingTrailer) return;
    const video = $("videoPlayer");
    const curTime =
      explicitTime !== null
        ? Math.floor(explicitTime)
        : video && Number.isFinite(video.currentTime)
          ? Math.floor(video.currentTime)
          : 0;
    const dur =
      explicitDur !== null
        ? Math.floor(explicitDur)
        : video && Number.isFinite(video.duration)
          ? Math.floor(video.duration)
          : 0;

    const list = readStorage(STORE_KEYS.HISTORY, []).filter(
      (x) => x.subjectId !== state.currentItem.subjectId
    );
    list.unshift({
      ...state.currentItem,
      lastSe: state.currentSe,
      lastEp: state.currentEp,
      currentTime: curTime,
      duration: dur,
      updatedAt: Date.now(),
    });
    writeStorage(STORE_KEYS.HISTORY, list.slice(0, 80));
  }

  function getSavedProgress(subjectId, se, ep) {
    const found = readStorage(STORE_KEYS.HISTORY, []).find((x) => x.subjectId === subjectId);
    if (!found) return 0;
    if (Number(found.lastSe || 0) === Number(se || 0) && Number(found.lastEp || 0) === Number(ep || 0)) {
      return Number(found.currentTime || 0);
    }
    return 0;
  }

  function updateWatchlistButton() {
    if (!state.currentItem) return;
    const exists = readStorage(STORE_KEYS.WATCHLIST, []).some(
      (x) => x.subjectId === state.currentItem.subjectId
    );
    $("actionWatchlistBtn").classList.toggle("active", exists);
    $("watchlistBtnLabel").textContent = exists ? "Saved" : "Watchlist";
  }

  function toggleWatchlist() {
    if (!state.currentItem || !state.currentItem.subjectId) return;
    let list = readStorage(STORE_KEYS.WATCHLIST, []);
    if (list.some((x) => x.subjectId === state.currentItem.subjectId)) {
      list = list.filter((x) => x.subjectId !== state.currentItem.subjectId);
      showToast("Removed from Watchlist");
    } else {
      list.unshift({ ...state.currentItem, savedAt: Date.now() });
      showToast("Added to Watchlist");
    }
    writeStorage(STORE_KEYS.WATCHLIST, list.slice(0, 200));
    updateWatchlistButton();
  }

  function switchMeTab(tabName) {
    document.querySelectorAll("#viewMe .dh-utab").forEach((b) => {
      b.classList.toggle("active", b.dataset.mtab === tabName);
    });
    document.querySelectorAll("#viewMe .dh-tab-pane").forEach((p) => {
      p.classList.toggle("active", p.id === `mtab-${tabName}`);
    });
  }

  function renderMeLibrary() {
    const hist = readStorage(STORE_KEYS.HISTORY, []);
    const hGrid = $("meHistoryGrid");
    hGrid.innerHTML = hist.length ? "" : '<div class="dh-center-msg">Your watch history is empty.</div>';
    hist.forEach((it) => hGrid.appendChild(createPosterCard(it)));

    const wl = readStorage(STORE_KEYS.WATCHLIST, []);
    const wGrid = $("meWatchlistGrid");
    wGrid.innerHTML = wl.length ? "" : '<div class="dh-center-msg">No saved movies or series yet.</div>';
    wl.forEach((it) => wGrid.appendChild(createPosterCard(it)));
  }

  function clearHistory() { writeStorage(STORE_KEYS.HISTORY, []); renderMeLibrary(); showToast("Watch history cleared"); }
  function clearWatchlist() { writeStorage(STORE_KEYS.WATCHLIST, []); renderMeLibrary(); showToast("Watchlist cleared"); }

  function savePreference(key, val) {
    state.prefs[key] = val;
    writeStorage(STORE_KEYS.PREFS, state.prefs);
    showToast("Preference saved");
  }

  function changeLocale(lang) {
    applyLocaleUI(lang);
    try { localStorage.setItem(STORE_KEYS.USER_LANG, state.lang); } catch (_) {}
    state.channelCache.clear();
    state.hotKeywords = [];
    state.hotChartCache = {};
    showToast(`Language switched to ${state.lang.toUpperCase()}`);
    if (state.activeView === "home") switchChannel(state.currentChannel, true);
  }

  async function openActorModal(star) {
    $("actorModal").classList.add("open");
    $("actorName").textContent = star.name || "Actor";
    $("actorBio").textContent = star.character ? `Role: ${star.character}` : "Loading filmography...";
    $("actorAvatar").src = star.avatarUrl || "";
    $("actorAvatar").referrerPolicy = "no-referrer";
    $("actorGrid").innerHTML = '<div class="dh-center-msg">Loading titles...</div>';
    notifyNativeState();
    try {
      const qs = new URLSearchParams({ staffId: star.staffId || "", detailPath: star.detailPath || "", name: star.name || "" });
      const data = await apiFetch(`/api/actor?${qs.toString()}`);
      if (data.bio) $("actorBio").textContent = data.bio;
      const grid = $("actorGrid");
      const items = data.items || [];
      grid.innerHTML = items.length ? "" : '<div class="dh-center-msg">No titles found.</div>';
      items.forEach((it) => grid.appendChild(createPosterCard(it)));
    } catch (_) {
      $("actorGrid").innerHTML = '<div class="dh-center-msg">Failed to load filmography.</div>';
    }
  }

  function closeActorModal() { $("actorModal").classList.remove("open"); notifyNativeState(); }
  function openUrlModal() { $("urlModal").classList.add("open"); setTimeout(() => $("directUrlInput").focus(), 100); notifyNativeState(); }
  function closeUrlModal() { $("urlModal").classList.remove("open"); notifyNativeState(); }

  async function openDirectUrl() {
    const raw = $("directUrlInput").value.trim();
    if (!raw) return;
    try {
      const data = await apiFetch("/api/parse-url", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ url: raw }),
      });
      closeUrlModal();
      $("directUrlInput").value = "";
      openItem(data.item, data.se, data.ep);
    } catch (err) {
      showToast(err.message || "Invalid MovieBox URL");
    }
  }

  function shareCurrentItem() {
    if (!state.currentItem) return;
    const title = state.currentItem.title || "MovieFox";
    const shareUrl = `${window.location.origin}/?id=${encodeURIComponent(state.currentItem.subjectId)}&path=${encodeURIComponent(state.currentItem.detailPath || "")}`;
    const text = `Watch ${title} on MovieFox`;
    if (hasBridge("shareContent")) return window.DekhoHatkeBridge.shareContent(title, text, shareUrl);
    if (navigator.share) return navigator.share({ title, text, url: shareUrl }).catch(() => {});
    if (navigator.clipboard) navigator.clipboard.writeText(shareUrl).then(() => showToast("Link copied!"));
  }

  function closeDetail() {
    const prev = state.viewHistory.length > 1 ? state.viewHistory[state.viewHistory.length - 2] : "home";
    state.viewHistory.pop();
    setActiveView(prev === "detail" ? "home" : prev, false);
  }

  /* -------------------- NATIVE -> WEB CALLBACKS -------------------- */
  window.DekhoAppNative = {
    onMaintenanceState(enabled, message) {
      const overlay = $("maintenanceOverlay");
      const messageEl = $("maintenanceMessage");
      if (!overlay || !messageEl) return;
      const isEnabled = Boolean(enabled);
      messageEl.textContent = String(message || "MovieFox is temporarily unavailable. Please try again soon.");
      overlay.classList.toggle("hidden", !isEnabled);
      document.body.classList.toggle("dh-maintenance-active", isEnabled);
    },

    onApiResponse(callId, payloadJson) {
      const pending = state.pendingApiRequests.get(callId);
      if (!pending) return;
      state.pendingApiRequests.delete(callId);
      try {
        const parsed = typeof payloadJson === "string" ? JSON.parse(payloadJson) : payloadJson;
        pending.resolve(parsed);
      } catch (_) {
        pending.reject(new Error("Invalid native API response"));
      }
    },

    handleBackPress() {
      if (state.dlSheetOpen) { closeDownloadSheet(); return true; }
      if ($("actorModal").classList.contains("open")) { closeActorModal(); return true; }
      if ($("urlModal").classList.contains("open")) { closeUrlModal(); return true; }
      if (state.searchOpen) { closeSearchOverlay(); return true; }
      if (state.activeView === "detail") { closeDetail(); return true; }
      if (state.activeView !== "home") { setActiveView("home", false); return true; }
      return false;
    },

    onStreamsResolved(callId, payloadJson) {
      const resolver = state.pendingNativeResolvers.get(callId);
      if (!resolver) return;
      state.pendingNativeResolvers.delete(callId);
      try {
        const parsed = typeof payloadJson === "string" ? JSON.parse(payloadJson) : payloadJson;
        resolver(parsed);
      } catch (_) {
        resolver(null);
      }
    },

    onPlaybackProgress(subjectId, se, ep, positionSec, durationSec) {
      if (state.currentItem && state.currentItem.subjectId === String(subjectId)) {
        state.currentSe = Number(se || 0);
        state.currentEp = Number(ep || 0);
        state.savedResumeSec = Number(positionSec || 0);
        saveWatchProgress(positionSec, durationSec);
      }
    },

    onEpisodeChanged(subjectId, se, ep) {
      if (state.currentItem && state.currentItem.subjectId === String(subjectId)) {
        state.currentSe = Number(se || 0);
        state.currentEp = Number(ep || 0);
        renderSeriesControls();
      }
    },

    onDownloadStatusUpdate(downloadsJson) {
      try {
        const parsed = typeof downloadsJson === "string" ? JSON.parse(downloadsJson) : downloadsJson;
        if (Array.isArray(parsed)) {
          state.nativeDownloads = parsed;
          updateDownloadBadge();
          if (state.activeView === "downloads") renderDownloadsView();
        }
      } catch (_) {}
    },

    onVoiceSearchResult(query) {
      if (!query) return;
      if (!state.searchOpen) openSearchOverlay();
      $("searchInput").value = query;
      executeSearch(1);
    },

    openDetailById(subjectId, detailPath = "", se = null, ep = null) {
      openItem(
        { subjectId: String(subjectId), detailPath: String(detailPath || ""), title: "Loading...", subjectType: se ? 2 : 1 },
        se,
        ep
      );
    },
  };

  window.DekhoApp = {
    navigate: (v) => setActiveView(v),
    switchChannel, stepCarousel, loadMoreChannel, openFilterView, setFilterChannel,
    applyFilters, resetFilters, openSearchOverlay, closeSearchOverlay, onSearchInput,
    executeSearch, clearSearchInput, clearRecentSearches, switchHotChart, filterSearchType,
    triggerVoiceSearch, closeDetail, playCurrentVideo, toggleTrailer, stepEpisode,
    setPlaybackSpeed, resumeSavedPosition, toggleDescription, switchDetailTab,
    loadMoreRelated, loadMoreReviews, toggleWatchlist, shareCurrentItem,
    openDownloadSheet, closeDownloadSheet, toggleDownloadSubPicker, confirmDownload,
    openDownloads, filterDownloads, refreshForYou, switchMeTab, clearHistory,
    clearWatchlist, savePreference, changeLocale, closeActorModal, openUrlModal,
    closeUrlModal, openDirectUrl,
  };

  function bindWebVideoEvents() {
    const video = $("videoPlayer");
    if (!video) return;
    video.addEventListener("timeupdate", () => {
      if (video.currentTime > 5 && Math.floor(video.currentTime) % 10 === 0) saveWatchProgress();
    });
    video.addEventListener("ended", () => {
      saveWatchProgress();
      if (!state.playingTrailer && $("autoNextChk").checked && state.currentSeasons.length) stepEpisode(1);
    });
  }

  window.addEventListener("DOMContentLoaded", () => {
    initLiquidDock();
    detectAndroidBridge();
    initUserIdentity();
    bindWebVideoEvents();
    const welcomeWasAcknowledged = readStorage(STORE_KEYS.WELCOME_ACKNOWLEDGED, false);
    showFirstRunDialog();
    if (welcomeWasAcknowledged && hasBridge("requestNotificationPermission")) {
      window.DekhoHatkeBridge.requestNotificationPermission();
    }
    window.setInterval(() => {
      if (state.isAndroidApp && state.activeView === "downloads") {
        syncNativeDownloads(true);
      }
    }, 1800);
    setupInfiniteScroll();

    const qs = new URLSearchParams(window.location.search);
    const deepId = qs.get("id");
    if (deepId) {
      openItem(
        { subjectId: deepId, detailPath: qs.get("path") || "", title: "Loading...", subjectType: qs.get("se") ? 2 : 1 },
        qs.get("se") ? Number(qs.get("se")) : null,
        qs.get("ep") ? Number(qs.get("ep")) : null
      );
    } else {
      switchChannel("trending");
    }
  });
})();
