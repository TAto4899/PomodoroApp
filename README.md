# 🍅 Pomodoro Timer App

> Una aplicación Android moderna de temporizador Pomodoro con estadísticas avanzadas, gamificación y gestión de tareas.

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.20-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.5-green.svg)](https://developer.android.com/jetpack/compose)
[![Material Design 3](https://img.shields.io/badge/Material%20Design-3-orange.svg)](https://m3.material.io/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 📖 Descripción

App de temporizador Pomodoro para Android desarrollada con las tecnologías más modernas del ecosistema Android: Jetpack Compose, Material Design 3 y arquitectura MVVM. Incluye sistema completo de estadísticas, gamificación con árbol virtual, gestión de tareas, widget funcional y más de 50 características implementadas.

## ✨ Características Principales

### 🎯 Núcleo de la Aplicación

#### ⏱️ Temporizador Principal
- ✅ Temporizador funcional con duraciones configurables
- ✅ Sesiones de trabajo (default: 25 min)
- ✅ Descansos cortos (default: 5 min)
- ✅ Descansos largos cada 4 pomodoros (default: 15 min)
- ✅ Controles: Iniciar, Pausar, Reiniciar
- ✅ Cambio automático entre sesiones
- ✅ Auto-inicio configurable (trabajo y descansos)

#### 🔔 Notificaciones
- ✅ Notificaciones al completar cada sesión
- ✅ Notificación persistente durante sesión activa
- ✅ Sonidos de notificación
- ✅ **NUEVO: Sonidos personalizados por tipo de sesión**
- ✅ Vibración configurable
- ✅ Solicitud de permisos en Android 13+

#### 💾 Base de Datos & Persistencia
- ✅ Room Database para almacenar datos
- ✅ Historial de todas las sesiones completadas
- ✅ Guardado automático de configuraciones
- ✅ Persistencia de tareas creadas

#### 📊 Estadísticas & Análisis
- ✅ Contador de pomodoros completados hoy
- ✅ Total de minutos trabajados
- ✅ Gráfico semanal con pomodoros por día
- ✅ Historial de últimas 7 días
- ✅ Interfaz de estadísticas dedicada
- ✅ **NUEVO: Dashboard avanzado completo**

#### 📈 Dashboard Avanzado (NUEVO)
- ✅ Métricas rápidas (pomodoros, minutos, semanal)
- ✅ Gráfico circular de distribución de tiempo
- ✅ Productividad por hora del día
- ✅ Calendario mensual con heatmap
- ✅ Gráfico de tendencia semanal
- ✅ Comparativa semana actual vs anterior

#### 🏷️ Sistema de Tareas
- ✅ Crear tareas con nombres personalizados
- ✅ Colores identificadores para cada tarea
- ✅ Asignar pomodoros a tareas específicas
- ✅ Listado de todas las tareas activas
- ✅ Selector de tarea desde pantalla principal

#### ⚙️ Configuración Completa
- ✅ Ajustar duración de sesiones (1-60 min trabajo, 1-30 min descanso corto, 5-60 min descanso largo)
- ✅ Activar/desactivar sonidos
- ✅ **NUEVO: Configurar sonidos personalizados (trabajo/descanso)**
- ✅ Activar/desactivar vibración
- ✅ Modo oscuro/claro
- ✅ Auto-inicio de sesiones
- ✅ **NUEVO: Modo No Molestar automático durante trabajo**
- ✅ Interfaz con sliders intuitivos

#### 🎨 Interfaz de Usuario
- ✅ Material Design 3
- ✅ Jetpack Compose moderno
- ✅ Navegación entre 5 pantallas principales
- ✅ Animaciones fluidas
- ✅ Diseño responsivo
- ✅ Modo oscuro completo
- ✅ **NUEVO: Widget funcional con controles**

#### 📱 Widget (NUEVO)
- ✅ Widget para home screen
- ✅ Temporizador en tiempo real
- ✅ Controles Play/Pause y Reset
- ✅ Contador de pomodoros completados hoy
- ✅ Actualización automática cada segundo
- ✅ Diseño personalizado con fondo tomate

#### 🌱 Gamificación
- ✅ Árbol virtual que crece con pomodoros
- ✅ Bosque de logros
- ✅ Sistema de 8 logros desbloqueables
- ✅ Barra de progreso general
- ✅ Exportar estadísticas a CSV

#### 🏗️ Arquitectura & Código
- ✅ MVVM (Model-View-ViewModel)
- ✅ StateFlow para estado reactivo
- ✅ Coroutines para operaciones asíncronas
- ✅ Repository pattern
- ✅ Inyección de dependencias manual
- ✅ Código limpio y modular

## 🎥 Demo

> 📸 **Screenshots próximamente** - La aplicación está en desarrollo activo

## 🏗️ Arquitectura

Este proyecto implementa **MVVM (Model-View-ViewModel)** con las siguientes capas:

- **UI Layer**: Jetpack Compose con Material Design 3
- **ViewModel**: Gestión de estado con StateFlow
- **Repository**: Abstracción de fuentes de datos
- **Data Layer**: Room Database para persistencia

### Principales Tecnologías

- **Jetpack Compose** - UI declarativa moderna
- **Material Design 3** - Sistema de diseño consistente
- **Room Database** - Base de datos local robusta
- **Kotlin Coroutines & Flow** - Programación asíncrona y reactiva
- **ViewModel & StateFlow** - Gestión de estado reactivo
- **WorkManager** - Notificaciones confiables

## 🚀 Roadmap

### ✅ Completado (v1.0)
- [x] Temporizador Pomodoro completo con todas las sesiones
- [x] Sistema de notificaciones inteligente
- [x] Base de datos Room con historial completo
- [x] Estadísticas y dashboard avanzado
- [x] Gestión de tareas con colores
- [x] Configuración completa
- [x] Widget funcional para home screen
- [x] Gamificación con árbol virtual y logros
- [x] Exportar estadísticas a CSV
- [x] Modo No Molestar automático
- [x] Sonidos personalizados por sesión

### 🔮 Futuras Mejoras (v2.0)
- [ ] Sincronización en la nube (Firebase)
- [ ] Modo Focus con bloqueo de apps
- [ ] Integración con Google Calendar
- [ ] Técnicas Pomodoro alternativas
- [ ] Modo colaborativo (sesiones en grupo)
- [ ] Widgets adicionales y complicaciones
- [ ] Wear OS companion app

## 🛠️ Tech Stack

| Categoría | Tecnología |
|-----------|-----------|
| **Lenguaje** | Kotlin 1.9.20 |
| **UI Framework** | Jetpack Compose |
| **Design System** | Material Design 3 |
| **Arquitectura** | MVVM + Repository Pattern |
| **Base de Datos** | Room Database |
| **Async** | Kotlin Coroutines + Flow |
| **DI** | Manual Dependency Injection |
| **Notificaciones** | NotificationManager + WorkManager |
| **Min SDK** | 24 (Android 7.0) |
| **Target SDK** | 34 (Android 14) |

## 📦 Estructura del Proyecto

```
app/src/main/java/com/pomodoro/app/
├── data/
│   ├── PomodoroDatabase.kt      # Room DB + Entities
│   └── PomodoroRepository.kt    # Data layer
├── ui/
│   ├── StatisticsScreen.kt      # Pantalla estadísticas
│   ├── SettingsScreen.kt        # Configuración
│   └── TasksScreen.kt           # Gestión de tareas
├── notification/
│   └── NotificationHelper.kt    # Sistema de notificaciones
├── widget/
│   └── PomodoroWidget.kt        # Widget home screen
├── MainActivity.kt               # Activity principal
├── PomodoroViewModel.kt         # Lógica de negocio
└── PomodoroApplication.kt       # Application class
```

## 🚀 Instalación y Ejecución

### Requisitos Previos

- **Android Studio**: Hedgehog (2023.1.1) o superior
- **JDK**: 17 o superior
- **Android SDK**: API 34
- **Kotlin**: 1.9.20+

### Pasos de Instalación

```bash
# 1. Clonar el repositorio
git clone https://github.com/TU_USUARIO/PomodoroApp.git
cd PomodoroApp

# 2. Abrir en Android Studio
# File -> Open -> Seleccionar carpeta del proyecto

# 3. Sincronizar Gradle
# Android Studio lo hará automáticamente

# 4. Ejecutar
# Click en Run ▶️ o presiona Shift+F10
```

### Dispositivos Soportados

- **Mínimo**: Android 7.0 (API 24)
- **Target**: Android 14 (API 34)
- **Recomendado**: Android 10+ para mejor experiencia

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Por favor:

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📝 Licencia

Este proyecto está bajo la Licencia MIT. Ver el archivo [LICENSE](LICENSE) para más detalles.

## 👤 Autor

**Franco Marin**

- GitHub: [@TU_USUARIO](https://github.com/TU_USUARIO)
- LinkedIn: [Tu Perfil](https://linkedin.com/in/tu-perfil)

## ⭐ Agradecimientos

Si este proyecto te fue útil, por favor considera darle una estrella ⭐

---

<p align="center">Hecho con ❤️ y ☕ usando Kotlin + Jetpack Compose</p>
