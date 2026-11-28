# Arquitectura: App guía de entrenamientos

Fecha: 28 de noviembre de 2026 · Se basa en `01-PRD.md`.

## 1. Stack

| Capa | Elección | Motivo |
|---|---|---|
| Lenguaje | Kotlin 2.x | Es el estándar actual en Android. |
| Interfaz | Jetpack Compose + Material 3 | Permite hacer pantallas a medida, como las ruedas, la animación y el tema oscuro. |
| Navegación | Navigation Compose | Navegación con tipos. |
| Inyección de dependencias | Hilt | Es lo estándar y facilita las pruebas. |
| Base de datos local | Room (SQLite) | Datos sin conexión y consultas para el historial y la memoria de pesos. |
| Preferencias | DataStore | Ajustes como el descanso por defecto y el sonido. |
| Autenticación | Firebase Authentication (correo y contraseña) | Incluye registro, inicio de sesión y recuperación de contraseña, gratis. |
| Temporizador | Foreground Service + notificación | El descanso sigue contando y avisa con la pantalla bloqueada. |
| Pruebas | JUnit 5, Turbine, pruebas de Room, Compose UI Test | |
| Build | Gradle (Kotlin DSL) + version catalog | |
| minSdk / targetSdk | 26 / 35 | |

## 2. Estructura de capas (MVVM + repositorios)

```
ui/            Pantallas Compose + ViewModels (StateFlow)
  home/  session/  summary/  history/  profile/  settings/  auth/
domain/        Casos de uso puros (sin Android)
  GetTodayRoutine, StartSession, GetReferenceForExercise,
  CompleteSet, SkipSet, FinishSession
data/          Repositorios, Room (DAO/Entities), DataStore, Auth
  db/  repository/  seed/
service/       RestTimerService (foreground)
```

## 3. Modelo de datos (Room)

```
Exercise(id, name, muscleGroup, defaultSets=3, repMin=8, repMax=12,
         weightStep=2.5, restSeconds=null)
ExerciseVariant(id, exerciseId, name)                     -- Pec Deck / Máquina
Routine(id, dayOfWeek, title)                             -- Lunes – Pecho, tríceps y hombros
RoutineExercise(routineId, exerciseId, position)

WorkoutSession(id, routineId, startedAt, finishedAt?, status[IN_PROGRESS|DONE|DISCARDED])
SessionExercise(id, sessionId, exerciseId, variantId?, position, skipped)
SetLog(id, sessionExerciseId, setNumber, weightKg, reps, status[DONE|SKIPPED], completedAt)

UserProfile(uid, email, bodyWeightKg?, heightCm?)
```

- El historial es **solo de inserción**: `SetLog` nunca se actualiza después de cerrar la sesión.
- Los datos de la rutina inicial se cargan con un `RoomDatabase.Callback` la primera vez que se crea la base.

## 4. Memoria de pesos (algoritmo)

`GetReferenceForExercise(exerciseId, variantId)`:

1. Busca la última `WorkoutSession` con estado `DONE` que tenga ese ejercicio y esa variante con al menos una serie `DONE`.
2. Para cada número de serie del 1 a N:
   - Si esa serie existe y su estado es `DONE`, usa su peso y sus repeticiones.
   - Si se saltó o no existe, usa el último `SetLog` `DONE` de ese número de serie en todo el historial.
   - Si tampoco hay, usa la última serie registrada de esa misma sesión (RF-16c).
   - Si no hay nada, usa 0 kg y `repMin` como repeticiones (RF-16d).
3. Devuelve `List<SetReference(setNumber, weightKg, reps)>`.

Consulta principal:

```sql
SELECT s.* FROM SetLog s
JOIN SessionExercise se ON se.id = s.sessionExerciseId
JOIN WorkoutSession ws ON ws.id = se.sessionId
WHERE se.exerciseId = :ex AND se.variantId IS :variant
  AND ws.status = 'DONE' AND s.status = 'DONE'
ORDER BY ws.finishedAt DESC
```

Como no se depende del día de la semana, la regla lunes ↔ jueves y martes ↔ viernes se cumple sola, y también cubre los hombros y el miércoles. Va a tener pruebas unitarias con los escenarios de RF-16a.

## 5. Sesión y temporizador

- `SessionViewModel` tiene una máquina de estados: `ExerciseIntro`, luego `SetReady`, `SetInProgress` y `Resting`, que vuelve a `SetReady` o pasa al siguiente ejercicio, y al final `Summary`.
- Cada serie terminada se guarda **de inmediato** en Room (RNF-07). Si la app se cierra, al abrirla se detecta la sesión `IN_PROGRESS` (RF-27).
- `RestTimerService` es un servicio en primer plano con notificación. Se guarda la hora de fin (`endsAt`), no un contador, para que el tiempo no se desfase. Al terminar avisa con vibración (`VibratorManager`), con sonido si está activado y con una notificación de prioridad alta.
- Mientras hay una sesión activa, la pantalla no se apaga (`FLAG_KEEP_SCREEN_ON`).

## 6. Componentes de interfaz clave

- `WheelPicker`: un `LazyColumn` con `snapFlingBehavior`, vibración leve en cada paso y valores generados según el salto (2,5 kg, etc.).
- `RestTimerRing`: un anillo de progreso grande con los segundos restantes.
- `StartAnimation`: una animación de transición, de menos de 2 segundos y que se puede saltar.
- Tema: `darkColorScheme` con la paleta del PRD; el acento `#A288E3` es el color `primary`.

## 7. Autenticación y datos

- Se usa Firebase Auth solo para la identidad. Los datos de entrenamiento se quedan en Room, en el teléfono.
- La v2 podrá sincronizar con Firestore usando el `uid`, y el modelo ya trae los campos que necesita.
- Hay que crear un proyecto de Firebase y bajar `google-services.json`, que no se sube al repositorio.

## 8. Riesgos

| Riesgo | Mitigación |
|---|---|
| Algunos fabricantes de Android frenan los servicios en segundo plano | Servicio en primer plano, más pruebas en un dispositivo real. |
| Perder datos si se desinstala la app | Exportar a un archivo como medida provisional en la v1.1, y sincronización en la v2. |
| Firebase necesita internet la primera vez | Está aceptado: después de iniciar sesión, la app funciona sin conexión. |
