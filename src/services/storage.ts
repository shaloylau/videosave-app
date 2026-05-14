import * as FileSystem from 'expo-file-system';
import { VideoEntry } from '../types';

const STORAGE_FILE = FileSystem.documentDirectory + 'videos.json';

export async function getAllVideos(): Promise<VideoEntry[]> {
  try {
    const info = await FileSystem.getInfoAsync(STORAGE_FILE);
    if (!info.exists) return [];
    const content = await FileSystem.readAsStringAsync(STORAGE_FILE);
    if (!content.trim()) return [];
    return JSON.parse(content) as VideoEntry[];
  } catch {
    return [];
  }
}

export async function saveAllVideos(videos: VideoEntry[]): Promise<void> {
  await FileSystem.writeAsStringAsync(STORAGE_FILE, JSON.stringify(videos, null, 2));
}

export async function addVideo(video: VideoEntry): Promise<void> {
  const current = await getAllVideos();
  await saveAllVideos([video, ...current]);
}

export async function deleteVideo(id: string): Promise<void> {
  const current = await getAllVideos();
  await saveAllVideos(current.filter((v) => v.id !== id));
}

export async function getVideoById(id: string): Promise<VideoEntry | null> {
  const all = await getAllVideos();
  return all.find((v) => v.id === id) ?? null;
}
