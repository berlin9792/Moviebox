const http = require("node:http");
const fs = require("node:fs");
const path = require("node:path");

const root = __dirname;
const apiOrigin = process.env.MOVIEWEB_API_ORIGIN || "https://dekhodev.dekhohatke.store";
const androidUserAgent =
  "Mozilla/5.0 (Linux; Android 13; K) AppleWebKit/537.36 " +
  "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 DekhoHatkeAndroid/1.0";
const port = Number(process.env.PORT || 4173);

const contentTypes = {
  ".css": "text/css; charset=utf-8",
  ".html": "text/html; charset=utf-8",
  ".js": "application/javascript; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".svg": "image/svg+xml",
};

const capturedResponses = new Map([
  ["/api/home", "api-home-response.json"],
  ["/api/search-suggest", "request-1-api-response.json"],
  ["/api/search", "request-2-api-response.json"],
  ["/api/detail", "request-3-api-response.json"],
  ["/api/subtitles", "request-4-api-response.json"],
  ["/api/play", "request-5-api-response.json"],
  ["/api/filter-options", "request-140-response.json"],
  ["/api/browse", "request-141-response.json"],
]);

function sendJson(response, status, value) {
  const body = JSON.stringify(value);
  response.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Content-Length": Buffer.byteLength(body),
  });
  response.end(body);
}

function copyResponseHeaders(source, target) {
  for (const [name, value] of source.headers) {
    const lowerName = name.toLowerCase();
    if (
      lowerName === "content-encoding" ||
      lowerName === "content-length" ||
      lowerName === "transfer-encoding" ||
      lowerName === "connection"
    ) {
      continue;
    }
    target.setHeader(name, value);
  }
}

function serveCapturedResponse(response, pathname) {
  const filename = capturedResponses.get(pathname);
  if (!filename) return Promise.resolve(false);

  return new Promise((resolve) => {
    fs.readFile(path.join(root, "evidence", filename), (error, content) => {
      if (error) {
        resolve(false);
        return;
      }
      response.writeHead(200, {
        "Content-Type": "application/json; charset=utf-8",
        "Content-Length": content.length,
        "X-MovieWeb-Captured-Fallback": "true",
      });
      response.end(content);
      resolve(true);
    });
  });
}

async function proxyApi(request, response, pathname) {
  const targetUrl = new URL(pathname + (new URL(request.url, "http://localhost").search), apiOrigin);
  const headers = new Headers();

  for (const name of [
    "accept",
    "accept-language",
    "authorization",
    "content-type",
    "origin",
    "referer",
    "x-user-aid",
    "x-user-lang",
    "x-user-token",
  ]) {
    if (request.headers[name]) headers.set(name, request.headers[name]);
  }
  headers.set("user-agent", androidUserAgent);

  const body =
    request.method === "GET" || request.method === "HEAD"
      ? undefined
      : await new Promise((resolve, reject) => {
          const chunks = [];
          request.on("data", (chunk) => chunks.push(chunk));
          request.on("end", () => resolve(Buffer.concat(chunks)));
          request.on("error", reject);
        });

  try {
    const upstream = await fetch(targetUrl, {
      method: request.method,
      headers,
      body,
      redirect: "follow",
    });
    if (upstream.status >= 400 && (await serveCapturedResponse(response, pathname))) {
      return;
    }
    const upstreamBody = Buffer.from(await upstream.arrayBuffer());
    copyResponseHeaders(upstream, response);
    response.setHeader("Content-Length", upstreamBody.length);
    response.writeHead(upstream.status);
    response.end(upstreamBody);
  } catch (error) {
    sendJson(response, 502, {
      error: "API proxy failed",
      message: error instanceof Error ? error.message : "Unknown proxy error",
    });
  }
}

function serveStatic(request, response, pathname) {
  const requestPath = pathname === "/" ? "/index.html" : pathname;
  const filePath = path.resolve(root, "." + requestPath);

  if (filePath !== root && !filePath.startsWith(root + path.sep)) {
    sendJson(response, 403, { error: "Forbidden" });
    return;
  }

  fs.readFile(filePath, (error, content) => {
    if (error) {
      sendJson(response, 404, { error: "Not found" });
      return;
    }
    response.writeHead(200, {
      "Content-Type": contentTypes[path.extname(filePath)] || "application/octet-stream",
      "Content-Length": content.length,
    });
    response.end(content);
  });
}

const server = http.createServer((request, response) => {
  const requestUrl = new URL(request.url, "http://localhost");
  if (requestUrl.pathname.startsWith("/api/")) {
    proxyApi(request, response, requestUrl.pathname).catch((error) => {
      sendJson(response, 500, {
        error: "Proxy request failed",
        message: error instanceof Error ? error.message : "Unknown proxy error",
      });
    });
    return;
  }
  serveStatic(request, response, requestUrl.pathname);
});

server.listen(port, () => {
  console.log(`MovieWeb listening at http://localhost:${port}`);
  console.log(`API proxy target: ${apiOrigin}`);
});
