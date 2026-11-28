# Épicas e historias: v1

Fecha: 28 de noviembre de 2026 · Se basa en `01-PRD.md` y `02-Arquitectura.md`.
Orden sugerido: E1, luego E2, E3, E4, E5, E6 y E7. Cada historia se puede implementar por separado.

---

## E1. Base del proyecto
**E1.1 Crear el proyecto Android**
Como desarrollador, quiero un proyecto Kotlin con Compose, Hilt, Room y Navigation listo para compilar.
- Criterios: compila, tiene minSdk 26 y abre una pantalla vacía con el tema oscuro.

**E1.2 Tema y paleta**
Como usuario, quiero que la app use mis colores.
- Criterios: `darkColorScheme` con #12061D, #190928, #1F0B32, #E0E0E0 y #A288E3, tipografía legible y botones grandes.

**E1.3 Base de datos y rutina inicial**
Como usuario, quiero que mi rutina semanal venga cargada.
- Criterios: entidades del modelo de datos, carga inicial de los 5 días con su orden y variantes, y Press militar, Elevaciones laterales y Rear Delt Fly comparten el mismo ejercicio en lunes, miércoles y viernes.

---

## E2. Cuenta y perfil
**E2.1 Registro e inicio de sesión con correo** (RF-02)
- Criterios: registro, inicio de sesión, mensajes de error claros, recuperar contraseña y sesión que queda abierta.

**E2.2 Perfil físico** (RF-03)
- Criterios: editar el peso corporal (kg) y la altura (cm) y que se guarden.

---

## E3. Pantalla de inicio
**E3.1 Rutina del día** (RF-04)
- Criterios: muestra "Día – Título" y la lista de ejercicios según el día de hoy; sábado y domingo muestra "Día de descanso".

**E3.2 Elegir otra rutina** (RF-04a)
- Criterios: un selector con los 5 días permite entrenar cualquier rutina hoy.

**E3.3 Comenzar con animación** (RF-05, RF-06)
- Criterios: el botón "Comenzar entrenamiento" crea la sesión `IN_PROGRESS`, muestra la animación (menos de 2 s, se puede saltar) y abre el primer ejercicio.

---

## E4. Sesión guiada
**E4.1 Componente WheelPicker** (RF-13, RF-14, RNF-03)
- Criterios: rueda deslizable con ajuste a cada valor y vibración leve; peso con saltos configurables (2,5 kg por defecto); repeticiones de 0 a 50.

**E4.2 Pantalla de la serie** (RF-07, RF-12, RF-21)
- Criterios: pantalla completa con el ejercicio, "Serie X de N", el peso, las repeticiones y el rango objetivo; sin tablas.

**E4.3 Elegir variante** (RF-07a)
- Criterios: los ejercicios con variantes las muestran al empezar, y la última elegida aparece seleccionada.

**E4.4 Controles de la serie** (RF-08, RF-09)
- Criterios: "Comenzar serie", "Terminar serie", "Saltar serie", "Siguiente ejercicio" y "Saltar ejercicio"; cada serie se guarda en Room al instante.

**E4.5 Cambiar la cantidad de series** (RF-20)
- Criterios: agregar o quitar series en el ejercicio actual (de 1 a 10); el cambio se recuerda para la próxima vez.

**E4.6 Retomar una sesión interrumpida** (RF-27)
- Criterios: al abrir la app con una sesión `IN_PROGRESS` aparecen las opciones "Continuar" y "Descartar", y "Continuar" vuelve a la serie donde quedó.

---

## E5. Memoria de pesos ⭐
**E5.1 Calcular la referencia por número de serie** (RF-15, RF-16, RF-16b/c/d)
- Criterios: caso de uso `GetReferenceForExercise` según el algoritmo de la arquitectura (sección 4); devuelve el peso y las repeticiones de cada serie.
- Pruebas obligatorias:
  - Lunes con 70, 65 y 60 kg da 70, 65 y 60 kg el jueves.
  - Si el jueves cambia a 72,5 kg, el lunes siguiente precarga 72,5 kg.
  - Press militar del lunes se precarga el miércoles, y el del miércoles el viernes.
  - El tren inferior toma los valores del miércoles anterior.
  - Una serie saltada usa el último valor `DONE` de esa serie.
  - Una serie extra copia la última serie registrada.
  - La primera vez, 0 kg y el mínimo de repeticiones.
  - La variante Pec Deck no comparte memoria con Máquina.

**E5.2 Precargar las ruedas** (RF-16)
- Criterios: al abrir cada serie, las ruedas muestran la referencia; un indicador discreto dice "última vez: 70 kg × 10".

**E5.3 Historial que no se modifica** (RF-17)
- Criterios: una sesión `DONE` no cambia nunca; una prueba lo verifica.

---

## E6. Temporizador de descanso
**E6.1 Arranque automático** (RF-10, RF-11)
- Criterios: "Terminar serie" inicia el descanso; las ruedas se pueden ajustar mientras corre.

**E6.2 Controles del temporizador** (RF-23)
- Criterios: pausar, reanudar, sumar o restar 15 s y saltar.

**E6.3 Servicio en segundo plano y avisos** (RF-24, RNF-06)
- Criterios: el descanso sigue con la pantalla bloqueada y al terminar vibra, muestra una notificación y suena si el sonido está activado; la pantalla no se apaga en la sesión.

**E6.4 Configurar el descanso** (RF-22)
- Criterios: descanso general en Ajustes (de 30 a 300 s, en pasos de 15 s) y descanso por ejercicio opcional.

---

## E7. Cierre e historial
**E7.1 Resumen de la sesión** (RF-25, RF-26)
- Criterios: duración, ejercicios completados y omitidos, y peso y repeticiones de cada serie con ↑ = ↓ frente a la referencia.

**E7.2 Lista de historial** (RF-18)
- Criterios: sesiones ordenadas de la más nueva a la más antigua, con fecha y título de la rutina.

**E7.3 Detalle de una sesión** (RF-19)
- Criterios: ejercicios con sus series, peso y repeticiones, en solo lectura.

---

## Backlog para la v2 (sin priorizar)
- Comparación semanal (P-11).
- Gráficos por ejercicio y por serie.
- Volumen y récords personales.
- Calendario.
- Editor de rutinas.
- Notas.
- Biblioteca de ejercicios.
- Sincronización en Firestore y exportar a un archivo.
- Recordatorios.
- Duplicar sesión.
