package com.example.padm.utils

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.DatePicker
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import org.w3c.dom.Text
import java.text.SimpleDateFormat
import java.util.*

class DatePickerFragment : DialogFragment(), DatePickerDialog.OnDateSetListener {
    public lateinit var result: TextView
    val c = Calendar.getInstance()
    public var year = c.get(Calendar.YEAR)
    public var month = c.get(Calendar.MONTH)
    public var day = c.get(Calendar.DAY_OF_MONTH)
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return DatePickerDialog(requireActivity(), this, year, month, day)
    }

    override fun onDateSet(view: DatePicker, year: Int, month: Int, day: Int) {
        result.text = year.toString() + "-" + (month + 1).toString() + "-" + day.toString()
    }
}