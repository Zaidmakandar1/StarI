package com.example.inventory.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Product::class], version = 7, exportSchema = false)
abstract class InventoryDatabase: RoomDatabase() {
    abstract fun productDao(): ProductDao
    
    companion object{
        private var Instance: InventoryDatabase? = null
        fun getDatabase(context: Context): InventoryDatabase{
             return Instance?: synchronized(this){
                 Room.databaseBuilder(context, InventoryDatabase::class.java, "inventory_database")
                     .fallbackToDestructiveMigration()
                     .build()
                     .also {
                         Instance = it
                         CoroutineScope(Dispatchers.IO).launch {
                             if (it.productDao().getProductCount() == 0) {
                                 it.productDao().insertAll(seedProducts)
                             }
                         }
                     }
             }
        }
    }
}