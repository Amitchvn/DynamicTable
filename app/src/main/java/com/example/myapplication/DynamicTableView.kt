package com.example.myapplication

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.google.gson.Gson

class DynamicTableView(context: Context) : LinearLayout(context) {

    private val mainContainer = LinearLayout(context)
    private var tableModel: TableModel? = null
    private val BRAND_WEIGHT = 2.2f
    private val VALUE_WEIGHT = 1f
    private val borderColor = Color.parseColor("#BDBDBD")
    private val headerBgColor = Color.parseColor("#1976D2")
    private val cellBgColor = Color.WHITE

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        )
    }

    fun setTableData(model: TableModel) {
        tableModel = model
        renderTable1()
    }

    fun getUpdatedData(): TableModel? {
        return tableModel
    }

    private fun renderTable() {
        mainContainer.removeAllViews()

        tableModel?.let { model ->

            // HEADER ROW
            val headerRow = createRow()
            headerRow.addView(createHeaderText("Vehicle Brand"))

            model.columns.forEach {
                headerRow.addView(createHeaderText(it.label))
            }

            mainContainer.addView(headerRow)

            // DATA ROWS
            model.rows.forEachIndexed { rowIndex, row ->

                val dataRow = createRow()
                dataRow.addView(createCellText(row.brand))

                model.columns.forEach { column ->

                    val editText = createEditText(
                        rowIndex = rowIndex,
                        columnKey = column.key,
                        value = (row.values[column.key] ?: 0).toString()
                    )
                    editText.addTextChangedListener(object : TextWatcher {
                        override fun afterTextChanged(s: Editable?) {
                            //val value: Int = s.toString().toIntOrNull() ?: 0
                            //row.values[column.key] = value
                            val value = s?.toString() ?: ""
                            // ✅ Now matches MutableMap<String, String>
                            row.values[column.key] = value
                        }

                        override fun beforeTextChanged(
                            s: CharSequence?,
                            start: Int,
                            count: Int,
                            after: Int,
                        ) {
                        }

                        override fun onTextChanged(
                            s: CharSequence?,
                            start: Int,
                            before: Int,
                            count: Int,
                        ) {
                        }
                    })

                    dataRow.addView(editText)
                }

                mainContainer.addView(dataRow)
            }
        }
    }


    private fun renderTable1() {
        removeAllViews()

        tableModel?.let { model ->

            setBackgroundColor(Color.parseColor("#E0E0E0"))

            // HEADER ROW
            val headerRow = createRow()

            headerRow.addView(createHeaderCell("Vehicle Brand", true))

            model.columns.forEach {
                headerRow.addView(createHeaderCell(it.label, false))
            }

            addView(headerRow)

            // EXACTLY 2 ROWS
            model.rows.forEachIndexed { rowIndex, row ->

                val dataRow = createRow()

                dataRow.addView(createBrandCell(row.brand))

                model.columns.forEach { column ->

                    val editText = createValueCell(
                        rowIndex,
                        column.key,
                        row.values[column.key] ?: ""
                    )

                    dataRow.addView(editText)
                }

                addView(dataRow)
            }
        }
    }

    private fun createRow(): LinearLayout {
        return LinearLayout(context).apply {
            orientation = HORIZONTAL
            layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT,   // 🔥 This is key
                LayoutParams.WRAP_CONTENT
            )
        }
    }

    private fun createHeaderCell(text: String, isBrand: Boolean): TextView {
        return TextView(context).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(16, 24, 16, 24)
            background = createBorderDrawable(Color.parseColor("#1565C0"))

            layoutParams = LinearLayout.LayoutParams(
                0,
                LayoutParams.WRAP_CONTENT,
                if (isBrand) BRAND_WEIGHT else VALUE_WEIGHT
            )
        }
    }

    private fun createBrandCell(text: String): TextView {
        return TextView(context).apply {
            this.text = text
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 24, 16, 24)
            background = createBorderDrawable(Color.WHITE)

            layoutParams = LinearLayout.LayoutParams(
                0,
                LayoutParams.WRAP_CONTENT,
                BRAND_WEIGHT
            )
        }
    }

    private fun createValueCell(
        rowIndex: Int,
        columnKey: String,
        value: String
    ): EditText {

        return EditText(context).apply {

            setText(value)
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            inputType = InputType.TYPE_CLASS_NUMBER
            setPadding(16, 24, 16, 24)
            background = createBorderDrawable(Color.WHITE)

            layoutParams = LinearLayout.LayoutParams(
                0,
                LayoutParams.WRAP_CONTENT,
                VALUE_WEIGHT
            )

            addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(s: Editable?) {
                    tableModel?.rows
                        ?.get(rowIndex)
                        ?.values
                        ?.set(columnKey, s?.toString() ?: "")
                }
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })
        }
    }


    // ---------- HEADER ----------
    private fun createHeaderText(text: String): TextView {
        return TextView(context).apply {
            this.text = text
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
            background = createBorderDrawable(headerBgColor)
            layoutParams = LinearLayout.LayoutParams(300, WRAP_CONTENT)
        }
    }

    // ---------- NORMAL CELL ----------
    private fun createCellText(text: String): TextView {
        return TextView(context).apply {
            this.text = text
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 20, 20, 20)
            background = createBorderDrawable(cellBgColor)

            layoutParams = LinearLayout.LayoutParams(
                0,                      // VERY IMPORTANT
                LayoutParams.WRAP_CONTENT,
                1f                      // Same weight as header
            )
        }
    }

    // ---------- EDIT TEXT CELL ----------
    private fun createEditText(
        rowIndex: Int,
        columnKey: String,
        value: String,
    ): EditText {

        return EditText(context).apply {

            setText(value)
            gravity = Gravity.CENTER
            inputType = InputType.TYPE_CLASS_NUMBER
            background = createBorderDrawable(cellBgColor)
            layoutParams = LinearLayout.LayoutParams(300, WRAP_CONTENT)

            addTextChangedListener(object : TextWatcher {

                override fun afterTextChanged(s: Editable?) {

                    val updatedValue = s?.toString() ?: ""

                    // 🔥 UPDATE JSON RUNTIME
                    tableModel?.rows?.get(rowIndex)
                        ?.values?.set(columnKey, updatedValue)

                    // Optional: Print updated JSON
                    Log.d(
                        "UpdatedJSON",
                        Gson().toJson(tableModel)
                    )
                }

                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?, start: Int, before: Int, count: Int,
                ) {
                }
            })
        }
    }

    // ---------- BORDER DRAWABLE ----------
    private fun createBorderDrawable(bgColor: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(bgColor)
            setStroke(1, borderColor)
        }
    }

}
