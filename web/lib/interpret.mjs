function getCandidateModels(preferredModel) {
  return [...new Set([
    preferredModel,
    'gemini-3.5-flash-lite',
    'gemini-3.5-flash',
    'gemini-flash-latest'
  ].filter(Boolean))];
}

/**
 * Deterministically parses offline voice/text commands across English, Hindi, and Marathi.
 */
export function parseLocalCommand(rawInput) {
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

/**
 * Calls the Gemini REST API as a fallback for unrecognized commands when GEMINI_API_KEY is configured.
 */
export async function callGemini(command, language, env = process.env) {
  const apiKey = (env.GEMINI_API_KEY || '').trim();
  if (!apiKey) {
    return {
      ok: false,
      keyMissing: true,
      message: 'Gemini API key is not set. Standard voice & settings commands still work locally, or add GEMINI_API_KEY to .env to test AI fallback.'
    };
  }

  const preferredModel = (env.GEMINI_MODEL || 'gemini-3.5-flash-lite').trim();
  const candidateModels = getCandidateModels(preferredModel);
  const prompt = [
    'You are ElderAssist, a gentle voice assistant for elderly Android users.',
    `Selected language: ${language}.`,
    `User request: "${command}"`,
    'Reply in strict JSON with keys: intent (OPEN_SETTING, OPEN_APP, PLACE_CALL, CLARIFY, UNSUPPORTED), summary (1 calm sentence).'
  ].join('\n');

  for (const model of candidateModels) {
    try {
      const url = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(model)}:generateContent?key=${encodeURIComponent(apiKey)}`;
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

/**
 * Shared request handler logic for /api/interpret across Node HTTP and Vercel Functions.
 */
export async function interpretCommand(payload, env = process.env) {
  const command = String(payload?.command || '').trim();
  const language = String(payload?.language || 'ENGLISH');
  const geminiConfigured = Boolean((env.GEMINI_API_KEY || '').trim());

  if (!command) {
    return {
      status: 400,
      body: { error: 'Please type or speak a command first.' }
    };
  }

  const local = parseLocalCommand(command);
  if (local) {
    return {
      status: 200,
      body: {
        matched: true,
        source: local.source,
        intent: local.intent,
        requiresConfirmation: local.requiresConfirmation,
        recipient: local.recipient || null,
        summary: local.summary,
        geminiConfigured
      }
    };
  }

  const ai = await callGemini(command, language, env);
  if (ai.ok) {
    return {
      status: 200,
      body: {
        matched: true,
        source: `GEMINI (${ai.model})`,
        intent: ai.intent,
        requiresConfirmation: ai.intent === 'PLACE_CALL',
        summary: ai.summary,
        geminiConfigured: true
      }
    };
  }

  return {
    status: 200,
    body: {
      matched: false,
      keyNotSet: Boolean(ai.keyMissing),
      source: 'AI_FALLBACK',
      summary: ai.message,
      geminiConfigured
    }
  };
}
