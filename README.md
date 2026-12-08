# MedTrack

MedTrack es una aplicación móvil desarrollada en Android (Java) diseñada para ayudar a los usuarios a llevar un control de su salud y la toma de medicamentos.

## Características Principales

1.  **Gestión de Perfil de Salud:**
    *   Registro y autenticación de usuarios mediante **Firebase Auth**.
    *   Cálculo automático de la **Edad** en base a la fecha de nacimiento.
    *   Cálculo automático del **IMC (Índice de Masa Corporal)** basado en el peso y la altura.
    *   Interfaz visual dinámica (Caras felices/tristes y colores) que refleja la categoría de salud (Bajo peso, Normal, Sobrepeso, Obesidad).

2.  **Seguimiento de Medicamentos:**
    *   Permite al usuario agregar medicamentos (nombre, dosis, concentración y hora).
    *   Lista visual de medicamentos pendientes del día, ordenada cronológicamente.
    *   Sistema de notificaciones usando **AlarmManager exacto** para alertar al usuario en el momento exacto en que debe tomar la medicación.
    *   Posibilidad de eliminar medicamentos agendados manteniendo presionado sobre ellos (Long Click).
    *   Una vez que suena la alarma, el medicamento se marca como tomado y desaparece de la lista de pendientes.

## Tecnologías y Arquitectura

*   **Lenguaje:** Java 17+
*   **Patrón de Arquitectura:** MVVM (Model-View-ViewModel) + Repositories.
*   **Base de Datos y Backend:** Firebase Firestore (Base de datos en tiempo real) y Firebase Authentication.
*   **Componentes de Android Jetpack:**
    *   `LiveData` y `ViewModel` para la gestión reactiva de la UI.
    *   `RecyclerView` para el listado de medicamentos.
    *   `NestedScrollView` para interfaces adaptables.
*   **Manejo de Tareas en Segundo Plano:** `AlarmManager` (Exact Alarms) y `BroadcastReceiver`.

## Requisitos de Ejecución

*   **Android Studio:** Jellyfish o superior.
*   **Gradle JDK:** Java 17 o Java 21 (Configurable en *Settings -> Build Tools -> Gradle -> Gradle JDK*).
*   **Conexión a Internet:** Requerido para la autenticación y base de datos en Firebase.
*   **Permisos en el Dispositivo:** La aplicación solicitará permisos de Notificaciones Push (`POST_NOTIFICATIONS`) y Alarmas Exactas (`SCHEDULE_EXACT_ALARM`) para su correcto funcionamiento.