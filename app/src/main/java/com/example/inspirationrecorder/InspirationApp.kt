package com.example.inspirationrecorder

import android.app.Application
import com.example.inspirationrecorder.data.db.AppDatabase
import com.example.inspirationrecorder.data.repository.InspirationRepository

class InspirationApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { InspirationRepository(database.inspirationDao()) }
}
