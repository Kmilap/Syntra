package me.camilanino.syntra.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Modulo Hilt que provee instancias de los servicios de Firebase.
 *
 * Estas clases (FirebaseAuth, FirebaseFirestore, FirebaseStorage) son
 * de Google Play Services y no podemos anotarlas con @Inject. Por eso
 * usamos @Provides para indicarle a Hilt como crearlas.
 *
 * Todas las instancias se proveen con @Singleton: una sola por toda
 * la vida de la aplicacion (es lo que internamente hace getInstance()
 * de Firebase de todas formas).
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage = FirebaseStorage.getInstance()
}