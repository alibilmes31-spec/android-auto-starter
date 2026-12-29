package com.example.androidautostarter

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.androidautostarter.car.CarDashboardView
import com.example.androidautostarter.car.StarterCarAppService

class MainActivity : AppCompatActivity() {

    private lateinit var previewView: CarDashboardView
    private lateinit var telemetryText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewView = findViewById(R.id.phone_car_preview)
        telemetryText = findViewById(R.id.txt_preview_telemetry)

        previewView.interactiveTouchEnabled = true
        previewView.onTelemetryChanged = { telemetry ->
            telemetryText.text = telemetry
        }

        findViewById<TextView>(R.id.txt_app_version).text =
            "Sürüm ${BuildConfig.VERSION_NAME} (${BuildConfig.BUILD_TYPE.uppercase()})"

        findViewById<Button>(R.id.btn_open_aa_settings).setOnClickListener {
            openAndroidAutoSettings()
        }

        findViewById<Button>(R.id.btn_toggle_preview_theme).setOnClickListener {
            previewView.setNightMode(!previewView.isNightModeEnabled())
        }

        findViewById<Button>(R.id.btn_reset_preview).setOnClickListener {
            previewView.resetView()
        }

        populateDiagnostics()
    }

    private fun populateDiagnostics() {
        val aaPackage = "com.google.android.projection.gearhead"
        val aaVersion = try {
            val info = packageManager.getPackageInfo(aaPackage, 0)
            info.versionName ?: "kurulu"
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }

        val badge = findViewById<TextView>(R.id.badge_aa_status)
        if (aaVersion != null) {
            badge.text = "AA Kurulu"
            badge.setBackgroundResource(R.drawable.bg_badge_ok)
            badge.setTextColor(ContextCompat.getColor(this, R.color.status_ok))
        } else {
            badge.text = "AA Yok"
            badge.setBackgroundResource(R.drawable.bg_badge_warn)
            badge.setTextColor(ContextCompat.getColor(this, R.color.status_warn))
        }

        val serviceExported = try {
            val serviceInfo = packageManager.getServiceInfo(
                ComponentName(this, StarterCarAppService::class.java),
                0
            )
            serviceInfo.exported
        } catch (_: Exception) {
            false
        }

        val requestedPermissions = try {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
                .requestedPermissions
                ?.toSet()
                ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        val hasNavTemplates = requestedPermissions.contains("androidx.car.app.NAVIGATION_TEMPLATES")
        val hasAccessSurface = requestedPermissions.contains("androidx.car.app.ACCESS_SURFACE")

        val container = findViewById<LinearLayout>(R.id.diag_container)
        container.removeAllViews()

        val checks = listOf(
            Triple(
                "Android Auto Uygulaması",
                aaVersion?.let { "Kurulu (v$it)" } ?: "Telefonda bulunamadı",
                aaVersion != null
            ),
            Triple(
                "StarterCarAppService (exported)",
                if (serviceExported) "Aktif (exported=true)" else "Kapalı veya eksik",
                serviceExported
            ),
            Triple(
                "NAVIGATION_TEMPLATES izni",
                if (hasNavTemplates) "Tanımlı" else "Eksik",
                hasNavTemplates
            ),
            Triple(
                "ACCESS_SURFACE izni",
                if (hasAccessSurface) "Tanımlı" else "Eksik",
                hasAccessSurface
            ),
            Triple(
                "minCarApiLevel",
                "API 2 (Action.PAN + kaydırma/zoom hazır)",
                true
            ),
            Triple(
                "HostValidator Modu",
                if (BuildConfig.DEBUG) "ALLOW_ALL (Debug/DHU)" else "Google Allowlist (Release)",
                true
            )
        )

        checks.forEach { (title, detail, ok) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 10, 0, 10)
            }
            val dot = TextView(this).apply {
                text = if (ok) "●" else "▲"
                textSize = 14f
                setTextColor(
                    ContextCompat.getColor(
                        this@MainActivity,
                        if (ok) R.color.status_ok else R.color.status_warn
                    )
                )
                setPadding(0, 0, 14, 0)
            }
            val textColumn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }
            textColumn.addView(
                TextView(this).apply {
                    text = title
                    textSize = 14f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_primary))
                }
            )
            textColumn.addView(
                TextView(this).apply {
                    text = detail
                    textSize = 12f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_secondary))
                }
            )
            row.addView(dot)
            row.addView(textColumn)
            container.addView(row)
        }
    }

    private fun openAndroidAutoSettings() {
        val aaPackage = "com.google.android.projection.gearhead"
        val candidates = listOfNotNull(
            Intent("com.google.android.projection.gearhead.SETTINGS_ACTIVITY"),
            packageManager.getLaunchIntentForPackage(aaPackage),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$aaPackage")
            }
        )
        for (intent in candidates) {
            try {
                if (intent.resolveActivity(packageManager) != null) {
                    startActivity(intent)
                    return
                }
            } catch (_: Exception) {
                // Try next fallback intent.
            }
        }
        Toast.makeText(this, R.string.aa_missing_toast, Toast.LENGTH_SHORT).show()
    }
}
