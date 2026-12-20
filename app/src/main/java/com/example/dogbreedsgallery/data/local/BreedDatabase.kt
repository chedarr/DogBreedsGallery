package com.example.dogbreedsgallery.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(
    entities = [BreedEntity::class],
    version = 1,
    exportSchema = false
)

abstract class BreedDatabase : RoomDatabase(){
    abstract fun breedDao() : BreedDao

    companion object{
        private var INSTANCE: BreedDatabase? = null

        fun getInstance(context: Context): BreedDatabase {
            synchronized(this) {
                var instance = INSTANCE

                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        BreedDatabase::class.java,
                        "breed_database"
                    ).build()

                    INSTANCE = instance
                }
                return instance
            }
        }
    }
}
