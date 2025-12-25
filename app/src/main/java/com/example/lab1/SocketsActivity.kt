package com.example.lab1

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.*
import android.telephony.CellInfo
import android.telephony.CellInfoLte
import android.telephony.TelephonyManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import org.zeromq.SocketType
import org.zeromq.ZMQ
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlin.concurrent.thread

class SocketsActivity : AppCompatActivity() {
    private lateinit var tvStatus: TextView
    private lateinit var tvFileContent: TextView
    private lateinit var btnSend: Button
    private lateinit var btnStartRecording: Button
    private lateinit var btnStopRecording: Button
    private lateinit var btnUpdateFile: Button
    private lateinit var tvLatitude: TextView
    private lateinit var tvLongitude: TextView
    private lateinit var tvAltitude: TextView
    private lateinit var tvTimestamp: TextView
    private lateinit var tvMCC: TextView
    private lateinit var tvMNC: TextView
    private lateinit var tvPCI: TextView
    private lateinit var tvTAC: TextView
    private lateinit var tvRSRP: TextView
    private lateinit var tvRSRQ: TextView
    private lateinit var locationManager: LocationManager
    private lateinit var telephonyManager: TelephonyManager
    private var isRecording = false
    private var recordingHandler = Handler(Looper.getMainLooper())
    private var recordingRunnable: Runnable? = null
    private var locationListener: LocationListener? = null
    private val fileName = "AndroidData.json"
    private val PERMISSIONS_REQUEST_CODE = 100

    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sockets)

        initViews()

        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

        checkAndRequestPermissions()
        setupButtons()
    }

    private fun initViews() {
        tvStatus = findViewById(R.id.tvStatus)
        tvFileContent = findViewById(R.id.tvFileContent)
        btnSend = findViewById(R.id.btnSend)
        btnStartRecording = findViewById(R.id.btnStartRecording)
        btnStopRecording = findViewById(R.id.btnStopRecording)
        btnUpdateFile = findViewById(R.id.btnUpdateFile)
        tvLatitude = findViewById(R.id.tvLatitude)
        tvLongitude = findViewById(R.id.tvLongitude)
        tvAltitude = findViewById(R.id.tvAltitude)
        tvTimestamp = findViewById(R.id.tvTimestamp)
        tvMCC = findViewById(R.id.tvMCC)
        tvMNC = findViewById(R.id.tvMNC)
        tvPCI = findViewById(R.id.tvPCI)
        tvTAC = findViewById(R.id.tvTAC)
        tvRSRP = findViewById(R.id.tvRSRP)
        tvRSRQ = findViewById(R.id.tvRSRQ)
    }

    private fun setupButtons() {
        btnSend.setOnClickListener {
            sendDataToServer()
        }

        btnStartRecording.setOnClickListener {
            startRecording()
        }

        btnStopRecording.setOnClickListener {
            stopRecording()
        }

        btnUpdateFile.setOnClickListener {
            updateFileContent()
        }
    }

    private fun checkAndRequestPermissions() {
        val permissions = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.READ_PHONE_STATE)
        }

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissions.toTypedArray(),
                PERMISSIONS_REQUEST_CODE
            )
        } else {
            setupLocationListener()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSIONS_REQUEST_CODE) {
            val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (allGranted) {
                setupLocationListener()
                Toast.makeText(this, "Все разрешения получены", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Нужны все разрешения для работы", Toast.LENGTH_LONG).show()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun setupLocationListener() {
        locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                updateLocationData(location)
            }

            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        try {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000,
                1f,
                locationListener!!
            )
        } catch (e: SecurityException) {
            tvStatus.text = "Ошибка доступа к локации"
        }
    }

    @SuppressLint("MissingPermission")
    private fun startRecording() {
        if (!checkPermissions()) {
            Toast.makeText(this, "Нет необходимых разрешений", Toast.LENGTH_SHORT).show()
            return
        }

        isRecording = true
        btnStartRecording.isEnabled = false
        btnStopRecording.isEnabled = true
        tvStatus.text = "Запись начата..."

        recordingRunnable = object : Runnable {
            override fun run() {
                if (isRecording) {
                    recordData()
                    recordingHandler.postDelayed(this, 5000) // Каждые 5 секунд
                }
            }
        }
        recordingHandler.post(recordingRunnable!!)

        recordData()
    }

    private fun stopRecording() {
        isRecording = false
        btnStartRecording.isEnabled = true
        btnStopRecording.isEnabled = false
        tvStatus.text = "Запись остановлена"

        recordingRunnable?.let {
            recordingHandler.removeCallbacks(it)
        }
    }
    @SuppressLint("MissingPermission")
    private fun updateLocationData(location: Location?) {
        val currentLocation = location ?: locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

        if (currentLocation != null) {
            runOnUiThread {
                tvLatitude.text = String.format(Locale.US, "Широта: %.6f", currentLocation.latitude)
                tvLongitude.text = String.format(Locale.US, "Долгота: %.6f", currentLocation.longitude)
                tvAltitude.text = String.format(Locale.US, "Высота: %.2f", currentLocation.altitude)
                tvTimestamp.text = "Время: ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}"
            }
        }
    }
    @SuppressLint("MissingPermission")
    private fun getCellInfoLte(): CellInfoLte? {
        return try {
            val allCellInfo: List<CellInfo>? = telephonyManager.allCellInfo
            allCellInfo?.firstOrNull { it is CellInfoLte } as? CellInfoLte
        } catch (e: Exception) {
            null
        }
    }

    private fun updateCellInfoData(cellInfo: CellInfoLte?) {
        if (cellInfo != null && cellInfo.cellIdentity != null) {
            val ci = cellInfo.cellIdentity
            val cs = cellInfo.cellSignalStrength

            runOnUiThread {
                tvMCC.text = "MCC: ${ci.mcc}"
                tvMNC.text = "MNC: ${ci.mnc}"
                tvPCI.text = "PCI: ${ci.pci}"
                tvTAC.text = "TAC: ${ci.tac}"
                tvRSRP.text = "RSRP: ${cs.rsrp}"
                tvRSRQ.text = "RSRQ: ${cs.rsrq}"
            }
        } else {
            runOnUiThread {
                tvMCC.text = "MCC: 0"
                tvMNC.text = "MNC: 0"
                tvPCI.text = "PCI: 0"
                tvTAC.text = "TAC: 0"
                tvRSRP.text = "RSRP: 0"
                tvRSRQ.text = "RSRQ: 0"
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun recordData() {
        try {
            val location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            val cellInfo = getCellInfoLte()

            updateLocationData(location)
            updateCellInfoData(cellInfo)

            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

            val locationData = if (location != null) {
                String.format(
                    Locale.US,
                    "%.6f, %.6f, %.2f, %s",
                    location.latitude,
                    location.longitude,
                    location.altitude,
                    timestamp
                )
            } else {
                "0.0, 0.0, 0.0, $timestamp"
            }

            val cellData = if (cellInfo != null) {
                val ci = cellInfo.cellIdentity
                val cs = cellInfo.cellSignalStrength
                "${ci.mcc}, ${ci.mnc}, ${ci.pci}, ${ci.tac}, ${cs.rsrp}, ${cs.rsrq}"
            } else {
                "0, 0, 0, 0, 0, 0"
            }


            val dataLine = "Location: $locationData; CellInfoLte: $cellData"


            writeToJsonFile(dataLine)

        } catch (e: Exception) {
            runOnUiThread {
                tvStatus.text = "Ошибка записи JSON: ${e.message}"
            }
        }
    }

    private fun writeToJsonFile(text: String) {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, fileName)

            val json = JSONObject().apply {
                put("data", text)
                put("timestamp", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()))
            }

            FileOutputStream(file, true).use { fos ->
                fos.write("${json.toString()}\n".toByteArray())
            }

            runOnUiThread {
                tvStatus.text = "JSON сохранен в: Загрузки/$fileName"
            }

        } catch (e: Exception) {
            val file = File(cacheDir, fileName)
            val json = JSONObject().apply {
                put("data", text)
                put("timestamp", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()))
            }

            FileOutputStream(file, true).use { fos ->
                fos.write("${json.toString()}\n".toByteArray())
            }
            runOnUiThread {
                tvStatus.text = " JSON сохранен в кэш приложения"
            }
        }
    }

    private fun updateFileContent() {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            var file = File(downloadsDir, fileName)

            if (!file.exists()) {
                file = File(cacheDir, fileName)
            }

            if (file.exists()) {
                val content = file.readText()
                val lines = content.trim().split("\n")

                val lastLines = lines.takeLast(2).joinToString("\n\n") { line ->
                    try {
                        val json = JSONObject(line)
                        " ${json.getString("timestamp")}\n ${json.getString("data")}"
                    } catch (e: Exception) {
                        " Ошибка чтения JSON"
                    }
                }

                tvFileContent.text = " JSON файл: ${file.path}\n" +
                        "Записей: ${lines.size}\n\n" +
                        "Последние записи:\n$lastLines"
                tvStatus.text = "JSON файл обновлен"
            } else {
                tvFileContent.text = "JSON файл не найден"
                tvStatus.text = "Файл не найден"
            }
        } catch (e: Exception) {
            tvStatus.text = "Ошибка чтения JSON файла: ${e.message}"
        }
    }

    private fun checkPermissions(): Boolean {
        return (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                == PackageManager.PERMISSION_GRANTED)
    }


    private fun sendDataToServer() {
        thread {
            try {
                if (!checkPermissions()) {
                    runOnUiThread {
                        tvStatus.text = "Нет разрешений на локацию\nРазреши доступ в настройках"
                    }
                    return@thread
                }

                val location = try {
                    locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                        ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                } catch (e: SecurityException) {
                    null
                }

                val cellInfo = getCellInfoLte()

                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                val locationData = if (location != null) {
                    String.format(
                        Locale.US,
                        "%.6f, %.6f, %.2f, %s",
                        location.latitude,
                        location.longitude,
                        location.altitude,
                        timestamp
                    )
                } else {
                    "0.0, 0.0, 0.0, $timestamp"
                }

                val cellData = if (cellInfo != null) {
                    val ci = cellInfo.cellIdentity
                    val cs = cellInfo.cellSignalStrength
                    "${ci.mcc}, ${ci.mnc}, ${ci.pci}, ${ci.tac}, ${cs.rsrp}, ${cs.rsrq}"
                } else {
                    "0, 0, 0, 0, 0, 0"
                }


                val dataToSend = "Location: $locationData; CellInfoLte: $cellData"

                // Отправляем на сервер
                val context = ZMQ.context(1)
                val socket = context.socket(SocketType.REQ)
                socket.connect("tcp://192.168.117.78:5555") // IP

                // Устанавливаем таймауты
                socket.setReceiveTimeOut(5000)
                socket.setSendTimeOut(5000)

                socket.send(dataToSend.toByteArray(ZMQ.CHARSET), 0)
                val reply = socket.recvStr(0)

                runOnUiThread {
                    tvStatus.text = " Отправлено на сервер!\n Данные: $dataToSend\n Ответ сервера: $reply"
                }

                socket.close()
                context.close()

            } catch (e: Exception) {
                runOnUiThread {
                    tvStatus.text = " Ошибка: ${e.message}\nПроверь:\n1. IP адрес\n2. Сервер запущен\n3. Wi-Fi сеть"
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
        locationListener?.let {
            locationManager.removeUpdates(it)
        }
    }
}