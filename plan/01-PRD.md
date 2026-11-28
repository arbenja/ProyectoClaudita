# PRD: App guía de entrenamientos (Android)

| Campo | Detalle |
|---|---|
| Versión | 1.0 (basada en el documento de requisitos v0.1) |
| Fecha | 28 de noviembre de 2026 |
| Estado | Aprobado para la v1 |
| Fuentes | `INFORME DE ENTRENAMIENTO SEMANAL.docx`, `Informe_requisitos_iniciales_app_entrenamiento.docx`, `paleta_de_colores.pdf` |

## 1. Objetivo

La app acompaña al usuario durante la sesión en el gimnasio. Al abrirla muestra la rutina del día. Luego guía la sesión ejercicio por ejercicio y serie por serie, y registra el peso y las repeticiones de cada serie. También recuerda los valores de la última vez para aplicar la sobrecarga progresiva.

**Principio de diseño:** durante la sesión se muestra una sola cosa a la vez, la serie en curso, sin tablas y con controles grandes.

## 2. Usuario y contexto

- Hay un usuario principal, el dueño de la app, que entrena de lunes a viernes con una rutina dividida por grupos musculares.
- La app se usa en el gimnasio con una mano, entre series y a veces con mala conexión.

## 3. Alcance de la v1

### Incluido
- Cuenta con correo y contraseña.
- Perfil con peso corporal y altura.
- La rutina semanal viene cargada, con sus variantes.
- Sesión guiada con una pantalla por serie.
- Ruedas para el peso y las repeticiones.
- Temporizador de descanso automático.
- Memoria de pesos en todos los ejercicios.
- Resumen al terminar la sesión.
- Historial básico de solo lectura.
- Tema oscuro con la paleta del usuario.
- Funciona sin conexión.

### Fuera de la v1 (para versiones posteriores)
- Comparación semanal con indicadores (P-11).
- Gráficos de progreso.
- Estadísticas de volumen y récords personales.
- Calendario de historial.
- Editor completo de rutinas (cambiar ejercicios, su orden o los días).
- Notas por ejercicio.
- Biblioteca con instrucciones o imágenes.
- Sincronización en la nube y respaldo.
- Recordatorios de entrenamiento.
- Duplicar una sesión.

## 4. Requisitos funcionales

### Cuenta y perfil
| ID | Requisito |
|---|---|
| RF-01 | La app funciona en Android 8.0 (API 26) o superior. |
| RF-02 | El usuario crea su cuenta e inicia sesión con correo y contraseña. Puede recuperar la contraseña por correo. La sesión queda abierta en el teléfono. |
| RF-03 | En el perfil se guardan el peso corporal (kg) y la altura (cm). |

### Pantalla de inicio
| ID | Requisito |
|---|---|
| RF-04 | Al abrir la app se ve la rutina del día de la semana, por ejemplo "Lunes – Pecho, tríceps y hombros", con la lista de ejercicios en orden. |
| RF-04a | El sábado y el domingo se muestra "Día de descanso". Además, el usuario puede elegir cualquier rutina de la semana para entrenarla ese día; esto también sirve si cambió el día. |
| RF-05 | Hay un botón grande "Comenzar entrenamiento". |
| RF-06 | Al comenzar se muestra una animación corta de transición, de menos de 2 segundos, que se puede saltar con un toque. |

### Sesión guiada
| ID | Requisito |
|---|---|
| RF-07 | Se muestra un ejercicio a la vez, en el orden de la rutina. |
| RF-07a | Si el ejercicio tiene variantes (por ejemplo, Pec Deck o aperturas en máquina), el usuario elige una al empezarlo. La app recuerda la última que eligió. |
| RF-08 | Los controles son "Comenzar serie", "Terminar serie", "Siguiente ejercicio", "Saltar serie" y "Saltar ejercicio". |
| RF-09 | Cada serie guarda su propio peso y sus repeticiones. |
| RF-10 | Al pulsar "Terminar serie" empieza el temporizador de descanso. |
| RF-11 | Durante el descanso, el usuario registra o corrige el peso y las repeticiones de la serie que acaba de terminar. |
| RF-12 | Cada serie se muestra en pantalla completa: nombre del ejercicio, "Serie 2 de 3", el peso, las repeticiones y el temporizador. |
| RF-13 | El peso y las repeticiones se eligen con ruedas que se deslizan hacia arriba o hacia abajo. |
| RF-14 | El salto de peso por defecto es de 2,5 kg. Se puede configurar por ejercicio (por ejemplo 1, 1,25, 2,5 o 5 kg). |

### Memoria de pesos (aplica a todos los ejercicios)
| ID | Requisito |
|---|---|
| RF-15 | **Cada número de serie tiene su propio valor de referencia.** Si la serie 1 se hizo con 70 kg, la serie 2 con 65 kg y la serie 3 con 60 kg, la próxima vez se precargan esos valores en ese mismo orden. |
| RF-16 | **Regla general:** al empezar un ejercicio, la app precarga el peso **y las repeticiones** de cada serie según **la última sesión terminada en que se hizo ese ejercicio con esa variante**, sea el día que sea. |
| RF-16a | El resultado esperado con la rutina actual es este: pecho y tríceps pasan de lunes a jueves y de jueves al lunes siguiente, y espalda y bíceps de martes a viernes y de viernes al martes siguiente. Los hombros pasan de lunes a miércoles, de miércoles a viernes y de viernes al lunes siguiente. El tren inferior pasa de un miércoles al siguiente. |
| RF-16b | Si en la sesión anterior una serie se saltó, se usa el último valor registrado para ese número de serie. |
| RF-16c | Si un ejercicio tiene más series que en la vez anterior, la serie nueva toma los valores de la última serie registrada. |
| RF-16d | **La primera vez que se hace un ejercicio** (o una variante), el peso empieza en 0 kg y las repeticiones en el mínimo del rango objetivo. |
| RF-17 | Los registros nuevos **nunca sobrescriben** el historial. La referencia se calcula a partir del historial; no se guarda aparte. |

### Series, repeticiones y descanso
| ID | Requisito |
|---|---|
| RF-20 | Por defecto, cada ejercicio tiene **3 series**. La cantidad se puede cambiar por ejercicio (de 1 a 10) desde la pantalla del ejercicio o desde Ajustes. |
| RF-21 | Cada ejercicio tiene un rango objetivo de repeticiones, **8 a 12** por defecto, que se puede editar. Ese rango se muestra como referencia en la pantalla de la serie. |
| RF-22 | El descanso dura **90 s** por defecto. Se puede configurar en general (de 30 a 300 s, en pasos de 15 s) y también por ejercicio. |
| RF-23 | Durante el descanso se puede pausar, reanudar, sumar 15 s, restar 15 s o saltar el descanso. |
| RF-24 | Al terminar el descanso hay vibración y un aviso visual, y también suena si el sonido está activado (viene apagado). El aviso llega aunque la pantalla esté bloqueada o la app esté en segundo plano. |

### Cierre e historial
| ID | Requisito |
|---|---|
| RF-25 | Al terminar la sesión se muestra un resumen: duración, ejercicios completados y omitidos, y peso y repeticiones por serie, comparados con la referencia (↑ más, = igual, ↓ menos). |
| RF-26 | Las series y los ejercicios saltados quedan marcados como "omitido" y no cambian la referencia. |
| RF-27 | Si la app se cierra a mitad de la sesión, al volver se ofrece continuarla o descartarla. |
| RF-18/19 | El historial es una lista de sesiones por fecha, de solo lectura, con el detalle por ejercicio y serie. Es la base de la comparación semanal y de los gráficos que vendrán en la v2. |

## 5. Requisitos no funcionales

| ID | Requisito |
|---|---|
| RNF-01 | El diseño es minimalista: durante la sesión solo se ve lo esencial. |
| RNF-02 | Se usa la paleta del usuario con tema oscuro: fondo `#12061D`, superficies `#190928` y `#1F0B32`, texto `#E0E0E0` y acento `#A288E3`. |
| RNF-03 | Las ruedas son grandes (zona táctil de 48 dp o más) y se manejan con una mano. Un ajuste no toma más de 2 gestos. |
| RNF-04 | Jerarquía visual en este orden: ejercicio, luego serie, luego valores y luego temporizador. El temporizador es lo más grande mientras dura el descanso. |
| RNF-05 | La app funciona sin conexión. Solo el registro y el primer inicio de sesión necesitan internet. |
| RNF-06 | La pantalla no se apaga mientras hay una sesión activa. |
| RNF-07 | Cada serie se guarda al instante, para no perder datos si se cierra la app. |

## 6. Rutina inicial cargada

| Día | Rutina | Ejercicios, en orden |
|---|---|---|
| Lunes | Pecho, tríceps y hombros | Press banca barra olímpica · Press banca inclinado · Aperturas de pecho (Pec Deck / Máquina) · Fondos en paralelas · Extensión tríceps en polea · Extensión tríceps tras cabeza con polea · Press militar · Elevaciones laterales con polea · Cable Rear Delt Fly |
| Martes | Espalda y bíceps | Jalón al pecho agarre prono · Jalón al pecho agarre neutro · Pullover con polea · Remo agarre cerrado · Curl predicador · Curl martillo (Unilateral en polea / Mancuernas) · Curl con barra Z |
| Miércoles | Tren inferior y hombros | Prensa de piernas · Extensión de cuádriceps · Curl femoral sentado · Máquina de aductores · Máquina de abductores · Hip Thrust · Press militar · Elevaciones laterales con polea · Cable Rear Delt Fly |
| Jueves | Pecho y tríceps | Igual que el lunes, sin hombros |
| Viernes | Espalda, bíceps y hombros | Igual que el martes, más los 3 de hombros |

Cuando un ejercicio aparece en varios días (por ejemplo, Press militar), es **el mismo ejercicio** y comparte su memoria de pesos.

## 7. Flujo de la sesión

1. Abrir la app y ver la rutina del día.
2. Pulsar "Comenzar entrenamiento" y ver la animación.
3. Ver el ejercicio 1: elegir la variante si tiene, y aparecen los valores precargados de la serie 1.
4. Pulsar "Comenzar serie" y hacer la serie.
5. Pulsar "Terminar serie": empieza el descanso y se ajustan las ruedas con lo que realmente se hizo.
6. Al terminar el descanso llega el aviso y se pasa a la siguiente serie. Después de la última serie, "Siguiente ejercicio".
7. Al terminar el último ejercicio se ve el resumen y la sesión queda guardada.

## 8. Métricas de éxito

- Registrar una serie toma menos de 5 segundos de interacción.
- La sesión completa se hace sin abrir otra pantalla que no sea la de la serie.
- Ningún dato se pierde al cerrar la app a mitad de la sesión.

## 9. Supuestos

- Todos los pesos se registran en kg.
- La semana va de lunes a domingo.
- Un ejercicio con variantes guarda una memoria de pesos distinta para cada variante, porque una máquina y una polea no cargan igual.
- La app es para uso personal; por ahora no se publica en Play Store.
