import { interpretCommand } from '../web/lib/interpret.mjs';

/**
 * Vercel Serverless Function for POST /api/interpret.
 */
export async function POST(request) {
  try {
    const body = await request.json().catch(() => null);
    if (!body || typeof body !== 'object') {
      return Response.json(
        { error: 'Invalid request payload.' },
        {
          status: 400,
          headers: { 'Cache-Control': 'no-store' }
        }
      );
    }

    const result = await interpretCommand(body);
    return Response.json(result.body, {
      status: result.status,
      headers: { 'Cache-Control': 'no-store' }
    });
  } catch (error) {
    console.error('Error in /api/interpret:', error);
    return Response.json(
      { error: 'Invalid request payload.' },
      {
        status: 400,
        headers: { 'Cache-Control': 'no-store' }
      }
    );
  }
}
