package com.example.smartexpensetracker.models

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.RealmList
import io.realm.kotlin.ext.realmListOf
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

class Category : RealmObject {
    @PrimaryKey
    var id: ObjectId = ObjectId()   // ✅ just call constructor
    var name: String = ""
    var expenses: RealmList<Expense> = realmListOf()
}
