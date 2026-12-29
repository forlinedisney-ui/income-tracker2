package com.example.incometracker

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class Income(val id: Long, val amount: Long, val createdAt: Long)

class IncomeDb(context: android.content.Context) :
    SQLiteOpenHelper(context, "income_tracker.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE incomes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount INTEGER NOT NULL CHECK(amount > 0),
                created_at INTEGER NOT NULL
            )
        """.trimIndent())
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun add(amount: Long) {
        writableDatabase.execSQL(
            "INSERT INTO incomes(amount, created_at) VALUES(?, ?)",
            arrayOf(amount, System.currentTimeMillis())
        )
    }
    fun update(id: Long, amount: Long) {
        writableDatabase.execSQL("UPDATE incomes SET amount=? WHERE id=?", arrayOf(amount, id))
    }
    fun delete(id: Long) {
        writableDatabase.delete("incomes", "id=?", arrayOf(id.toString()))
    }
    fun all(): List<Income> {
        val result = mutableListOf<Income>()
        readableDatabase.rawQuery(
            "SELECT id, amount, created_at FROM incomes ORDER BY created_at DESC, id DESC", null
        ).use { c ->
            while (c.moveToNext()) result.add(Income(c.getLong(0), c.getLong(1), c.getLong(2)))
        }
        return result
    }
}

class MainActivity : Activity() {
    private lateinit var db: IncomeDb
    private lateinit var amountInput: EditText
    private lateinit var summary: TextView
    private lateinit var list: LinearLayout
    private var selectedPeriod = 0 // 0 day, 1 week, 2 month
    private val green = Color.rgb(22, 131, 74)
    private val dark = Color.rgb(30, 41, 35)
    private val muted = Color.rgb(105, 117, 110)
    private val money = NumberFormat.getNumberInstance(Locale("th", "TH"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = IncomeDb(this)
        buildScreen()
        refresh()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(246, 249, 247))
            setPadding(dp(18), dp(18), dp(18), dp(12))
        }
        val title = TextView(this).apply {
            text = "💰  บันทึกรายได้"
            textSize = 25f
            setTextColor(dark)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(8), 0, dp(18))
        }
        root.addView(title)

        val inputCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(16))
            setBackgroundColor(Color.WHITE)
        }
        inputCard.addView(label("จำนวนเงิน (บาท)"))
        amountInput = EditText(this).apply {
            hint = "0"
            textSize = 28f
            inputType = InputType.TYPE_CLASS_NUMBER
            singleLine = true
            setTextColor(dark)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        inputCard.addView(amountInput, LinearLayout.LayoutParams(-1, dp(58)))
        val save = Button(this).apply {
            text = "＋  บันทึกรายได้"
            setTextColor(Color.WHITE)
            setBackgroundColor(green)
            setOnClickListener {
                val value = amountInput.text.toString().toLongOrNull()
                if (value == null || value <= 0) {
                    amountInput.error = "กรุณากรอกตัวเลขมากกว่า 0"
                } else {
                    db.add(value)
                    amountInput.text.clear()
                    refresh()
                    Toast.makeText(this@MainActivity, "บันทึกแล้ว", Toast.LENGTH_SHORT).show()
                }
            }
        }
        inputCard.addView(save, LinearLayout.LayoutParams(-1, dp(52)))
        root.addView(inputCard)

        root.addView(label("สรุปรายได้").apply { setPadding(0, dp(20), 0, dp(8)) })
        summary = TextView(this).apply {
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(green)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(Color.WHITE)
        }
        root.addView(summary, LinearLayout.LayoutParams(-1, -2))

        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(12), 0, dp(8))
        }
        listOf("รายวัน", "รายสัปดาห์", "รายเดือน").forEachIndexed { index, text ->
            val b = Button(this).apply {
                this.text = text
                textSize = 12f
                setOnClickListener { selectedPeriod = index; refresh() }
            }
            tabs.addView(b, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        root.addView(tabs)

        root.addView(label("ประวัติรายการ  ·  แตะ แก้ไข หรือ ลบ").apply {
            setPadding(0, dp(8), 0, dp(8))
        })
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun label(text: String) = TextView(this).apply {
        this.text = text
        textSize = 15f
        setTextColor(muted)
    }

    private fun startOfDay(time: Long): Long {
        val c = Calendar.getInstance().apply { timeInMillis = time }
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }
    private fun startOfWeek(time: Long): Long {
        val c = Calendar.getInstance().apply { timeInMillis = startOfDay(time) }
        val day = c.get(Calendar.DAY_OF_WEEK)
        val diff = (day + 5) % 7 // Monday start
        c.add(Calendar.DAY_OF_MONTH, -diff)
        return c.timeInMillis
    }
    private fun startOfMonth(time: Long): Long {
        val c = Calendar.getInstance().apply { timeInMillis = time }
        c.set(Calendar.DAY_OF_MONTH, 1)
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }
    private fun refresh() {
        val now = System.currentTimeMillis()
        val start = when (selectedPeriod) {
            0 -> startOfDay(now)
            1 -> startOfWeek(now)
            else -> startOfMonth(now)
        }
        val all = db.all()
        val filtered = all.filter { it.createdAt >= start && it.createdAt <= now }
        val total = filtered.sumOf { it.amount }
        val periodName = listOf("วันนี้", "สัปดาห์นี้", "เดือนนี้")[selectedPeriod]
        summary.text = "${money.format(total)} บาท\nรายได้$periodName"
        list.removeAllViews()
        if (all.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "ยังไม่มีรายการรายได้"
                textSize = 15f; setTextColor(muted); gravity = Gravity.CENTER
                setPadding(0, dp(28), 0, dp(28))
            })
            return
        }
        all.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.WHITE)
                setPadding(dp(14), dp(10), dp(14), dp(10))
            }
            val date = SimpleDateFormat("dd/MM/yyyy  HH:mm", Locale("th", "TH"))
                .format(Date(item.createdAt))
            val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            val info = TextView(this).apply {
                text = "${money.format(item.amount)} บาท\n$date"
                textSize = 16f; setTextColor(dark)
                setPadding(0, dp(4), 0, dp(4))
            }
            top.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            val edit = Button(this).apply {
                text = "แก้ไข"; textSize = 11f
                setOnClickListener { editItem(item) }
            }
            val delete = Button(this).apply {
                text = "ลบ"; textSize = 11f
                setTextColor(Color.rgb(180, 45, 45))
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("ยืนยันการลบ")
                        .setMessage("ต้องการลบรายการ ${money.format(item.amount)} บาท หรือไม่?")
                        .setNegativeButton("ยกเลิก", null)
                        .setPositiveButton("ลบ") { _, _ -> db.delete(item.id); refresh() }
                        .show()
                }
            }
            top.addView(edit); top.addView(delete)
            row.addView(top)
            list.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
        }
    }

    private fun editItem(item: Income) {
        val field = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(item.amount.toString())
            textSize = 22f
            selectAll()
        }
        AlertDialog.Builder(this)
            .setTitle("แก้ไขจำนวนเงิน")
            .setView(field)
            .setNegativeButton("ยกเลิก", null)
            .setPositiveButton("บันทึก") { _, _ ->
                val value = field.text.toString().toLongOrNull()
                if (value == null || value <= 0) {
                    Toast.makeText(this, "กรุณากรอกตัวเลขมากกว่า 0", Toast.LENGTH_SHORT).show()
                } else {
                    db.update(item.id, value)
                    refresh()
                }
            }
            .show()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}
