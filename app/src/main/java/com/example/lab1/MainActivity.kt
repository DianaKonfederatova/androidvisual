package com.example.lab1

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : ComponentActivity() {
    private val TAG = "MainActivity"
    private var log_tag: String = "MY_LOG_TAG"
    private lateinit var textViewInput: EditText
    private lateinit var textViewResult: TextView
    private lateinit var buttonAdd: Button
    private lateinit var buttonSubtract: Button
    private lateinit var buttonDivision: Button
    private lateinit var buttonMultiplication: Button
    private lateinit var buttonEquals: Button
    private lateinit var goToMenuButton: Button
    private var firstOperand: Double? = null
    private var secondOperand: Double? = null
    private var currentOperator: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate started")

        try {
            setContentView(R.layout.calculator)
            enableEdgeToEdge()

            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }

            initViews()
            setupListeners()
            Log.d(TAG, "Initialization completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Initialization failed", e)
            showErrorAndFinish("Ошибка инициализации калькулятора")
        }
    }

    private fun showErrorAndFinish(message: String) {
        Log.e(TAG, message)
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }

    private fun initViews() {
        try {
            textViewInput = findViewById(R.id.textView)
            textViewResult = findViewById(R.id.textView2)
            buttonAdd = findViewById(R.id.button1)
            buttonSubtract = findViewById(R.id.button2)
            buttonDivision = findViewById(R.id.button3)
            buttonMultiplication = findViewById(R.id.button4)
            buttonEquals = findViewById(R.id.button5)
            goToMenuButton = findViewById(R.id.vixodbutton)
        } catch (e: Exception) {
            Log.e(TAG, "View initialization failed", e)
            showErrorAndFinish("Ошибка инициализации элементов интерфейса")
        }
    }

    private fun setupListeners() {
        goToMenuButton.setOnClickListener {
            val intent = Intent(this, MainMenuActivity::class.java)
            startActivity(intent)
            finish()
        }

        buttonAdd.setOnClickListener { handleOperatorClick("+") }
        buttonSubtract.setOnClickListener { handleOperatorClick("-") }
        buttonMultiplication.setOnClickListener { handleOperatorClick("*") }
        buttonDivision.setOnClickListener { handleOperatorClick("/") }
        buttonEquals.setOnClickListener { calculateResult() }
    }

    private fun handleOperatorClick(operator: String) {
        val inputText = textViewInput.text.toString()
        if (inputText.isNotEmpty()) {
            try {
                firstOperand = inputText.toDouble()
                currentOperator = operator
                textViewInput.text.clear()
            } catch (e: NumberFormatException) {
                Log.e(log_tag, "NumberFormatException", e)
                textViewResult.text = "Введенные данные неверны"
            }
        }
    }

    private fun calculateResult() {
        val inputText = textViewInput.text.toString()
        if (inputText.isEmpty()) return

        try {
            secondOperand = inputText.toDouble()
        } catch (e: NumberFormatException) {
            Log.e(log_tag, "NumberFormatException", e)
            textViewResult.text = "Введенные данные неверны"
            return
        }

        if (firstOperand == null || currentOperator.isEmpty() || secondOperand == null) {
            return
        }

        try {
            val result = when (currentOperator) {
                "+" -> firstOperand!! + secondOperand!!
                "-" -> firstOperand!! - secondOperand!!
                "*" -> firstOperand!! * secondOperand!!
                "/" -> {
                    if (secondOperand == 0.0) {
                        textViewResult.text = "Деление на ноль"
                        Log.w(log_tag, "Деление на ноль")
                        return
                    } else {
                        firstOperand!! / secondOperand!!
                    }
                }
                else -> return
            }

            textViewResult.text = result.toString()
            resetCalculator()
        } catch (e: Exception) {
            Log.e(log_tag, "Calculation error", e)
            textViewResult.text = "Ошибка"
        }
    }

    private fun resetCalculator() {
        firstOperand = null
        secondOperand = null
        currentOperator = ""
        textViewInput.text.clear()
    }
}