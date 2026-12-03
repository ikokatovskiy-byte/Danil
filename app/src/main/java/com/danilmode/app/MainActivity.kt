package com.danilmode.app

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.media.AudioManager
import android.media.ToneGenerator
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.ScaleAnimation
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random

class MainActivity : Activity() {
    private val ink = Color.rgb(19, 22, 35)
    private val card = Color.rgb(29, 34, 51)
    private val muted = Color.rgb(164, 172, 192)
    private val lime = Color.rgb(198, 245, 112)
    private val violet = Color.rgb(166, 142, 255)
    private val excuses = listOf(
        "Я уже почти вышел. Осталось найти, куда.",
        "Будильник прозвенел, но я решил дать ему выговориться.",
        "Проверял, точно ли сегодня пара. Проверка затянулась.",
        "Вышел заранее, но по дороге встретил очень важный перекус.",
        "Мой план был идеальным. Не учёл существование кровати.",
        "Шёл быстро, но мыслили мы с расписанием в разных темпах."
    )

    private lateinit var scoreText: TextView
    private lateinit var meterFill: View
    private lateinit var excuseText: TextView
    private lateinit var homeScreen: View
    private var soundEnabled = false
    private var toneGenerator: ToneGenerator? = null
    private var score = 87

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ink
        window.navigationBarColor = ink

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(28))
            setBackgroundColor(ink)
        }

        val scroll = ScrollView(this).apply {
            clipToPadding = false
            addView(page)
        }

        page.addView(topBar())
        page.addView(titleBlock(), margins(bottom = 22))
        page.addView(legendCard(), margins(bottom = 14))
        page.addView(statsRow(), margins(bottom = 20))
        page.addView(quizCard(), margins(bottom = 14))
        page.addView(excuseCard(), margins(bottom = 14))

        val boostButton = actionButton("ПРОКАЧАТЬ ЛЕГЕНДАРНОСТЬ", lime, ink)
        boostButton.setOnClickListener {
            val boost = Random.nextInt(3, 10)
            score = (score + boost).coerceAtMost(100)
            updateScore()
            boostButton.text = if (score == 100) "ЛЕГЕНДА УЖЕ ЗДЕСЬ" else "ЕЩЁ +$boost К ХАРИЗМЕ"
        }
        page.addView(boostButton, margins(bottom = 10))

        val excuseButton = actionButton("НУЖНА УВАЖИТЕЛЬНАЯ ПРИЧИНА?", violet, ink)
        excuseButton.setOnClickListener {
            excuseText.text = excuses.random()
        }
        page.addView(excuseButton, margins(bottom = 18))
        page.addView(label("ДАННЫЕ НЕ ПРОВЕРЕНЫ. УЛЫБКА — ПРОВЕРЕНА.", muted, 10f))

        homeScreen = scroll
        setContentView(homeScreen)
    }

    private fun topBar(): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL

        addView(label("DK / LAB", lime, 13f, bold = true), LinearLayout.LayoutParams(0, dp(36), 1f))
        addView(label("ШУТОЧНАЯ ВЕРСИЯ 1.0", muted, 10f, bold = true).apply {
            gravity = Gravity.CENTER
            background = rounded(Color.rgb(38, 43, 61), 18)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        })
    }

    private fun titleBlock(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(label("ПРИЛОЖЕНИЕ ПРО", violet, 11f, bold = true), margins(bottom = 8))
        addView(label("Данил\nКолесов", Color.WHITE, 38f, bold = true).apply {
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            setLineSpacing(dp(-2).toFloat(), 1f)
        }, margins(bottom = 8))
        addView(label("У него своя параллельная вселенная.\nМы просто сделали к ней интерфейс.", muted, 14f))
    }

    private fun legendCard(): View {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        content.addView(label("УРОВЕНЬ ЛЕГЕНДАРНОСТИ", muted, 11f, bold = true), margins(bottom = 12))

        val scoreRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        scoreText = label("$score%", Color.WHITE, 48f, bold = true)
        scoreRow.addView(scoreText, LinearLayout.LayoutParams(0, dp(58), 1f))
        scoreRow.addView(label("😎", Color.WHITE, 34f))
        content.addView(scoreRow, margins(bottom = 10))
        content.addView(label("Выше, чем шанс услышать: «а что задали?»", muted, 12f), margins(bottom = 16))

        val track = LinearLayout(this).apply {
            background = rounded(Color.rgb(48, 54, 72), 10)
            clipToOutline = true
        }
        meterFill = View(this).apply {
            background = rounded(lime, 10)
        }
        track.addView(meterFill, LinearLayout.LayoutParams(0, dp(9)))
        content.addView(track, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(9)
        ))
        meterFill.post { updateScore() }

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(label("РАНГ: «СВОЙ ЧЕЛОВЕК»", lime, 10f, bold = true), LinearLayout.LayoutParams(0, dp(34), 1f))
            addView(label("НЕ НАУЧНО", muted, 10f))
        }
        content.addView(footer, margins(top = 8))
        return content.apply { background = rounded(card, 22) }
    }

    private fun statsRow(): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        addView(statCard("СКОРОСТЬ НА ПАРУ", "0.8×", "через минутку", lime), LinearLayout.LayoutParams(0, dp(112), 1f).apply {
            marginEnd = dp(7)
        })
        addView(statCard("УРОВЕНЬ ХАРИЗМЫ", "MAX-ish", "по версии друзей", violet), LinearLayout.LayoutParams(0, dp(112), 1f).apply {
            marginStart = dp(7)
        })
    }

    private fun statCard(title: String, value: String, note: String, accent: Int): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(13), dp(10), dp(12))
            background = rounded(card, 18)
            addView(label(title, muted, 9f, bold = true), margins(bottom = 7))
            addView(label(value, accent, 21f, bold = true), margins(bottom = 2))
            addView(label(note, muted, 10f))
        }

    private fun excuseCard(): View {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(18))
        }
        content.addView(label("🎙️  ОТДЕЛ ПО ОБЪЯСНЕНИЯМ", violet, 11f, bold = true), margins(bottom = 10))
        excuseText = label("«Я уже почти вышел. Осталось найти, куда.»", Color.WHITE, 16f, bold = true)
        content.addView(excuseText)
        return content.apply { background = rounded(Color.rgb(36, 31, 57), 20) }
    }

    private fun quizCard(): View {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(18))
            background = rounded(card, 20)
        }
        content.addView(label("МИНИ-ТЕСТ  ·  ПРОВЕРЬ СВОЮ ИНТУИЦИЮ", lime, 11f, bold = true), margins(bottom = 10))
        content.addView(label("Данил пишет: «Я уже выхожу». Где он?", Color.WHITE, 16f, bold = true), margins(bottom = 8))
        content.addView(label(
            "Неверный ответ покажет внезапный комичный экран. Звук отдельно включается ниже.",
            muted,
            12f
        ), margins(bottom = 12))

        val wrongAnswer = actionButton("УЖЕ СТОИТ У АУДИТОРИИ", Color.rgb(48, 54, 72), Color.WHITE)
        wrongAnswer.setOnClickListener { showScareScreen() }
        content.addView(wrongAnswer, margins(bottom = 8))

        val rightAnswer = actionButton("ИЩЕТ ВТОРОЙ НОСОК", Color.rgb(48, 54, 72), Color.WHITE)
        rightAnswer.setOnClickListener {
            Toast.makeText(this, "Верно! Носок найден, выход почти начался.", Toast.LENGTH_SHORT).show()
        }
        content.addView(rightAnswer, margins(bottom = 10))

        val soundToggle = CheckBox(this).apply {
            text = "Короткий тихий звук (по умолчанию выкл.)"
            setTextColor(Color.WHITE)
            textSize = 12f
            buttonTintList = ColorStateList.valueOf(violet)
            isChecked = false
            setOnCheckedChangeListener { _, checked -> soundEnabled = checked }
        }
        content.addView(soundToggle)
        content.addView(label("Включай только если тебе комфортно.", muted, 11f))
        return content
    }

    private fun showScareScreen() {
        val scareScreen = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(24, 4, 12))
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(28), dp(28), dp(28))
        }
        content.addView(label("👹", Color.WHITE, 104f), centeredMargins(bottom = 20))
        content.addView(label("ПОПАЛСЯ!", Color.rgb(255, 88, 104), 38f, bold = true), centeredMargins(bottom = 12))
        content.addView(label("Данил всё ещё «уже выходит».\nА ты только что выбрал неверный ответ.", Color.WHITE, 16f), centeredMargins(bottom = 28))

        val closeButton = actionButton("ЛАДНО, Я ПОНЯЛ", lime, ink)
        closeButton.setOnClickListener { setContentView(homeScreen) }
        content.addView(closeButton, centeredMargins())
        scareScreen.addView(content, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        setContentView(scareScreen)

        content.startAnimation(ScaleAnimation(
            0.65f, 1f, 0.65f, 1f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
            ScaleAnimation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 220
            interpolator = AccelerateDecelerateInterpolator()
        })

        if (soundEnabled) {
            toneGenerator?.release()
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 20).also {
                it.startTone(ToneGenerator.TONE_CDMA_ABBR_ALERT, 550)
            }
        }
    }

    private fun actionButton(text: String, backgroundColor: Int, textColor: Int): TextView =
        label(text, textColor, 12f, bold = true).apply {
            gravity = Gravity.CENTER
            minHeight = dp(54)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = rounded(backgroundColor, 16)
            isClickable = true
            isFocusable = true
        }

    private fun updateScore() {
        scoreText.text = "$score%"
        val track = meterFill.parent as? View ?: return
        val params = meterFill.layoutParams as LinearLayout.LayoutParams
        params.width = (track.width * score / 100f).toInt()
        meterFill.layoutParams = params
    }

    private fun label(
        text: String,
        color: Int,
        size: Float,
        bold: Boolean = false
    ): TextView = TextView(this).apply {
        this.text = text
        setTextColor(color)
        textSize = size
        if (bold) setTypeface(typeface, Typeface.BOLD)
        includeFontPadding = false
    }

    private fun rounded(color: Int, radiusDp: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }

    private fun margins(
        top: Int = 0,
        bottom: Int = 0
    ) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply {
        topMargin = dp(top)
        bottomMargin = dp(bottom)
    }

    private fun centeredMargins(
        top: Int = 0,
        bottom: Int = 0
    ) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply {
        this.topMargin = dp(top)
        this.bottomMargin = dp(bottom)
        gravity = Gravity.CENTER_HORIZONTAL
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        toneGenerator?.release()
        toneGenerator = null
        super.onDestroy()
    }
}
