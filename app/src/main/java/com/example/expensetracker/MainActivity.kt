package com.example.expensetracker
import android.graphics.Paint
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseDatabase
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme
import com.example.expensetracker.viewModel.ExpenseViewModel
import com.example.expensetracker.viewModel.ExpenseViewModelFactory
import org.w3c.dom.Text
import androidx.compose.material3.Icon
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = ExpenseDatabase.getDatabase(applicationContext)
        val repository = ExpenseRepository(database.expenseDao())
        val factory = ExpenseViewModelFactory(repository)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
              ExpenseTrackerScreen(factory)
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTrackerScreen(factory: ExpenseViewModelFactory) {
    val viewModel : ExpenseViewModel = viewModel(factory = factory)
    val expenses by viewModel.expense.collectAsState()
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar( title = { Text("Expense Tracker")})
        }
    ) {
        paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {title = it},
                label = { Text("title")},
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = amount,
                onValueChange = {amount= it},
                label = {Text("amount")},
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = isIncome , onCheckedChange = {isIncome = it})
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isIncome) "Income" else "Expense")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val value = amount.toDoubleOrNull()
                    if(title.isNotBlank()&& value != null){
                        viewModel.addExpense(title , value , isIncome)
                        title = ""
                        amount = ""
                    }
                },
                modifier = Modifier.align(Alignment.End)
            ) { Text("Add") }
        }
        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(modifier = Modifier.fillMaxSize()) { items(expenses) { expense ->
            ExpenseItem(expense , OnDelete = {viewModel.deleteExpense(expense)})
        }

        }
    }

}

@Composable
fun ExpenseItem(expense: Expense , OnDelete: ()-> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) { Row( modifier = Modifier.padding(16.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically

    ) { Column(modifier = Modifier.weight(1f)) {
        Text(expense.title , style = MaterialTheme.typography.titleMedium)
        Text(
            text = "${ if(expense.isIncome) "+" else "-"}${expense.amount}" ,
            color = if(expense.isIncome) Color.Green else Color.Red
        )
    }
        IconButton(onClick = OnDelete) {
            Icon(Icons.Default.Delete , contentDescription = "Delete", tint = Color.Red)
        }


    }


    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ExpenseTrackerTheme {

    }
}