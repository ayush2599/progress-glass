package com.progressglass.di

import android.content.Context
import androidx.room.Room
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.progressglass.data.local.ProgressDatabase
import com.progressglass.data.repository.ProgressRepositoryImpl
import com.progressglass.domain.repository.ProgressRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import java.time.Clock
import okhttp3.OkHttpClient
import com.progressglass.data.remote.GoogleSheetCsvConnector
import com.progressglass.data.remote.SheetCsvConnector
import com.progressglass.data.remote.GoogleSheetDataSource
import com.progressglass.data.remote.SheetDataSource
import com.progressglass.domain.usecase.KotlinRandomSource
import com.progressglass.domain.usecase.RandomSource

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton fun database(@ApplicationContext context: Context): ProgressDatabase = Room.databaseBuilder(context, ProgressDatabase::class.java, "progress-glass.db").build()
    @Provides @Singleton fun repository(database: ProgressDatabase): ProgressRepository = ProgressRepositoryImpl(database)
    @Provides @Singleton fun preferences(@ApplicationContext context: Context): DataStore<Preferences> = PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("progress_glass.preferences_pb") }
    @Provides @Singleton fun httpClient(): OkHttpClient = OkHttpClient.Builder().build()
    @Provides @Singleton fun clock(): Clock = Clock.systemUTC()
    @Provides @Singleton fun sheetConnector(connector: GoogleSheetCsvConnector): SheetCsvConnector = connector
    @Provides @Singleton fun sheetDataSource(source: GoogleSheetDataSource): SheetDataSource = source
    @Provides @Singleton fun randomSource(source: KotlinRandomSource): RandomSource = source
}
