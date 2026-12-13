# Gestión Veterinaria

**Proyecto Android — Desarrollo App Móviles (PMY2201) · Semana 8: «Aplicando Android UI»**

Aplicación móvil desarrollada en **Kotlin**, utilizando **Jetpack Compose** y **Material 3**. Permite registrar dueños y mascotas, asociar mascotas con sus dueños, gestionar consultas veterinarias y visualizar un resumen de los registros. Incorpora componentes Android como `Activity`, `Service`, `ContentProvider`, `BroadcastReceiver`, Intents y `WorkManager`.

## 1. Tecnologías y configuración

- **IDE:** Android Studio.
- **Lenguaje:** Kotlin.
- **Interfaz:** Jetpack Compose y Material 3.
- **Arquitectura:** proyecto Gradle multimódulo, con ViewModels, LiveData y repositorios.
- **SDK mínimo:** Android API 24.
- **SDK de compilación y destino:** API 37.
- **Identificador de aplicación:** `com.example.pizzeriaapp` (conservado de la base original del proyecto).
- **Emulador utilizado en las pruebas:** Pixel 4 con Android 15.

La aplicación muestra el nombre **Gestión Veterinaria**. Algunos identificadores internos, como el paquete `com.example.pizzeriaapp` y el estilo `Theme.PizzeriaApp`, se conservan por compatibilidad con la evolución del proyecto.

## 2. Organización del proyecto

| Módulo o carpeta | Responsabilidad |
| --- | --- |
| `app/` | Punto de entrada y componentes Android: `MainActivity`, `ConsultasActivity`, Service, Content Provider, Broadcast Receiver y Worker. |
| `data/` | Entidades, interfaces de repositorios y gestión de los datos en memoria. |
| `ui/` | Pantallas Compose, formularios, listas y ViewModels. |
| `utils/` | Utilidades compartidas del proyecto. |
| `evidencias/` | Capturas de funcionamiento y respaldo de la evaluación, incorporadas para la entrega. |

## 3. Funcionalidades implementadas

### Gestión de dueños y mascotas

- Registro de dueños con nombre, teléfono, correo electrónico y dirección.
- Registro de mascotas con nombre, especie, edad y selección de dueño.
- Listados de registros y controles de validación en los formularios.

### Gestión de consultas veterinarias

- Registro de consultas asociadas a mascotas.
- Listado dinámico con `LazyColumn`.
- Estados de consulta: **Pendiente**, **En atención**, **Finalizada** y **Cancelada**.
- Transiciones permitidas: `Pendiente → En atención`, `Pendiente → Cancelada`, `En atención → Finalizada` y `En atención → Cancelada`.
- Resumen en Inicio con la cantidad de dueños, mascotas y consultas finalizadas. La cifra «Consultas realizadas» considera únicamente el estado **Finalizada**.

### Componentes Android

| Componente | Implementación |
| --- | --- |
| **Activities** | `MainActivity` y `ConsultasActivity`, con navegación mediante Intent explícito. |
| **Service** | `NotificacionesConsultaService`: notificación inmediata después de un cambio de estado exitoso y finalización del servicio con `stopSelf()`. |
| **Broadcast Receiver** | `ModoAvionReceiver`: detecta cambios de modo avión mediante un `IntentFilter` registrado dinámicamente y muestra un diálogo. |
| **Content Provider** | `ConsultasContentProvider`: lectura de identificador, fecha y estado de consultas mediante `ContentResolver`. |
| **Intent implícito** | Uso de `ACTION_SEND` para compartir un resumen de consulta con otra aplicación. |
| **Intent Filter externo** | Apertura de `ConsultasActivity` mediante `gestionveterinaria://consultas`. |
| **WorkManager** | `RecordatorioConsultaWorker`: programa un aviso de seguimiento al iniciar la atención de una consulta y solicita cancelar el trabajo cuando finaliza o se cancela. |

## 4. Notificaciones y trabajo en segundo plano

Al iniciar, finalizar o cancelar una consulta, la aplicación publica una notificación inmediata a través del Service, siempre que el cambio de estado se haya aceptado y exista permiso para notificar cuando corresponda.

Al cambiar una consulta a **En atención**, WorkManager programa un recordatorio con un **retraso inicial de 2 minutos**. Android puede ejecutarlo más tarde. Si el usuario finaliza o cancela la consulta antes de que se ejecute el trabajo, la aplicación solicita cancelar el recordatorio pendiente.

En el emulador se verificó que el recordatorio programado apareció mientras la aplicación no estaba en primer plano. **Esto comprueba el trabajo de WorkManager, pero no significa que el Service pueda iniciarse libremente desde segundo plano.**

## 5. Content Provider y permisos

El proveedor ofrece las siguientes URI:

- Todas las consultas: `content://com.example.pizzeriaapp.consultas/consultas`
- Una consulta: `content://com.example.pizzeriaapp.consultas/consultas/{id}`

Las columnas expuestas son `_id`, `fecha` y `estado`. El proveedor es **de solo lectura**: no admite inserción, modificación ni eliminación de registros desde su API pública.

El permiso de lectura `com.example.pizzeriaapp.permission.READ_CONSULTAS` utiliza protección **`signature`**. Por ello, una aplicación externa debe estar firmada con el certificado autorizado para obtener acceso. Se comprobó el acceso mediante una prueba instrumentada de la propia aplicación y se verificó que una consulta externa desde `adb shell` sin permiso es rechazada con `SecurityException`. **No se realizó una prueba positiva desde una segunda aplicación firmada con el mismo certificado.**

## 6. Compilación y ejecución

1. Abrir la carpeta raíz del proyecto en Android Studio.
2. Sincronizar Gradle y comprobar que el SDK de Android esté configurado localmente.
3. Iniciar un emulador o conectar un dispositivo compatible.
4. Ejecutar el módulo `app` desde Android Studio.

Desde PowerShell, en la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

Para ejecutar las pruebas automatizadas y compilar:

```powershell
.\gradlew.bat :data:testDebugUnitTest :ui:testDebugUnitTest :app:connectedDebugAndroidTest :app:assembleDebug
```

El comando `connectedDebugAndroidTest` **requiere un emulador o dispositivo conectado**.

## 7. Pruebas y validación realizadas

- Compilación y ejecución de pruebas unitarias de `data` y `ui` con resultado `BUILD SUCCESSFUL`.
- Prueba instrumentada del Content Provider en un Pixel 4 con Android 15: lectura de una consulta y verificación de estados **Pendiente → En atención → Finalizada**, con resultado `BUILD SUCCESSFUL`.
- Comprobación manual de registro de dueños, registro de mascotas y asociación de registros.
- Comprobación de registro, inicio, finalización y cancelación de consultas.
- Comprobación de notificaciones inmediatas al cambiar el estado.
- Comprobación de los diálogos del Broadcast Receiver al activar y desactivar el modo avión.
- Comprobación del selector de aplicaciones para compartir consultas.
- Comprobación de la apertura directa de `ConsultasActivity` desde un Intent externo.
- Comprobación visual de la notificación programada por WorkManager con la aplicación fuera de primer plano.
- Comprobación de rechazo del acceso no autorizado al Content Provider mediante ADB.

**Prueba del enlace externo** (con ADB disponible en el equipo):

```powershell
& "C:\Android\Sdk\platform-tools\adb.exe" shell am start -W -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d "gestionveterinaria://consultas" -p com.example.pizzeriaapp
```

Se obtuvo `Status: ok` y apertura de `com.example.pizzeriaapp/.ConsultasActivity`.

## 8. Evidencias

La carpeta `evidencias/` debe contener las capturas seleccionadas para la entrega, por ejemplo:

- Pantalla principal con los contadores actualizados.
- Registro de dueño y mascota asociados.
- Consulta veterinaria registrada y sus controles de estado.
- Notificación inmediata del Service.
- Aviso del Broadcast Receiver por cambio del modo avión.
- Notificaciones inmediata y programada visibles, como demostración de WorkManager.

Se recomienda usar **datos ficticios** en las imágenes que se compartan en la entrega.

## 9. Limitaciones conocidas

1. **Datos en memoria:** los repositorios actuales no ofrecen persistencia garantizada cuando Android finaliza el proceso. No se utiliza todavía una base de datos persistente como Room.
2. **Recordatorios:** el Worker recibe un identificador, pero no consulta un almacenamiento persistente para confirmar el estado más reciente de la consulta. La aplicación solicita cancelarlo al finalizar o cancelar desde sus botones; quedan posibles casos límite si el proceso se reinicia o si la ejecución y la cancelación ocurren simultáneamente.
3. **Service y segundo plano:** el Service se inicia durante una interacción con la aplicación y publica la notificación inmediatamente. La ejecución diferida en segundo plano está implementada mediante WorkManager, no mediante el arranque del Service desde segundo plano.
4. **Proveedor externo:** la lectura desde una segunda aplicación autorizada con la misma firma no se ha probado de forma independiente.
5. **Adaptabilidad:** la interfaz se comprobó visualmente en el emulador Pixel 4; conviene ampliar las pruebas a otros tamaños de pantalla.

## 10. Entrega

La entrega corresponde al proyecto **Android Studio** completo junto a las evidencias, comprimido en **ZIP o RAR**. Se deben incluir el código fuente, los scripts de Gradle, el Gradle Wrapper, este `README.md` y las capturas seleccionadas.

No es necesario incluir directorios generados automáticamente como `.gradle/`, `.kotlin/` o `build/`, ni rutas locales sensibles como `local.properties`.
