package com.example.smartexpensetracker.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartexpensetracker.models.Category
import com.example.smartexpensetracker.viewmodel.CategoryViewModel
import org.mongodb.kbson.ObjectId   // ✅ Correct import

@Composable
fun CategoryScreen(viewModel: CategoryViewModel) {
    val categories by viewModel.categories.collectAsState()
    var categoryName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Categories", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = categoryName,
            onValueChange = { categoryName = it },
            label = { Text("New Category Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (categoryName.isNotBlank()) {
                    viewModel.addCategory(categoryName)
                    categoryName = ""
                }
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Add Category")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(categories) { category ->
                CategoryItem(
                    category = category,
                    total = viewModel.getCategoryTotal(category),
                    onClick = {
                        // ✅ Using category.id (not _id)
                        viewModel.selectCategory(category.id)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Overall Total: ₱${viewModel.getOverallTotal()}",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CategoryItem(category: Category, total: Double, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(category.name, style = MaterialTheme.typography.bodyLarge)
            Text("₱${"%.2f".format(total)}", fontWeight = FontWeight.Bold)
        }
    }
}
