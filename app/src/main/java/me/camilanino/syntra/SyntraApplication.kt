package me.camilanino.syntra

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Clase Application principal de Syntra.
 *
 * Anotada con @HiltAndroidApp para activar el sistema de inyeccion de
 * dependencias de Hilt. Esta es la entrada del grafo de DI: cuando la
 * app arranca, Hilt usa esta clase para crear el `SingletonComponent`
 * que mantiene las instancias de los Repository y servicios marcados
 * como @Singleton.
 *
 * Para que Hilt funcione correctamente, esta clase debe estar registrada
 * en AndroidManifest.xml mediante:
 *   <application android:name=".SyntraApplication" ...>
 */
@HiltAndroidApp
class SyntraApplication : Application()