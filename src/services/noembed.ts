interface NoEmbedResult {
  title: string;
  authorName: string;
  thumbnailUrl: string | null;
}

export async function fetchVideoMetadata(url: string): Promise<NoEmbedResult | null> {
  try {
    const response = await fetch(
      `https://noembed.com/embed?url=${encodeURIComponent(url)}`
    );
    if (!response.ok) return null;
    const data = await response.json();
    if (data.error || !data.title) return null;
    return {
      title: data.title as string,
      authorName: (data.author_name as string) || '',
      thumbnailUrl: (data.thumbnail_url as string) || null,
    };
  } catch {
    return null;
  }
}
