import { NativeStackScreenProps } from '@react-navigation/native-stack';
import React, { useEffect, useState } from 'react';
import {
  ActivityIndicator,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from 'react-native';
import PlatformBadge from '../components/PlatformBadge';
import { generateVideoSummary } from '../services/openai';
import { fetchVideoMetadata } from '../services/noembed';
import { addVideo } from '../services/storage';
import { RootStackParamList, VideoPlatform } from '../types';
import { detectPlatform, PLATFORM_LABELS } from '../utils/platformDetector';

type Props = NativeStackScreenProps<RootStackParamList, 'AddVideo'>;

export default function AddVideoScreen({ navigation, route }: Props) {
  const [url, setUrl] = useState(route.params?.sharedUrl ?? '');
  const [manualTitle, setManualTitle] = useState('');
  const [userNote, setUserNote] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const detectedPlatform: VideoPlatform = detectPlatform(url);

  useEffect(() => {
    setError('');
  }, [url]);

  const handleSave = async () => {
    const trimmedUrl = url.trim();
    if (!trimmedUrl) {
      setError('Ingresa una URL válida.');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const platform = detectPlatform(trimmedUrl);
      const platformName = PLATFORM_LABELS[platform];

      // 1. Obtener metadatos
      const metadata = await fetchVideoMetadata(trimmedUrl);
      const title = metadata?.title ?? manualTitle.trim() || `Video de ${platformName}`;
      const authorName = metadata?.authorName ?? '';
      const thumbnailUrl = metadata?.thumbnailUrl ?? null;
      const isTitleManual = !metadata?.title;

      // 2. Generar resumen con IA
      const aiSummary = await generateVideoSummary(title, platformName, userNote.trim());

      // 3. Guardar en archivo JSON
      await addVideo({
        id: Date.now().toString() + Math.random().toString(36).slice(2),
        url: trimmedUrl,
        platform,
        title,
        authorName,
        thumbnailUrl,
        userNote: userNote.trim(),
        aiSummary,
        savedAt: Date.now(),
        isTitleManual,
      });

      navigation.goBack();
    } catch (e: any) {
      setError(`Error al guardar: ${e.message ?? 'Error desconocido'}`);
    } finally {
      setLoading(false);
    }
  };

  return (
    <KeyboardAvoidingView
      style={{ flex: 1 }}
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
    >
      <ScrollView style={styles.container} contentContainerStyle={styles.content} keyboardShouldPersistTaps="handled">

        <Text style={styles.label}>URL del video</Text>
        <View style={styles.urlRow}>
          <TextInput
            style={[styles.input, styles.urlInput]}
            value={url}
            onChangeText={setUrl}
            placeholder="https://www.tiktok.com/…"
            placeholderTextColor="#aaa"
            autoCapitalize="none"
            autoCorrect={false}
            keyboardType="url"
          />
          <View style={styles.badgeContainer}>
            <PlatformBadge platform={detectedPlatform} />
          </View>
        </View>

        <Text style={styles.label}>
          Título <Text style={styles.optional}>(opcional — se detecta automáticamente)</Text>
        </Text>
        <TextInput
          style={styles.input}
          value={manualTitle}
          onChangeText={setManualTitle}
          placeholder="Título del video"
          placeholderTextColor="#aaa"
        />

        <Text style={styles.label}>¿Por qué guardas este video?</Text>
        <TextInput
          style={[styles.input, styles.noteInput]}
          value={userNote}
          onChangeText={setUserNote}
          placeholder="Ej: Receta para hacer en casa, truco útil…"
          placeholderTextColor="#aaa"
          multiline
          numberOfLines={4}
          textAlignVertical="top"
        />

        <View style={styles.aiChip}>
          <Text style={styles.aiChipText}>✨ La IA generará un resumen en español automáticamente</Text>
        </View>

        {error ? (
          <View style={styles.errorBox}>
            <Text style={styles.errorText}>{error}</Text>
          </View>
        ) : null}

        {loading ? (
          <View style={styles.loadingBox}>
            <ActivityIndicator color="#1B6FDE" />
            <Text style={styles.loadingText}>
              Obteniendo metadatos y generando resumen con IA…
            </Text>
          </View>
        ) : null}

        <TouchableOpacity
          style={[styles.saveBtn, loading && styles.saveBtnDisabled]}
          onPress={handleSave}
          disabled={loading}
          activeOpacity={0.85}
        >
          <Text style={styles.saveBtnText}>Guardar Video</Text>
        </TouchableOpacity>

      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F5F6FA' },
  content: { padding: 16, paddingBottom: 40 },
  label: { fontSize: 13, fontWeight: '600', color: '#444', marginTop: 16, marginBottom: 6 },
  optional: { fontWeight: '400', color: '#888' },
  input: {
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#DDD',
    borderRadius: 10,
    paddingHorizontal: 14,
    paddingVertical: 12,
    fontSize: 15,
    color: '#1B1B1F',
  },
  urlRow: { flexDirection: 'row', alignItems: 'center', gap: 8 },
  urlInput: { flex: 1 },
  badgeContainer: { paddingBottom: 0 },
  noteInput: { minHeight: 100 },
  aiChip: {
    marginTop: 16,
    backgroundColor: '#EBF2FF',
    borderRadius: 20,
    paddingHorizontal: 14,
    paddingVertical: 8,
    alignSelf: 'flex-start',
  },
  aiChipText: { fontSize: 12, color: '#1B6FDE', fontWeight: '500' },
  errorBox: {
    marginTop: 12,
    backgroundColor: '#FFEBEE',
    borderRadius: 8,
    padding: 12,
  },
  errorText: { color: '#C62828', fontSize: 13 },
  loadingBox: {
    marginTop: 12,
    flexDirection: 'row',
    alignItems: 'center',
    gap: 10,
    backgroundColor: '#EBF2FF',
    borderRadius: 8,
    padding: 12,
  },
  loadingText: { flex: 1, fontSize: 13, color: '#1B6FDE' },
  saveBtn: {
    marginTop: 24,
    backgroundColor: '#1B6FDE',
    borderRadius: 12,
    paddingVertical: 16,
    alignItems: 'center',
  },
  saveBtnDisabled: { opacity: 0.5 },
  saveBtnText: { color: '#fff', fontSize: 16, fontWeight: '700' },
});
