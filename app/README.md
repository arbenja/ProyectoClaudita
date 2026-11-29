# Entreno

App Android para guiar los entrenamientos del gimnasio. El plan está en `..\plan\`.

## Abrir y ejecutar
1. Abre esta carpeta (`app`) en Android Studio (versión Ladybug 2024.2 o más nueva).
2. Espera a que termine la sincronización de Gradle (la primera vez descarga dependencias).
3. Elige un emulador o tu teléfono con depuración USB y pulsa ▶ Run.

Pruebas: `gradlew test` (o clic derecho en `app/src/test` › Run Tests).

## Estado
- [x] E1 Base: proyecto, tema con la paleta, base de datos y rutina precargada
- [x] Navegación inferior: Inicio, Resumen, Perfil
- [x] Inicio: rutina del día y selector de día (sirve para entrenar cualquier día)
- [x] E4 Sesión guiada: animación de inicio, variantes, pantalla por serie con ruedas, saltar serie/ejercicio, cambiar n.º de series
- [x] E5 Memoria de pesos por número de serie en todos los ejercicios (con pruebas)
- [x] E6 Descanso automático con pausa, ±15 s y vibración (dentro de la app)
- [x] E7 Resumen al terminar + Resumen diario, semanal y mensual
- [x] Perfil: peso, altura, IMC, descanso por defecto y vibración
- [ ] Inicio de sesión con correo (Firebase)
- [ ] Descanso con la pantalla bloqueada (servicio en segundo plano)
- [ ] Retomar una sesión interrumpida
