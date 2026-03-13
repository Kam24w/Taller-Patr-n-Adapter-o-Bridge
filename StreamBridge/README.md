# StreamBridge 🎵
### Taller Patrones de Software — Patrón Adapter & Bridge
**Docente:** Jhonatan Andres Mideros Narvaez | **Semestre:** Cuarto

---

## Estructura del Proyecto

```
StreamBridge/
├── src/
│   ├── patterns/
│   │   ├── adapter/
│   │   │   ├── LegacyPlayer.java          ← Adaptado (Adaptee)
│   │   │   ├── ModernPlayer.java          ← Objetivo (Target interface)
│   │   │   └── LegacyPlayerAdapter.java   ← Adaptador (Adapter)
│   │   └── bridge/
│   │       ├── OutputDevice.java          ← Implementación (Implementation interface)
│   │       ├── Headphones.java            ← Implementación Concreta 1
│   │       ├── BluetoothSpeaker.java      ← Implementación Concreta 2
│   │       ├── HDMIOutput.java            ← Implementación Concreta 3
│   │       ├── StreamContent.java         ← Abstracción (Abstraction)
│   │       ├── Song.java                  ← Abstracción Refinada 1
│   │       └── Podcast.java               ← Abstracción Refinada 2
│   ├── model/
│   │   ├── PlaylistManager.java           ← Gestión de la lista
│   │   └── DeviceRegistry.java            ← Registro de dispositivos
│   └── ui/
│       └── StreamBridgeApp.java           ← Interfaz gráfica (Swing)
├── run.sh                                 ← Ejecutar en Linux/Mac
├── run.bat                                ← Ejecutar en Windows
└── README.md
```

---

## Cómo ejecutar

### Requisitos
- Java JDK 8 o superior instalado

### Linux / Mac
```bash
chmod +x run.sh
./run.sh
```

### Windows
```
run.bat
```

### Manual
```bash
mkdir out
javac -d out -sourcepath src src/ui/StreamBridgeApp.java
java -cp out ui.StreamBridgeApp
```

---

## Patrones Implementados

### Patrón Adapter
- **Problema:** `LegacyPlayer` tiene métodos incompatibles (`iniciarReproduccionLegacy()`, `obtenerInfoLegacy()`).
- **Solución:** `LegacyPlayerAdapter` implementa `ModernPlayer` y traduce cada llamada moderna al método legacy correspondiente.
- **En la app:** Selecciona el tipo "⚙️ Legacy (Adapter)" al agregar contenido.

### Patrón Bridge
- **Problema:** Si combinamos 3 tipos de contenido × 3 dispositivos con herencia, necesitamos 9 clases.
- **Solución:** `StreamContent` (abstracción) referencia a `OutputDevice` (implementación). Se combinan en tiempo de ejecución.
- **En la app:** Cambia el dispositivo activo; el contenido se redirige automáticamente sin modificar ninguna clase.
