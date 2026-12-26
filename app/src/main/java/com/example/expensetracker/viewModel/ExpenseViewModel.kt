package com.example.expensetracker.viewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.Expense
import com.example.expensetracker.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
class ExpenseViewModel(private val repository: ExpenseRepository): ViewModel() {
      private val _expense = MutableStateFlow<List<Expense>>(emptyList())
    val expense: StateFlow<List<Expense>> = _expense
    init {
        loadAllExpense()
    }
    fun loadAllExpense(){
        viewModelScope.launch {
            repository.allExpenses.collect { list->
                _expense.value = list
            }
        }
    }
    fun addExpense(title: String , amount: Double , isIncome: Boolean){
        viewModelScope.launch {
            val newExpense = Expense(title = title , amount = amount, isIncome = isIncome)
            repository.insertExpenses(newExpense)
        }
    }
    fun deleteExpense(expense: Expense){
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }
}