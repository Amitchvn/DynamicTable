package com.example.myapplication

data class TableModel(
    val columns: List<Column>,
    val rows: MutableList<Row>
)

data class Column(
    val key: String,
    val label: String
)

data class Row(
    val brand: String,
    val values: MutableMap<String, String>
)