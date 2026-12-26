package com.example.expensetracker.repository
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseDao
import kotlinx.coroutines.flow.Flow
class ExpenseRepository (private val expenseDao: ExpenseDao){
    val allExpenses : Flow<List<Expense>>  = expenseDao.getAllExpense()
    suspend fun insertExpenses(expense: Expense){
        expenseDao.insertExpense(expense)
    }
    suspend fun deleteExpense(expense: Expense){
        expenseDao.insertExpense(expense)
    }
}