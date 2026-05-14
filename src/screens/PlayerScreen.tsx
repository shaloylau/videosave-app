import { NativeStackScreenProps } from '@react-navigation/native-stack';
import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import { WebView } from 'react-native-webview';
import { RootStackParamList } from '../types';
import { detectPlatform, PLATFORM_LABELS } from '../utils/platformDetector';

type Props = NativeStackScreenProps<RootStackParamList, 'Player'>;

export default function PlayerScreen({ route }: Props) {
  const { url } = route.params;
  const platform = detectPlatform(url);
  const requiresLogin = platform === 'FACEBOOK' || platform === 'INSTAGRAM';

  return (
    <View style={styles.container}>
      {requiresLogin && (
        <View style={styles.warning}>
          <Text style={styles.warningText}>
            ⚠️ Este video puede requerir iniciar sesión en {PLATFORM_LABELS[platform]} para reproducirse.
          </Text>
        </View>
      )}
      <WebView
        source={{ uri: url }}
        style={styles.webview}
        javaScriptEnabled
        domStorageEnabled
        mediaPlaybackRequiresUserAction={false}
        allowsInlineMediaPlayback
        userAgent="Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#000' },
  warning: {
    backgroundColor: '#FFF8E1',
    padding: 10,
    borderBottomWidth: 1,
    borderBottomColor: '#FFE082',
  },
  warningText: { fontSize: 12, color: '#5D4037', lineHeight: 18 },
  webview: { flex: 1 },
});
