package com.example.wardrobemodel2

import android.app.Application
import com.example.wardrobemodel2.data.WardrobeDatabase
import com.example.wardrobemodel2.data.WardrobeRepository

class WardrobeApplication : Application() {
    val database by lazy { WardrobeDatabase.getDatabase(this) }
    val repository by lazy { WardrobeRepository(database.wardrobeDao()) }
}
