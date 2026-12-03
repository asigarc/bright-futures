# Bright Futures — Aplicación Educativa Gamificada para Android

Aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose**, bajo arquitectura **MVVM**, diseñada para reforzar el aprendizaje de idiomas mediante actividades interactivas, mecánicas de gamificación, herramientas de accesibilidad y gestión docente.

## Características principales

- **Módulos de Aprendizaje Interactivo:**
  - **Flashcards:** tarjetas de estudio interactivas para trabajar vocabulario y realizar un seguimiento del progreso.
  - **Conjugación y Construcción de Frases:** ejercicios de opción múltiple y de completar huecos con retroalimentación inmediata.
  - **Quizzes y Vocabulario:** evaluaciones organizadas por lecciones con resúmenes de aciertos y errores.
- **Gamificación y Seguimiento del Aprendizaje:** sistema de puntuación, rankings competitivos entre alumnos e historial individual de partidas mediante `GameRecord`.
- **Panel Docente y Administración:** creación y edición de lecciones, flashcards, preguntas y ejercicios, gestión de códigos de clase y consulta del progreso del alumnado.
- **Accesibilidad Integrada:** incorporación de la tipografía **OpenDyslexic** para facilitar la lectura y adaptar la experiencia a estudiantes con dificultades lectoras, incluida la dislexia.

## Stack tecnológico

| Tecnología | Uso |
| :--- | :--- |
| **Kotlin** | Lenguaje principal de desarrollo Android |
| **Jetpack Compose** | Desarrollo de interfaces declarativas y reactivas |
| **Material 3** | Componentes y diseño de la interfaz |
| **Arquitectura MVVM** | Separación de interfaz, lógica de presentación y datos |
| **Firebase Authentication** | Autenticación de alumnos y profesores |
| **Cloud Firestore** | Almacenamiento y sincronización de datos en la nube |
| **Gradle (Kotlin DSL)** | Gestión de dependencias y compilación |
| **JUnit / Testing** | Verificación y pruebas del funcionamiento de la aplicación |

## Estructura del proyecto

```text
bright-futures/
├── app/
│   ├── google-services.json.example
│   └── src/
│       └── main/
│           ├── java/com/brightfutures/
│           │   ├── model/          # Entidades del dominio
│           │   ├── repository/     # Acceso a datos y repositorios Firebase
│           │   ├── ui/             # Pantallas, componentes y temas Compose
│           │   ├── utils/          # Utilidades y gestión de historial
│           │   └── viewmodel/      # ViewModels y estados de interfaz
│           └── res/
│               └── font/           # Tipografía OpenDyslexic
├── docs/
│   └── tests/                      # Plan de pruebas, QA y registro de bugs
├── documentacion/                  # Documentación técnica y manual de usuario
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Instalación y ejecución local

### 1. Clonar el repositorio

```bash
git clone https://github.com/asigarc/bright-futures.git
cd bright-futures
```

### 2. Configurar Firebase

1. Crea un proyecto en [Firebase Console](https://console.firebase.google.com/).
2. Registra una aplicación Android utilizando el identificador de paquete `com.brightfutures`.
3. Descarga el archivo `google-services.json`.
4. Coloca el archivo descargado dentro de la carpeta `app/`. Puedes utilizar `app/google-services.json.example` como referencia para conocer la estructura del archivo de configuración.

> **Importante:** El archivo `app/google-services.json` está excluido del repositorio mediante `.gitignore` para evitar publicar configuraciones privadas. Cada desarrollador debe configurar su propio proyecto Firebase.

### 3. Abrir y ejecutar la aplicación

1. Abre el proyecto desde **Android Studio** (Ladybug o superior).
2. Espera a que finalice la sincronización de **Gradle**.
3. Comprueba que la configuración de Firebase se ha realizado correctamente.
4. Ejecuta la aplicación en un emulador Android o dispositivo físico compatible.

**Requisitos:** Android 8.0 (API 26) o superior, siempre que coincida con el `minSdk` configurado en el proyecto.

## Documentación adicional

El proyecto incluye documentación complementaria para facilitar su comprensión, mantenimiento y validación:

- **Plan de pruebas:** `docs/tests/TEST_PLAN.md`
- **Informe de pruebas:** `docs/tests/TEST_REPORT.md`
- **Documentación técnica:** carpeta `documentacion/`
- **Manual de usuario:** disponible en la documentación del proyecto.

## Autores

Proyecto académico desarrollado en la **Universidad de Valladolid (UVa)** por:

- **Asier García Anta** — GitHub: [@asigarc](https://github.com/asigarc)
- **Eric Soto San José** — GitHub: [@Eric021324](https://github.com/Eric021324)