import { NativeStackScreenProps } from '@react-navigation/native-stack';
import React, { useEffect, useState } from 'react';
import {
  ActivityIndicator,
  Image,
  ScrollView,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';
import PlatformBadge from '../components/PlatformBadge';
import { showDeleteConfirm } from '../components/ConfirmDeleteDialog';
import { deleteVideo, getVideoById } from '../services/storage';
import { RootStackParamList, VideoEntry } from '../types';
import { formatDate } from '../utils/dateFormatter';

type Props = NativeStackScreenProps<RootStackParamList, 'Detail'>;

export default function DetailScreen({ navigation, route }: Props) {
  const { videoId } = route.params;
  const [video, setVideo] = useState<VideoEntry | null>(null);

  useEffect(() => {
    getVideoById(videoId).then(setVideo);
  }, [videoId]);

  const handleDelete = () => {
    if (!video) return;
    showDeleteConfirm(video.title, async () => {
      await deleteVideo(videoId);
      navigation.goBack();
    });
  };

  if (!video) {
    return (
      <View style={styles.centered}>
        <ActivityIndicator size="large" color="#1B6FDE" />
      </View>
    );
  }

  return (
    <ScrollView style={styles.container} contentContainerStyle={styles.content}>

      {video.thumbnailUrl ? (
        <Image source={{ uri: video.thumbnailUrl }} style={styles.thumbnail} />
      ) : (
        <View style={[styles.thumbnail, styles.thumbnailPlaceholder]}>
          <Text style={styles.playIconBig}>▶</Text>
        </View>
      )}

      <View style={styles.badgeRow}>
        <PlatformBadge platform={video.platform} />
        {video.isTitleManual && (
          <View style={styles.manualBadge}>
            <Text style={styles.manualBadgeText}>✏ Título manual</Text>
          </View>
        )}
      </View>

      <Text style={styles.title}>{video.title}</Text>

      {video.authorName ? (
        <Text style={styles.author}>{video.authorName}</Text>
      ) : null}

      <Text style={styles.date}>Guardado el {formatDate(video.savedAt)}</Text>

      <View style={styles.summaryCard}>
        <Text style={styles.sectionTitle}>✨ Resumen generado por IA</Text>
        <Text style={styles.summaryText}>{video.aiSummary}</Text>
      </View>

      {video.userNote ? (
        <View style={styles.noteCard}>
          <Text style={styles.sectionTitle}>📝 Tu nota personal</Text>
          <Text style={styles.noteText}>{video.userNote}</Text>
        </View>
      ) : null}

      <TouchableOpacity
        style={styles.playBtn}
        onPress={() => navigation.navigate('Player', { url: video.url })}
        activeOpacity={0.85}
      >
        <Text style={styles.playBtnText}>▶  Reproducir en App</Text>
      </TouchableOpacity>

      <TouchableOpacity style={styles.deleteBtn} onPress={handleDelete} activeOpacity={0.85}>
        <Text style={styles.deleteBtnText}>🗑  Eliminar video</Text>
      </TouchableOpacity>

    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F5F6FA' },
  content: { padding: 16, paddingBottom: 40 },
  centered: { flex: 1, justifyContent: 'center', alignItems: 'center' },
  thumbnail: {
    width: '100%',
    aspectRatio: 16 / 9,
    borderRadius: 12,
    backgroundColor: '#E0E0E0',
  },
  thumbnailPlaceholder: {
    justifyContent: 'center',
    alignItems: 'center',
  },
  playIconBig: { fontSize: 48, color: '#BDBDBD' },
  badgeRow: { flexDirection: 'row', gap: 8, marginTop: 16, flexWrap: 'wrap' },
  manualBadge: {
    backgroundColor: '#E8EAF6',
    borderRadius: 4,
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderWidth: 1,
    borderColor: '#C5CAE9',
  },
  manualBadgeText: { fontSize: 11, color: '#3949AB', fontWeight: '600' },
  title: { fontSize: 20, fontWeight: '700', color: '#1B1B1F', marginTop: 12 },
  author: { fontSize: 14, color: '#555', marginTop: 4 },
  date: { fontSize: 12, color: '#999', marginTop: 4, marginBottom: 16 },
  summaryCard: {
    backgroundColor: '#EBF2FF',
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
  },
  sectionTitle: { fontSize: 13, fontWeight: '700', color: '#1B6FDE', marginBottom: 8 },
  summaryText: { fontSize: 14, color: '#1B1B1F', lineHeight: 22 },
  noteCard: {
    backgroundColor: '#F3F4F6',
    borderRadius: 12,
    padding: 16,
    marginBottom: 12,
  },
  noteText: { fontSize: 14, color: '#444', lineHeight: 22 },
  playBtn: {
    backgroundColor: '#1B6FDE',
    borderRadius: 12,
    paddingVertical: 15,
    alignItems: 'center',
    marginTop: 8,
  },
  playBtnText: { color: '#fff', fontSize: 16, fontWeight: '700' },
  deleteBtn: {
    backgroundColor: '#fff',
    borderRadius: 12,
    paddingVertical: 15,
    alignItems: 'center',
    marginTop: 10,
    borderWidth: 1.5,
    borderColor: '#EF5350',
  },
  deleteBtnText: { color: '#EF5350', fontSize: 15, fontWeight: '600' },
});
