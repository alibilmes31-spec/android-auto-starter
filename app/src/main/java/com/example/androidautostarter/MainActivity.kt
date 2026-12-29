package com.example.androidautostarter

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.androidautostarter.car.CarDashboardView
import com.example.androidautostarter.car.StarterCarAppService
import com.example.androidautostarter.data.Focus3Repository
import com.example.androidautostarter.data.FocusCategory
import com.example.androidautostarter.data.InfoItem

class MainActivity : AppCompatActivity() {

    private lateinit var previewView: CarDashboardView
    private lateinit var chipContainer: LinearLayout
    private lateinit var cardsContainer: LinearLayout
    private lateinit var searchInput: EditText

    private var selectedCategory: FocusCategory? = null
    private var currentQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        previewView = findViewById(R.id.phone_car_preview)
        chipContainer = findViewById(R.id.chip_container)
        cardsContainer = findViewById(R.id.cards_container)
        searchInput = findViewById(R.id.edit_search)

        previewView.interactiveTouchEnabled = true

        findViewById<TextView>(R.id.txt_app_version).text =
            "Sürüm ${BuildConfig.VERSION_NAME} (${BuildConfig.BUILD_TYPE.uppercase()}) • Android Auto Destekli"

        findViewById<Button>(R.id.btn_prev_slide).setOnClickListener {
            previewView.previousSlide()
        }
        findViewById<Button>(R.id.btn_next_slide).setOnClickListener {
            previewView.nextSlide()
        }
        findViewById<Button>(R.id.btn_toggle_preview_theme).setOnClickListener {
            previewView.setNightMode(!previewView.isNightModeEnabled())
        }
        findViewById<Button>(R.id.btn_reset_preview).setOnClickListener {
            previewView.resetView()
        }
        findViewById<Button>(R.id.btn_open_aa_settings).setOnClickListener {
            openAndroidAutoSettings()
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s?.toString().orEmpty()
                renderCards()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        renderChips()
        renderCards()
        populateDiagnostics()
    }

    private fun renderChips() {
        chipContainer.removeAllViews()
        val entries: List<Pair<FocusCategory?, String>> = buildList {
            add(null to "Tümü")
            FocusCategory.entries.forEach { add(it to it.label) }
        }
        entries.forEach { (category, label) ->
            val active = category == selectedCategory
            val chip = TextView(this).apply {
                text = label
                textSize = 13f
                setTextColor(
                    ContextCompat.getColor(
                        this@MainActivity,
                        if (active) R.color.ui_text_primary else R.color.ui_text_secondary
                    )
                )
                setBackgroundResource(
                    if (active) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive
                )
                setPadding(dp(16), dp(9), dp(16), dp(9))
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = dp(8)
                }
                layoutParams = lp
                setOnClickListener {
                    selectedCategory = category
                    renderChips()
                    renderCards()
                }
            }
            chipContainer.addView(chip)
        }
    }

    private fun renderCards() {
        cardsContainer.removeAllViews()
        val items = Focus3Repository.search(currentQuery, selectedCategory)
        if (items.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Aramanızla eşleşen Focus 3 bilgisi bulunamadı."
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_secondary))
                setBackgroundResource(R.drawable.bg_card)
                setPadding(dp(18), dp(22), dp(18), dp(22))
            }
            cardsContainer.addView(empty)
            return
        }

        items.forEach { item ->
            cardsContainer.addView(buildInfoCard(item))
        }
    }

    private fun buildInfoCard(item: InfoItem): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_card)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(10)
            }
        }

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        headerRow.addView(
            TextView(this).apply {
                text = item.title
                textSize = 15f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_primary))
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply { marginEnd = dp(8) }
            }
        )
        headerRow.addView(
            TextView(this).apply {
                text = item.badge
                textSize = 10.5f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.brand_accent))
                setBackgroundResource(R.drawable.bg_chip_inactive)
                setPadding(dp(9), dp(4), dp(9), dp(4))
            }
        )
        card.addView(headerRow)

        card.addView(
            TextView(this).apply {
                text = item.summary
                textSize = 12.5f
                setLineSpacing(dp(2).toFloat(), 1f)
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_secondary))
                setPadding(0, dp(6), 0, dp(8))
            }
        )

        item.details.forEach { (key, value) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(4), 0, dp(4))
            }
            row.addView(
                TextView(this).apply {
                    text = key
                    textSize = 12f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_secondary))
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        0.42f
                    ).apply { marginEnd = dp(8) }
                }
            )
            row.addView(
                TextView(this).apply {
                    text = value
                    textSize = 12.5f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_primary))
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        0.58f
                    )
                }
            )
            card.addView(row)
        }

        if (!item.warning.isNullOrBlank()) {
            card.addView(
                TextView(this).apply {
                    text = "⚠  ${item.warning}"
                    textSize = 12f
                    setLineSpacing(dp(2).toFloat(), 1f)
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.status_warn))
                    setBackgroundResource(R.drawable.bg_warning_box)
                    setPadding(dp(12), dp(9), dp(12), dp(9))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = dp(8) }
                }
            )
        }

        return card
    }

    private fun populateDiagnostics() {
        val aaPackage = "com.google.android.projection.gearhead"
        val aaVersion = try {
            packageManager.getPackageInfo(aaPackage, 0).versionName ?: "kurulu"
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
            packageManager.getServiceInfo(
                ComponentName(this, StarterCarAppService::class.java),
                0
            ).exported
        } catch (_: Exception) {
            false
        }

        val requestedPermissions = try {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
                .requestedPermissions?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }

        val hasNavTemplates = requestedPermissions.contains("androidx.car.app.NAVIGATION_TEMPLATES")
        val hasAccessSurface = requestedPermissions.contains("androidx.car.app.ACCESS_SURFACE")

        val container = findViewById<LinearLayout>(R.id.diag_container)
        container.removeAllViews()

        val checks = listOf(
            Triple("Android Auto", aaVersion?.let { "Kurulu (v$it)" } ?: "Telefonda bulunamadı", aaVersion != null),
            Triple("CarAppService", if (serviceExported) "Aktif (exported=true)" else "Kapalı / eksik", serviceExported),
            Triple("NAVIGATION_TEMPLATES", if (hasNavTemplates) "Tanımlı" else "Eksik", hasNavTemplates),
            Triple("ACCESS_SURFACE", if (hasAccessSurface) "Tanımlı" else "Eksik", hasAccessSurface),
            Triple("minCarApiLevel", "API 2 (Action.PAN + kaydırma/zoom)", true),
            Triple("HostValidator", if (BuildConfig.DEBUG) "ALLOW_ALL (Debug/DHU)" else "Google Allowlist (Release)", true)
        )

        checks.forEach { (title, detail, ok) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(5), 0, dp(5))
            }
            row.addView(
                TextView(this).apply {
                    text = if (ok) "●" else "▲"
                    textSize = 13f
                    setTextColor(
                        ContextCompat.getColor(
                            this@MainActivity,
                            if (ok) R.color.status_ok else R.color.status_warn
                        )
                    )
                    setPadding(0, 0, dp(10), 0)
                }
            )
            val col = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }
            col.addView(
                TextView(this).apply {
                    text = title
                    textSize = 13f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_primary))
                }
            )
            col.addView(
                TextView(this).apply {
                    text = detail
                    textSize = 11.5f
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.ui_text_secondary))
                }
            )
            row.addView(col)
            container.addView(row)
        }
    }

    private fun openAndroidAutoSettings() {
        val aaPackage = "com.google.android.projection.gearhead"
        val candidates = listOf(
            Intent("com.google.android.projection.gearhead.SETTINGS_ACTIVITY"),
            packageManager.getLaunchIntentForPackage(aaPackage),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$aaPackage")
            }
        )
        for (intent in candidates) {
            if (intent == null) continue
            try {
                if (intent.resolveActivity(packageManager) != null) {
                    startActivity(intent)
                    return
                }
            } catch (_: Exception) {
                // Continue fallback chain
            }
        }
        Toast.makeText(this, R.string.aa_missing_toast, Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
