package com.example.smartexpensetracker.models

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class Expense : RealmObject {
    @PrimaryKey
    var id: ObjectId = ObjectId() // ✅ Fixed to use ObjectId (not BsonObjectId)
    var title: String = ""
    var amount: Double = 0.0
    var date: String = ""
}
