interface Env {
  PAGES: KVNamespace;
  ADMIN_TOKEN: string;
  PUBLIC_BASE_URL: string;
}
interface PageData {
  title: string;
  message: string;
  buttonText: string;
  createdAt: string;
}

const headers = {
  "content-type": "application/json; charset=utf-8",
  "cache-control": "no-store",
  "x-content-type-options": "nosniff"
};

function json(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data), { status, headers });
}
function escapeHtml(value: string): string {
  return value.replace(/[&<>"']/g, c => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  })[c]!);
}
function validText(v: unknown, max: number): v is string {
  return typeof v === "string" && v.trim().length > 0 && v.length <= max;
}
function makeId(): string {
  return crypto.randomUUID().replace(/-/g, "").slice(0, 16);
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: {
        "access-control-allow-origin": "*",
        "access-control-allow-methods": "POST, GET, DELETE, OPTIONS",
        "access-control-allow-headers": "authorization, content-type",
        "access-control-max-age": "86400"
      }});
    }

    if (url.pathname === "/api/pages" && request.method === "GET") {
      if (!env.ADMIN_TOKEN || request.headers.get("authorization") !== `Bearer ${env.ADMIN_TOKEN}`) {
        return json({ error: "Unauthorized" }, 401);
      }
      const listed = await env.PAGES.list({ limit: 100 });
      const pages = await Promise.all(listed.keys.map(async key => {
        const raw = await env.PAGES.get(key.name);
        if (!raw) return null;
        const page = JSON.parse(raw) as PageData;
        return { id: key.name, title: page.title, createdAt: page.createdAt,
          url: `${env.PUBLIC_BASE_URL.replace(/\/$/, "")}/p/${key.name}` };
      }));
      return json({ pages: pages.filter(Boolean).sort((a, b) =>
        (b!.createdAt).localeCompare(a!.createdAt)) });
    }

    if (url.pathname.startsWith("/api/pages/") && request.method === "DELETE") {
      if (!env.ADMIN_TOKEN || request.headers.get("authorization") !== `Bearer ${env.ADMIN_TOKEN}`) {
        return json({ error: "Unauthorized" }, 401);
      }
      const id = url.pathname.slice("/api/pages/".length);
      if (!/^[a-f0-9]{16}$/.test(id)) return json({ error: "Invalid page ID" }, 400);
      const existing = await env.PAGES.get(id);
      if (!existing) return json({ error: "Not found" }, 404);
      await env.PAGES.delete(id);
      return json({ deleted: true });
    }

    if (url.pathname === "/api/deploy" && request.method === "POST") {
      if (!env.ADMIN_TOKEN || request.headers.get("authorization") !== `Bearer ${env.ADMIN_TOKEN}`) {
        return json({ error: "Unauthorized" }, 401);
      }
      let body: Partial<PageData>;
      try { body = await request.json() as Partial<PageData>; }
      catch { return json({ error: "Invalid JSON" }, 400); }

      if (!validText(body.title, 90) || !validText(body.message, 600) ||
          !validText(body.buttonText, 40)) {
        return json({ error: "Title, message, or button text is invalid." }, 400);
      }
      const id = makeId();
      const page: PageData = {
        title: body.title.trim(),
        message: body.message.trim(),
        buttonText: body.buttonText.trim(),
        createdAt: new Date().toISOString()
      };
      await env.PAGES.put(id, JSON.stringify(page), { expirationTtl: 60 * 60 * 24 * 30 });
      return json({ id, url: `${env.PUBLIC_BASE_URL.replace(/\/$/, "")}/p/${id}` }, 201);
    }

    if (url.pathname.startsWith("/p/") && request.method === "GET") {
      const id = url.pathname.slice(3);
      if (!/^[a-f0-9]{16}$/.test(id)) return new Response("Not found", { status: 404 });
      const raw = await env.PAGES.get(id);
      if (!raw) return new Response("Not found", { status: 404 });
      const page = JSON.parse(raw) as PageData;
      const html = `<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<meta name="robots" content="noindex,nofollow"><title>${escapeHtml(page.title)}</title>
<style>
*{box-sizing:border-box}body{margin:0;min-height:100vh;background:#09090c;color:#f5f5f5;font:16px system-ui;display:grid;place-items:center;padding:24px}
main{max-width:560px;width:100%;background:#171217;border:1px solid #76202c;border-radius:20px;padding:30px;box-shadow:0 20px 70px #000}
.tag{color:#ff4055;font-size:12px;font-weight:800;letter-spacing:2px}h1{font-size:28px}p{line-height:1.7;color:#d2c7cb}
.notice{background:#2b1119;border-left:4px solid #ff304f;padding:14px;border-radius:8px;color:#ffdce1;font-size:14px}
button{background:#ff304f;color:white;border:0;border-radius:10px;padding:13px 18px;font-weight:700}
footer{color:#958b90;font-size:12px;margin-top:24px}
</style></head><body><main><div class="tag">HACK AC · SECURITY AWARENESS</div>
<h1>${escapeHtml(page.title)}</h1><p>${escapeHtml(page.message)}</p>
<div class="notice">Training simulation: this page is not affiliated with any third-party service. Never enter a real password or sensitive information.</div>
<p><button type="button" id="ack">${escapeHtml(page.buttonText)}</button></p>
<p id="result" aria-live="polite"></p><footer>Authorized educational demonstration · No credentials are requested or stored.</footer>
</main><script>
document.getElementById('ack').addEventListener('click',()=>{document.getElementById('result').textContent='Thank you. Simulation acknowledged.';});
</script></body></html>`;
      return new Response(html, { headers: {
        "content-type": "text/html; charset=utf-8",
        "x-content-type-options": "nosniff",
        "content-security-policy": "default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; base-uri 'none'; frame-ancestors 'none'",
        "referrer-policy": "no-referrer",
        "cache-control": "public, max-age=60"
      }});
    }
    return json({ service: "HACK AC", status: "online" });
  }
};
