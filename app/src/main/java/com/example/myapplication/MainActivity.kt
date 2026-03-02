package com.example.myapplication

import android.app.Activity
import android.os.Bundle
import com.google.gson.Gson

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tableView = DynamicTableView(this)
        val jsonString="{ \"columns\": [ { \"key\": \"mhcv\", \"label\": \"M/HCV\" }, { \"key\": \"lcv\", \"label\": \"LCV\" } ], \"rows\": [ { \"brand\": \"Tata\", \"values\": { \"mhcv\": 0, \"lcv\": 0 } }, { \"brand\": \"Ashok Leyland\", \"values\": { \"mhcv\": 0, \"lcv\": 0 } },{ \"brand\": \"Suzuki\", \"values\": { \"mhcv\": 0, \"lcv\": 0 } } ] }"

        val model = Gson().fromJson(jsonString, TableModel::class.java)

        tableView.setTableData(model)

        setContentView(tableView)


    }
}