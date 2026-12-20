import json
import re
import threading
import uuid
from collections import OrderedDict
from urllib.parse import parse_qs, urljoin, urlparse
from flask import (
    Flask,
    Response,
    jsonify,
    render_template_string,
    request,
    stream_with_context,
    url_for,
)
import requests
from requests.adapters import HTTPAdapter

app = Flask(__name__)

USER_AGENT = (
    "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/157.0.0.0 Safari/537.36"
)

API_HOSTS = [
    "https://h5-api.aoneroom.com",
    "https://moviebox01.com",
    "https://mzfi.me",
]

PLAY_HOSTS = [
    "https://mzfi.me",
    "https://moviebox01.com",
    "https://h5-api.aoneroom.com",
]

# Extended peer hosts observed in MovieBox Nuxt config (used by extended endpoints)
EXTENDED_API_HOSTS = API_HOSTS + [
    "https://123movienow.cc",
]

SEED_SUBJECT_ID = "6345447110997328152"

AUTH_STATE = {
    "token": "",
    "u_aid": str(uuid.uuid4()),
}

SUPPORTED_LOCALES = [
    {"code": "en", "name": "English", "dir": "ltr"},
    {"code": "ar", "name": "العربية", "dir": "rtl"},
    {"code": "fr", "name": "Français", "dir": "ltr"},
    {"code": "id", "name": "Bahasa Indonesia", "dir": "ltr"},
    {"code": "hi", "name": "हिन्दी", "dir": "ltr"},
    {"code": "ur", "name": "اردو", "dir": "rtl"},
    {"code": "fil", "name": "Filipino", "dir": "ltr"},
]

CURRENT_LOCALE = {"lang": "en"}
_EMBEDDED_SERVER = None
_EMBEDDED_SERVER_LOCK = threading.Lock()


def start_embedded_server(port=8765):
    global _EMBEDDED_SERVER
    with _EMBEDDED_SERVER_LOCK:
        if _EMBEDDED_SERVER is not None:
            return f"http://127.0.0.1:{port}"

        from werkzeug.serving import make_server

        server = make_server("127.0.0.1", int(port), app, threaded=True)
        thread = threading.Thread(target=server.serve_forever, daemon=True)
        thread.start()
        _EMBEDDED_SERVER = server
        threading.Thread(target=refresh_guest_token, daemon=True).start()
        return f"http://127.0.0.1:{port}"


def stop_embedded_server():
    global _EMBEDDED_SERVER
    with _EMBEDDED_SERVER_LOCK:
        if _EMBEDDED_SERVER is not None:
            _EMBEDDED_SERVER.shutdown()
            _EMBEDDED_SERVER.server_close()
            _EMBEDDED_SERVER = None


@app.before_request
def apply_request_locale():
    requested_locale = (
        request.headers.get("X-User-Lang")
        or request.args.get("lang")
        or ""
    ).strip().lower()
    if requested_locale:
        match = next(
            (locale for locale in SUPPORTED_LOCALES if locale["code"] == requested_locale),
            None,
        )
        if match:
            CURRENT_LOCALE["lang"] = match["code"]


@app.after_request
def attach_user_token(response):
    response.headers["X-User-Token"] = AUTH_STATE["token"]
    return response


@app.route("/api/health")
def api_health():
    return jsonify({"status": "ok"})


DEFAULT_FILTER_OPTIONS = {
    "genres": [
        "All", "Action", "Adventure", "Animation", "Biography", "Comedy",
        "Crime", "Documentary", "Drama", "Family", "Fantasy", "History",
        "Horror", "Music", "Mystery", "Romance", "Sci-Fi", "Sport",
        "Thriller", "War", "Western",
    ],
    "countries": [
        "All", "United States", "India", "Korea", "China", "Japan",
        "United Kingdom", "France", "Spain", "Thailand", "Philippines",
        "Indonesia", "Turkey", "Germany", "Canada", "Italy", "Russia",
    ],
    "years": ["All"] + [str(y) for y in range(2026, 1999, -1)],
    "sorts": [
        {"value": "ForYou", "label": "For You"},
        {"value": "Hottest", "label": "Most Popular"},
        {"value": "Latest", "label": "Latest Release"},
        {"value": "Rating", "label": "Top Rated"},
    ],
}

# Keep bounded cache of active proxied streams for Termux RAM efficiency
ACTIVE_STREAMS = OrderedDict()
MAX_STREAMS = 200

session = requests.Session()
adapter = HTTPAdapter(pool_connections=30, pool_maxsize=30)
session.mount("http://", adapter)
session.mount("https://", adapter)

HTML_PAGE = r"""<!DOCTYPE html>
<html lang="en" dir="ltr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>MovieBox Localhost</title>
  <script src="https://cdn.jsdelivr.net/npm/dashjs@4.7.4/dist/dash.all.min.js"></script>
  <script src="https://cdn.jsdelivr.net/npm/hls.js@1.5.15/dist/hls.min.js"></script>
  <style>
    * { box-sizing: border-box; }
    body {
      margin: 0; background: #0b0d12; color: #f3f4f6;
      font-family: system-ui, -apple-system, sans-serif;
    }
    header {
      position: sticky; top: 0; z-index: 50;
      background: rgba(15, 18, 25, 0.96); backdrop-filter: blur(8px);
      border-bottom: 1px solid #1f2430; padding: 10px 14px 8px;
    }
    .nav-inner {
      max-width: 1180px; margin: 0 auto;
      display: flex; gap: 8px; align-items: center; flex-wrap: wrap;
    }
    .brand {
      font-size: 18px; font-weight: 800; color: #38bdf8;
      cursor: pointer; margin-right: 6px; user-select: none;
    }
    .search-box {
      flex: 1 1 220px; display: flex; gap: 6px; position: relative;
    }
    input, select {
      width: 100%; padding: 9px 12px; border-radius: 8px;
      border: 1px solid #2d3444; background: #131722; color: #fff; font-size: 14px;
    }
    select { width: auto; cursor: pointer; }
    button {
      padding: 9px 14px; border: 0; border-radius: 8px;
      background: #2563eb; color: #fff; font-weight: 600;
      cursor: pointer; font-size: 13px; white-space: nowrap;
 8   }
    button.ghost { background: #1e2432; color: #d1d5db; border: 1px solid #2d3444; }
    button.ghost.active { background: #2563eb; border-color: #60a5fa; color: #fff; }
    button.accent { background: #059669; color: #fff; }
    button:disabled { opacity: 0.5; cursor: not-allowed; }
    main { max-width: 1180px; margin: 0 auto; padding: 14px; }

    /* Search autocomplete dropdown */
    .search-dropdown {
      display: none; position: absolute; top: calc(100% + 6px); left: 0; right: 0;
      background: #141821; border: 1px solid #2d3444; border-radius: 10px;
      box-shadow: 0 12px 30px rgba(0,0,0,0.65); z-index: 80;
      max-height: 360px; overflow-y: auto; padding: 8px;
    }
    .search-dropdown.open { display: block; }
    .suggest-head {
      font-size: 11px; color: #9ca3af; text-transform: uppercase;
      letter-spacing: 0.4px; margin: 4px 6px 6px;
    }
    .suggest-item {
      padding: 8px 10px; border-radius: 7px; cursor: pointer;
      display: flex; align-items: center; justify-content: space-between; gap: 8px;
      font-size: 13px; color: #e5e7eb;
    }
    .suggest-item:hover { background: #1f2533; }
    .hot-chips { display: flex; flex-wrap: wrap; gap: 6px; padding: 4px; }
    .hot-chip {
      background: #1f2533; border: 1px solid #323a4d; color: #cbd5e1;
      padding: 5px 10px; border-radius: 999px; font-size: 12px; cursor: pointer;
    }
    .hot-chip:hover { border-color: #38bdf8; color: #fff; }

    /* Channel Navigation Strip */
    .channel-bar {
      max-width: 1180px; margin: 8px auto 0;
      display: flex; gap: 6px; overflow-x: auto; padding-bottom: 2px;
      scrollbar-width: none;
    }
    .channel-bar::-webkit-scrollbar { display: none; }
    .channel-tab {
      background: #151a26; border: 1px solid #262d3d; color: #cbd5e1;
      padding: 6px 13px; border-radius: 999px; font-size: 13px; font-weight: 600;
      cursor: pointer; white-space: nowrap;
    }
    .channel-tab.active {
      background: linear-gradient(120deg, #2563eb, #0ea5e9);
      border-color: transparent; color: #fff;
    }

    /* Filter Bar */
    .filter-bar {
      display: none; flex-wrap: wrap; gap: 8px; align-items: center;
      background: #141821; border: 1px solid #1f2430; border-radius: 10px;
      padding: 10px 12px; margin-bottom: 16px;
    }
    .filter-bar.open { display: flex; }
    .filter-bar select { padding: 7px 10px; font-size: 13px; }

    /* Player section */
    #watchSection { display: none; margin-bottom: 24px; }
    .player-card {
      background: #141821; border: 1px solid #1f2430;
      border-radius: 12px; overflow: hidden;
    }
    video {
      width: 100%; max-height: 68vh; background: #000; display: block;
    }
    .player-body { padding: 14px; }
    .watch-top {
      display: flex; justify-content: space-between; align-items: flex-start;
      gap: 10px; flex-wrap: wrap;
    }
    .watch-actions { display: flex; gap: 6px; flex-wrap: wrap; align-items: center; }
    .watch-title { margin: 0; font-size: 20px; font-weight: 700; }
    .watch-meta {
      font-size: 12px; color: #9ca3af; margin-top: 4px;
      display: flex; gap: 10px; flex-wrap: wrap;
    }
    .watch-desc {
      font-size: 13px; color: #cbd5e1; margin: 10px 0 0; line-height: 1.45;
    }
    #status {
      font-size: 13px; color: #93c5fd; margin: 10px 0 6px; word-break: break-word;
    }
    .toolbar-row {
      display: flex; gap: 8px; flex-wrap: wrap; align-items: center;
      margin-top: 10px; padding-top: 10px; border-top: 1px solid #1f2430;
    }
    .toolbar-row select { padding: 6px 8px; font-size: 12px; }
    .label-row {
      font-size: 12px; color: #9ca3af; font-weight: 600;
      margin: 12px 0 6px; text-transform: uppercase; letter-spacing: 0.4px;
    }
    .chip-row { display: flex; gap: 7px; flex-wrap: wrap; }
    .chip {
      background: #1f2533; border: 1px solid #323a4d; color: #e5e7eb;
      padding: 7px 12px; border-radius: 8px; font-size: 13px;
    }
    .chip.active { background: #16a34a; border-color: #22c55e; color: #fff; }
    .chip.sub-active { background: #0284c7; border-color: #38bdf8; color: #fff; }
    .ep-grid {
      display: flex; gap: 6px; flex-wrap: wrap; max-height: 150px; overflow-y: auto;
    }
    .ep-btn {
      min-width: 44px; padding: 7px 10px; background: #1f2533;
      border: 1px solid #323a4d; color: #e5e7eb; border-radius: 6px; font-size: 12px;
    }
    .ep-btn.active { background: #2563eb; border-color: #60a5fa; }

    /* Detail Tabs (More Like This / Cast / Reviews) */
    .detail-tabs {
      display: flex; gap: 8px; border-bottom: 1px solid #1f2430;
      margin: 22px 0 14px; padding-bottom: 8px; flex-wrap: wrap;
    }
    .detail-tab-btn {
      background: #141821; border: 1px solid #262d3d; color: #cbd5e1;
      padding: 7px 14px; border-radius: 8px; font-size: 13px; font-weight: 600;
    }
    .detail-tab-btn.active { background: #2563eb; border-color: #3b82f6; color: #fff; }
    .tab-pane { display: none; }
    .tab-pane.active { display: block; }

    /* Cast Grid */
    .cast-grid {
      display: grid; grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
      gap: 12px;
    }
    .cast-card {
      background: #141821; border: 1px solid #1f2430; border-radius: 10px;
      padding: 10px 8px; text-align: center; cursor: pointer;
      transition: transform 0.15s, border-color 0.15s;
    }
    .cast-card:hover { transform: translateY(-2px); border-color: #38bdf8; }
    .cast-avatar {
      width: 68px; height: 68px; border-radius: 50%; object-fit: cover;
      background: #1f2533; margin: 0 auto 8px; display: block;
    }
    .cast-name { font-size: 13px; font-weight: 600; color: #f3f4f6; }
    .cast-role { font-size: 11px; color: #9ca3af; margin-top: 3px; }

    /* Reviews List */
    .review-list { display: flex; flex-direction: column; gap: 10px; }
    .review-card {
      background: #141821; border: 1px solid #1f2430; border-radius: 10px;
      padding: 12px; display: flex; gap: 10px; align-items: flex-start;
    }
    .review-avatar {
      width: 38px; height: 38px; border-radius: 50%; object-fit: cover;
      background: #1f2533; flex-shrink: 0;
    }
    .review-body { flex: 1; min-width: 0; }
    .review-user { font-size: 13px; font-weight: 700; color: #e5e7eb; }
    .review-time { font-size: 11px; color: #9ca3af; margin-left: 8px; font-weight: 400; }
    .review-text { font-size: 13px; color: #cbd5e1; margin: 6px 0; line-height: 1.45; word-break: break-word; }
    .review-stats { font-size: 11px; color: #9ca3af; display: flex; gap: 12px; }

    /* Sections & poster grid */
    .section-block { margin-bottom: 26px; }
    .section-head {
      display: flex; justify-content: space-between; align-items: center;
      margin-bottom: 12px; gap: 8px; flex-wrap: wrap;
    }
    .section-title { margin: 0; font-size: 18px; font-weight: 700; }
    .grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(135px, 1fr));
      gap: 12px;
    }
    .card {
      background: #141821; border: 1px solid #1f2430; border-radius: 10px;
      overflow: hidden; cursor: pointer; transition: transform 0.15s, border-color 0.15s;
      display: flex; flex-direction: column;
    }
    .card:hover { transform: translateY(-2px); border-color: #38bdf8; }
    .poster-wrap {
      position: relative; width: 100%; aspect-ratio: 2 / 3; background: #1d2230;
      overflow: hidden;
    }
    .poster-wrap img {
      width: 100%; height: 100%; object-fit: cover; display: block;
    }
    .badge-tl, .badge-tr, .badge-bl, .badge-rank {
      position: absolute; font-size: 11px; font-weight: 700;
      padding: 2px 6px; border-radius: 5px; background: rgba(0,0,0,0.78);
    }
    .badge-tl { top: 6px; left: 6px; color: #fbbf24; }
    .badge-tr { top: 6px; right: 6px; color: #38bdf8; }
    .badge-bl { bottom: 6px; left: 6px; color: #e5e7eb; }
    .badge-rank {
      bottom: 6px; right: 6px; background: linear-gradient(135deg, #f59e0b, #ef4444);
      color: #fff; font-size: 12px;
    }
    .progress-bar-bg {
      position: absolute; bottom: 0; left: 0; right: 0; height: 4px;
      background: rgba(255,255,255,0.2);
    }
    .progress-bar-fill { height: 100%; background: #38bdf8; }
    .card-info { padding: 8px; }
    .card-title {
      font-size: 13px; font-weight: 600; line-height: 1.3;
      display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
      overflow: hidden;
    }
    .card-sub { font-size: 11px; color: #9ca3af; margin-top: 4px; }

    /* Actor Modal */
    .modal-overlay {
      display: none; position: fixed; inset: 0; z-index: 100;
      background: rgba(0,0,0,0.78); backdrop-filter: blur(4px);
      padding: 18px; overflow-y: auto;
    }
    .modal-overlay.open { display: block; }
    .modal-box {
      max-width: 920px; margin: 20px auto; background: #141821;
      border: 1px solid #2d3444; border-radius: 14px; padding: 16px;
    }
    .actor-head {
      display: flex; gap: 14px; align-items: center; flex-wrap: wrap;
      margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid #1f2430;
    }
    .actor-head img {
      width: 78px; height: 78px; border-radius: 50%; object-fit: cover; background: #1f2533;
    }

    .url-bar {
      display: none; max-width: 1180px; margin: 8px auto 0;
      gap: 6px; flex-wrap: wrap;
    }
    .url-bar.open { display: flex; }
    .center-msg {
      text-align: center; padding: 28px 10px; color: #9ca3af; font-size: 14px;
    }
    .load-more-wrap { text-align: center; margin-top: 14px; }
  </style>
</head>
<body>
  <header>
    <div class="nav-inner">
      <div class="brand" onclick="switchChannel('home')">MovieBox</div>
      <div class="search-box">
        <input id="searchInput" type="text" autocomplete="off"
          placeholder="Search movies, series & actors..."
          onfocus="openSearchDropdown()"
          oninput="onSearchInput()"
          onkeydown="if(event.key==='Enter'){closeSearchDropdown();doSearch(1);}">
        <button onclick="closeSearchDropdown();doSearch(1)">Search</button>
        <div id="searchDropdown" class="search-dropdown"></div>
      </div>
      <select id="localeSelect" title="Language" onchange="changeLocale(this.value)">
        <option value="en">EN</option>
        <option value="hi">हिन्दी</option>
        <option value="ar">العربية</option>
        <option value="fr">FR</option>
        <option value="id">ID</option>
        <option value="ur">اردو</option>
        <option value="fil">FIL</option>
      </select>
      <button class="ghost" onclick="toggleUrlBar()">Paste URL</button>
    </div>

    <div id="urlBar" class="url-bar">
      <input id="directUrlInput" style="flex:1 1 260px" type="text"
        placeholder="Paste https://moviebox01.com/detail/... or /movies/... URL">
      <button onclick="openDirectUrl()">Open Link</button>
    </div>

    <div id="channelBar" class="channel-bar">
      <button class="channel-tab active" data-ch="home" onclick="switchChannel('home')">Home</button>
      <button class="channel-tab" data-ch="movie" onclick="switchChannel('movie')">Movies</button>
      <button class="channel-tab" data-ch="tv" onclick="switchChannel('tv')">TV Shows</button>
      <button class="channel-tab" data-ch="animation" onclick="switchChannel('animation')">Animation</button>
      <button class="channel-tab" data-ch="midnight" onclick="switchChannel('midnight')">Midnight</button>
      <button class="channel-tab" data-ch="ranking" onclick="switchChannel('ranking')">Most Watched</button>
      <button class="channel-tab" data-ch="history" onclick="switchChannel('history')">History</button>
      <button class="channel-tab" data-ch="watchlist" onclick="switchChannel('watchlist')">Watchlist</button>
    </div>
  </header>

  <main>
    <!-- Watch / Player View -->
    <section id="watchSection">
      <div class="player-card">
        <video id="player" controls playsinline crossorigin="anonymous"></video>
        <div class="player-body">
          <div class="watch-top">
            <div>
              <h1 id="watchTitle" class="watch-title">Loading...</h1>
              <div id="watchMeta" class="watch-meta"></div>
            </div>
            <div class="watch-actions">
              <button id="trailerBtn" class="ghost" style="display:none" onclick="toggleTrailer()">Trailer</button>
              <button id="watchlistBtn" class="ghost" onclick="toggleWatchlistCurrent()">+ Watchlist</button>
              <button id="downloadBtn" class="accent" style="display:none" onclick="downloadCurrentMp4()">Download MP4</button>
              <button class="ghost" onclick="closeWatch()">Back to Browse</button>
            </div>
          </div>
          <div id="status">Fetching playable streams...</div>

          <div class="toolbar-row">
            <label style="font-size:12px;color:#9ca3af">Speed:</label>
            <select id="speedSelect" onchange="video.playbackRate = Number(this.value)">
              <option value="0.75">0.75x</option>
              <option value="1" selected>1x</option>
              <option value="1.25">1.25x</option>
              <option value="1.5">1.5x</option>
              <option value="2">2x</option>
            </select>
            <button id="prevEpBtn" class="ghost" style="display:none" onclick="stepEpisode(-1)">Prev Ep</button>
            <button id="nextEpBtn" class="ghost" style="display:none" onclick="stepEpisode(1)">Next Ep</button>
            <label id="autoNextWrap" style="display:none;font-size:12px;color:#cbd5e1;align-items:center;gap:5px;cursor:pointer">
              <input id="autoNextChk" type="checkbox" checked style="width:auto"> Auto-Next
            </label>
            <button id="resumeBtn" class="ghost" style="display:none" onclick="resumeSavedTime()">Resume</button>
          </div>

          <div id="dubsSection" style="display:none">
            <div class="label-row">Audio / Language Versions</div>
            <div id="dubList" class="chip-row"></div>
          </div>

          <div class="label-row">Qualities</div>
          <div id="qualities" class="chip-row"></div>

          <div id="subtitlesSection" style="display:none">
            <div class="label-row">Subtitles</div>
            <div id="subtitleList" class="chip-row"></div>
          </div>

          <div id="seriesControls" style="display:none">
            <div class="label-row">Seasons</div>
            <div id="seasonList" class="chip-row"></div>
            <div class="label-row">Episodes</div>
            <div id="episodeList" class="ep-grid"></div>
          </div>

          <p id="watchDesc" class="watch-desc"></p>
          <div id="uploadCredit" class="watch-meta" style="margin-top:8px"></div>
        </div>
      </div>

      <!-- Extended Detail Tabs below the player -->
      <div class="detail-tabs">
        <button class="detail-tab-btn active" data-tab="related" onclick="switchDetailTab('related')">More Like This</button>
        <button class="detail-tab-btn" data-tab="cast" onclick="switchDetailTab('cast')">Cast & Crew <span id="castCount"></span></button>
        <button class="detail-tab-btn" data-tab="reviews" onclick="switchDetailTab('reviews')">Reviews <span id="reviewCount"></span></button>
      </div>

      <div id="tab-related" class="tab-pane active section-block">
        <div id="relatedGrid" class="grid"></div>
        <div class="load-more-wrap">
          <button id="moreRelatedBtn" class="ghost" style="display:none" onclick="loadMoreRelated()">
            Load More Videos
          </button>
        </div>
      </div>

      <div id="tab-cast" class="tab-pane section-block">
        <div id="castGrid" class="cast-grid"></div>
      </div>

      <div id="tab-reviews" class="tab-pane section-block">
        <div id="reviewsList" class="review-list"></div>
        <div class="load-more-wrap">
          <button id="moreReviewsBtn" class="ghost" style="display:none" onclick="loadMoreReviews()">
            Load More Reviews
          </button>
        </div>
      </div>
    </section>

    <!-- Home / Channel / Search Browse View -->
    <section id="browseSection">
      <div id="filterBar" class="filter-bar">
        <select id="filterGenre" onchange="applyBrowseFilters(1)"></select>
        <select id="filterCountry" onchange="applyBrowseFilters(1)"></select>
        <select id="filterYear" onchange="applyBrowseFilters(1)"></select>
        <select id="filterSort" onchange="applyBrowseFilters(1)"></select>
        <button class="ghost" onclick="resetBrowseFilters()">Reset</button>
      </div>
      <div id="browseContainer"><div class="center-msg">Loading videos...</div></div>
    </section>
  </main>

  <!-- Actor Filmography Modal -->
  <div id="actorModal" class="modal-overlay" onclick="if(event.target===this) closeActorModal()">
    <div class="modal-box">
      <div class="actor-head">
        <img id="actorAvatar" src="" alt="">
        <div style="flex:1">
          <h2 id="actorName" style="margin:0;font-size:19px"></h2>
          <div id="actorSub" style="font-size:12px;color:#9ca3af;margin-top:4px"></div>
        </div>
        <button class="ghost" onclick="closeActorModal()">Close</button>
      </div>
      <div id="actorGrid" class="grid"></div>
    </div>
  </div>

  <script>
    const video = document.getElementById("player");
    const statusEl = document.getElementById("status");
    const qualitiesEl = document.getElementById("qualities");
    const watchSection = document.getElementById("watchSection");
    const browseSection = document.getElementById("browseSection");
    const browseContainer = document.getElementById("browseContainer");
    const relatedGrid = document.getElementById("relatedGrid");
    const moreRelatedBtn = document.getElementById("moreRelatedBtn");

    let dashPlayer = null;
    let hlsPlayer = null;
    let currentDashStreamId = null;

    let currentItem = null;
    let currentSeasons = [];
    let currentSe = 0;
    let currentEp = 0;
    let relatedPage = 1;
    let lastSearchKeyword = "";
    let searchPage = 1;

    // Extended state
    let currentChannel = "home";
    let browsePage = 1;
    let rankingPage = 1;
    let rankingType = 0;
    let currentTrailer = null;
    let playingTrailer = false;
    let currentMp4Option = null;
    let currentReviewsPager = { hasMore: false, nextPage: "" };
    let currentReviewsPage = 1;
    let savedResumeSeconds = 0;
    let hotSearchesCache = [];
    let suggestTimer = null;
    let filterOptionsLoaded = false;

    const HISTORY_KEY = "mb_local_history_v1";
    const WATCHLIST_KEY = "mb_local_watchlist_v1";

    function setStatus(msg) { statusEl.textContent = msg; }

    function toggleUrlBar() {
      document.getElementById("urlBar").classList.toggle("open");
    }

    function resetPlayers() {
      if (dashPlayer) { dashPlayer.reset(); dashPlayer = null; }
      if (hlsPlayer) { hlsPlayer.destroy(); hlsPlayer = null; }
      currentDashStreamId = null;
      currentMp4Option = null;
      document.getElementById("downloadBtn").style.display = "none";
      video.pause();
      video.querySelectorAll("track").forEach(t => t.remove());
      video.removeAttribute("src");
      video.load();
    }

    function closeWatch() {
      saveWatchProgress();
      resetPlayers();
      playingTrailer = false;
      watchSection.style.display = "none";
      browseSection.style.display = "block";
      window.scrollTo({ top: 0, behavior: "smooth" });
    }

    /* ---------- LocalStorage History & Watchlist ---------- */
    function readStore(key) {
      try { return JSON.parse(localStorage.getItem(key) || "[]"); }
      catch (_) { return []; }
    }
    function writeStore(key, arr) {
      try { localStorage.setItem(key, JSON.stringify(arr)); } catch (_) {}
    }

    function saveWatchProgress() {
      if (!currentItem || !currentItem.subjectId || playingTrailer) return;
      const list = readStore(HISTORY_KEY).filter(x => x.subjectId !== currentItem.subjectId);
      const curTime = Number.isFinite(video.currentTime) ? Math.floor(video.currentTime) : 0;
      const dur = Number.isFinite(video.duration) ? Math.floor(video.duration) : 0;
      list.unshift({
        ...currentItem,
        lastSe: currentSe,
        lastEp: currentEp,
        currentTime: curTime,
        duration: dur,
        updatedAt: Date.now()
      });
      writeStore(HISTORY_KEY, list.slice(0, 60));
    }

    function getSavedProgress(subjectId, se, ep) {
      const found = readStore(HISTORY_KEY).find(x => x.subjectId === subjectId);
      if (!found) return 0;
      if (Number(found.lastSe || 0) === Number(se || 0) && Number(found.lastEp || 0) === Number(ep || 0)) {
        return Number(found.currentTime || 0);
      }
      return 0;
    }

    function isInWatchlist(subjectId) {
      return readStore(WATCHLIST_KEY).some(x => x.subjectId === subjectId);
    }

    function updateWatchlistBtn() {
      const btn = document.getElementById("watchlistBtn");
      if (!currentItem) return;
      const saved = isInWatchlist(currentItem.subjectId);
      btn.textContent = saved ? "✓ In Watchlist" : "+ Watchlist";
      btn.classList.toggle("active", saved);
    }

    function toggleWatchlistCurrent() {
      if (!currentItem || !currentItem.subjectId) return;
      let list = readStore(WATCHLIST_KEY);
      if (list.some(x => x.subjectId === currentItem.subjectId)) {
        list = list.filter(x => x.subjectId !== currentItem.subjectId);
      } else {
        list.unshift({ ...currentItem, savedAt: Date.now() });
      }
      writeStore(WATCHLIST_KEY, list.slice(0, 200));
      updateWatchlistBtn();
    }

    // Periodically persist watch progress
    video.addEventListener("timeupdate", () => {
      if (Math.floor(video.currentTime) % 10 === 0 && video.currentTime > 5) {
        saveWatchProgress();
      }
    });
    video.addEventListener("ended", () => {
      saveWatchProgress();
      if (!playingTrailer && document.getElementById("autoNextChk").checked && currentSeasons.length) {
        stepEpisode(1);
      }
    });

    function resumeSavedTime() {
      if (savedResumeSeconds > 0 && Number.isFinite(savedResumeSeconds)) {
        video.currentTime = savedResumeSeconds;
        document.getElementById("resumeBtn").style.display = "none";
        video.play().catch(() => {});
      }
    }

    /* ---------- Cards & Rendering ---------- */
    function createCard(item, rankNum = null) {
      const card = document.createElement("div");
      card.className = "card";
      card.onclick = () => {
        closeActorModal();
        openItem(item, item.lastSe || null, item.lastEp || null);
      };

      const posterUrl = item.coverUrl
        ? `/proxy/img?url=${encodeURIComponent(item.coverUrl)}`
        : "";
      const typeTag = item.subjectType === 2 ? "Series" : "Movie";
      const year = item.releaseDate ? String(item.releaseDate).slice(0, 4) : "";
      let pct = 0;
      if (item.currentTime && item.duration && item.duration > 30) {
        pct = Math.min(100, Math.round((item.currentTime / item.duration) * 100));
      }
      const epNote = item.lastSe > 0 ? `S${item.lastSe}E${item.lastEp}` : "";

      card.innerHTML = `
        <div class="poster-wrap">
          ${posterUrl ? `<img loading="lazy" src="${posterUrl}" alt="">` : ""}
          ${item.rating ? `<span class="badge-tl">★ ${escapeHtml(item.rating)}</span>` : ""}
          ${item.corner ? `<span class="badge-tr">${escapeHtml(item.corner)}</span>` : ""}
          <span class="badge-bl">${epNote || typeTag}</span>
          ${rankNum ? `<span class="badge-rank">#${rankNum}</span>` : ""}
          ${pct > 0 ? `<div class="progress-bar-bg"><div class="progress-bar-fill" style="width:${pct}%"></div></div>` : ""}
        </div>
        <div class="card-info">
          <div class="card-title">${escapeHtml(item.title || "Untitled")}</div>
          <div class="card-sub">${escapeHtml([year, item.genre].filter(Boolean).join(" • "))}</div>
        </div>
      `;
      return card;
    }

    function escapeHtml(str) {
      return String(str || "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
    }

    function renderBrowseSections(sections, appendSearch = false) {
      if (!appendSearch) browseContainer.innerHTML = "";
      if (!sections || !sections.length) {
        browseContainer.innerHTML = '<div class="center-msg">No videos found.</div>';
        return;
      }

      sections.forEach((sec) => {
        if (!sec.items || !sec.items.length) return;
        const block = document.createElement("div");
        block.className = "section-block";

        const head = document.createElement("div");
        head.className = "section-head";
        head.innerHTML = `<h2 class="section-title">${escapeHtml(sec.title)}</h2>`;
        block.appendChild(head);

        const grid = document.createElement("div");
        grid.className = "grid";
        sec.items.forEach((it) => grid.appendChild(createCard(it)));
        block.appendChild(grid);

        browseContainer.appendChild(block);
      });
    }

    /* ---------- Channel Navigation & Filters ---------- */
    function setActiveChannelTab(ch) {
      currentChannel = ch;
      document.querySelectorAll(".channel-tab").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.ch === ch);
      });
      const showFilter = ["movie", "tv", "animation", "midnight"].includes(ch);
      document.getElementById("filterBar").classList.toggle("open", showFilter);
    }

    async function ensureFilterOptions() {
      if (filterOptionsLoaded) return;
      try {
        const res = await fetch("/api/filter-options");
        const opts = await res.json();
        fillSelect("filterGenre", opts.genres, "Genre: ");
        fillSelect("filterCountry", opts.countries, "Country: ");
        fillSelect("filterYear", opts.years, "Year: ");
        const sortSel = document.getElementById("filterSort");
        sortSel.innerHTML = "";
        (opts.sorts || []).forEach(s => {
          const o = document.createElement("option");
          o.value = s.value; o.textContent = "Sort: " + s.label;
          sortSel.appendChild(o);
        });
        filterOptionsLoaded = true;
      } catch (_) {}
    }

    function fillSelect(id, values, prefix) {
      const sel = document.getElementById(id);
      sel.innerHTML = "";
      (values || []).forEach(v => {
        const o = document.createElement("option");
        o.value = v === "All" ? "" : v;
        o.textContent = v === "All" ? `${prefix}All` : v;
        sel.appendChild(o);
      });
    }

    function resetBrowseFilters() {
      ["filterGenre", "filterCountry", "filterYear"].forEach(id => {
        document.getElementById(id).value = "";
      });
      document.getElementById("filterSort").selectedIndex = 0;
      applyBrowseFilters(1);
    }

    async function switchChannel(ch) {
      setActiveChannelTab(ch);
      closeWatch();
      if (ch === "home") {
        await loadHome();
      } else if (ch === "ranking") {
        await loadRanking(1, rankingType);
      } else if (ch === "history") {
        renderLocalCollection("Continue Watching & History", HISTORY_KEY, true);
      } else if (ch === "watchlist") {
        renderLocalCollection("My Watchlist", WATCHLIST_KEY, false);
      } else {
        await ensureFilterOptions();
        await applyBrowseFilters(1);
      }
    }

    function renderLocalCollection(title, key, isHistory) {
      const items = readStore(key);
      browseContainer.innerHTML = "";
      const block = document.createElement("div");
      block.className = "section-block";
      block.innerHTML = `
        <div class="section-head">
          <h2 class="section-title">${escapeHtml(title)} (${items.length})</h2>
          ${items.length ? `<button class="ghost" onclick="clearLocalCollection('${key}','${escapeHtml(title)}',${isHistory})">Clear All</button>` : ""}
        </div>
        <div id="localGrid" class="grid"></div>
      `;
      browseContainer.appendChild(block);
      const grid = document.getElementById("localGrid");
      if (!items.length) {
        grid.innerHTML = `<div class="center-msg">Nothing saved here yet.</div>`;
        return;
      }
      items.forEach(it => grid.appendChild(createCard(it)));
    }

    function clearLocalCollection(key, title, isHistory) {
      writeStore(key, []);
      renderLocalCollection(title, key, isHistory);
    }

    async function applyBrowseFilters(page = 1) {
      browsePage = page;
      const genre = document.getElementById("filterGenre").value || "";
      const country = document.getElementById("filterCountry").value || "";
      const year = document.getElementById("filterYear").value || "";
      const sort = document.getElementById("filterSort").value || "ForYou";

      const chTitles = {
        movie: "Movies",
        tv: "TV Shows",
        animation: "Animation",
        midnight: "Midnight",
      };
      const title = chTitles[currentChannel] || "Browse";

      if (page === 1) {
        browseContainer.innerHTML = `<div class="center-msg">Loading ${escapeHtml(title)}...</div>`;
      }

      try {
        const qs = new URLSearchParams({
          channel: currentChannel, genre, country, year, sort, page
        });
        const res = await fetch(`/api/browse?${qs.toString()}`);
        const data = await res.json();
        const items = data.items || [];

        if (page === 1) {
          browseContainer.innerHTML = "";
          const block = document.createElement("div");
          block.className = "section-block";
          block.innerHTML = `
            <div class="section-head">
              <h2 class="section-title">${escapeHtml(title)}</h2>
            </div>
            <div id="channelGrid" class="grid"></div>
            <div class="load-more-wrap">
              <button id="moreChannelBtn" class="ghost" onclick="applyBrowseFilters(browsePage + 1)">Load More</button>
            </div>
          `;
          browseContainer.appendChild(block);
        }

        const grid = document.getElementById("channelGrid");
        items.forEach(it => grid.appendChild(createCard(it)));
        const moreBtn = document.getElementById("moreChannelBtn");
        if (moreBtn) moreBtn.style.display = items.length >= 12 ? "inline-block" : "none";
        if (page === 1 && !items.length) {
          grid.innerHTML = '<div class="center-msg">No filter results found. Try resetting filters.</div>';
        }
      } catch (err) {
        browseContainer.innerHTML = `<div class="center-msg">Browse error: ${escapeHtml(err.message)}</div>`;
      }
    }

    async function loadRanking(page = 1, subjectType = 0) {
      rankingPage = page;
      rankingType = subjectType;
      if (page === 1) {
        browseContainer.innerHTML = '<div class="center-msg">Loading Most Watched rankings...</div>';
      }
      try {
        const res = await fetch(`/api/ranking?page=${page}&subjectType=${subjectType}`);
        const data = await res.json();
        const items = data.items || [];

        if (page === 1) {
          browseContainer.innerHTML = "";
          const block = document.createElement("div");
          block.className = "section-block";
          block.innerHTML = `
            <div class="section-head">
              <h2 class="section-title">Most Watched</h2>
              <div class="chip-row">
                <button class="ghost ${subjectType===0?'active':''}" onclick="loadRanking(1,0)">All</button>
                <button class="ghost ${subjectType===1?'active':''}" onclick="loadRanking(1,1)">Movies</button>
                <button class="ghost ${subjectType===2?'active':''}" onclick="loadRanking(1,2)">TV Shows</button>
              </div>
            </div>
            <div id="rankingGrid" class="grid"></div>
            <div class="load-more-wrap">
              <button id="moreRankBtn" class="ghost" onclick="loadRanking(rankingPage + 1, rankingType)">Load More</button>
            </div>
          `;
          browseContainer.appendChild(block);
        }

        const grid = document.getElementById("rankingGrid");
        const offset = (page - 1) * 24;
        items.forEach((it, idx) => grid.appendChild(createCard(it, offset + idx + 1)));
        const moreBtn = document.getElementById("moreRankBtn");
        if (moreBtn) moreBtn.style.display = items.length >= 12 ? "inline-block" : "none";
        if (page === 1 && !items.length) {
          grid.innerHTML = '<div class="center-msg">No ranked videos available.</div>';
        }
      } catch (err) {
        browseContainer.innerHTML = `<div class="center-msg">Ranking error: ${escapeHtml(err.message)}</div>`;
      }
    }

    /* ---------- Locale Switcher ---------- */
    async function changeLocale(lang) {
      try {
        const res = await fetch("/api/locale", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ lang })
        });
        const data = await res.json();
        document.documentElement.lang = data.lang || "en";
        document.documentElement.dir = data.dir || "ltr";
        hotSearchesCache = [];
        switchChannel(currentChannel);
      } catch (_) {}
    }

    /* ---------- Search Autocomplete & Hot Searches ---------- */
    async function openSearchDropdown() {
      const dd = document.getElementById("searchDropdown");
      dd.classList.add("open");
      const q = document.getElementById("searchInput").value.trim();
      if (q) {
        onSearchInput();
        return;
      }
      if (!hotSearchesCache.length) {
        dd.innerHTML = '<div class="suggest-head">Loading trending searches...</div>';
        try {
          const res = await fetch("/api/hot-search");
          const data = await res.json();
          hotSearchesCache = data.items || [];
        } catch (_) {}
      }
      renderHotSearches();
    }

    function closeSearchDropdown() {
      document.getElementById("searchDropdown").classList.remove("open");
    }

    function renderHotSearches() {
      const dd = document.getElementById("searchDropdown");
      if (!hotSearchesCache.length) {
        dd.innerHTML = '<div class="suggest-head">Type to search movies & series</div>';
        return;
      }
      dd.innerHTML = `<div class="suggest-head">Everyone's Searching</div><div class="hot-chips" id="hotChipWrap"></div>`;
      const wrap = document.getElementById("hotChipWrap");
      hotSearchesCache.slice(0, 14).forEach(kw => {
        const c = document.createElement("span");
        c.className = "hot-chip";
        c.textContent = kw;
        c.onmousedown = (e) => {
          e.preventDefault();
          document.getElementById("searchInput").value = kw;
          closeSearchDropdown();
          doSearch(1);
        };
        wrap.appendChild(c);
      });
    }

    function onSearchInput() {
      clearTimeout(suggestTimer);
      const q = document.getElementById("searchInput").value.trim();
      if (!q) { renderHotSearches(); return; }
      suggestTimer = setTimeout(async () => {
        try {
          const res = await fetch(`/api/search-suggest?q=${encodeURIComponent(q)}`);
          const data = await res.json();
          const dd = document.getElementById("searchDropdown");
          const suggestions = data.suggestions || [];
          if (!suggestions.length) {
            dd.innerHTML = `<div class="suggest-head">Press Enter to search "${escapeHtml(q)}"</div>`;
            return;
          }
          dd.innerHTML = '<div class="suggest-head">Suggestions</div>';
          suggestions.forEach(s => {
            const row = document.createElement("div");
            row.className = "suggest-item";
            row.innerHTML = `<span>${escapeHtml(s.title)}</span><span style="font-size:11px;color:#9ca3af">${escapeHtml(s.meta || "")}</span>`;
            row.onmousedown = (e) => {
              e.preventDefault();
              closeSearchDropdown();
              if (s.item) {
                openItem(s.item);
              } else {
                document.getElementById("searchInput").value = s.title;
                doSearch(1);
              }
            };
            dd.appendChild(row);
          });
        } catch (_) {}
      }, 260);
    }

    document.addEventListener("click", (e) => {
      if (!e.target.closest(".search-box")) closeSearchDropdown();
    });

    /* ---------- Original Core Home / Search / Direct URL ---------- */
    async function loadHome() {
      closeWatch();
      setActiveChannelTab("home");
      browseContainer.innerHTML = '<div class="center-msg">Loading catalog from MovieBox...</div>';
      try {
        const res = await fetch("/api/home");
        const data = await res.json();
        if (!res.ok || data.error) {
          browseContainer.innerHTML = `<div class="center-msg">Failed to load home: ${escapeHtml(data.error || "Unknown error")}</div>`;
          return;
        }
        const sections = [];
        const hist = readStore(HISTORY_KEY).slice(0, 8);
        if (hist.length) {
          sections.push({ title: "Continue Watching", items: hist });
        }
        (data.sections || []).forEach(s => sections.push(s));
        renderBrowseSections(sections);
      } catch (err) {
        browseContainer.innerHTML = `<div class="center-msg">Error: ${escapeHtml(err.message)}</div>`;
      }
    }

    async function doSearch(page = 1) {
      const q = document.getElementById("searchInput").value.trim();
      if (!q) { loadHome(); return; }
      lastSearchKeyword = q;
      searchPage = page;
      document.getElementById("filterBar").classList.remove("open");
      closeWatch();

      if (page === 1) {
        browseContainer.innerHTML = `<div class="center-msg">Searching "${escapeHtml(q)}"...</div>`;
      }

      try {
        const res = await fetch(`/api/search?q=${encodeURIComponent(q)}&page=${page}`);
        const data = await res.json();
        if (!res.ok || data.error) {
          browseContainer.innerHTML = `<div class="center-msg">Search failed: ${escapeHtml(data.error)}</div>`;
          return;
        }

        if (page === 1) {
          browseContainer.innerHTML = "";
          const block = document.createElement("div");
          block.className = "section-block";
          block.innerHTML = `
            <div class="section-head">
              <h2 class="section-title">Search Results for "${escapeHtml(q)}"</h2>
            </div>
            <div id="searchGrid" class="grid"></div>
            <div class="load-more-wrap">
              <button id="moreSearchBtn" class="ghost" onclick="doSearch(searchPage + 1)">Load More</button>
            </div>
          `;
          browseContainer.appendChild(block);
        }

        const grid = document.getElementById("searchGrid");
        const items = data.items || [];
        items.forEach((it) => grid.appendChild(createCard(it)));
        const moreBtn = document.getElementById("moreSearchBtn");
        if (moreBtn) moreBtn.style.display = items.length >= 12 ? "inline-block" : "none";
        if (page === 1 && !items.length) {
          grid.innerHTML = '<div class="center-msg">No matches found.</div>';
        }
      } catch (err) {
        browseContainer.innerHTML = `<div class="center-msg">Search error: ${escapeHtml(err.message)}</div>`;
      }
    }

    async function openDirectUrl() {
      const raw = document.getElementById("directUrlInput").value.trim();
      if (!raw) return;
      try {
        const res = await fetch("/api/parse-url", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ url: raw })
        });
        const data = await res.json();
        if (!res.ok || data.error) {
          alert(data.error || "Invalid URL");
          return;
        }
        openItem(data.item, data.se, data.ep);
      } catch (err) {
        alert("Failed to parse URL: " + err.message);
      }
    }

    /* ---------- Detail Tabs & Extended Watch View ---------- */
    function switchDetailTab(tabName) {
      document.querySelectorAll(".detail-tab-btn").forEach(b => {
        b.classList.toggle("active", b.dataset.tab === tabName);
      });
      document.querySelectorAll(".tab-pane").forEach(p => {
        p.classList.toggle("active", p.id === `tab-${tabName}`);
      });
    }

    async function openItem(item, explicitSe = null, explicitEp = null) {
      resetPlayers();
      playingTrailer = false;
      currentTrailer = null;
      currentItem = { ...item };
      browseSection.style.display = "none";
      watchSection.style.display = "block";
      switchDetailTab("related");
      window.scrollTo({ top: 0, behavior: "smooth" });

      updateWatchHeader(currentItem);
      updateWatchlistBtn();
      qualitiesEl.innerHTML = "";
      document.getElementById("dubsSection").style.display = "none";
      document.getElementById("subtitlesSection").style.display = "none";
      document.getElementById("trailerBtn").style.display = "none";
      document.getElementById("uploadCredit").textContent = "";
      document.getElementById("castGrid").innerHTML = '<div class="center-msg">Loading cast...</div>';
      document.getElementById("reviewsList").innerHTML = '<div class="center-msg">Loading reviews...</div>';
      document.getElementById("castCount").textContent = "";
      document.getElementById("reviewCount").textContent = "";
      relatedGrid.innerHTML = '<div class="center-msg">Loading related videos...</div>';
      moreRelatedBtn.style.display = "none";
      document.getElementById("seriesControls").style.display = "none";
      setStatus("Loading video info & streams...");

      // Fetch full detail + seasons in parallel with related videos
      relatedPage = 1;
      loadRelated(currentItem.subjectId, 1);

      let detailData = null;
      try {
        const dRes = await fetch(
          `/api/detail?subjectId=${encodeURIComponent(currentItem.subjectId)}&detailPath=${encodeURIComponent(currentItem.detailPath || "")}`
        );
        if (dRes.ok) detailData = await dRes.json();
      } catch (_) {}

      if (detailData && detailData.item) {
        currentItem = { ...currentItem, ...detailData.item, ...(detailData.extraMeta || {}) };
        updateWatchHeader(currentItem);
      }

      renderDetailExtras(detailData || {});

      currentSeasons = (detailData && detailData.seasons && detailData.seasons.length)
        ? detailData.seasons
        : buildFallbackSeasons(currentItem);

      if (explicitSe !== null && explicitEp !== null) {
        currentSe = Number(explicitSe);
        currentEp = Number(explicitEp);
      } else if (currentItem.subjectType === 2 || currentSeasons.length > 0) {
        currentSe = currentSeasons.length ? currentSeasons[0].se : 1;
        currentEp = 1;
      } else {
        currentSe = 0;
        currentEp = 0;
      }

      renderSeriesControls();
      await fetchAndPlayStreams(currentSe, currentEp);
    }

    function renderDetailExtras(detailData) {
      // Trailer button
      currentTrailer = detailData.trailer || null;
      const tBtn = document.getElementById("trailerBtn");
      tBtn.style.display = (currentTrailer && currentTrailer.url) ? "inline-block" : "none";
      tBtn.textContent = "Watch Trailer";

      // Dubs / Audio versions
      const dubs = detailData.dubs || [];
      const dubSec = document.getElementById("dubsSection");
      const dubList = document.getElementById("dubList");
      if (dubs.length > 1) {
        dubSec.style.display = "block";
        dubList.innerHTML = "";
        dubs.forEach(d => {
          const btn = document.createElement("button");
          btn.className = "chip" + (d.subjectId === currentItem.subjectId ? " active" : "");
          btn.textContent = d.lanName + (d.original ? " (Orig)" : "");
          btn.onclick = () => {
            if (d.subjectId === currentItem.subjectId) return;
            openItem({
              ...currentItem,
              subjectId: d.subjectId,
              detailPath: d.detailPath || currentItem.detailPath,
              corner: d.lanName,
            });
          };
          dubList.appendChild(btn);
        });
      } else {
        dubSec.style.display = "none";
      }

      // Resource upload credit
      const rInfo = detailData.resourceInfo || {};
      const creditParts = [];
      if (rInfo.uploadBy) creditParts.push(`Uploaded by: ${rInfo.uploadBy}`);
      if (rInfo.source) creditParts.push(`Source: ${rInfo.source}`);
      document.getElementById("uploadCredit").textContent = creditParts.join("  •  ");

      // Cast & Crew
      const stars = detailData.stars || [];
      const castGrid = document.getElementById("castGrid");
      document.getElementById("castCount").textContent = stars.length ? `(${stars.length})` : "";
      if (!stars.length) {
        castGrid.innerHTML = '<div class="center-msg">No cast information available.</div>';
      } else {
        castGrid.innerHTML = "";
        stars.forEach(st => {
          const card = document.createElement("div");
          card.className = "cast-card";
          card.onclick = () => openActorModal(st);
          const av = st.avatarUrl ? `/proxy/img?url=${encodeURIComponent(st.avatarUrl)}` : "";
          card.innerHTML = `
            ${av ? `<img class="cast-avatar" loading="lazy" src="${av}" alt="">` : `<div class="cast-avatar"></div>`}
            <div class="cast-name">${escapeHtml(st.name)}</div>
            <div class="cast-role">${escapeHtml(st.character || "")}</div>
          `;
          castGrid.appendChild(card);
        });
      }

      // Reviews / Posts
      const reviews = detailData.reviews || [];
      currentReviewsPager = detailData.reviewsPager || { hasMore: false, nextPage: "" };
      currentReviewsPage = 1;
      renderReviews(reviews, false);
    }

    function renderReviews(reviews, append = false) {
      const listEl = document.getElementById("reviewsList");
      const moreBtn = document.getElementById("moreReviewsBtn");
      if (!append) listEl.innerHTML = "";

      const meaningful = reviews.filter(r => r.content || r.title);
      if (!append) {
        document.getElementById("reviewCount").textContent = meaningful.length ? `(${meaningful.length}${currentReviewsPager.hasMore ? "+" : ""})` : "";
      }

      if (!meaningful.length && !append) {
        listEl.innerHTML = '<div class="center-msg">No reviews yet.</div>';
        moreBtn.style.display = "none";
        return;
      }

      meaningful.forEach(r => {
        const card = document.createElement("div");
        card.className = "review-card";
        const av = r.avatar ? `/proxy/img?url=${encodeURIComponent(r.avatar)}` : "";
        const dateStr = r.createdAt ? new Date(Number(r.createdAt)).toLocaleDateString() : "";
        card.innerHTML = `
          ${av ? `<img class="review-avatar" loading="lazy" src="${av}" alt="">` : `<div class="review-avatar"></div>`}
          <div class="review-body">
            <div class="review-user">${escapeHtml(r.nickname || "User")}<span class="review-time">${escapeHtml(dateStr)}</span></div>
            <div class="review-text">${escapeHtml(r.content || r.title)}</div>
            <div class="review-stats">
              <span>👍 ${Number(r.likeCount || 0)}</span>
              <span>💬 ${Number(r.commentCount || 0)}</span>
              <span>👁 ${Number(r.viewCount || 0)}</span>
            </div>
          </div>
        `;
        listEl.appendChild(card);
      });

      moreBtn.style.display = currentReviewsPager.hasMore ? "inline-block" : "none";
    }

    async function loadMoreReviews() {
      if (!currentItem) return;
      currentReviewsPage += 1;
      try {
        const qs = new URLSearchParams({
          subjectId: currentItem.subjectId,
          page: currentReviewsPage,
          nextPage: currentReviewsPager.nextPage || "",
        });
        const res = await fetch(`/api/reviews?${qs.toString()}`);
        const data = await res.json();
        currentReviewsPager = data.pager || { hasMore: false, nextPage: "" };
        renderReviews(data.items || [], true);
      } catch (_) {
        document.getElementById("moreReviewsBtn").style.display = "none";
      }
    }

    async function openActorModal(star) {
      const modal = document.getElementById("actorModal");
      modal.classList.add("open");
      document.getElementById("actorName").textContent = star.name || "Actor";
      document.getElementById("actorSub").textContent = star.character ? `Role: ${star.character}` : "Loading filmography...";
      document.getElementById("actorAvatar").src = star.avatarUrl
        ? `/proxy/img?url=${encodeURIComponent(star.avatarUrl)}`
        : "";
      document.getElementById("actorGrid").innerHTML = '<div class="center-msg">Loading movies & shows...</div>';

      try {
        const qs = new URLSearchParams({
          staffId: star.staffId || "",
          detailPath: star.detailPath || "",
          name: star.name || "",
        });
        const res = await fetch(`/api/actor?${qs.toString()}`);
        const data = await res.json();
        const items = data.items || [];
        if (data.bio) {
          document.getElementById("actorSub").textContent = data.bio;
        }
        const grid = document.getElementById("actorGrid");
        if (!items.length) {
          grid.innerHTML = '<div class="center-msg">No titles found for this actor.</div>';
          return;
        }
        grid.innerHTML = "";
        items.forEach(it => grid.appendChild(createCard(it)));
      } catch (err) {
        document.getElementById("actorGrid").innerHTML = `<div class="center-msg">Failed to load filmography.</div>`;
      }
    }

    function closeActorModal() {
      document.getElementById("actorModal").classList.remove("open");
    }

    function toggleTrailer() {
      if (!currentTrailer || !currentTrailer.url) return;
      const tBtn = document.getElementById("trailerBtn");
      if (playingTrailer) {
        playingTrailer = false;
        tBtn.textContent = "Watch Trailer";
        fetchAndPlayStreams(currentSe, currentEp);
        return;
      }
      resetPlayers();
      playingTrailer = true;
      tBtn.textContent = "Back to Full Video";
      setStatus("Playing official trailer...");
      video.src = `/proxy/media?url=${encodeURIComponent(currentTrailer.url)}`;
      video.play().catch(() => setStatus("Trailer ready. Tap Play."));
    }

    function downloadCurrentMp4() {
      if (!currentMp4Option || !currentMp4Option.stream_id) return;
      const safeTitle = (currentItem.title || "video").replace(/[^a-zA-Z0-9._ -]/g, "_").trim();
      const epTag = currentSe > 0 ? `_S${currentSe}E${currentEp}` : "";
      const filename = `${safeTitle}${epTag}.mp4`;
      window.open(`/download/mp4/${currentMp4Option.stream_id}?filename=${encodeURIComponent(filename)}`, "_blank");
    }

    function stepEpisode(delta) {
      if (!currentSeasons.length) return;
      const activeSeason = currentSeasons.find(s => s.se === currentSe) || currentSeasons[0];
      const maxEp = Math.max(1, Number(activeSeason.maxEp || 1));
      let nextSe = currentSe;
      let nextEp = currentEp + delta;
      if (nextEp > maxEp) {
        const nextSeasonObj = currentSeasons.find(s => s.se === currentSe + 1);
        if (!nextSeasonObj) return;
        nextSe = nextSeasonObj.se;
        nextEp = 1;
      } else if (nextEp < 1) {
        const prevSeasonObj = currentSeasons.find(s => s.se === currentSe - 1);
        if (!prevSeasonObj) return;
        nextSe = prevSeasonObj.se;
        nextEp = Math.max(1, Number(prevSeasonObj.maxEp || 1));
      }
      currentSe = nextSe;
      currentEp = nextEp;
      renderSeriesControls();
      fetchAndPlayStreams(currentSe, currentEp);
    }

    function buildFallbackSeasons(item) {
      if (item.subjectType !== 2 && !item.maxSe) return [];
      const maxSe = Math.max(1, Number(item.maxSe || 1));
      const maxEp = Math.max(1, Number(item.maxEp || 1));
      const seasons = [];
      for (let s = 1; s <= maxSe; s++) {
        seasons.push({ se: s, maxEp: s === maxSe ? maxEp : Math.max(maxEp, 10) });
      }
      return seasons;
    }

    function updateWatchHeader(item) {
      document.getElementById("watchTitle").textContent = item.title || item.detailPath || "Video";
      const metaParts = [];
      if (item.rating) {
        metaParts.push(`★ ${item.rating}` + (item.imdbRatingCount ? ` (${item.imdbRatingCount})` : ""));
      }
      if (item.releaseDate) metaParts.push(item.releaseDate);
      if (item.countryName) metaParts.push(item.countryName);
      if (item.duration) metaParts.push(item.duration);
      if (item.genre) metaParts.push(item.genre);
      if (item.corner) metaParts.push(item.corner);
      document.getElementById("watchMeta").textContent = metaParts.join("  •  ");
      document.getElementById("watchDesc").textContent = item.description || "";
    }

    function renderSeriesControls() {
      const box = document.getElementById("seriesControls");
      const seasonList = document.getElementById("seasonList");
      const episodeList = document.getElementById("episodeList");
      const hasSeries = currentSeasons.length > 0;

      document.getElementById("prevEpBtn").style.display = hasSeries ? "inline-block" : "none";
      document.getElementById("nextEpBtn").style.display = hasSeries ? "inline-block" : "none";
      document.getElementById("autoNextWrap").style.display = hasSeries ? "inline-flex" : "none";

      if (!hasSeries) {
        box.style.display = "none";
        return;
      }
      box.style.display = "block";
      seasonList.innerHTML = "";
      episodeList.innerHTML = "";

      currentSeasons.forEach((sObj) => {
        const btn = document.createElement("button");
        btn.className = "chip" + (sObj.se === currentSe ? " active" : "");
        const resHint = (sObj.resolutions && sObj.resolutions.length)
          ? ` (${Math.max(...sObj.resolutions)}p)`
          : "";
        btn.textContent = `Season ${sObj.se}${resHint}`;
        btn.onclick = () => {
          currentSe = sObj.se;
          currentEp = 1;
          renderSeriesControls();
          fetchAndPlayStreams(currentSe, currentEp);
        };
        seasonList.appendChild(btn);
      });

      const activeSeason = currentSeasons.find(s => s.se === currentSe) || currentSeasons[0];
      const totalEps = Math.max(1, Number(activeSeason.maxEp || 1));
      for (let ep = 1; ep <= totalEps; ep++) {
        const btn = document.createElement("button");
        btn.className = "ep-btn" + (ep === currentEp ? " active" : "");
        btn.textContent = `E${ep}`;
        btn.onclick = () => {
          currentEp = ep;
          renderSeriesControls();
          fetchAndPlayStreams(currentSe, currentEp);
        };
        episodeList.appendChild(btn);
      }
    }

    /* ---------- Subtitles Loader ---------- */
    async function loadSubtitles(se, ep) {
      const sec = document.getElementById("subtitlesSection");
      const listEl = document.getElementById("subtitleList");
      sec.style.display = "none";
      listEl.innerHTML = "";
      try {
        const qs = new URLSearchParams({
          subjectId: currentItem.subjectId,
          detailPath: currentItem.detailPath || "",
          se,
          ep,
        });
        const res = await fetch(`/api/subtitles?${qs.toString()}`);
        if (!res.ok) return;
        const data = await res.json();
        const subs = data.subtitles || [];
        if (!subs.length) return;

        sec.style.display = "block";
        const offBtn = document.createElement("button");
        offBtn.className = "chip sub-active";
        offBtn.textContent = "Off";
        offBtn.onclick = () => selectSubtitle(null, offBtn);
        listEl.appendChild(offBtn);

        subs.forEach(s => {
          const btn = document.createElement("button");
          btn.className = "chip";
          btn.textContent = s.lanName || s.lan || "Subtitle";
          btn.onclick = () => selectSubtitle(s, btn);
          listEl.appendChild(btn);
        });
      } catch (_) {}
    }

    function selectSubtitle(sub, btn) {
      document.querySelectorAll("#subtitleList .chip").forEach(b => b.classList.remove("sub-active"));
      if (btn) btn.classList.add("sub-active");
      video.querySelectorAll("track").forEach(t => t.remove());
      for (let i = 0; i < video.textTracks.length; i++) {
        video.textTracks[i].mode = "disabled";
      }
      if (!sub || !sub.url) return;

      const track = document.createElement("track");
      track.kind = "subtitles";
      track.label = sub.lanName || sub.lan || "Subtitle";
      track.srclang = sub.lan || "en";
      track.src = `/proxy/sub?url=${encodeURIComponent(sub.url)}`;
      track.default = true;
      video.appendChild(track);
      setTimeout(() => {
        if (video.textTracks && video.textTracks.length) {
          video.textTracks[video.textTracks.length - 1].mode = "showing";
        }
      }, 150);
    }

    /* ---------- Original Stream Fetch & Quality Playback ---------- */
    async function fetchAndPlayStreams(se, ep) {
      resetPlayers();
      playingTrailer = false;
      if (currentTrailer) document.getElementById("trailerBtn").textContent = "Watch Trailer";
      qualitiesEl.innerHTML = "";
      const epTag = se > 0 ? ` (S${se}E${ep})` : "";
      setStatus(`Fetching playable links${epTag}...`);

      // Check saved resume position
      savedResumeSeconds = getSavedProgress(currentItem.subjectId, se, ep);
      const rBtn = document.getElementById("resumeBtn");
      if (savedResumeSeconds > 15) {
        const mins = Math.floor(savedResumeSeconds / 60);
        const secs = String(savedResumeSeconds % 60).padStart(2, "0");
        rBtn.textContent = `Resume ${mins}:${secs}`;
        rBtn.style.display = "inline-block";
      } else {
        rBtn.style.display = "none";
      }

      // Fetch subtitles in parallel without delaying stream startup
      loadSubtitles(se, ep);

      try {
        const res = await fetch("/api/play", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            subjectId: currentItem.subjectId,
            detailPath: currentItem.detailPath || "",
            se,
            ep,
          })
        });
        const data = await res.json();

        if (!res.ok || data.error) {
          setStatus("Error: " + (data.error || "Could not load stream"));
          return;
        }

        const options = data.options || [];
        if (!options.length) {
          setStatus("No playable streams returned (may be VIP-locked).");
          return;
        }

        renderQualityButtons(options);

        // Auto-play first MP4 for instant compatibility, otherwise first DASH/HLS option
        const defaultIdx = options.findIndex(o => o.type === "MP4");
        const pickIdx = defaultIdx >= 0 ? defaultIdx : 0;
        const buttons = qualitiesEl.querySelectorAll(".chip");
        selectQuality(options[pickIdx], buttons[pickIdx]);
        saveWatchProgress();
      } catch (err) {
        setStatus("Stream fetch failed: " + err.message);
      }
    }

    function renderQualityButtons(options) {
      qualitiesEl.innerHTML = "";
      options.forEach((opt) => {
        const btn = document.createElement("button");
        btn.className = "chip";
        btn.textContent = opt.label;
        btn.onclick = () => selectQuality(opt, btn);
        qualitiesEl.appendChild(btn);
      });
    }

    function markActiveQuality(btn) {
      qualitiesEl.querySelectorAll(".chip").forEach(b => b.classList.remove("active"));
      if (btn) btn.classList.add("active");
    }

    function applyDashQuality(targetHeight) {
      if (!dashPlayer) return;
      if (!targetHeight) {
        dashPlayer.updateSettings({
          streaming: { abr: { autoSwitchBitrate: { video: true } } }
        });
        setStatus("Playing DASH (Auto quality)");
        return;
      }
      const list = dashPlayer.getBitrateInfoListFor("video") || [];
      if (!list.length) return;

      let match = list.find(b => b.height === targetHeight);
      if (!match) {
        match = list.reduce((prev, curr) =>
          Math.abs(curr.height - targetHeight) < Math.abs(prev.height - targetHeight) ? curr : prev
        );
      }
      dashPlayer.updateSettings({
        streaming: { abr: { autoSwitchBitrate: { video: false } } }
      });
      dashPlayer.setQualityFor("video", match.qualityIndex, true);
      setStatus(`Playing DASH locked to ${match.height}p`);
    }

    function selectQuality(opt, btn) {
      markActiveQuality(btn);

      if (opt.type === "MP4") {
        resetPlayers();
        currentMp4Option = opt;
        document.getElementById("downloadBtn").style.display = "inline-block";
        setStatus(`Loading ${opt.label}...`);
        video.src = opt.proxy_url;
        video.playbackRate = Number(document.getElementById("speedSelect").value || 1);
        video.play()
          .then(() => setStatus(`Playing ${opt.label}`))
          .catch(() => setStatus(`${opt.label} ready. Tap Play on the video.`));
        return;
      }

      if (opt.type === "HLS") {
        resetPlayers();
        setStatus(`Loading ${opt.label}...`);
        if (Hls.isSupported()) {
          hlsPlayer = new Hls();
          hlsPlayer.loadSource(opt.proxy_url);
          hlsPlayer.attachMedia(video);
          hlsPlayer.on(Hls.Events.MANIFEST_PARSED, () => {
            video.playbackRate = Number(document.getElementById("speedSelect").value || 1);
            video.play().catch(() => {});
            setStatus(`Playing ${opt.label}`);
          });
        } else {
          video.src = opt.proxy_url;
          video.play().catch(() => {});
        }
        return;
      }

      if (opt.type === "DASH") {
        if (dashPlayer && currentDashStreamId === opt.stream_id) {
          applyDashQuality(opt.height);
          return;
        }
        resetPlayers();
        currentDashStreamId = opt.stream_id;
        setStatus(`Loading ${opt.label}...`);

        dashPlayer = dashjs.MediaPlayer().create();
        dashPlayer.updateSettings({
          streaming: {
            abr: { autoSwitchBitrate: { video: !opt.height } },
            fastSwitchEnabled: true
          }
        });

        dashPlayer.on(dashjs.MediaPlayer.events.STREAM_INITIALIZED, () => {
          applyDashQuality(opt.height);
          video.playbackRate = Number(document.getElementById("speedSelect").value || 1);
          video.play().catch(() => {
            setStatus(`${opt.label} ready. Tap Play if autoplay was blocked.`);
          });
        });

        dashPlayer.on(dashjs.MediaPlayer.events.ERROR, (e) => {
          const detail = e && e.error ? (e.error.message || e.error.code) : "Playback error";
          setStatus(`DASH error: ${detail}`);
        });

        dashPlayer.initialize(video, opt.proxy_url, true);
      }
    }

    async function loadRelated(subjectId, page = 1) {
      try {
        const res = await fetch(`/api/related?subjectId=${encodeURIComponent(subjectId)}&page=${page}`);
        const data = await res.json();
        const items = data.items || [];
        if (page === 1) relatedGrid.innerHTML = "";
        if (!items.length && page === 1) {
          relatedGrid.innerHTML = '<div class="center-msg">No related videos found.</div>';
          moreRelatedBtn.style.display = "none";
          return;
        }
        items.forEach((it) => relatedGrid.appendChild(createCard(it)));
        moreRelatedBtn.style.display = items.length >= 12 ? "inline-block" : "none";
      } catch (err) {
        if (page === 1) {
          relatedGrid.innerHTML = `<div class="center-msg">Could not load related videos.</div>`;
        }
      }
    }

    function loadMoreRelated() {
      if (!currentItem) return;
      relatedPage += 1;
      loadRelated(currentItem.subjectId, relatedPage);
    }

    // Keyboard shortcuts while watching
    document.addEventListener("keydown", (e) => {
      if (watchSection.style.display !== "block") return;
      if (["INPUT", "TEXTAREA", "SELECT"].includes(document.activeElement.tagName)) return;
      if (e.code === "Space") {
        e.preventDefault();
        video.paused ? video.play() : video.pause();
      } else if (e.code === "ArrowRight") {
        video.currentTime = Math.min(video.duration || 0, video.currentTime + 10);
      } else if (e.code === "ArrowLeft") {
        video.currentTime = Math.max(0, video.currentTime - 10);
      } else if (e.key === "m" || e.key === "M") {
        video.muted = !video.muted;
      } else if (e.key === "f" || e.key === "F") {
        if (document.fullscreenElement) document.exitFullscreen();
        else video.requestFullscreen && video.requestFullscreen();
      }
    });

    window.addEventListener("DOMContentLoaded", loadHome);
  </script>
</body>
</html>
"""


def save_stream(stream_id, info):
    ACTIVE_STREAMS[stream_id] = info
    ACTIVE_STREAMS.move_to_end(stream_id)
    while len(ACTIVE_STREAMS) > MAX_STREAMS:
        ACTIVE_STREAMS.popitem(last=False)


def api_headers(
    referer="https://moviebox01.com/",
    origin="https://moviebox01.com",
    include_auth=True,
):
    token = AUTH_STATE["token"]
    lang = CURRENT_LOCALE["lang"]
    headers = {
        "User-Agent": USER_AGENT,
        "Accept": "application/json",
        "Referer": referer,
        "x-vip-restrict": "1",
        "x-source": "",
        "x-client-info": '{"timezone":"Asia/Calcutta"}',
        "x-no-high-risk-restrict": "0",
        "x-request-lang": lang,
    }
    if origin:
        headers["Origin"] = origin
    if include_auth and token:
        headers["Authorization"] = f"Bearer {token}"
        headers["x-u-aid"] = AUTH_STATE["u_aid"]
        headers["Cookie"] = (
            f'mb_guest_token=%22{token}%22; mb_token=%22{token}%22; i18n_lang={lang}'
        )
    return headers


def maybe_capture_token(response):
    x_user = response.headers.get("x-user")
    if x_user:
        try:
            info = json.loads(x_user)
            if info.get("token"):
                AUTH_STATE["token"] = info["token"]
        except Exception:
            pass
    if response.cookies.get("token"):
        AUTH_STATE["token"] = response.cookies.get("token")


def normalize_item(raw):
    if not isinstance(raw, dict):
        return None
    if isinstance(raw.get("subject"), dict):
        raw = raw["subject"]

    subject_id = str(raw.get("subjectId") or raw.get("id") or "").strip()
    if not subject_id:
        return None

    cover = raw.get("cover") or raw.get("image") or {}
    cover_url = cover.get("url") if isinstance(cover, dict) else str(cover or "")
    update_info = raw.get("updateInfo") if isinstance(raw.get("updateInfo"), dict) else {}

    return {
        "subjectId": subject_id,
        "subjectType": int(raw.get("subjectType") or 1),
        "title": raw.get("title") or raw.get("postTitle") or "Untitled",
        "description": raw.get("description") or "",
        "releaseDate": raw.get("releaseDate") or "",
        "genre": raw.get("genre") or "",
        "coverUrl": cover_url,
        "rating": str(raw.get("imdbRatingValue") or ""),
        "corner": raw.get("corner") or "",
        "detailPath": raw.get("detailPath") or "",
        "maxSe": update_info.get("maxSe") or 0,
        "maxEp": update_info.get("maxEp") or 0,
    }


def fetch_json_fallback(hosts, path, method="GET", params=None, json_body=None, referer=None):
    last_err = "Request failed"
    for base in hosts:
        url = base + path
        origin = base
        ref = referer or (base + "/")
        try:
            if method == "POST":
                r = session.post(
                    url,
                    params=params,
                    json=json_body,
                    headers=api_headers(referer=ref, origin=origin),
                    timeout=15,
                )
            else:
                r = session.get(
                    url,
                    params=params,
                    headers=api_headers(referer=ref, origin=origin),
                    timeout=15,
                )
            maybe_capture_token(r)
            if r.status_code == 200:
                payload = r.json()
                if payload.get("code") == 0 and isinstance(payload.get("data"), dict):
                    return payload["data"], ref, origin
                last_err = payload.get("message") or f"API code {payload.get('code')}"
            else:
                last_err = f"HTTP {r.status_code} from {url}"
        except Exception as e:
            last_err = str(e)
    raise RuntimeError(last_err)


def refresh_guest_token(subject_id=SEED_SUBJECT_ID):
    session.cookies.clear()
    for path in (
        "/wefeed-h5api-bff/country-code",
        "/wefeed-h5api-bff/vip/member-rights",
    ):
        try:
            r = session.get(
                "https://h5-api.aoneroom.com" + path,
                headers=api_headers(
                    referer="https://mzfi.me/",
                    origin="https://mzfi.me",
                    include_auth=False,
                ),
                timeout=15,
            )
            maybe_capture_token(r)
            if r.headers.get("x-user") or r.cookies.get("token"):
                break
        except Exception:
            continue
    return AUTH_STATE["token"]


def format_size(size_val):
    try:
        mb = int(size_val) / (1024 * 1024)
        return f" • {mb:.0f} MB"
    except Exception:
        return ""


def build_quality_options(data, referer, origin):
    options = []

    for item in data.get("streams") or []:
        url = (item.get("url") or "").strip()
        if not url:
            continue
        stream_id = uuid.uuid4().hex[:10]
        save_stream(stream_id, {
            "type": "MP4",
            "url": url,
            "sign_cookie": item.get("signCookie") or "",
            "sign_header_key": item.get("signHeaderKey") or "X-MB-Token",
            "referer": referer,
            "origin": origin,
        })
        res = item.get("resolutions") or "MP4"
        codec = item.get("codecName") or "h264"
        options.append({
            "type": "MP4",
            "stream_id": stream_id,
            "label": f"{res}p MP4 ({codec}){format_size(item.get('size'))}",
            "proxy_url": f"/proxy/mp4/{stream_id}",
        })

    for item in data.get("dash") or []:
        url = (item.get("url") or "").strip()
        if not url:
            continue
        stream_id = uuid.uuid4().hex[:10]
        parsed = urlparse(url)
        mpd_filename = parsed.path.rsplit("/", 1)[-1]
        base_url = url.rsplit("/", 1)[0] + "/"

        save_stream(stream_id, {
            "type": "DASH",
            "url": url,
            "base_url": base_url,
            "sign_cookie": item.get("signCookie") or "",
            "sign_header_key": item.get("signHeaderKey") or "X-MB-Token",
            "referer": referer,
            "origin": origin,
        })

        codec = item.get("codecName") or "dash"
        proxy_url = f"/proxy/dash/{stream_id}/{mpd_filename}"
        res_raw = str(item.get("resolutions") or "")
        heights = [int(x.strip()) for x in res_raw.split(",") if x.strip().isdigit()]

        for h in sorted(set(heights), reverse=True):
            options.append({
                "type": "DASH",
                "stream_id": stream_id,
                "height": h,
                "label": f"{h}p DASH ({codec})",
                "proxy_url": proxy_url,
            })

        options.append({
            "type": "DASH",
            "stream_id": stream_id,
            "height": None,
            "label": f"Auto DASH ({codec})",
            "proxy_url": proxy_url,
        })

    for item in data.get("hls") or []:
        url = (item.get("url") or "").strip()
        if not url:
            continue
        stream_id = uuid.uuid4().hex[:10]
        parsed = urlparse(url)
        m3u8_name = parsed.path.rsplit("/", 1)[-1]
        base_url = url.rsplit("/", 1)[0] + "/"

        save_stream(stream_id, {
            "type": "HLS",
            "url": url,
            "base_url": base_url,
            "sign_cookie": item.get("signCookie") or "",
            "sign_header_key": item.get("signHeaderKey") or "X-MB-Token",
            "referer": referer,
            "origin": origin,
        })
        res = item.get("resolutions") or "Auto"
        options.append({
            "type": "HLS",
            "stream_id": stream_id,
            "label": f"{res} HLS",
            "proxy_url": f"/proxy/hls/{stream_id}/{m3u8_name}",
        })

    return options


def build_upstream_headers(stream_info):
    headers = {
        "User-Agent": USER_AGENT,
        "Referer": stream_info["referer"],
        "Origin": stream_info["origin"],
        "Accept": "*/*",
        "Accept-Language": "en-US,en;q=0.9",
    }
    if "Range" in request.headers:
        headers["Range"] = request.headers["Range"]

    sign_cookie = stream_info.get("sign_cookie")
    if sign_cookie:
        header_key = stream_info.get("sign_header_key") or "X-MB-Token"
        headers[header_key] = sign_cookie
        headers["Cookie"] = sign_cookie

    return headers


def stream_proxy(target_url, stream_info):
    upstream_headers = build_upstream_headers(stream_info)
    r = session.get(target_url, headers=upstream_headers, stream=True, timeout=25)

    def generate():
        try:
            for chunk in r.iter_content(chunk_size=65536):
                if chunk:
                    yield chunk
        finally:
            r.close()

    resp_headers = {
        "Access-Control-Allow-Origin": "*",
        "Accept-Ranges": r.headers.get("Accept-Ranges", "bytes"),
    }
    for h in ("Content-Type", "Content-Length", "Content-Range"):
        if h in r.headers:
            resp_headers[h] = r.headers[h]

    return Response(
        stream_with_context(generate()),
        status=r.status_code,
        headers=resp_headers,
    )


# ---------------- Extended Helpers ----------------

def format_duration(seconds):
    try:
        sec = int(seconds or 0)
        if sec <= 0:
            return ""
        h, rem = divmod(sec, 3600)
        m, _ = divmod(rem, 60)
        return f"{h}h {m}m" if h else f"{m}m"
    except Exception:
        return ""


def normalize_post(raw):
    if not isinstance(raw, dict):
        return None
    user = raw.get("user") if isinstance(raw.get("user"), dict) else {}
    stat = raw.get("stat") if isinstance(raw.get("stat"), dict) else {}
    return {
        "postId": str(raw.get("postId") or ""),
        "title": raw.get("title") or "",
        "content": raw.get("content") or "",
        "createdAt": raw.get("createdAt") or "",
        "nickname": user.get("nickname") or user.get("username") or "User",
        "avatar": user.get("avatar") or "",
        "viewCount": stat.get("viewCount") or 0,
        "likeCount": stat.get("likeCount") or 0,
        "commentCount": stat.get("commentCount") or 0,
    }


def extract_detail_extras(data):
    subj = data.get("subject") if isinstance(data.get("subject"), dict) else data
    resource = data.get("resource") if isinstance(data.get("resource"), dict) else {}

    # Trailer
    trailer = None
    tr_raw = subj.get("trailer")
    if isinstance(tr_raw, dict):
        va = tr_raw.get("videoAddress") if isinstance(tr_raw.get("videoAddress"), dict) else {}
        cov = tr_raw.get("cover") if isinstance(tr_raw.get("cover"), dict) else {}
        if va.get("url"):
            trailer = {
                "url": va.get("url"),
                "duration": va.get("duration") or 0,
                "coverUrl": cov.get("url") or "",
            }

    # Dubs / Language Versions
    dubs = []
    for d in subj.get("dubs") or []:
        if isinstance(d, dict) and d.get("subjectId"):
            dubs.append({
                "subjectId": str(d.get("subjectId")),
                "lanName": d.get("lanName") or d.get("lanCode") or "Audio",
                "lanCode": d.get("lanCode") or "",
                "original": bool(d.get("original")),
                "type": int(d.get("type") or 0),
                "detailPath": d.get("detailPath") or "",
            })

    # Stars / Cast
    stars = []
    for st in data.get("stars") or []:
        if isinstance(st, dict) and st.get("name"):
            stars.append({
                "staffId": str(st.get("staffId") or ""),
                "name": st.get("name") or "",
                "character": st.get("character") or "",
                "avatarUrl": st.get("avatarUrl") or "",
                "detailPath": st.get("detailPath") or "",
            })

    # Reviews / Post list
    post_list = data.get("postList") if isinstance(data.get("postList"), dict) else {}
    pager_raw = post_list.get("pager") if isinstance(post_list.get("pager"), dict) else {}
    reviews = [p for p in (normalize_post(x) for x in (post_list.get("items") or [])) if p]
    reviews_pager = {
        "hasMore": bool(pager_raw.get("hasMore")),
        "nextPage": str(pager_raw.get("nextPage") or ""),
    }

    # Resource info
    resource_info = {
        "source": resource.get("source") or "",
        "uploadBy": resource.get("uploadBy") or "",
    }

    extra_meta = {
        "countryName": subj.get("countryName") or "",
        "countryIso": subj.get("countryIso") or "",
        "duration": format_duration(subj.get("duration")),
        "imdbRatingCount": subj.get("imdbRatingCount") or 0,
        "subtitles": subj.get("subtitles") or "",
    }

    return {
        "trailer": trailer,
        "dubs": dubs,
        "stars": stars,
        "reviews": reviews,
        "reviewsPager": reviews_pager,
        "resourceInfo": resource_info,
        "extraMeta": extra_meta,
    }


def srt_to_vtt(text):
    clean = text.lstrip("\ufeff").replace("\r\n", "\n").replace("\r", "\n")
    if clean.lstrip().startswith("WEBVTT"):
        return clean
    converted = re.sub(r"(\d{1,2}:\d{2}:\d{2}),(\d{3})", r"\1.\2", clean)
    return "WEBVTT\n\n" + converted


# ---------------- Original Core Routes ----------------

@app.route("/")
def index():
    return render_template_string(HTML_PAGE)


@app.route("/api/home")
def api_home():
    sections = []

    # 1. Try MovieBox official home feed
    try:
        data, _, _ = fetch_json_fallback(API_HOSTS, "/wefeed-h5api-bff/home")
        for block in data.get("operatingList") or []:
            title = block.get("title") or "Featured"
            raw_list = block.get("subjects") or []
            if not raw_list and isinstance(block.get("banner"), dict):
                raw_list = block["banner"].get("items") or []
            items = [x for x in (normalize_item(r) for r in raw_list) if x]
            if items:
                sections.append({"title": title, "items": items})
    except Exception:
        pass

    # 2. Fallback to trending feed if home returned empty
    if not sections:
        try:
            data, _, _ = fetch_json_fallback(
                API_HOSTS,
                "/wefeed-h5api-bff/subject/trending",
                params={"page": 1, "perPage": 24},
            )
            raw_list = data.get("subjectList") or data.get("items") or []
            items = [x for x in (normalize_item(r) for r in raw_list) if x]
            if items:
                sections.append({"title": "Trending Now", "items": items})
        except Exception:
            pass

    # 3. Guaranteed fallback via detail-rec endpoint
    if not sections:
        try:
            data, _, _ = fetch_json_fallback(
                API_HOSTS,
                "/wefeed-h5api-bff/subject/detail-rec",
                params={"subjectId": SEED_SUBJECT_ID, "page": 1, "perPage": 24},
            )
            items = [x for x in (normalize_item(r) for r in (data.get("items") or [])) if x]
            if items:
                sections.append({"title": "Popular Videos", "items": items})
        except Exception as e:
            return jsonify({"error": str(e)}), 502

    return jsonify({"sections": sections})


@app.route("/api/search")
def api_search():
    q = request.args.get("q", "").strip()
    page = int(request.args.get("page", 1))
    if not q:
        return jsonify({"items": []})

    try:
        data, _, _ = fetch_json_fallback(
            API_HOSTS,
            "/wefeed-h5api-bff/subject/search",
            method="POST",
            json_body={
                "keyword": q,
                "page": page,
                "perPage": 24,
                "subjectType": int(request.args.get("subjectType", 0)),
            },
        )
        raw_list = data.get("items") or data.get("subjectList") or []
        items = [x for x in (normalize_item(r) for r in raw_list) if x]
        return jsonify({"items": items})
    except Exception as e:
        return jsonify({"error": str(e)}), 502


@app.route("/api/related")
def api_related():
    subject_id = request.args.get("subjectId", "").strip() or SEED_SUBJECT_ID
    page = int(request.args.get("page", 1))
    try:
        data, _, _ = fetch_json_fallback(
            API_HOSTS,
            "/wefeed-h5api-bff/subject/detail-rec",
            params={"subjectId": subject_id, "page": page, "perPage": 24},
        )
        items = [x for x in (normalize_item(r) for r in (data.get("items") or [])) if x]
        return jsonify({"items": items})
    except Exception as e:
        return jsonify({"error": str(e), "items": []}), 502


@app.route("/api/detail")
def api_detail():
    subject_id = request.args.get("subjectId", "").strip()
    detail_path = request.args.get("detailPath", "").strip()
    data = None

    for path, params in (
        ("/wefeed-h5api-bff/detail", {"detailPath": detail_path}),
        ("/wefeed-h5api-bff/subject/detail", {"subjectId": subject_id, "detailPath": detail_path}),
    ):
        if not params.get("detailPath") and not params.get("subjectId"):
            continue
        try:
            data, _, _ = fetch_json_fallback(API_HOSTS, path, params=params)
            if data:
                break
        except Exception:
            continue

    if not data:
        return jsonify({"item": None, "seasons": []})

    subj = data.get("subject") if isinstance(data.get("subject"), dict) else data
    item = normalize_item(subj)

    seasons = []
    resource = data.get("resource") if isinstance(data.get("resource"), dict) else {}
    for s in resource.get("seasons") or []:
        se_num = int(s.get("se") or 0)
        max_ep = int(s.get("maxEp") or 0)
        if se_num > 0 and max_ep > 0:
            res_list = [
                int(r.get("resolution"))
                for r in (s.get("resolutions") or [])
                if isinstance(r, dict) and str(r.get("resolution") or "").isdigit()
            ]
            seasons.append({"se": se_num, "maxEp": max_ep, "resolutions": res_list})

    extras = extract_detail_extras(data)
    return jsonify({"item": item, "seasons": seasons, **extras})


@app.route("/api/parse-url", methods=["POST"])
def api_parse_url():
    raw_url = (request.get_json(silent=True) or {}).get("url", "").strip()
    parsed = urlparse(raw_url)
    if not parsed.scheme or not parsed.netloc:
        return jsonify({"error": "Invalid URL"}), 400

    qs = parse_qs(parsed.query)
    subject_id = (qs.get("id") or qs.get("subjectId") or [""])[0].strip()
    if not subject_id:
        return jsonify({"error": "No 'id' parameter found in URL"}), 400

    parts = [p for p in parsed.path.split("/") if p]
    detail_path = parts[-1] if parts else ""
    se = (qs.get("se") or qs.get("detailSe") or [""])[0].strip()
    ep = (qs.get("ep") or qs.get("detailEp") or [""])[0].strip()

    return jsonify({
        "item": {
            "subjectId": subject_id,
            "subjectType": 2 if (se or ep) else 1,
            "title": detail_path.replace("-", " ").title(),
            "detailPath": detail_path,
        },
        "se": int(se) if se.isdigit() else None,
        "ep": int(ep) if ep.isdigit() else None,
    })


@app.route("/api/play", methods=["POST"])
def api_play():
    body = request.get_json(silent=True) or {}
    subject_id = str(body.get("subjectId") or "").strip()
    detail_path = str(body.get("detailPath") or "").strip()
    se = str(body.get("se") if body.get("se") is not None else "0")
    ep = str(body.get("ep") if body.get("ep") is not None else "0")

    if not subject_id:
        return jsonify({"error": "Missing subjectId"}), 400

    params = {
        "subjectId": subject_id,
        "se": se,
        "ep": ep,
        "detailPath": detail_path,
        "streamSignType": "1",
        "supportCodecs[hevc]": "1",
        "supportCodecs[h264]": "1",
    }

    def try_fetch_options(req_params):
        last_err = "No playable streams returned"
        lang = CURRENT_LOCALE["lang"]
        for base in PLAY_HOSTS:
            if "mzfi.me" in base:
                ref = (
                    f"{base}/spa/videoPlayPage/movies/{detail_path}"
                    f"?id={subject_id}&detailSe=&detailEp=&lang={lang}&type=%2Fmovie%2Fdetail"
                )
                orig = None
                stream_origin = base
            else:
                ref = (
                    f"{base}/movies/{detail_path}"
                    f"?id={subject_id}&type=/movie/detail&detailSe=&detailEp=&lang={lang}"
                )
                orig = base
                stream_origin = base
            try:
                r = session.get(
                    base + "/wefeed-h5api-bff/subject/play",
                    params=req_params,
                    headers=api_headers(referer=ref, origin=orig),
                    timeout=15,
                )
                maybe_capture_token(r)
                if r.status_code != 200:
                    last_err = f"HTTP {r.status_code} from {base}"
                    continue
                payload = r.json()
                if payload.get("code") == 0 and isinstance(payload.get("data"), dict):
                    opts = build_quality_options(payload["data"], ref, stream_origin)
                    if opts:
                        return opts, None
                    last_err = "Empty streams (VIP/limited)"
                else:
                    last_err = payload.get("message") or f"API code {payload.get('code')}"
            except Exception as e:
                last_err = str(e)
        return [], last_err

    options, last_err = try_fetch_options(params)

    # Refresh guest token and retry if streams were empty or failed
    if not options:
        refresh_guest_token(subject_id)
        options, last_err = try_fetch_options(params)

    # Auto-fallback for series clicked with se=0/ep=0
    if not options and se == "0" and ep == "0":
        params["se"], params["ep"] = "1", "1"
        options, last_err = try_fetch_options(params)

    if not options:
        return jsonify({"error": last_err, "options": []}), 502

    local_origin = request.host_url.rstrip("/")
    for option in options:
        proxy_url = option.get("proxy_url")
        if proxy_url:
            local_url = urljoin(local_origin + "/", proxy_url.lstrip("/"))
            option["url"] = local_url
            option["direct_url"] = local_url
            option["directUrl"] = local_url
            option["web_url"] = local_url
            option["headers"] = {}

    return jsonify({"options": options})


@app.route("/proxy/img")
@app.route("/api/img")
def proxy_img():
    url = request.args.get("url", "").strip()
    if not url.startswith(("http://", "https://")):
        return "Bad URL", 400
    try:
        r = session.get(
            url,
            headers={
                "User-Agent": USER_AGENT,
                "Referer": "https://h5-static.aoneroom.com/",
                "Accept": "image/avif,image/webp,image/*,*/*;q=0.8",
            },
            timeout=15,
        )
        return Response(
            r.content,
            status=r.status_code,
            headers={
                "Content-Type": r.headers.get("Content-Type", "image/jpeg"),
                "Cache-Control": "public, max-age=86400",
            },
        )
    except Exception:
        return "Image error", 502


@app.route("/proxy/mp4/<stream_id>")
def proxy_mp4(stream_id):
    stream_info = ACTIVE_STREAMS.get(stream_id)
    if not stream_info:
        return "Stream not found", 404
    return stream_proxy(stream_info["url"], stream_info)


@app.route("/proxy/dash/<stream_id>/<path:subpath>")
def proxy_dash(stream_id, subpath):
    stream_info = ACTIVE_STREAMS.get(stream_id)
    if not stream_info:
        return "Stream not found", 404

    base_url = stream_info["base_url"]
    target_url = urljoin(base_url, subpath)
    if request.query_string:
        target_url += "?" + request.query_string.decode("utf-8")

    if subpath.endswith(".mpd"):
        headers = build_upstream_headers(stream_info)
        r = session.get(target_url, headers=headers, timeout=20)
        manifest = r.text.replace(base_url, f"/proxy/dash/{stream_id}/")
        return Response(
            manifest,
            status=r.status_code,
            headers={
                "Content-Type": "application/dash+xml",
                "Access-Control-Allow-Origin": "*",
            },
        )

    return stream_proxy(target_url, stream_info)


@app.route("/proxy/hls/<stream_id>/<path:subpath>")
def proxy_hls(stream_id, subpath):
    stream_info = ACTIVE_STREAMS.get(stream_id)
    if not stream_info:
        return "Stream not found", 404

    base_url = stream_info["base_url"]
    target_url = urljoin(base_url, subpath)
    if request.query_string:
        target_url += "?" + request.query_string.decode("utf-8")

    if subpath.endswith(".m3u8"):
        headers = build_upstream_headers(stream_info)
        r = session.get(target_url, headers=headers, timeout=20)
        playlist = r.text.replace(base_url, f"/proxy/hls/{stream_id}/")
        return Response(
            playlist,
            status=r.status_code,
            headers={
                "Content-Type": "application/vnd.apple.mpegurl",
                "Access-Control-Allow-Origin": "*",
            },
        )

    return stream_proxy(target_url, stream_info)


# ---------------- Extended Feature Routes ----------------

@app.route("/api/locale", methods=["GET", "POST"])
def api_locale():
    if request.method == "POST":
        body = request.get_json(silent=True) or {}
        req_lang = str(body.get("lang") or "en").strip().lower()
        match = next((x for x in SUPPORTED_LOCALES if x["code"] == req_lang), SUPPORTED_LOCALES[0])
        CURRENT_LOCALE["lang"] = match["code"]
        return jsonify({"lang": match["code"], "dir": match["dir"], "locales": SUPPORTED_LOCALES})

    cur = next((x for x in SUPPORTED_LOCALES if x["code"] == CURRENT_LOCALE["lang"]), SUPPORTED_LOCALES[0])
    return jsonify({"lang": cur["code"], "dir": cur["dir"], "locales": SUPPORTED_LOCALES})


@app.route("/api/filter-options")
def api_filter_options():
    return jsonify(DEFAULT_FILTER_OPTIONS)


@app.route("/api/hot-search")
def api_hot_search():
    keywords = []
    for path in (
        "/wefeed-h5api-bff/subject/everyone-search",
        "/wefeed-h5api-bff/subject/search-rank",
    ):
        try:
            data, _, _ = fetch_json_fallback(EXTENDED_API_HOSTS, path)
            raw = data.get("everyoneSearch") or data.get("hot") or data.get("items") or []
            for entry in raw:
                if isinstance(entry, str) and entry.strip():
                    keywords.append(entry.strip())
                elif isinstance(entry, dict):
                    t = entry.get("title") or entry.get("word") or entry.get("keyword")
                    if t:
                        keywords.append(str(t).strip())
            if keywords:
                break
        except Exception:
            continue

    if not keywords:
        try:
            data, _, _ = fetch_json_fallback(
                EXTENDED_API_HOSTS,
                "/wefeed-h5api-bff/subject/trending",
                params={"page": 1, "perPage": 14},
            )
            for r in data.get("subjectList") or data.get("items") or []:
                it = normalize_item(r)
                if it and it["title"]:
                    keywords.append(it["title"])
        except Exception:
            pass

    return jsonify({"items": list(dict.fromkeys(keywords))})


@app.route("/api/search-suggest")
def api_search_suggest():
    q = request.args.get("q", "").strip()
    if not q:
        return jsonify({"suggestions": []})

    suggestions = []
    try:
        data, _, _ = fetch_json_fallback(
            EXTENDED_API_HOSTS,
            "/wefeed-h5api-bff/subject/search-suggest",
            method="POST",
            json_body={"keyword": q, "perPage": 8},
        )
        for entry in data.get("items") or []:
            if isinstance(entry, dict):
                word = entry.get("word") or entry.get("title") or ""
                if word:
                    suggestions.append({"title": word, "meta": "Search"})
    except Exception:
        pass

    if not suggestions:
        try:
            data, _, _ = fetch_json_fallback(
                EXTENDED_API_HOSTS,
                "/wefeed-h5api-bff/subject/search",
                method="POST",
                json_body={"keyword": q, "page": 1, "perPage": 8, "subjectType": 0},
            )
            for raw in data.get("items") or data.get("subjectList") or []:
                it = normalize_item(raw)
                if it:
                    yr = str(it["releaseDate"])[:4]
                    suggestions.append({
                        "title": it["title"],
                        "meta": f"{'Series' if it['subjectType']==2 else 'Movie'} {yr}".strip(),
                        "item": it,
                    })
        except Exception:
            pass

    return jsonify({"suggestions": suggestions[:8]})


@app.route("/api/browse")
def api_browse():
    channel = request.args.get("channel", "movie").strip().lower()
    genre = request.args.get("genre", "").strip()
    country = request.args.get("country", "").strip()
    year = request.args.get("year", "").strip()
    sort = request.args.get("sort", "ForYou").strip()
    page = int(request.args.get("page", 1))
    per_page = int(request.args.get("perPage", 24))

    channel_map = {
        "movie": {"channelId": 1, "subjectType": 1, "defaultGenre": ""},
        "tv": {"channelId": 2, "subjectType": 2, "defaultGenre": ""},
        "animation": {"channelId": 1006, "subjectType": 0, "defaultGenre": "Animation"},
        "anime": {"channelId": 1006, "subjectType": 0, "defaultGenre": "Animation"},
        "indian": {"channelId": 1, "subjectType": 0, "defaultGenre": "", "defaultCountry": "India"},
        "hindi": {"channelId": 1, "subjectType": 0, "defaultGenre": "", "defaultCountry": "India"},
        "kids": {"channelId": 1, "subjectType": 0, "defaultGenre": "Family"},
        "shorttv": {"channelId": 2, "subjectType": 2, "defaultGenre": ""},
        "midnight": {"channelId": 1007, "subjectType": 0, "defaultGenre": ""},
    }
    cfg = channel_map.get(channel, {"channelId": 1, "subjectType": 0, "defaultGenre": ""})
    eff_genre = genre or cfg["defaultGenre"]
    eff_country = country or cfg.get("defaultCountry", "")

    payload = {
        "channelId": cfg["channelId"],
        "page": page,
        "perPage": per_page,
        "sort": sort,
    }
    if cfg["subjectType"]:
        payload["subjectType"] = cfg["subjectType"]
    if eff_genre:
        payload["genre"] = eff_genre
    if eff_country:
        payload["country"] = eff_country
    if year:
        payload["year"] = year

    items = []
    # 1. Primary MovieBox filter endpoint
    try:
        data, _, _ = fetch_json_fallback(
            EXTENDED_API_HOSTS,
            "/wefeed-h5api-bff/subject/filter",
            method="POST",
            json_body=payload,
        )
        raw_list = data.get("items") or data.get("subjectList") or []
        items = [x for x in (normalize_item(r) for r in raw_list) if x]
    except Exception:
        pass

    # 2. Fallback to keyword search if filter endpoint returned empty
    if not items:
        fallback_kw = " ".join(x for x in (eff_genre, eff_country, year) if x).strip()
        if not fallback_kw:
            fallback_kw = {
                "animation": "anime",
                "anime": "anime",
                "indian": "Indian",
                "hindi": "Hindi",
                "shorttv": "short drama",
                "midnight": "18",
            }.get(channel, "2025")
        try:
            data, _, _ = fetch_json_fallback(
                EXTENDED_API_HOSTS,
                "/wefeed-h5api-bff/subject/search",
                method="POST",
                json_body={
                    "keyword": fallback_kw,
                    "page": page,
                    "perPage": per_page,
                    "subjectType": cfg["subjectType"],
                },
            )
            raw_list = data.get("items") or data.get("subjectList") or []
            items = [x for x in (normalize_item(r) for r in raw_list) if x]
        except Exception:
            pass

    return jsonify({"items": items})


@app.route("/api/ranking")
def api_ranking():
    page = int(request.args.get("page", 1))
    per_page = int(request.args.get("perPage", 24))
    subject_type = int(request.args.get("subjectType", 0))

    items = []
    for path, params in (
        ("/wefeed-h5api-bff/subject/trending", {"page": page, "perPage": per_page}),
        ("/wefeed-h5api-bff/ranking-list/content", {"id": "1", "page": page, "perPage": per_page}),
    ):
        try:
            data, _, _ = fetch_json_fallback(EXTENDED_API_HOSTS, path, params=params)
            raw_list = data.get("subjectList") or data.get("items") or []
            parsed = [x for x in (normalize_item(r) for r in raw_list) if x]
            if subject_type in (1, 2):
                parsed = [x for x in parsed if x["subjectType"] == subject_type]
            if parsed:
                items = parsed
                break
        except Exception:
            continue

    return jsonify({"items": items})


@app.route("/api/subtitles")
def api_subtitles():
    subject_id = request.args.get("subjectId", "").strip()
    detail_path = request.args.get("detailPath", "").strip()
    se = request.args.get("se", "0").strip()
    ep = request.args.get("ep", "0").strip()
    if not subject_id:
        return jsonify({"subtitles": []})

    referer = (
        f"https://moviebox01.com/movies/{detail_path}"
        f"?id={subject_id}&type=/movie/detail&detailSe=&detailEp=&lang={CURRENT_LOCALE['lang']}"
    )
    params = {
        "id": subject_id,
        "subjectId": subject_id,
        "detailPath": detail_path,
        "se": se,
        "ep": ep,
    }
    subtitles = []
    for path in (
        "/wefeed-h5api-bff/subject/caption",
        "/wefeed-h5api-bff/subject/subtitle",
    ):
        try:
            data, _, _ = fetch_json_fallback(PLAY_HOSTS, path, params=params, referer=referer)
            raw_subs = data.get("captions") or data.get("subtitles") or data.get("items") or []
            for s in raw_subs:
                if isinstance(s, dict) and s.get("url"):
                    subtitles.append({
                        "id": str(s.get("id") or ""),
                        "lan": s.get("lan") or s.get("lanCode") or "en",
                        "lanName": s.get("lanName") or s.get("lan") or "Subtitle",
                        "url": url_for(
                            "proxy_sub",
                            url=s.get("url"),
                            _external=True,
                        ),
                    })
            if subtitles:
                break
        except Exception:
            continue

    return jsonify({"subtitles": subtitles})


@app.route("/proxy/sub")
@app.route("/api/sub-vtt")
def proxy_sub():
    url = request.args.get("url", "").strip()
    if not url.startswith(("http://", "https://")):
        return "Bad URL", 400
    try:
        r = session.get(
            url,
            headers={
                "User-Agent": USER_AGENT,
                "Referer": "https://moviebox01.com/",
                "Accept": "*/*",
            },
            timeout=15,
        )
        vtt_text = srt_to_vtt(r.text)
        return Response(
            vtt_text,
            status=200,
            headers={
                "Content-Type": "text/vtt; charset=utf-8",
                "Access-Control-Allow-Origin": "*",
            },
        )
    except Exception:
        return "Subtitle error", 502


@app.route("/proxy/media")
def proxy_media():
    url = request.args.get("url", "").strip()
    if not url.startswith(("http://", "https://")):
        return "Bad URL", 400
    stream_info = {
        "referer": "https://moviebox01.com/",
        "origin": "https://moviebox01.com",
        "sign_cookie": "",
    }
    return stream_proxy(url, stream_info)


@app.route("/download/mp4/<stream_id>")
def download_mp4(stream_id):
    stream_info = ACTIVE_STREAMS.get(stream_id)
    if not stream_info:
        return "Stream not found", 404
    filename = request.args.get("filename", "video.mp4").strip() or "video.mp4"
    safe_name = re.sub(r'[^a-zA-Z0-9._ -]', "_", filename)
    upstream_headers = build_upstream_headers(stream_info)
    r = session.get(stream_info["url"], headers=upstream_headers, stream=True, timeout=25)

    def generate():
        try:
            for chunk in r.iter_content(chunk_size=65536):
                if chunk:
                    yield chunk
        finally:
            r.close()

    resp_headers = {
        "Content-Type": r.headers.get("Content-Type", "video/mp4"),
        "Content-Disposition": f'attachment; filename="{safe_name}"',
        "Access-Control-Allow-Origin": "*",
    }
    if "Content-Length" in r.headers:
        resp_headers["Content-Length"] = r.headers["Content-Length"]

    return Response(stream_with_context(generate()), status=r.status_code, headers=resp_headers)


@app.route("/api/reviews")
def api_reviews():
    subject_id = request.args.get("subjectId", "").strip()
    page = request.args.get("page", "1").strip()
    next_page = request.args.get("nextPage", "").strip()
    if not subject_id:
        return jsonify({"items": [], "pager": {"hasMore": False, "nextPage": ""}})

    params = {"subjectId": subject_id, "page": next_page or page, "perPage": 15}
    try:
        data, _, _ = fetch_json_fallback(
            EXTENDED_API_HOSTS,
            "/wefeed-h5api-bff/post/subject-list",
            params=params,
        )
        items = [p for p in (normalize_post(x) for x in (data.get("items") or [])) if p]
        pager = data.get("pager") if isinstance(data.get("pager"), dict) else {}
        return jsonify({
            "items": items,
            "pager": {
                "hasMore": bool(pager.get("hasMore")),
                "nextPage": str(pager.get("nextPage") or ""),
            },
        })
    except Exception:
        return jsonify({"items": [], "pager": {"hasMore": False, "nextPage": ""}})


@app.route("/api/actor")
def api_actor():
    staff_id = request.args.get("staffId", "").strip()
    detail_path = request.args.get("detailPath", "").strip()
    name = request.args.get("name", "").strip()
    bio = ""
    items = []

    if staff_id or detail_path:
        for path, params in (
            ("/wefeed-h5api-bff/staff/detail", {"staffId": staff_id, "detailPath": detail_path}),
            ("/wefeed-h5api-bff/staff/subject-list", {"staffId": staff_id, "page": 1, "perPage": 24}),
        ):
            try:
                data, _, _ = fetch_json_fallback(EXTENDED_API_HOSTS, path, params=params)
                if isinstance(data.get("staff"), dict):
                    bio = data["staff"].get("description") or data["staff"].get("biography") or bio
                raw_list = (
                    data.get("items")
                    or data.get("subjects")
                    or data.get("subjectList")
                    or []
                )
                parsed = [x for x in (normalize_item(r) for r in raw_list) if x]
                if parsed:
                    items = parsed
                    break
            except Exception:
                continue

    if not items and name:
        try:
            data, _, _ = fetch_json_fallback(
                EXTENDED_API_HOSTS,
                "/wefeed-h5api-bff/subject/search",
                method="POST",
                json_body={"keyword": name, "page": 1, "perPage": 24, "subjectType": 0},
            )
            raw_list = data.get("items") or data.get("subjectList") or []
            items = [x for x in (normalize_item(r) for r in raw_list) if x]
        except Exception:
            pass

    return jsonify({"bio": bio, "items": items})


if __name__ == "__main__":
    print("Open in your browser: http://127.0.0.1:8080")
    app.run(host="127.0.0.1", port=8080, threaded=True)
