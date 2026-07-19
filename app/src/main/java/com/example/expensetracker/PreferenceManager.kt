package com.example.expensetracker

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PreferenceManager(context: Context) {

    private val sharedPreferences =
        context.getSharedPreferences("ExpenseTracker", Context.MODE_PRIVATE)

    fun saveExpenses(expenses: List<Expense>) {

        val jsonArray = JSONArray()

        for (expense in expenses) {

            val jsonObject = JSONObject()
            jsonObject.put("title", expense.title)
            jsonObject.put("category", expense.category)
            jsonObject.put("amount", expense.amount)

            jsonArray.put(jsonObject)
        }

        sharedPreferences.edit()
            .putString("expenses", jsonArray.toString())
            .apply()
    }

    fun loadExpenses(): MutableList<Expense> {

        val list = mutableListOf<Expense>()

        val data = sharedPreferences.getString("expenses", null)

        if (data != null) {

            val jsonArray = JSONArray(data)

            for (i in 0 until jsonArray.length()) {

                val obj = jsonArray.getJSONObject(i)

                list.add(
                    Expense(
                        obj.getString("title"),
                        obj.getString("category"),
                        obj.getDouble("amount")
                    )
                )
            }
        }

        return list
    }
}