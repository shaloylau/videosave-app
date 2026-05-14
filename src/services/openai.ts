const API_KEY = process.env.EXPO_PUBLIC_GEMINI_API_KEY ?? '';
const GEMINI_URL =
  'https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent';

export async function generateVideoSummary(
  title: string,
  platformName: string,
  userNote: string
): Promise<string> {
  if (!API_KEY || API_KEY === 'AIzaSy-your-gemini-api-key-here') {
    return 'Resumen no disponible. Configura tu API key de Gemini en el archivo .env (obtenla gratis en aistudio.google.com).';
  }

  const prompt = [
    'Crea un resumen de exactamente 3 oraciones sobre este video guardado:',
    `- Plataforma: ${platformName}`,
    `- Título: ${title}`,
    userNote ? `- Nota del usuario: ${userNote}` : '',
    '',
    'El resumen debe describir de qué trata el video y por qué el usuario lo guardó. Responde solo en español.',
  ]
    .filter(Boolean)
    .join('\n');

  try {
    const response = await fetch(`${GEMINI_URL}?key=${API_KEY}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        contents: [{ parts: [{ text: prompt }] }],
        generationConfig: { maxOutputTokens: 300, temperature: 0.7 },
      }),
    });

    if (!response.ok) {
      const err = await response.json().catch(() => ({}));
      throw new Error((err as any)?.error?.message ?? `HTTP ${response.status}`);
    }

    const data = await response.json();
    const text: string = data?.candidates?.[0]?.content?.parts?.[0]?.text ?? '';
    return text.trim() || 'Resumen no disponible.';
  } catch (e: any) {
    return `Error al generar resumen: ${e.message ?? 'Error desconocido'}`;
  }
}
