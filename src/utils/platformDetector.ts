import { VideoPlatform } from '../types';

export function detectPlatform(url: string): VideoPlatform {
  const lower = url.toLowerCase();
  if (lower.includes('facebook.com') || lower.includes('fb.watch') || lower.includes('fb.me')) {
    return 'FACEBOOK';
  }
  if (lower.includes('instagram.com') || lower.includes('instagr.am')) {
    return 'INSTAGRAM';
  }
  if (lower.includes('tiktok.com') || lower.includes('vm.tiktok.com') || lower.includes('vt.tiktok.com')) {
    return 'TIKTOK';
  }
  return 'UNKNOWN';
}

export const PLATFORM_LABELS: Record<VideoPlatform, string> = {
  FACEBOOK: 'Facebook',
  INSTAGRAM: 'Instagram',
  TIKTOK: 'TikTok',
  UNKNOWN: 'Desconocido',
};

export const PLATFORM_COLORS: Record<VideoPlatform, string> = {
  FACEBOOK: '#1877F2',
  INSTAGRAM: '#E1306C',
  TIKTOK: '#000000',
  UNKNOWN: '#888888',
};
