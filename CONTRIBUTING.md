# Guía de Contribución

¡Gracias por tu interés en contribuir a Pomodoro Timer App! 🎉

## 🚀 Cómo Contribuir

### Reportar Bugs

Si encuentras un bug, por favor crea un issue con:

- Descripción clara del problema
- Pasos para reproducirlo
- Comportamiento esperado vs actual
- Versión de Android y dispositivo
- Screenshots si es posible

### Sugerir Mejoras

Para sugerir nuevas funcionalidades:

1. Verifica que no exista ya un issue similar
2. Crea un nuevo issue explicando:
   - El problema que resuelve
   - La solución propuesta
   - Alternativas consideradas

### Pull Requests

1. **Fork** el repositorio
2. **Crea una rama** desde `main`:
   ```bash
   git checkout -b feature/mi-nueva-feature
   ```
3. **Implementa** tus cambios siguiendo las guías de estilo
4. **Testea** que todo funcione correctamente
5. **Commit** con mensajes descriptivos:
   ```bash
   git commit -m "feat: agregar notificaciones personalizadas"
   ```
6. **Push** a tu fork:
   ```bash
   git push origin feature/mi-nueva-feature
   ```
7. **Abre un Pull Request** describiendo los cambios

## 📝 Estilo de Código

### Kotlin

- Seguir las [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Usar nombres descriptivos para variables y funciones
- Comentar solo código complejo o no obvio
- Mantener funciones pequeñas y enfocadas

### Jetpack Compose

- Un Composable = Una responsabilidad
- Extraer lógica compleja a funciones auxiliares
- Usar `remember` y `LaunchedEffect` apropiadamente
- Previsualizar Composables con `@Preview`

### Commits

Seguir [Conventional Commits](https://www.conventionalcommits.org/):

- `feat:` Nueva funcionalidad
- `fix:` Corrección de bug
- `docs:` Cambios en documentación
- `style:` Formato, punto y coma faltantes, etc.
- `refactor:` Refactorización de código
- `test:` Agregar tests
- `chore:` Cambios en build, dependencias, etc.

## 🏗️ Desarrollo Local

### Configuración Inicial

```bash
# Clonar tu fork
git clone https://github.com/TU_USUARIO/PomodoroApp.git
cd PomodoroApp

# Agregar upstream
git remote add upstream https://github.com/AUTOR_ORIGINAL/PomodoroApp.git

# Instalar dependencias (Gradle lo hace automáticamente)
./gradlew build
```

### Mantener tu Fork Actualizado

```bash
git fetch upstream
git checkout main
git merge upstream/main
git push origin main
```

## ✅ Checklist antes de PR

- [ ] El código compila sin errores
- [ ] La app corre sin crashes
- [ ] Se siguen las guías de estilo
- [ ] Se agregó documentación si es necesario
- [ ] Los commits tienen mensajes descriptivos
- [ ] El PR tiene una descripción clara

## 🤔 ¿Dudas?

Si tienes preguntas, abre un issue con la etiqueta `question` o contacta al mantenedor.

---

¡Gracias por contribuir! 🙌
