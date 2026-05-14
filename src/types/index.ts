export type VideoPlatform = 'FACEBOOK' | 'INSTAGRAM' | 'TIKTOK' | 'UNKNOWN';

export interface VideoEntry {
  id: string;
  url: string;
  platform: VideoPlatform;
  title: string;
  authorName: string;
  thumbnailUrl: string | null;
  userNote: string;
  aiSummary: string;
  savedAt: number;
  isTitleManual: boolean;
}

export type RootStackParamList = {
  Home: undefined;
  AddVideo: { sharedUrl?: string } | undefined;
  Detail: { videoId: string };
  Player: { url: string };
};
