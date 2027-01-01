package com.example.calculator2

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        var text=""
        setContentView(R.layout.activity_main)



        val display=findViewById<TextView>(R.id.textViewDisplay)
        display.showSoftInputOnFocus=false

        fun press(value: String) {
            val at = display.selectionStart.coerceIn(0, text.length)
            text = text.substring(0, at) + value + text.substring(at)
            display.text = text
            (display as EditText).setSelection(at + 1)
        }

        val button1=findViewById<Button>(R.id.button1)
        button1.setOnClickListener { press("1")}

        val button2=findViewById<Button>(R.id.button2)
        button2.setOnClickListener { press("2") }

        val button3=findViewById<Button>(R.id.button3)
        button3.setOnClickListener { press("3") }

        val button4=findViewById<Button>(R.id.button4)
        button4.setOnClickListener { press("4") }

        val button5=findViewById<Button>(R.id.button5)
        button5.setOnClickListener { press("5") }

        val button6=findViewById<Button>(R.id.button6)
        button6.setOnClickListener { press("6") }

        val button7=findViewById<Button>(R.id.button7)
        button7.setOnClickListener { press("7") }

        val button8=findViewById<Button>(R.id.button8)
        button8.setOnClickListener { press("8") }

        val button9=findViewById<Button>(R.id.button9)
        button9.setOnClickListener { press("9") }

        val button0=findViewById<Button>(R.id.button0)
        button0.setOnClickListener { press("0") }

        val buttonDec=findViewById<Button>(R.id.buttonDecimal)
        buttonDec.setOnClickListener { press(".")
        }

        val buttonAllClear=findViewById<Button>(R.id.buttonAllClear)
        buttonAllClear.setOnClickListener {
            text=""
            display.text=text
        }

        val buttonClear=findViewById<Button>(R.id.buttonClear)
        buttonClear.setOnClickListener {
            val at = display.selectionStart.coerceIn(0, text.length)
            if (at > 0) {
                text = text.substring(0, at - 1) + text.substring(at)
                display.text = text
                (display as EditText).setSelection(at - 1)
            } else {
                display.text = text
            }
        }



        fun pressOperator(op: String) {
            val at = display.selectionStart.coerceIn(0, text.length)
            if (at == 0) return
            // cursor ke baad operator ho to hatao
            if (at < text.length && text[at] in "+-×÷") {
                text = text.substring(0, at) + text.substring(at + 1)
            }
            // cursor ke pehle operator ho to hatao
            if (text[at - 1] in "+-×÷") {
                text = text.substring(0, at - 1) + text.substring(at)
                display.text = text
                (display as EditText).setSelection(at - 1)
            }
            press(op)
        }

        fun toParts(sum: String): MutableList<String>{
            val parts=mutableListOf<String>()
            var number=""
            for (c in sum){
                if (c in "+-×÷" && number!=""){
                   parts.add(number)
                    parts.add(c.toString())
                    number=""
                }else{
                    number=number+c
                }
            }
            parts.add(number)
            return parts
        }

        fun solve(parts: MutableList<String>,ops: String)
        {
            var i=1
            while(i<parts.size){
                if(parts[i] in ops){
                    val a=parts[i-1].toDouble()
                    val b=parts[i+1].toDouble()
                    val answer=when(parts[i]){
                        "×" -> a * b
                        "÷" -> a / b
                        "+" -> a + b
                        else -> a - b
                    }
                    parts[i-1]=answer.toString()
                    parts.removeAt(i)
                    parts.removeAt(i)
                }else{
                    i=i+2
                }
            }
        }

        fun calculate(sum: String): String {
            val parts = toParts(sum)
            solve(parts, "×÷")
            solve(parts, "+-")
            return parts[0].toBigDecimal().toPlainString()
        }

        fun solveAll(question: String): String {
            var s = question
            // 2(3) ko 2×(3) banao
            for (n in "0123456789.)") s = s.replace("$n(", "$n×(")
            for (n in "0123456789.") s = s.replace(")$n", ")×$n")

            while (")" in s) {
                val close = s.indexOf(")")
                val open = s.lastIndexOf("(", close)
                val inside = calculate(s.substring(open + 1, close))
                s = s.substring(0, open) + inside + s.substring(close + 1)
            }
            val answer = calculate(s).toBigDecimal()
            return answer.round(java.math.MathContext(12)).stripTrailingZeros().toPlainString()
        }

        val buttonAdd=findViewById<Button>(R.id.buttonAdd)
        buttonAdd.setOnClickListener { pressOperator("+") }

        val buttonSubtract=findViewById<Button>(R.id.buttonSubtract)
        buttonSubtract.setOnClickListener { pressOperator("-") }

        val buttonMultiply=findViewById<Button>(R.id.buttonMultiply)
        buttonMultiply.setOnClickListener {
            pressOperator("×")
        }

        val buttonDivide=findViewById<Button>(R.id.buttonDivide)
        buttonDivide.setOnClickListener {
            pressOperator("÷")
        }

        val buttonBracket=findViewById<Button>(R.id.buttonBracket)
        buttonBracket.setOnClickListener { press("(") }


        val buttonBracket2=findViewById<Button>(R.id.buttonBracket2)
        buttonBracket2.setOnClickListener { press(")") }

        val buttonEquals=findViewById<Button>(R.id.buttonEqualsTo)
        buttonEquals.setOnClickListener {
            if (text != "") {
                try {
                    text = solveAll(text)
                    display.text = text
                    (display as EditText).setSelection(text.length)
                } catch (e: Exception) {
                    text = ""
                    display.text = "Error"
                }
            }

        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}