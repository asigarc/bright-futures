# Informe de pruebas y errores  

![Estado](https://img.shields.io/badge/Estado-Completado-brightgreen)
![Versión](https://img.shields.io/badge/Versión-1.0-blue)
![Testing](https://img.shields.io/badge/Testing-Manual-orange)

## Application Bright Futures  

### Pruebas, calidad, notificación de errores y documentación  
#### Fechas de las pruebas: **14/11/2025 – 20/11/2025**  

## Tabla de Contenidos
- [1. Introducción](#1-introducción)
- [2. Entorno y método de prueba ](#2-entorno-y-método-de-prueba)
- [3. Funcionalidades implementadas ](#3-funcionalidades-implementadas)
- [4. Campañas de prueba  ](#4-campañas-de-prueba)
- [5. Resumen de los escenarios de prueba  ](#5-resumen-de-los-escenarios-de-prueba)
- [6. Errores detectados y análisis técnico](#6-errores-detectados-y-análisis-técnico)
- [7. Conclusion](#7-conclusion)


---

### 1. Introducción  
Bright Futures es una aplicación para android desarrollada en Kotlin con una interfaz en 
XML. La aplicación ofrece módulos de aprendizaje para estudiantes y herramientas de 
administración para profesores. Las funciones incluyen:   
• Inicio de sesión mediante código de clase  
• Tarjetas de audio, frases para completar  
• Cuestionarios  
• Sistema de puntos y gestión de clases por parte de los profesores.  
La arquitectura sigue un modelo MVC adaptado a Android.   

---
### 2. Entorno y método de prueba 
Las pruebas se realizaron en dos entornos:  
• Entorno de desarrollo  
• Emulador Android Studio Medium Phone API 35.  
• Móvil (Android) 

Pruebas técnicas: inicio, fluidez, secuencia de pantallas, compatibilidad:  
• Entorno real  
• Pruebas con una profesora de sistemas móviles el 14/11/2025.  
• Pruebas con una profesora de francés el 19/11/2025.  
• Pruebas con un profesor de inglés el 20/11/2025.  

**Enfoque metodológico**  
Las pruebas son manuales. Cada sesión sigue un guion basado en:  
• Condiciones previas  
• acciones realizadas,  
• resultados esperados,  
• resultados obtenidos,  
• comentarios pedagógicos.  
Los comentarios de los profesores sirven para enriquecer el diseño de la aplicación. 

---
### 3. Funcionalidades implementadas  
La aplicación incluye los siguientes módulos:   
• Inicio de sesión con nombre de usuario y código de clase.   
• Tarjetas didácticas con visualización de la palabra y reproducción de audio.  
• Cuestionarios y ejercicios para completar frases   
• Sistema de puntos actualizado automáticamente.   
• Interfaz para profesores: creación de clases, adición de actividades, asociación de 
ejercicios y clases.   
• Base de datos.  

---

### 4. Campañas de prueba  
<details>
<summary>Prueba con la profesora de sistemas móviles – 14/11/2025</summary> 
  
##### Objetivo
Evaluar el inicio, la estabilidad y el comportamiento inicial de la aplicación.  

##### Condiciones:  
• Emulador Medium Phone API 35.  
• Versión v1.0.  
• Base francesa activa, base inglesa ausente.  

##### Resultados  
• El inicio se considera lento.  
• Navegación fluida entre las páginas principales, estable, sin interrupciones.  
• Fichas, cuestionarios y frases para completar funcionales. 

##### Observaciones pedagógicas:  
• Las respuestas dadas no se resaltan.  
• La profesora pide que se resalte la respuesta elegida.  
• Las respuestas incorrectas deben aparecer en gris para ayudar al alumno a 
comprender el error.  
• Ausencia de contenidos en inglés en esta fase. 
</details>

<details>
<summary>4.2. Prueba con la profesora de francés – 19/11/2025</summary>
  
**Objetivo**  
Evaluar la comprensión de los ejercicios por parte de los alumnos y validar la parte 
francesa.  

Resultados
El sistema registra y corrige las respuestas.  
Observaciones pedagógicas  
• Las frases que hay que completar deben mostrar un tema visible (escuela, 
alimentación, familia).  
• El tema ayuda al alumno a comprender el campo léxico estudiado.  
</details>

<details>
<summary>4.3. Prueba con el profesor de inglés – 20/11/2025</summary>   
  
**Objetivo**  
Probar los módulos en inglés tras añadir la base.  

Resultados 
• Fichas en inglés funcionales.  
• Cuestionario en inglés operativo.  
• No se han observado errores.  
</details>

<details>
<summary>4.4. Prueba realizada en el colegio – 03/12/2025</summary>
  
**Objetivo**
Confirmar la estabilidad de la aplicación después de integrar la base de datos inglesa y los 
últimos ajustes realizados. 

**Condiciones de prueba**
• Dispositivo Android real (teléfono) 
• Versión de la aplicación: v1.0 actualizada 
• Base francesa y inglesa activas 
• Módulos utilizados: tarjetas, frases para completar, cuestionarios 

Resultados
• luidez general correcta 
• Inicio satisfactorio 
• Navegación funcional 
• Puntuaciones actualizadas correctamente 
• Experiencia global evaluada como positiva por los profesores y alumnos del 
centro 

**Observación destacada** 
Para la presentación en inglés, el audio no funcionaba en el teléfono utilizado. 
Este es el único error detectado durante esta sesión. 
</details>

 ---

### 5. Resumen de los escenarios de prueba  

| ID | Funcionalidad        | Requisitos previos        | Pasos                                      | Resultado esperado                         | Resultado obtenido                                |
|----|-----------------------|----------------------------|---------------------------------------------|---------------------------------------------|---------------------------------------------------|
| T1 | Conexión del alumno   | Identificadores válidos    | Introducir nombre + código de la clase      | Carga de la página de inicio                | Conexión correcta                                 |
| T2 | Navegación            | Aplicación iniciada        | Ir a módulos y volver                       | Retorno fluido                              | Retorno ausente en algunas pantallas              |
| T3 | Tarjetas didácticas   | Base FR activa             | Abrir tarjetas didácticas y responder       | Audio + actualización de puntos             | Funciona                                          |
| T4 | Frases completas      | Clase activa               | Responder a las frases                      | Puntuación mostrada                         | Funciona, tema ausente                            |
| T5 | Cuestionario          | Preguntas disponibles      | Responder                                   | Puntuación final                            | Funciona                                          |
| T6 | Interfaz profesor     | Cuenta prof conectada      | Crear clase, añadir actividad, consultar     | Clase funcional                              | Funciona                                          |

  
---
    
### 6. Errores detectados y análisis técnico  
#### 6.1. Error 1: tiempo de inicio elevado  

**Comportamiento observado**: tiempo de inicio considerable en la API AVD Medium Phone 
35.  

**Causa probable**: inicialización pesada, ejecución en un emulador de bajo rendimiento.  
**Efecto**: apertura lenta del módulo principal.  
**Solución propuesta**: optimizar la inicialización, probar en un dispositivo físico. 

#### 6.2. Error 2: ausencia de un botón de retorno visible  
**Comportamiento observado**: las pantallas secundarias no contienen ningún medio para 
volver atrás.  
**Causa**: ausencia de barra de herramientas o icono específico en los diseños XML.  
**Efecto**: navegación bloqueada para el usuario.  
**Corrección recomendada**: añadir una barra de acciones armonizada. 

#### 6.3. Bug 3 – Blocage de l’émulateur sur l’écran Google  
**Comportamiento observado**: el emulador se bloquea en la pantalla de Google al iniciarse.  
**Causa**: incompatibilidad o inestabilidad del AVD utilizado.  
**Efecto**: imposibilidad de iniciar la aplicación.  
**Solución recomendada**: volver a crear un AVD API 33 o utilizar un dispositivo físico.  

#### 6.4. Bug4 - Nuevo error detectado – Audio inglés no funciona en 
dispositivo físico (03/12/2025) 
**Comportamiento observado**: Durante la prueba en el colegio el 03/12/2025, el audio de las tarjetas en inglés no se 
reproducía en un móvil Android, mientras que funcionaba correctamente en el emulador.

**Causa probable**
• Ruta del archivo de audio incorrecta en entorno de producción 
• Diferencias entre el motor de audio del emulador y el dispositivo real 
• Permisos de acceso a archivos no concedidos 
• Archivo no incluido en el build final Efecto 
• El alumno no puede escuchar la pronunciación en inglés 
• Reducción de la eficacia pedagógica del módulo de “flashcards” 

---
### 7. Conclusion  
Las pruebas realizadas muestran una estabilidad general de la aplicación. Las 
observaciones de los tres profesores han permitido identificar mejoras importantes: 
mejor presentación de las respuestas, adición de temas y optimización de la navegación. 
Los errores identificados provienen principalmente del entorno de desarrollo.  
