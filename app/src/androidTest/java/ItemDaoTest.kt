package com.example.inventory

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.inventory.data.InventoryDatabase
import com.example.inventory.data.Item
import com.example.inventory.data.ItemDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ItemDaoTest {
    
    private lateinit var itemDao: ItemDao
    private lateinit var itemDatabase: InventoryDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext() as android.content.Context
        itemDatabase = Room.inMemoryDatabaseBuilder(context, InventoryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        itemDao = itemDatabase.itemDao()
    }

    @After
    fun closeDb() {
        itemDatabase.close()
    }

    @Test
    fun daoInsert_insertsItemIntoDB() = runBlocking {
        val item = Item(0, "Apples", 10.0, 20)
        itemDao.insert(item)
        val allItems = itemDao.getAllItems().first()
        assert(allItems.size == 1)
        assert(allItems[0].name == "Apples")
        assert(allItems[0].price == 10.0)
        assert(allItems[0].quantity == 20)
    }

    @Test
    fun daoGetAllItems_returnsAllItemsFromDB() = runBlocking {
        val item1 = Item(0, "Apples", 10.0, 20)
        val item2 = Item(0, "Bananas", 15.0, 97)
        itemDao.insert(item1)
        itemDao.insert(item2)
        val allItems = itemDao.getAllItems().first()
        assert(allItems.size == 2)
        val itemNames = allItems.map { it.name }
        assert(itemNames.contains("Apples"))
        assert(itemNames.contains("Bananas"))
    }

    @Test
    fun daoUpdateItems_updatesItemsInDB() = runBlocking {
        val item = Item(0, "Apples", 10.0, 20)
        itemDao.insert(item)
        val insertedItems = itemDao.getAllItems().first()
        val insertedItem = insertedItems[0]
        
        val updatedItem = insertedItem.copy(price = 15.0, quantity = 25)
        itemDao.update(updatedItem)
        
        val allItems = itemDao.getAllItems().first()
        assert(allItems.size == 1)
        assert(allItems[0].name == "Apples")
        assert(allItems[0].price == 15.0)
        assert(allItems[0].quantity == 25)
    }

    @Test
    fun daoDeleteItems_deletesAllItemsFromDB() = runBlocking {
        val item1 = Item(0, "Apples", 10.0, 20)
        val item2 = Item(0, "Bananas", 15.0, 97)
        itemDao.insert(item1)
        itemDao.insert(item2)
        
        val insertedItems = itemDao.getAllItems().first()
        assert(insertedItems.size == 2)
        
        insertedItems.forEach { itemDao.delete(it) }
        
        val allItems = itemDao.getAllItems().first()
        assert(allItems.isEmpty())
    }

    @Test
    fun daoGetItem_returnsItemFromDB() = runBlocking {
        val item = Item(0, "Apples", 10.0, 20)
        itemDao.insert(item)
        val insertedItems = itemDao.getAllItems().first()
        val insertedItem = insertedItems[0]
        
        val retrievedItem = itemDao.getItem(insertedItem.id).first()
        assert(retrievedItem == insertedItem)
    }
}