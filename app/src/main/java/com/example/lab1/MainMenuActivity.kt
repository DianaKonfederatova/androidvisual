package com.example.lab1

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainMenuActivity : AppCompatActivity() {
    private lateinit var goToPlayerButton: Button
    private lateinit var goToCalculatorButton: Button
    private lateinit var goToGPSButton: Button

    private lateinit var goToMobileButton: Button

    private lateinit var goToSocketsButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_menu)

        goToPlayerButton = findViewById(R.id.button_player)
        goToCalculatorButton = findViewById(R.id.button_calculator)
        goToGPSButton = findViewById(R.id.button_gps)
        goToMobileButton = findViewById(R.id.button_mobile)
        goToSocketsButton = findViewById(R.id.button_sockets)


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.m)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        goToPlayerButton.setOnClickListener {
            val intent = Intent(this, SecondActivity::class.java)
            startActivity(intent)
        }

        goToCalculatorButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        goToGPSButton.setOnClickListener {
            val intent = Intent(this, GPSActivity::class.java)
            startActivity(intent)
        }

        goToMobileButton.setOnClickListener {
            val intent = Intent( this, TelephonyActivity::class.java )
            startActivity(intent)
        }

        goToSocketsButton.setOnClickListener {
            val intent = Intent(this, SocketsActivity::class.java)
            startActivity(intent)
        }
    }
}