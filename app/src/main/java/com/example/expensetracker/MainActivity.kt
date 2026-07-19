package com.example.expensetracker

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var etTitle: TextInputEditText
    private lateinit var etAmount: TextInputEditText
    private lateinit var spCategory: Spinner
    private lateinit var btnAdd: Button
    private lateinit var tvTotal: TextView
    private lateinit var recyclerView: RecyclerView

    private lateinit var preferenceManager: PreferenceManager

    private lateinit var adapter: ExpenseAdapter
    private var expenseList = mutableListOf<Expense>()

    private val categories = arrayOf(
        "Food",
        "Travel",
        "Shopping",
        "Entertainment",
        "Bills",
        "Health",
        "Others"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )
            insets
        }

        etTitle = findViewById(R.id.etTitle)
        etAmount = findViewById(R.id.etAmount)
        spCategory = findViewById(R.id.spCategory)
        btnAdd = findViewById(R.id.btnAdd)
        tvTotal = findViewById(R.id.tvTotal)
        recyclerView = findViewById(R.id.recyclerView)

        preferenceManager = PreferenceManager(this)

        expenseList = preferenceManager.loadExpenses()

        adapter = ExpenseAdapter(expenseList) { position ->

            expenseList.removeAt(position)

            adapter.notifyItemRemoved(position)

            preferenceManager.saveExpenses(expenseList)

            updateTotal()
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        spCategory.adapter = spinnerAdapter

        updateTotal()

        btnAdd.setOnClickListener {

            val title = etTitle.text.toString().trim()
            val amountText = etAmount.text.toString().trim()
            val category = spCategory.selectedItem.toString()

            if (title.isEmpty() || amountText.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please enter all details",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val amount = amountText.toDouble()

            expenseList.add(
                Expense(
                    title,
                    category,
                    amount
                )
            )

            adapter.notifyItemInserted(expenseList.size - 1)

            preferenceManager.saveExpenses(expenseList)

            etTitle.text?.clear()
            etAmount.text?.clear()

            updateTotal()
        }
    }

private fun updateTotal() {

    var total = 0.0

    for (expense in expenseList) {
        total += expense.amount
    }

    tvTotal.text = "Total : ₹%.2f".format(total)
}
}