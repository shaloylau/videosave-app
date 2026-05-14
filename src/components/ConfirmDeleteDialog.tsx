import React from 'react';
import { Alert } from 'react-native';

export function showDeleteConfirm(title: string, onConfirm: () => void) {
  Alert.alert(
    '¿Eliminar video?',
    `Se eliminará "${title}" de tu lista permanentemente.`,
    [
      { text: 'Cancelar', style: 'cancel' },
      { text: 'Eliminar', style: 'destructive', onPress: onConfirm },
    ]
  );
}
