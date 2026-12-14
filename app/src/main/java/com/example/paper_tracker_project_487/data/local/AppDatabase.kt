package com.example.paper_tracker_project_487.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.paper_tracker_project_487.data.local.dao.CollectionDao
import com.example.paper_tracker_project_487.data.local.dao.PaperDao
import com.example.paper_tracker_project_487.data.local.entity.CollectionEntity
import com.example.paper_tracker_project_487.data.local.entity.PaperCollectionCrossRef
import com.example.paper_tracker_project_487.data.local.entity.PaperEntity

@Database(
    entities = [PaperEntity::class, CollectionEntity::class, PaperCollectionCrossRef::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun paperDao(): PaperDao
    abstract fun collectionDao(): CollectionDao

    // Singleton: the whole app shares one database object
    companion object {
        private const val DB_NAME = "paper_tracker.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // synchronized stops two threads from building two databases
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, DB_NAME
                ).build().also { instance = it }
            }
        }
    }
}
