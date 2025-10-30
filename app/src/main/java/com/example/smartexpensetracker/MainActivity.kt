package com.example.smartexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import kotlinx.coroutines.launch
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Realm
        val config = RealmConfiguration.Builder(
            schema = setOf(Expense::class)
        ).build()
        val realm = Realm.open(config)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ExpenseScreen(realm)
                }
            }
        }
    }
}

// Realm Object
class Expense : RealmObject {
    @PrimaryKey
    var id: String = UUID.randomUUID().toString()
    var name: String = ""
    var amount: Double = 0.0
}

// Compose UI
@Composable
fun ExpenseScreen(realm: Realm) {
    val scope = rememberCoroutineScope()
    var expenseName by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenses by remember { mutableStateOf(listOf<Expense>()) }

    // Load data from Realm
    LaunchedEffect(Unit) {
        val allExpenses = realm.query<Expense>().find()
        expenses = allExpenses
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = expenseName,
            onValueChange = { expenseName = it },
            label = { Text("Expense Name") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = expenseAmount,
            onValueChange = { expenseAmount = it },
            label = { Text("Amount") }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            scope.launch {
                realm.write {
                    val expense = Expense().apply {
                        name = expenseName
                        amount = expenseAmount.toDoubleOrNull() ?: 0.0
                    }
                    copyToRealm(expense)
                }
                // Refresh list
                expenses = realm.query<Expense>().find()
                expenseName = ""
                expenseAmount = ""
            }
        }) {
            Text("Add Expense")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Expenses", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        // List all expenses
        expenses.forEach { exp ->
            Text("${exp.name}: $${exp.amount}")
        }
    }
}
