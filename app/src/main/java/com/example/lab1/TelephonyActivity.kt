package com.example.lab1

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.*
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class TelephonyActivity : AppCompatActivity() {

    private lateinit var textView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dattamobile)

        textView = findViewById(R.id.textView)

        // Проверяем разрешения сразу
        checkPermissions()
    }

    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        if (permissions.all { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }) {
            showCellInfo()
        } else {
            ActivityCompat.requestPermissions(this, permissions, 100)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            showCellInfo()
        } else {
            textView.text = "Нужны разрешения для работы"
            Toast.makeText(this, "Дайте разрешения в настройках", Toast.LENGTH_LONG).show()
        }
    }

    private fun showCellInfo() {
        val tm = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val sb = StringBuilder()

        try {
            sb.append("ДАННЫЕ МОБИЛЬНОЙ СЕТИ\n\n")
            sb.append("Оператор: ${tm.networkOperatorName}\n")
            sb.append("Код сети: ${tm.networkOperator}\n")

            @Suppress("DEPRECATION")
            sb.append("Тип сети: ${getNetworkType(tm.networkType)}\n")

            val allCellInfo = tm.allCellInfo
            if (allCellInfo != null && allCellInfo.isNotEmpty()) {
                sb.append("\nИНФОРМАЦИЯ О СОТАХ\n\n")

                for (cellInfo in allCellInfo) {
                    when (cellInfo) {
                        is CellInfoGsm -> {
                            val gsm = cellInfo
                            sb.append("2G GSM:\n")
                            sb.append("  LAC: ${gsm.cellIdentity.lac}\n")
                            sb.append("  CID: ${gsm.cellIdentity.cid}\n")
                            sb.append("  Уровень: ${gsm.cellSignalStrength.level}\n")
                        }

                        is CellInfoWcdma -> {
                            val wcdma = cellInfo
                            sb.append("3G WCDMA:\n")
                            sb.append("  LAC: ${wcdma.cellIdentity.lac}\n")
                            sb.append("  CID: ${wcdma.cellIdentity.cid}\n")
                            sb.append("  Уровень: ${wcdma.cellSignalStrength.level}\n")
                        }

                        is CellInfoLte -> {
                            val lte = cellInfo
                            sb.append("4G LTE:\n")
                            try {
                                sb.append("  TAC: ${lte.cellIdentity.tac}\n")
                            } catch (e: Exception) {
                                sb.append("  TAC: не поддерживается\n")
                            }
                            sb.append("  PCI: ${lte.cellIdentity.pci}\n")
                            sb.append("  Уровень: ${lte.cellSignalStrength.level}\n")
                        }

                        else -> sb.append("Неизвестный тип сети\n")
                    }
                    sb.append("\n")
                }
            } else {
                sb.append("\nНет данных о сотах\n")
            }

        } catch (e: SecurityException) {
            sb.clear()
            sb.append("Нет разрешения на доступ к данным телефона.\n")
            sb.append("Предоставьте разрешение READ_PHONE_STATE в настройках.")
        } catch (e: Exception) {
            sb.clear()
            sb.append("Ошибка при получении данных: ${e.message}")
        }

        textView.text = sb.toString()
    }

    private fun getNetworkType(type: Int): String {
        return when (type) {
            TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
            TelephonyManager.NETWORK_TYPE_EDGE -> "2G"
            TelephonyManager.NETWORK_TYPE_UMTS -> "3G"
            TelephonyManager.NETWORK_TYPE_HSDPA -> "3G"
            TelephonyManager.NETWORK_TYPE_HSUPA -> "3G"
            TelephonyManager.NETWORK_TYPE_HSPA -> "3G"
            TelephonyManager.NETWORK_TYPE_LTE -> "4G"
            else -> "Неизвестно ($type)"
        }
    }
}