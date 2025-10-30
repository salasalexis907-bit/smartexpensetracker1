package com.example.smartexpensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.models.Category
import com.example.smartexpensetracker.models.Expense
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import io.realm.kotlin.notifications.ResultsChange
import io.realm.kotlin.types.RealmList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId  // ✅ make sure this is imported
import java.util.Date              // ✅ correct for date type

class CategoryViewModel(private val realm: Realm) : ViewModel() {

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories

    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses

    private var selectedCategoryId: ObjectId? = null

    init {
        observeCategories()
    }

    // ✅ Observe changes in the Category table
    private fun observeCategories() {
        viewModelScope.launch {
            realm.query<Category>().asFlow().collect { results: ResultsChange<Category> ->
                _categories.value = results.list
            }
        }
    }

    // ✅ Add a new category
    fun addCategory(name: String) {
        if (name.isNotBlank()) {
            viewModelScope.launch {
                realm.write {
                    copyToRealm(Category().apply {
                        this.name = name
                    })
                }
            }
        }
    }

    // ✅ Select a category and observe its expenses
    fun selectCategory(categoryId: ObjectId) {
        selectedCategoryId = categoryId
        viewModelScope.launch {
            realm.query<Category>("id == $0", categoryId).first().asFlow().collect { result ->
                val category = result.obj
                if (category != null) {
                    _expenses.value = category.expenses
                }
            }
        }
    }

    // ✅ Add an expense to the selected category
    fun addExpense(title: String, amount: Double) {
        val categoryId = selectedCategoryId ?: return
        if (title.isNotBlank() && amount > 0) {
            viewModelScope.launch {
                realm.write {
                    val category = query<Category>("id == $0", categoryId).first().find()
                    if (category != null) {
                        val newExpense = Expense().apply {
                            this.title = title
                            this.amount = amount
                            this.date = Date().toString() // ✅ store date as String
                        }
                        category.expenses.add(newExpense)
                        copyToRealm(newExpense)
                    }
                }
            }
        }
    }

    // ✅ Delete an expense by ID
    fun deleteExpense(expenseId: ObjectId) {
        viewModelScope.launch {
            realm.write {
                val expense = query<Expense>("id == $0", expenseId).first().find()
                if (expense != null) delete(expense)
            }
        }
    }

    // ✅ Compute total spending per category
    fun getCategoryTotal(category: Category): Double {
        return category.expenses.sumOf { it.amount }
    }

    // ✅ Compute overall total of all categories
    fun getOverallTotal(): Double {
        return _categories.value.sumOf { category ->
            category.expenses.sumOf { it.amount }
        }
    }
}
