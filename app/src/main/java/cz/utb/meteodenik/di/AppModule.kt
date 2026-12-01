package cz.utb.meteodenik.di

import android.content.Context
import android.util.Log
import androidx.room.Room
import cz.utb.meteodenik.MestaRepository
import cz.utb.meteodenik.MeteoApi
import cz.utb.meteodenik.RoomMestaRepository
import cz.utb.meteodenik.Sit
import cz.utb.meteodenik.data.local.DenikDatabaze
import cz.utb.meteodenik.data.local.MestoDao
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabazeModule {
    @Provides
    @Singleton
    fun poskytniDatabazi(@ApplicationContext context: Context): DenikDatabaze {
        Log.d("Hilt", "poskytniDatabazi")
        return Room.databaseBuilder(context, DenikDatabaze::class.java, "meteodenik.db")
            // Vyvojove zjednoduseni pro prvni verzi schematu
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    fun poskytniMestoDao(databaze: DenikDatabaze): MestoDao = databaze.mestoDao()

    @Provides
    @Singleton
    fun poskytniMeteoApi(): MeteoApi = Sit.api
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindMestaRepository(impl: RoomMestaRepository): MestaRepository
}
