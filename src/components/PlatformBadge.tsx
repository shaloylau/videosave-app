import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { VideoPlatform } from '../types';
import { PLATFORM_COLORS, PLATFORM_LABELS } from '../utils/platformDetector';

interface Props {
  platform: VideoPlatform;
}

export default function PlatformBadge({ platform }: Props) {
  const color = PLATFORM_COLORS[platform];
  const label = PLATFORM_LABELS[platform];

  return (
    <View style={[styles.badge, { backgroundColor: color + '22', borderColor: color + '55' }]}>
      <Text style={[styles.text, { color }]}>{label}</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  badge: {
    alignSelf: 'flex-start',
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 4,
    borderWidth: 1,
  },
  text: {
    fontSize: 11,
    fontWeight: '600',
  },
});
