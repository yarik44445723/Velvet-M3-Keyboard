package com.velvet.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("velvet_m3_prefs", Context.MODE_PRIVATE)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0A0C10"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(36))
        }

        root.addView(TextView(this).apply {
            text = "Velvet M3 Keyboard"
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "Настройка Material You, Т9, смайликов, анимаций и ИИ"
            textSize = 14f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, dp(4), 0, dp(16))
        })

        root.addView(createM3Button("1. Включить Velvet M3 в настройках", "#38BDF8", "#001E2B") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(createM3Button("2. Выбрать клавиатуру основной", "#1E293B", "#F8FAFC") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })

        val testInput = EditText(this).apply {
            hint = "Нажмите сюда, чтобы сразу проверить клавиатуру..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 14f
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#141821"))
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), Color.parseColor("#38BDF8"))
            }
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
        }
        root.addView(testInput)

        root.addView(createSectionHeader("Удобство и функции"))
        root.addView(createSwitchCard(
            "Верхний ряд цифр (1–0)",
            "Постоянные цифры над буквами",
            prefs.getBoolean("show_numbers", true)
        ) { isChecked ->
            prefs.edit().putBoolean("show_numbers", isChecked).apply()
        })

        root.addView(createSwitchCard(
            "Умный Т9 и автодополнение",
            "Панель подсказок слов над клавиатурой",
            prefs.getBoolean("enable_t9", true)
        ) { isChecked ->
            prefs.edit().putBoolean("enable_t9", isChecked).apply()
        })

        root.addView(createSectionHeader("Темы клавиатуры (8 стилей)"))
        val themes = listOf(
            Triple("AMOLED Чёрная", "#000000", "#141416"),
            Triple("Material Графит", "#111318", "#1E222B"),
            Triple("Белая Material You", "#F1F5F9", "#FFFFFF"),
            Triple("Киберпанк Ночь", "#090A1A", "#16193B"),
            Triple("Тёмный Изумруд", "#061410", "#0F2922"),
            Triple("Глубокий Бордо", "#17080C", "#2B1118"),
            Triple("Ночной Сапфир", "#070E1C", "#11203B"),
            Triple("Тёплый Шоколад", "#140E0A", "#261B14")
        )
        themes.forEach { (name, bgHex, keyHex) ->
            root.addView(createOptionCard(name, "Фон: $bgHex • Клавиши: $keyHex") {
                prefs.edit()
                    .putString("bg_color", bgHex)
                    .putString("key_color", keyHex)
                    .putBoolean("is_light", bgHex == "#F1F5F9")
                    .apply()
                Toast.makeText(this, "Тема «$name» выбрана", Toast.LENGTH_SHORT).show()
            })
        }

        root.addView(createSectionHeader("Цвет акцента и подсветки (Радуга)"))
        val palette = listOf(
            "Чёрный" to "#18181B",
            "Белый" to "#F8FAFC",
            "Красный" to "#EF4444",
            "Оранжевый" to "#F97316",
            "Жёлтый" to "#EAB308",
            "Зелёный" to "#22C55E",
            "Бирюзовый" to "#14B8A6",
            "Голубой" to "#38BDF8",
            "Синий" to "#3B82F6",
            "Фиолетовый" to "#A855F7",
            "Розовый" to "#EC4899"
        )
        val colorScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val colorStrip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(6), 0, dp(6))
        }
        palette.forEach { (colorName, hex) ->
            val chip = TextView(this).apply {
                text = colorName
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(if (hex == "#F8FAFC" || hex == "#EAB308") Color.BLACK else Color.WHITE)
                background = GradientDrawable().apply {
                    setColor(Color.parseColor(hex))
                    cornerRadius = dp(20).toFloat()
                    setStroke(dp(1), Color.parseColor("#55FFFFFF"))
                }
                setPadding(dp(16), dp(12), dp(16), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(8) }
                setOnClickListener {
                    prefs.edit().putString("accent_color", hex).apply()
                    Toast.makeText(this@MainActivity, "Акцент: $colorName", Toast.LENGTH_SHORT).show()
                }
            }
            colorStrip.addView(chip)
        }
        colorScroll.addView(colorStrip)
        root.addView(colorScroll)

        root.addView(createSectionHeader("Анимация нажатия и появления"))
        val animations = listOf(
            "Пружина (отскок клавиши)" to 1,
            "Неоновая вспышка при нажатии" to 2,
            "Плавное появление клавиатуры" to 3,
            "Без анимации (максимальная скорость)" to 0
        )
        animations.forEach { (animName, animId) ->
            root.addView(createOptionCard(animName, "Режим анимации #$animId") {
                prefs.edit().putInt("anim_mode", animId).apply()
                Toast.makeText(this, "Анимация: $animName", Toast.LENGTH_SHORT).show()
            })
        }

        root.addView(createSectionHeader("Форма и размер клавиш"))
        val shapes = listOf(
            "Скруглённые капсулы (Material 3)" to 16,
            "Мягкие квадраты" to 8,
            "Овальные кнопки" to 24,
            "Строгие прямоугольники" to 2
        )
        shapes.forEach { (shapeName, radius) ->
            root.addView(createOptionCard(shapeName, "Скругление: ${radius}dp") {
                prefs.edit().putInt("key_radius", radius).apply()
                Toast.makeText(this, "Форма: $shapeName", Toast.LENGTH_SHORT).show()
            })
        }

        root.addView(createSectionHeader("Звук печати клавиш"))
        val sounds = listOf(
            "Без звука" to 0,
            "Стандартный клик системы" to 1,
            "Механическая клавиатура" to 2,
            "Печатная машинка" to 3,
            "Мягкий пузырёк" to 4
        )
        sounds.forEach { (soundName, mode) ->
            root.addView(createOptionCard(soundName, "Звуковой профиль #$mode") {
                prefs.edit().putInt("sound_mode", mode).apply()
                Toast.makeText(this, "Звук: $soundName", Toast.LENGTH_SHORT).show()
            })
        }

        root.addView(createSectionHeader("Встроенный ИИ-помощник"))
        val apiInput = EditText(this).apply {
            hint = "API-ключ (OpenAI / OpenRouter) или оставьте пустым"
            setText(prefs.getString("ai_key", ""))
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 14f
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#141821"))
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), Color.parseColor("#334155"))
            }
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        root.addView(apiInput)
        root.addView(createM3Button("Сохранить настройки ИИ", "#A855F7", "#FFFFFF") {
            prefs.edit().putString("ai_key", apiInput.text.toString().trim()).apply()
            Toast.makeText(this, "Настройки ИИ сохранены", Toast.LENGTH_SHORT).show()
        })

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun dp(v: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics
    ).toInt()

    private fun createSectionHeader(textStr: String): TextView = TextView(this).apply {
        text = textStr
        textSize = 16f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.parseColor("#38BDF8"))
        setPadding(0, dp(22), 0, dp(8))
    }

    private fun createM3Button(label: String, bgHex: String, textHex: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
