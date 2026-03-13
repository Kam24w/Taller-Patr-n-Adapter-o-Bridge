#!/bin/bash
# ═══════════════════════════════════════════════════════
# StreamBridge — Script de compilación y ejecución
# Patrones Adapter & Bridge | Patrones de Software
# ═══════════════════════════════════════════════════════

echo "╔══════════════════════════════════════════╗"
echo "║  StreamBridge — Compilando...            ║"
echo "╚══════════════════════════════════════════╝"

# Crear carpeta de clases
mkdir -p out

# Compilar todos los archivos Java
javac -d out -sourcepath src \
  src/patterns/bridge/OutputDevice.java \
  src/patterns/bridge/Headphones.java \
  src/patterns/bridge/BluetoothSpeaker.java \
  src/patterns/bridge/HDMIOutput.java \
  src/patterns/bridge/StreamContent.java \
  src/patterns/bridge/Song.java \
  src/patterns/bridge/Podcast.java \
  src/patterns/adapter/LegacyPlayer.java \
  src/patterns/adapter/ModernPlayer.java \
  src/patterns/adapter/LegacyPlayerAdapter.java \
  src/model/PlaylistManager.java \
  src/model/DeviceRegistry.java \
  src/ui/StreamBridgeApp.java

if [ $? -eq 0 ]; then
  echo "✅ Compilación exitosa."
  echo "🚀 Iniciando StreamBridge..."
  java -cp out ui.StreamBridgeApp
else
  echo "❌ Error de compilación."
fi
