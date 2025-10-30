package com.example.smartexpensetracker

import android.app.Application
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration

class MyApp : Application() {
    companion object {
        lateinit var realm: Realm
    }

    override fun onCreate() {
        super.onCreate()

        // Configure Realm with the schema classes you'll add later
        val config = RealmConfiguration.Builder(
            schema = setOf()   // add Category::class, Expense::class later
        ).build()

        realm = Realm.open(config)
    }
}
