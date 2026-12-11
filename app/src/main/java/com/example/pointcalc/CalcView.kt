package com.example.pointcalc

import android.content.Context
import android.graphics.Color
import android.text.InputType
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/** ตรรกะคำนวณ: แต้ม = 5% ของยอดที่จ่ายจริง (ปัดเศษทิ้ง), 1 แต้ม = 1 บาท */
object PointLogic {
    fun points(amount: Long): Long = amount * 5 / 100
}

/** หน้าจอคำนวณ ใช้ร่วมกันทั้งในแอพฯ และหน้าต่างลอย */
class CalcView(ctx: Context) : LinearLayout(ctx) {

    val header = TextView(ctx).apply {
        text = "คิดแต้ม 5%"
        textSize = 16f
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.parseColor("#1565C0"))
        setPadding(24, 20, 24, 20)
        gravity = Gravity.CENTER_VERTICAL
    }
    private val total = field(ctx, "ราคาสินค้ารวมทั้งบิล (บาท)")
    private val redeem = field(ctx, "ราคาสินค้าที่จะใช้แต้มแลก (บาท) - ไม่บังคับ")
    private val result = TextView(ctx).apply {
        textSize = 16f
        setTextColor(Color.parseColor("#212121"))
        setPadding(0, 16, 0, 0)
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(Color.WHITE)
        addView(header)
        val body = LinearLayout(ctx).apply {
            orientation = VERTICAL
            setPadding(32, 16, 32, 24)
            addView(total); addView(redeem); addView(result)
        }
        addView(body)
        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = update()
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        }
        total.addTextChangedListener(watcher)
        redeem.addTextChangedListener(watcher)
        update()
    }

    private fun field(ctx: Context, hintText: String) = EditText(ctx).apply {
        hint = hintText
        inputType = InputType.TYPE_CLASS_NUMBER
        textSize = 15f
        filters = arrayOf(android.text.InputFilter.LengthFilter(9))
    }

    private fun update() {
        val t = total.text.toString().toLongOrNull()
        val r = redeem.text.toString().toLongOrNull() ?: 0L
        if (t == null) { result.text = "กรอกราคาสินค้ารวมเพื่อคำนวณ"; return }

        val sb = StringBuilder()
        if (r == 0L) {
            sb.append("ยอดจ่าย: %,d บาท\n".format(t))
            sb.append("ได้แต้ม: %,d แต้ม".format(PointLogic.points(t)))
        } else if (r > t) {
            sb.append("⚠ ราคาสินค้าที่ใช้แต้มมากกว่ายอดรวม")
        } else {
            val bill1 = t - r
            sb.append("ใช้แต้มแลกสินค้า: %,d แต้ม\n".format(r))
            sb.append("บิลแรกที่ต้องจ่าย: %,d บาท\n".format(bill1))
            sb.append("แต้มที่ได้จากบิลแรก: %,d แต้ม".format(PointLogic.points(bill1)))
        }
        result.text = sb.toString()
    }
}
