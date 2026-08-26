# 🎮 Aprende Jugando - Juegos para niños con TEA y TDAH

Aplicación Android nativa diseñada para niños con Trastorno del Espectro Autista (TEA) y Trastorno por Déficit de Atención con Hiperactividad (TDAH).

## ✨ Características

### 🧠 Juegos Cognitivos
- **Memoria** - Emparejar tarjetas con pictogramas (mejora memoria de trabajo)
- **Emparejar** - Identificar pictogramas por nombre
- **Contar** - Contar objetos y seleccionar el número correcto
- **Emociones** - Reconocer expresiones faciales y emociones
- **Secuencias** - Repetir patrones de colores (atención y memoria)
- **Puzle** - Deslizar fichas para completar la imagen

### 📖 Vocabulario con Pictos
- 7 categorías: Animales, Comida, Cuerpo, Acciones, Emociones, Objetos, Colores
- Cada palabra se pronuncia con voz (TTS) en **Español** e **Inglés**
- Toca un picto para escuchar su nombre

### 🛁 Rutinas Diarias
- Ir al baño (pasos: ir, limpiarse, usar papel, lavarse las manos...)
- Lavarse las manos
- Lavarse los dientes
- Vestirse
- Hora de dormir
- Volver a casa
- Desayunar
- Hora de jugar
- Cada paso se pronuncia en voz alta

### 🔊 Escucha y Aprende
- Tablero interactivo con todos los pictogramas
- Filtrar por categoría
- Toca para escuchar la palabra

## ⚙️ Configuración
- **Idioma**: Español 🇪🇸 / English 🇬🇧
- **Nivel 1** (3-6 años): Menos opciones, más apoyo visual
- **Nivel 2** (6-10 años): Mayor dificultad
- **Sonido**: Activar / Desactivar
- ⭐ Sistema de estrellas de recompensa

## 🛠 Tecnología
- **Kotlin** + Android SDK nativo
- Sin dependencias externas pesadas
- TTS (Text-to-Speech) del sistema
- Pictogramas con emojis (accesibles sin recursos externos)
- Compatible con Android 8.0+ (API 26)

## 📲 Instalación
1. Descarga `AprendeJugando-v1.0.apk`
2. En tu móvil, ve a **Ajustes > Seguridad** y activa "Fuentes desconocidas"
3. Abre el archivo APK y pulsa **Instalar**

## 📁 Estructura del proyecto
```
app/src/main/java/com/aprendejugando/app/
├── core/
│   ├── Picto.kt          - Pictogramas y datos
│   ├── SettingsManager.kt - Preferencias
│   ├── SoundFx.kt        - Sonidos de feedback
│   └── TtsManager.kt     - Voz (Text-to-Speech)
├── ui/
│   ├── games/             - 6 juegos cognitivos
│   ├── vocab/             - Vocabulario con pictos
│   ├── routines/          - Rutinas paso a paso
│   ├── practica/          - Tablero interactivo
│   ├── SettingsActivity.kt
│   └── UiHelpers.kt
└── MainActivity.kt        - Menú principal
```

## Licencia
Proyecto educativo sin fines de lucro.
