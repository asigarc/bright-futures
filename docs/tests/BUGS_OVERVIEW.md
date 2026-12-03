# Visión general de los errores 

Este documento presenta los errores detectados durante las campañas de prueba del 14/11/2025 al 03/12/2025.

| ID | Fecha | Resumen | Gravedad | Situación | Issue |
|----|--------|----------------------------|----------|----------|--------|
| B1 | 14/11/2025 | Tiempo de arranque elevado en AVD Medium Phone API 35 | Medio | Cerrado | #11 |
| B2 | 14/11/2025 | No hay botón de retorno en las pantallas secundarias | Alta | Abierta | — |
| B3 | 14/11/2025 | Bloqueo del emulador en la pantalla de Google | Media | Cerrado (vinculado al AVD) | — |
| B4 | 03/12/2025 | El audio en inglés no funciona en el teléfono real | Alto | Abierto | — |


## Detalles rápidos

#### B1 - Tiempo de lanzamiento elevado
Aplicación lenta en emulador API 35. Causa probable: arranque pesado. Impacto moderado.

### B2 - No hay botón de retorno
Algunas pantallas no permiten volver atrás. Problema ergonómico importante.

### B3 - Bloqueo de pantalla de Google
Bug relacionado con AVD. Resuelto al recrear el emulador de API 33.

### B4 - Audio en inglés inactivo
En el teléfono, el audio EN no se reproduce. Funciona con emulador. Es necesario comprobar los archivos de audio y los permisos.


