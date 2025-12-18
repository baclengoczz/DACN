package com.example.appwther;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    // 1. Khai báo các Views
    private TextView txtTemp, txtHumi, txtSoil, txtMode, txtPump;
    private Button btnAuto, btnManual, btnPumpOn, btnPumpOff, btnChart;


    private static final String ESP_IP = "http://192.168.1.7";

    // 3. Khai báo RequestQueue cho Volley
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Khởi tạo Volley Request Queue
        requestQueue = Volley.newRequestQueue(this);

        // 4. Ánh xạ các Views từ XML
        initViews();

        // 5. Thiết lập sự kiện nhấn nút
        setupButtonListeners();

        // 6. Tự động cập nhật dữ liệu khi khởi động
        fetchSensorData();
    }


    // PHẦN 1: KHỞI TẠO VÀ ÁNH XẠ


    private void initViews() {
        txtTemp = findViewById(R.id.txtTemp);
        txtHumi = findViewById(R.id.txtHumi);
        txtSoil = findViewById(R.id.txtSoil);
        txtMode = findViewById(R.id.txtMode);
        txtPump = findViewById(R.id.txtPump);

        btnAuto = findViewById(R.id.btnAuto);
        btnManual = findViewById(R.id.btnManual);
        btnPumpOn = findViewById(R.id.btnPumpOn);
        btnPumpOff = findViewById(R.id.btnPumpOff);
        btnChart = findViewById(R.id.btnChart);
    }

    private void setupButtonListeners() {
        // Nút chuyển chế độ
        btnAuto.setOnClickListener(v -> sendCommand("/mode/auto"));
        btnManual.setOnClickListener(v -> sendCommand("/mode/manual"));

        // Nút điều khiển bơm
        btnPumpOn.setOnClickListener(v -> sendCommand("/pump/on"));
        btnPumpOff.setOnClickListener(v -> sendCommand("/pump/off"));


        btnChart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ChartActivity.class);
            startActivity(intent);
        });
    }

    // =========================================================================
    // PHẦN 2: GIAO TIẾP VỚI ESP8266
    // =========================================================================

    /**
     * Gửi yêu cầu HTTP GET để điều khiển ESP8266 (ví dụ: /pump/on)
     * @param endpoint Ví dụ: "/mode/auto" hoặc "/pump/on"
     */
    private void sendCommand(String endpoint) {
        String url = ESP_IP + endpoint;

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    // Xử lý thành công
                    Toast.makeText(MainActivity.this, "Đã gửi: " + endpoint, Toast.LENGTH_SHORT).show();
                    // Cập nhật lại dữ liệu sau khi gửi lệnh
                    fetchSensorData();
                },
                error -> {
                    // Xử lý lỗi
                    Toast.makeText(MainActivity.this, "Lỗi kết nối: " + error.toString(), Toast.LENGTH_LONG).show();
                    error.printStackTrace();
                });

        requestQueue.add(stringRequest);
    }

    /**
     * Lấy dữ liệu cảm biến (JSON) từ ESP8266 (endpoint /data)
     */
    private void fetchSensorData() {
        String url = ESP_IP + "/data";

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            // Phân tích dữ liệu JSON và cập nhật UI
                            updateUI(response);
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(MainActivity.this, "Lỗi phân tích JSON", Toast.LENGTH_SHORT).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(MainActivity.this, "Lỗi lấy dữ liệu: " + error.toString(), Toast.LENGTH_LONG).show();
                // Đặt lại giá trị nếu lỗi
                resetUI();
            }
        });

        requestQueue.add(jsonObjectRequest);
    }

    // PHẦN 3: HIỂN THỊ DỮ LIỆU LÊN UI


    /**
     * Cập nhật các TextView dựa trên dữ liệu JSON từ ESP8266
     */
    private void updateUI(JSONObject data) throws JSONException {

        // 1. Lấy dữ liệu
        double temp = data.getDouble("temp");
        int humi = data.getInt("humi");
        int soil = data.getInt("soil");

        // SỬA ĐỔI: Lấy mode và pump dưới dạng Integer (0 hoặc 1)
        int modeInt = data.getInt("mode");
        int pumpInt = data.getInt("pump");

        // 2. Định dạng và cập nhật TextViews
        txtTemp.setText("🌡️ Nhiệt độ: " + String.format("%.1f", temp) + "°C");
        txtHumi.setText("💧 Độ ẩm: " + humi + "%");
        txtSoil.setText("🌱 Đất: " + soil);

        // Định dạng chế độ: 0 là MANUAL, khác 0 là AUTO
        String modeDisplay = (modeInt == 0) ? "THỦ CÔNG" : "TỰ ĐỘNG";
        txtMode.setText("⚙️ Chế độ: " + modeDisplay);

        // Định dạng trạng thái bơm: 0 là ĐANG TẮT, khác 0 là ĐANG BẬT
        String pumpDisplay = (pumpInt == 0) ? "ĐANG TẮT" : "ĐANG BẬT";
        txtPump.setText("🚰 Bơm: " + pumpDisplay);
    }

    private void resetUI() {
        txtTemp.setText("🌡️ Nhiệt độ: --");
        txtHumi.setText("💧 Độ ẩm: --");
        txtSoil.setText("🌱 Đất: --");
        txtMode.setText("⚙️ Chế độ: --");
        txtPump.setText("🚰 Bơm: --");
    }
}