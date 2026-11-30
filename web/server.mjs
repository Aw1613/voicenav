import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const PUBLIC_DIR = path.join(__dirname, 'public');
const PORT = Number(process.env.PORT || 3000);
const GEMINI_API_KEY = (process.env.GEMINI_API_KEY || '').trim();
const GEMINI_MODEL = (process.env.GEMINI_MODEL || 'gemini-3.5-flash-lite').trim();
const APK_PATH = path.join(PUBLIC_DIR, 'elderassist.apk');

const candidateModels = [...new Set([
  GEMINI_MODEL,
  'gemini-3.5-flash-lite',
  'gemini-3.5-flash',
  'gemini-flash-latest'
].filter(Boolean))];

function sendJson(res, status, data) {
  const body = JSON.stringify(data);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store'
  });
  res.end(body);
}

function parseLocalCommand(rawInput) {
  const q = String(rawInput || '').trim().toLowerCase();
  if (!q) return null;

  const settingRules = [
    { key: 'HOTSPOT', label: 'Hotspot Settings', words: ['hotspot', 'हॉटस्पॉट', 'हॉटस्पॉट्स', 'tethering'] },
    { key: 'WIFI', label: 'Wi-Fi Settings', words: ['wifi', 'wi-fi', 'वाई-फाई', 'वाईफाई', 'वाय-फाय', 'वायफाय'] },
    { key: 'BLUETOOTH', label: 'Bluetooth Settings', words: ['bluetooth', 'ब्लूटूथ'] },
    { key: 'DISPLAY', label: 'Display & Brightness', words: ['display', 'brightness', 'स्क्रीन', 'चमक', 'डिस्प्ले', 'तेजस्वीपणा'] },
    { key: 'SOUND', label: 'Sound & Volume', words: ['sound', 'volume', 'आवाज', 'आवाज़', 'व्हॉल्यूम'] },
    { key: 'BATTERY', label: 'Battery Saver', words: ['battery', 'बैटरी', 'बॅटरी'] }
  ];

  for (const rule of settingRules) {
    if (rule.words.some((w) => q.includes(w))) {
      return {
        matched: true,
        source: 'LOCAL_PARSER',
        intent: 'OPEN_SETTING',
        destination: rule.key,
        requiresConfirmation: false,
        summary: `Opening ${rule.label}.`
      };
    }
  }

  const callMatch = q.match(/(?:whatsapp|video|वीडियो|व्हिडिओ)?\s*(?:call|कॉल|फोन करा)\s+(.+)/i);
  if (callMatch && callMatch[1]) {
    const recipient = callMatch[1].replace(/(?:को|यांना|please|करो|करा)$/gi, '').trim() || 'Contact';
    const isWhatsApp = q.includes('whatsapp') || q.includes('व्हाट्सएप') || q.includes('व्हॉट्सॲप') || q.includes('video');
    return {
      matched: true,
      source: 'LOCAL_PARSER',
      intent: isWhatsApp ? 'PLACE_WHATSAPP_CALL' : 'PLACE_CALL',
      recipient,
      requiresConfirmation: true,
      summary: `Ready to ${isWhatsApp ? 'WhatsApp call' : 'call'} ${recipient} after your confirmation.`
    };
  }

  if (q.includes('home') || q.includes('होम') || q.includes('घर')) {
    return {
      matched: true,
      source: 'LOCAL_PARSER',
      intent: 'GO_HOME',
      requiresConfirmation: false,
      summary: 'Returning to the Home screen.'
    };
  }

  if (q.includes('youtube') || q.includes('यूट्यूब') || q.includes('chrome') || q.includes('whatsapp')) {
    const appName = q.includes('youtube') || q.includes('यूट्यूब')
      ? 'YouTube'
      : q.includes('chrome')
        ? 'Chrome'
        : 'WhatsApp';
    return {
      matched: true,
      source: 'LOCAL_PARSER',
      intent: 'OPEN_NAMED_APP',
      appName,
      requiresConfirmation: false,
      summary: `Opening ${appName}.`
    };
  }

  return null;
}

async function callGemini(command, language) {
  if (!GEMINI_API_KEY) {
    return {
      ok: false,
      keyMissing: true,
      message: 'Gemini API key is not set. Standard voice & settings commands still work locally, or add GEMINI_API_KEY to .env to test AI fallback.'
    };
  }

  const prompt = [
    'You are ElderAssist, a gentle voice assistant for elderly Android users.',
    `Selected language: ${language}.`,
    `User request: "${command}"`,
    'Reply in strict JSON with keys: intent (OPEN_SETTING, OPEN_APP, PLACE_CALL, CLARIFY, UNSUPPORTED), summary (1 calm sentence).'
  ].join('\n');

  for (const model of candidateModels) {
    try {
      const url = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(GEMINI_API_KEY)}`;
      const response = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          contents: [{ parts: [{ text: prompt }] }],
          generationConfig: {
            temperature: 0.1,
            responseMimeType: 'application/json'
          }
        })
      });
      if (!response.ok) continue;
      const payload = await response.json();
      const rawText = payload?.candidates?.[0]?.content?.parts?.[0]?.text || '';
      if (!rawText) continue;
      let parsed = null;
      try {
        parsed = JSON.parse(rawText);
      } catch {
        parsed = { intent: 'CLARIFY', summary: rawText };
      }
      return {
        ok: true,
        model,
        intent: parsed.intent || 'CLARIFY',
        summary: parsed.summary || 'Understood your request.'
      };
    } catch {
      // Try next candidate model
    }
  }

  return {
    ok: false,
    keyMissing: false,
    message: 'Could not reach Gemini API right now. Please verify your GEMINI_API_KEY or network access.'
  };
}

function readRequestBody(req) {
  return new Promise((resolve, reject) => {
    let raw = '';
    req.on('data', (chunk) => {
      raw += chunk;
      if (raw.length > 64 * 1024) {
        reject(new Error('Body too large'));
      }
    });
    req.on('end', () => resolve(raw));
    req.on('error', reject);
  });
}

const server = http.createServer(async (req, res) => {
  const reqUrl = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);
  const pathname = reqUrl.pathname;

  if (req.method === 'GET' && pathname === '/api/health') {
    return sendJson(res, 200, {
      status: 'ok',
      app: 'ElderAssist',
      geminiConfigured: Boolean(GEMINI_API_KEY),
      apkAvailable: fs.existsSync(APK_PATH)
    });
  }

  if (req.method === 'POST' && pathname === '/api/interpret') {
    try {
      const bodyRaw = await readRequestBody(req);
      const body = bodyRaw ? JSON.parse(bodyRaw) : {};
      const command = String(body.command || '').trim();
      const language = String(body.language || 'ENGLISH');
      if (!command) {
        return sendJson(res, 400, { error: 'Please type or speak a command first.' });
      }

      const local = parseLocalCommand(command);
      if (local) {
        return sendJson(res, 200, {
          matched: true,
          source: local.source,
          intent: local.intent,
          requiresConfirmation: local.requiresConfirmation,
          recipient: local.recipient || null,
          summary: local.summary,
          geminiConfigured: Boolean(GEMINI_API_KEY)
        });
      }

      const ai = await callGemini(command, language);
      if (ai.ok) {
        return sendJson(res, 200, {
          matched: true,
          source: `GEMINI (${ai.model})`,
          intent: ai.intent,
          requiresConfirmation: ai.intent === 'PLACE_CALL',
          summary: ai.summary,
          geminiConfigured: true
        });
      }

      return sendJson(res, 200, {
        matched: false,
        keyNotSet: Boolean(ai.keyMissing),
        source: 'AI_FALLBACK',
        summary: ai.message,
        geminiConfigured: Boolean(GEMINI_API_KEY)
      });
    } catch {
      return sendJson(res, 400, { error: 'Invalid request payload.' });
    }
  }

  if (req.method === 'GET' && pathname === '/download/elderassist.apk') {
    if (!fs.existsSync(APK_PATH)) {
      return sendJson(res, 404, { error: 'Android APK is not bundled yet.' });
    }
    const stat = fs.statSync(APK_PATH);
    res.writeHead(200, {
      'Content-Type': 'application/vnd.android.package-archive',
      'Content-Disposition': 'attachment; filename="ElderAssist.apk"',
      'Content-Length': stat.size
    });
    fs.createReadStream(APK_PATH).pipe(res);
    return;
  }

  if (req.method === 'GET') {
    const safePath = pathname === '/' ? '/index.html' : pathname;
    const filePath = path.join(PUBLIC_DIR, path.normalize(safePath));
    if (!filePath.startsWith(PUBLIC_DIR) || !fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
      const indexFile = path.join(PUBLIC_DIR, 'index.html');
      res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
      fs.createReadStream(indexFile).pipe(res);
      return;
    }

    const stat = fs.statSync(filePath);
    const ext = path.extname(filePath).toLowerCase();
    const mimeMap = {
      '.html': 'text/html; charset=utf-8',
      '.css': 'text/css; charset=utf-8',
      '.js': 'application/javascript; charset=utf-8',
      '.json': 'application/json; charset=utf-8',
      '.mp4': 'video/mp4',
      '.webm': 'video/webm',
      '.mov': 'video/quicktime',
      '.png': 'image/png',
      '.jpg': 'image/jpeg',
      '.jpeg': 'image/jpeg',
      '.svg': 'image/svg+xml'
    };
    const mime = mimeMap[ext] || 'application/octet-stream';
    const range = req.headers.range;
    if (range && stat.size > 0) {
      const m = range.match(/bytes=(\d*)-(\d*)/);
      const start = m && m[1] ? parseInt(m[1], 10) : 0;
      const end = m && m[2] ? Math.min(parseInt(m[2], 10), stat.size - 1) : stat.size - 1;
      if (start >= stat.size || end < start) {
        res.writeHead(416, { 'Content-Range': `bytes */${stat.size}` });
        res.end();
        return;
      }
      res.writeHead(206, {
        'Content-Range': `bytes ${start}-${end}/${stat.size}`,
        'Accept-Ranges': 'bytes',
        'Content-Length': end - start + 1,
        'Content-Type': mime
      });
      fs.createReadStream(filePath, { start, end }).pipe(res);
      return;
    }

    res.writeHead(200, {
      'Content-Type': mime,
      'Content-Length': stat.size,
      'Accept-Ranges': 'bytes'
    });
    fs.createReadStream(filePath).pipe(res);
    return;
  }

  sendJson(res, 405, { error: 'Method not allowed' });
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`ElderAssist web portal listening on http://0.0.0.0:${PORT}`);
});
