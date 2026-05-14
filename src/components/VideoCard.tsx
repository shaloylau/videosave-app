import React from 'react';
import { Image, StyleSheet, Text, TouchableOpacity, View } from 'react-native';
import { VideoEntry } from '../types';
import { formatDate } from '../utils/dateFormatter';
import PlatformBadge from './PlatformBadge';

interface Props {
  video: VideoEntry;
  onPress: () => void;
  onDelete: () => void;
}

export default function VideoCard({ video, onPress, onDelete }: Props) {
  return (
    <TouchableOpacity style={styles.card} onPress={onPress} activeOpacity={0.8}>
      <View style={styles.row}>
        {video.thumbnailUrl ? (
          <Image source={{ uri: video.thumbnailUrl }} style={styles.thumbnail} />
        ) : (
          <View style={[styles.thumbnail, styles.thumbnailPlaceholder]}>
            <Text style={styles.playIcon}>▶</Text>
          </View>
        )}

        <View style={styles.info}>
          <PlatformBadge platform={video.platform} />
          <Text style={styles.title} numberOfLines={2}>
            {video.title}
          </Text>
          {video.authorName ? (
            <Text style={styles.author} numberOfLines={1}>
              {video.authorName}
            </Text>
          ) : null}
          <Text style={styles.date}>{formatDate(video.savedAt)}</Text>
        </View>

        <TouchableOpacity onPress={onDelete} style={styles.deleteBtn} hitSlop={8}>
          <Text style={styles.deleteIcon}>🗑</Text>
        </TouchableOpacity>
      </View>
    </TouchableOpacity>
  );
}

const styles = StyleSheet.create({
  card: {
    backgroundColor: '#fff',
    borderRadius: 12,
    marginHorizontal: 16,
    marginVertical: 6,
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.1,
    shadowRadius: 3,
  },
  row: {
    flexDirection: 'row',
    padding: 12,
    alignItems: 'flex-start',
  },
  thumbnail: {
    width: 80,
    height: 80,
    borderRadius: 8,
    backgroundColor: '#E0E0E0',
  },
  thumbnailPlaceholder: {
    justifyContent: 'center',
    alignItems: 'center',
  },
  playIcon: {
    fontSize: 28,
    color: '#BDBDBD',
  },
  info: {
    flex: 1,
    marginLeft: 12,
    gap: 4,
  },
  title: {
    fontSize: 14,
    fontWeight: '600',
    color: '#1B1B1F',
    marginTop: 4,
  },
  author: {
    fontSize: 12,
    color: '#666',
  },
  date: {
    fontSize: 11,
    color: '#999',
  },
  deleteBtn: {
    paddingLeft: 8,
    paddingTop: 4,
  },
  deleteIcon: {
    fontSize: 18,
  },
});
