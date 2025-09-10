package com.example.mynotesapp.presentation.di

import android.content.Context
import com.example.mynotesapp.data.local.dao.NoteDao
import com.example.mynotesapp.data.local.database.NoteDatabase
import com.example.mynotesapp.data.repository.NoteRepositoryImpl
import com.example.mynotesapp.domain.repository.NoteRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideNoteDatabase(@ApplicationContext context: Context): NoteDatabase {
        return NoteDatabase.getDatabase(context)
    }

    @Provides
    fun provideNoteDao(database: NoteDatabase): NoteDao {
        return database.noteDao()
    }

    @Provides
    @Singleton
    fun provideNoteRepository(
        noteDao: NoteDao,
    ): NoteRepository {
        return NoteRepositoryImpl(noteDao)
    }
}
