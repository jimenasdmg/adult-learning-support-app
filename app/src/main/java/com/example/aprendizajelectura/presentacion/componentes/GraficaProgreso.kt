package com.example.aprendizajelectura.presentacion.componentes

import android.graphics.Color
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun GraficaProgreso(
    basico:Int,
    medio:Int,
    avanzado:Int
){

    AndroidView(

        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),

        factory = { context ->

            val chart = BarChart(context)

            chart.description.isEnabled = false
            chart.axisRight.isEnabled = false
            chart.setDrawGridBackground(false)
            chart.setDrawBarShadow(false)

            chart.legend.isEnabled = false

            chart.axisLeft.setDrawGridLines(false)

            val xAxis = chart.xAxis
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            xAxis.setDrawGridLines(false)
            xAxis.textSize = 12f

            chart

        },

        update = { chart ->

            val entries = listOf(

                BarEntry(0f, basico.toFloat()),
                BarEntry(1f, medio.toFloat()),
                BarEntry(2f, avanzado.toFloat())

            )

            val dataSet = BarDataSet(entries, "Progreso")

            dataSet.colors = listOf(
                Color.parseColor("#6C63FF"),
                Color.parseColor("#00BFA6"),
                Color.parseColor("#FF7A59")
            )

            dataSet.valueTextSize = 14f
            dataSet.valueTextColor = Color.DKGRAY

            val barData = BarData(dataSet)

            barData.barWidth = 0.5f

            chart.data = barData

            val labels = listOf(
                "Básico",
                "Medio",
                "Avanzado"
            )

            chart.xAxis.valueFormatter =
                IndexAxisValueFormatter(labels)

            chart.animateY(1000)

            chart.invalidate()

        }

    )

}