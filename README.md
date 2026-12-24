# Pizzería EFT

Aplicación Android en Kotlin para gestionar los pedidos de una pizzería desde la preparación hasta la entrega. El administrador organiza los repartos y cada cliente puede consultar el historial de sus pedidos y las promociones disponibles.

**[Abrir la versión final](./Semana9)** · [Ver la pantalla de pedidos](./Semana9/ui/src/main/java/com/example/pizzeriaapp/ui/pizzeria/PantallaPedidos.kt) · [Ver las pruebas de reparto](./Semana9/app/src/androidTest/java/com/example/pizzeriaapp/FlujoPedidosRoomInstrumentedTest.kt)

> El repositorio reúne las entregas del curso Desarrollo de Aplicaciones Móviles de Duoc UC. Para ejecutar Pizzería EFT, abre **Semana9** en Android Studio. Las carpetas anteriores corresponden a otras etapas y ejercicios del curso.

## Cómo se gestiona un pedido

¿Qué ocurre si se intenta despachar un pedido sin repartidor? La aplicación lo mantiene **en preparación**. Para enviarlo, el administrador debe asignar un repartidor disponible y confirmar el cambio de estado.

```mermaid
flowchart TD
    A["Registrar pedido"] --> B["En preparación"]
    B --> C{"¿Tiene repartidor asignado?"}
    C -->|No| D["Asignar repartidor disponible"]
    D --> C
    C -->|Sí| E["Marcar en camino"]
    E --> F["Confirmar entrega"]
    F --> G["Entregado · solo consulta"]
```

Cada cambio de estado queda registrado con fecha y responsable. El [repositorio de pedidos](./Semana9/data/src/main/java/com/example/pizzeriaapp/model/pizzeria/RepositorioPedidosRoom.kt) actualiza el pedido y su historial en una misma transacción de Room. Una vez entregado, la interfaz deshabilita la edición y la eliminación.

## Ejecutar la aplicación

Necesitas Android Studio con Android SDK 37 y un emulador o dispositivo con Android 7.0 (API 24) o superior. La [configuración de Android](./Semana9/app/build.gradle.kts) está en el módulo app. El proyecto incluye Gradle Wrapper y configura [JDK 25 para el proceso de Gradle](./Semana9/gradle/gradle-daemon-jvm.properties).

1. Clona el repositorio y entra en la carpeta de la aplicación.

   ```bash
   git clone https://github.com/poblo-13/App_Moviles.git
   cd App_Moviles/Semana9
   ```

2. En Android Studio, selecciona **Open** y abre la carpeta `Semana9`, donde está [settings.gradle.kts](./Semana9/settings.gradle.kts).
3. Espera a que termine la sincronización de Gradle. Selecciona el módulo **app**, elige el dispositivo y pulsa **Run**.

También puedes generar el APK de depuración desde `Semana9` en PowerShell con `.\gradlew.bat :app:assembleDebug`. El archivo se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Probar los dos roles

Las cuentas y los pedidos se guardan localmente. Usa **la misma instalación** para todo el recorrido y datos ficticios para las pruebas. En una base vacía, la [primera cuenta registrada](./Semana9/data/src/main/java/com/example/pizzeriaapp/model/pizzeria/RepositorioAutenticacionRoom.kt) recibe el rol de administrador y las siguientes reciben el rol de cliente. Esta regla es específica del prototipo académico.

1. **Prepara los datos.** Crea la primera cuenta, guarda el código de recuperación que se muestra una sola vez e inicia sesión. En **Clientes**, agrega un cliente. En **Repartidores**, registra un repartidor disponible.
2. **Registra un pedido.** En **Pedidos → Nuevo pedido**, selecciona al cliente y completa los datos de la pizza. Comprueba que el pedido siga en preparación mientras no tenga repartidor.
3. **Completa el reparto.** Selecciona **Asignar repartidor**, luego **Marcar en camino** y finalmente **Marcar entregado**. Abre **Ver historial** para consultar los tres estados.
4. **Crea la cuenta del cliente.** Pulsa **Salir** y registra una segunda cuenta con otro correo. La cuenta de acceso y la ficha del cliente son registros distintos.
5. **Vincula la cuenta.** Vuelve a iniciar sesión como administrador. En **Clientes**, busca la ficha que usaste para el pedido, pulsa **Vincular cuenta** y selecciona la segunda cuenta.
6. **Comprueba el resultado.** Entra con la segunda cuenta y abre el [portal del cliente](./Semana9/ui/src/main/java/com/example/pizzeriaapp/ui/pizzeria/PantallaPortalCliente.kt). El pedido entregado debe aparecer con su historial.

## Organización del código

| Módulo | Responsabilidad |
| --- | --- |
| [app](./Semana9/app) | Inicio de sesión, navegación entre pantallas y notificaciones de pedidos y promociones. |
| [ui](./Semana9/ui) | Pantallas en Jetpack Compose y gestión del estado con ViewModel. |
| [data](./Semana9/data) | Reglas de negocio, repositorios, entidades, consultas y migraciones de Room. |
| [utils](./Semana9/utils) | Validaciones compartidas de los datos de clientes. |

## Pruebas

El código incluye **4 pruebas unitarias y 14 instrumentadas**. Las instrumentadas requieren un emulador activo o un dispositivo conectado.

| Suite | Casos | Qué comprueba |
| --- | ---: | --- |
| [Validaciones](./Semana9/utils/src/test/java/com/example/pizzeriaapp/utils/ValidacionesTest.kt) | 4 | Nombre, correo, teléfono y dirección. |
| [Clientes](./Semana9/app/src/androidTest/java/com/example/pizzeriaapp/RepositorioClientesRoomInstrumentedTest.kt) | 9 | Registro, edición, eliminación, búsqueda, orden y rechazo de datos inválidos. |
| [Repartos](./Semana9/app/src/androidTest/java/com/example/pizzeriaapp/FlujoPedidosRoomInstrumentedTest.kt) | 4 | Historial completo, despacho sin repartidor y eliminación de repartidores con o sin pedidos. |
| [Integridad de datos](./Semana9/app/src/androidTest/java/com/example/pizzeriaapp/IntegridadPedidosRoomInstrumentedTest.kt) | 1 | Conservación de los datos de un cliente al intentar eliminarlo con pedidos asociados. |

Ejecuta los siguientes comandos desde `Semana9` en PowerShell.

```powershell
.\gradlew.bat :utils:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

En macOS o Linux, sustituye `.\gradlew.bat` por `bash ./gradlew`.
