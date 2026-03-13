@echo off
echo =============================================
echo  StreamBridge — Compilando...
echo =============================================

mkdir out 2>nul

javac -d out -sourcepath src ^
  src\patterns\bridge\OutputDevice.java ^
  src\patterns\bridge\Headphones.java ^
  src\patterns\bridge\BluetoothSpeaker.java ^
  src\patterns\bridge\HDMIOutput.java ^
  src\patterns\bridge\StreamContent.java ^
  src\patterns\bridge\Song.java ^
  src\patterns\bridge\Podcast.java ^
  src\patterns\adapter\LegacyPlayer.java ^
  src\patterns\adapter\ModernPlayer.java ^
  src\patterns\adapter\LegacyPlayerAdapter.java ^
  src\model\PlaylistManager.java ^
  src\model\DeviceRegistry.java ^
  src\ui\StreamBridgeApp.java

if %errorlevel%==0 (
  echo Compilacion exitosa.
  echo Iniciando StreamBridge...
  java -cp out ui.StreamBridgeApp
) else (
  echo Error de compilacion.
  pause
)
