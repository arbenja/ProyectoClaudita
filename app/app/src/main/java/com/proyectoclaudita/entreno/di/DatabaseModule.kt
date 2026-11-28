package com.proyectoclaudita.entreno.di

import android.content.Context
import androidx.room.Room
import com.proyectoclaudita.entreno.data.db.EntrenoDatabase
import com.proyectoclaudita.entreno.data.db.RoutineDao
import com.proyectoclaudita.entreno.data.db.SessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): EntrenoDatabase =
        Room.databaseBuilder(context, EntrenoDatabase::class.java, "entreno.db").build()

    @Provides fun provideRoutineDao(db: EntrenoDatabase): RoutineDao = db.routineDao()
    @Provides fun provideSessionDao(db: EntrenoDatabase): SessionDao = db.sessionDao()
}
