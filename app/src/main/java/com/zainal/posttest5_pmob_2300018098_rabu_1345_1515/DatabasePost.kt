package com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Post::class], version = 1, exportSchema = false)
abstract class DatabasePost : RoomDatabase() {
    abstract fun postDao(): PostDao

    companion object {
        @Volatile
        private var INSTANCE: DatabasePost? = null

        fun getDatabase(context: Context): DatabasePost {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DatabasePost::class.java,
                    "db_post"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
