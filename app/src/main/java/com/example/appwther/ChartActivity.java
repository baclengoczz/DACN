package com.example.appwther;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;

public class ChartActivity extends AppCompatActivity {

    private LineChart lineChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chart);

        lineChart = findViewById(R.id.lineChart);

        // Gọi hàm để vẽ biểu đồ
        setupChart();
        loadMockData();
    }

    private void setupChart() {
        // Cấu hình chung cho biểu đồ
        Description desc = new Description();
        desc.setText("Dữ liệu cảm biến theo thời gian");
        lineChart.setDescription(desc);
        lineChart.setNoDataText("Không có dữ liệu để hiển thị.");
        lineChart.setTouchEnabled(true);
        lineChart.setDragEnabled(true);
        lineChart.setScaleEnabled(true);
        lineChart.setPinchZoom(true);
        lineChart.animateY(1000); // Hiệu ứng động khi load

        // Cấu hình trục X (Thời gian/Điểm dữ liệu)
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);

        // Đặt nhãn cho trục X (Ví dụ: 0h, 1h, 2h, ...)
        final String[] labels = new String[] {"0h", "1h", "2h", "3h", "4h", "5h"};
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f); // Chỉ hiển thị các giá trị nguyên
    }

    /**
     * Tải dữ liệu giả định và vẽ lên biểu đồ
     */
    private void loadMockData() {
        // Dữ liệu giả định cho Nhiệt độ
        List<Entry> tempEntries = new ArrayList<>();
        tempEntries.add(new Entry(0, 25f));
        tempEntries.add(new Entry(1, 28f));
        tempEntries.add(new Entry(2, 26f));
        tempEntries.add(new Entry(3, 29f));
        tempEntries.add(new Entry(4, 27f));
        tempEntries.add(new Entry(5, 30f));

        // Dữ liệu giả định cho Độ ẩm
        List<Entry> humiEntries = new ArrayList<>();
        humiEntries.add(new Entry(0, 60f));
        humiEntries.add(new Entry(1, 65f));
        humiEntries.add(new Entry(2, 62f));
        humiEntries.add(new Entry(3, 70f));
        humiEntries.add(new Entry(4, 75f));
        humiEntries.add(new Entry(5, 70f));

        // Dữ liệu giả định cho Độ ẩm Đất
        List<Entry> soilEntries = new ArrayList<>();
        soilEntries.add(new Entry(0, 800f));
        soilEntries.add(new Entry(1, 750f));
        soilEntries.add(new Entry(2, 700f));
        soilEntries.add(new Entry(3, 650f));
        soilEntries.add(new Entry(4, 600f));
        soilEntries.add(new Entry(5, 550f));

        // Tạo các DataSet (Đường vẽ)
        LineDataSet tempDataSet = createDataSet(tempEntries, "Nhiệt độ (°C)", Color.RED);
        LineDataSet humiDataSet = createDataSet(humiEntries, "Độ ẩm (%)", Color.BLUE);
        LineDataSet soilDataSet = createDataSet(soilEntries, "Độ ẩm Đất", Color.GREEN);

        // Tập hợp tất cả các đường vẽ vào LineData
        LineData data = new LineData(tempDataSet, humiDataSet, soilDataSet);

        // Đặt dữ liệu vào biểu đồ và làm mới
        lineChart.setData(data);
        lineChart.invalidate();
    }

    /**
     * Hàm tiện ích để cấu hình đường vẽ (DataSet)
     */
    private LineDataSet createDataSet(List<Entry> entries, String label, int color) {
        LineDataSet dataSet = new LineDataSet(entries, label);
        dataSet.setColor(color);
        dataSet.setCircleColor(color);
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(3f);
        dataSet.setDrawCircleHole(false);
        dataSet.setValueTextSize(9f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER); // Đường cong mượt mà
        return dataSet;
    }
}