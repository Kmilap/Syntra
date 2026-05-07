package me.camilanino.syntra.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import me.camilanino.syntra.data.repository.AuthRepositoryImpl
import me.camilanino.syntra.data.repository.ChatbotRepositoryImpl
import me.camilanino.syntra.data.repository.FeedbackRepositoryImpl
import me.camilanino.syntra.data.repository.NotificationRepositoryImpl
import me.camilanino.syntra.data.repository.ReportRepositoryImpl
import me.camilanino.syntra.data.repository.StorageRepositoryImpl
import me.camilanino.syntra.data.repository.UserRepositoryImpl
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.ChatbotRepository
import me.camilanino.syntra.domain.repository.FeedbackRepository
import me.camilanino.syntra.domain.repository.NotificationRepository
import me.camilanino.syntra.domain.repository.ReportRepository
import me.camilanino.syntra.domain.repository.StorageRepository
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Singleton

/**
 * Modulo Hilt que conecta las interfaces del dominio con sus
 * implementaciones en la capa de datos.
 *
 * Este modulo es el corazon del principio de Inversion de Dependencias
 * (la D de SOLID): el dominio no conoce a las clases concretas, solo
 * conoce las interfaces. Aqui le decimos a Hilt: "cuando alguien pida
 * un AuthRepository, dale un AuthRepositoryImpl".
 *
 * Usamos @Binds (no @Provides) porque solo redirigimos una interfaz a
 * su implementacion concreta: es mas eficiente y declarativo.
 *
 * Todas las implementaciones son @Singleton: una sola instancia
 * compartida por toda la app.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindReportRepository(impl: ReportRepositoryImpl): ReportRepository

    @Binds
    @Singleton
    abstract fun bindStorageRepository(impl: StorageRepositoryImpl): StorageRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindChatbotRepository(impl: ChatbotRepositoryImpl): ChatbotRepository

    @Binds
    @Singleton
    abstract fun bindFeedbackRepository(impl: FeedbackRepositoryImpl): FeedbackRepository
}