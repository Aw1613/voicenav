/**
 * Vercel Serverless Function for GET /api/health.
 */
export function GET() {
  const geminiConfigured = Boolean((process.env.GEMINI_API_KEY || '').trim());
  return Response.json(
    {
      status: 'ok',
      app: 'ElderAssist',
      geminiConfigured,
      apkAvailable: true
    },
    {
      headers: {
        'Cache-Control': 'no-store'
      }
    }
  );
}
