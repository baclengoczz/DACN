#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>
#include <DHT.h>
#include <Wire.h>
#include <LiquidCrystal_I2C.h>
#include <ArduinoJson.h> // Thư viện bắt buộc để gửi dữ liệu cho App

// ---------- Cấu hình WiFi ----------
const char* ssid = "TÊN_WIFI_CỦA_BẠN";
const char* password = "MẬT_KHẨU_WIFI";

ESP8266WebServer server(80);

// ---------- LCD I2C ----------
LiquidCrystal_I2C lcd(0x27, 16, 2);

// ---------- DHT11 ----------
#define DHTPIN 12   // D6
#define DHTTYPE DHT11
DHT dht(DHTPIN, DHTTYPE);

// ---------- Soil Sensor ----------
#define SOIL_PIN A0

// ---------- LED & Pump ----------
#define LED_AUTO 13     // D7
#define LED_MANUAL 14   // D5
#define LED_SOIL 0      // D3 (GPIO0) - Đây là chân điều khiển Bơm/LED mô phỏng

// ---------- Buttons ----------
#define MODE_BUTTON_PIN 16   // D0
#define MANUAL_BUTTON_PIN 3  // RX

bool manualMode = false;     // false = AUTO, true = MANUAL
bool soilLedState = false;   // Trạng thái Bơm

int lastModeButtonState = HIGH;
int lastManualButtonState = HIGH;

const int SOIL_LOW_THRESHOLD = 450;
const int SOIL_HIGH_THRESHOLD = 550;

// ================== CÁC HÀM XỬ LÝ GIAO TIẾP VỚI APP ANDROID ==================

// Gửi dữ liệu JSON khi App gọi /data
void handleData() {
  float h = dht.readHumidity();
  float t = dht.readTemperature();
  int soilValue = analogRead(SOIL_PIN);
  
  StaticJsonDocument<200> doc;
  doc["temp"] = isnan(t) ? 0 : t;
  doc["humi"] = isnan(h) ? 0 : (int)h;
  doc["soil"] = soilValue;
  doc["mode"] = manualMode ? 0 : 1; // Khớp logic App: 0 là MANUAL, 1 là AUTO
  doc["pump"] = soilLedState ? 1 : 0;

  String jsonResponse;
  serializeJson(doc, jsonResponse);
  server.send(200, "application/json", jsonResponse);
}

// Các lệnh điều khiển từ App
void handlePumpOn() {
  if (manualMode) soilLedState = true;
  server.send(200, "text/plain", "OK");
}

void handlePumpOff() {
  if (manualMode) soilLedState = false;
  server.send(200, "text/plain", "OK");
}

void handleModeAuto() {
  manualMode = false;
  server.send(200, "text/plain", "OK");
}

void handleModeManual() {
  manualMode = true;
  server.send(200, "text/plain", "OK");
}

// ============================================================================

void setup() {
  Serial.begin(115200);

  // Kết nối WiFi
  WiFi.begin(ssid, password);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  
  // Khởi tạo Server khớp với các lệnh sendCommand() trong Android
  server.on("/data", handleData);
  server.on("/pump/on", handlePumpOn);
  server.on("/pump/off", handlePumpOff);
  server.on("/mode/auto", handleModeAuto);
  server.on("/mode/manual", handleModeManual);
  server.begin();

  Wire.begin(D2, D1);      
  dht.begin();
  lcd.init();
  lcd.backlight();

  pinMode(LED_AUTO, OUTPUT);
  pinMode(LED_MANUAL, OUTPUT);
  pinMode(LED_SOIL, OUTPUT);

  pinMode(MODE_BUTTON_PIN, INPUT_PULLUP);
  pinMode(MANUAL_BUTTON_PIN, INPUT_PULLUP);

  lcd.setCursor(0, 0);
  lcd.print("IP: ");
  lcd.print(WiFi.localIP()); 
  delay(3000);
}

void loop() {
  server.handleClient(); // Lắng nghe lệnh từ App Android

  // ====== LOGIC NÚT BẤM VẬT LÝ  ======
  int modeButtonState = digitalRead(MODE_BUTTON_PIN);
  if (modeButtonState == LOW && lastModeButtonState == HIGH) {
    manualMode = !manualMode;
    delay(200);
  }
  lastModeButtonState = modeButtonState;

  float h = dht.readHumidity();
  float t = dht.readTemperature();
  int soilValue = analogRead(SOIL_PIN);

  // ====== XỬ LÝ CHẾ ĐỘ ======
  if (!manualMode) { // AUTO
    digitalWrite(LED_AUTO, HIGH);
    digitalWrite(LED_MANUAL, LOW);
    if (soilLedState) {
      if (soilValue > SOIL_HIGH_THRESHOLD) soilLedState = false;
    } else {
      if (soilValue < SOIL_LOW_THRESHOLD) soilLedState = true;
    }
  } else { // MANUAL
    digitalWrite(LED_AUTO, LOW);
    digitalWrite(LED_MANUAL, HIGH);
    int manualButtonState = digitalRead(MANUAL_BUTTON_PIN);
    if (manualButtonState == LOW && lastManualButtonState == HIGH) {
      soilLedState = !soilLedState;
      delay(200);
    }
    lastManualButtonState = manualButtonState;
  }
  
  digitalWrite(LED_SOIL, soilLedState ? HIGH : LOW);

  // ====== HIỂN THỊ LCD ======
  lcd.setCursor(0, 0);
  lcd.print("T:"); lcd.print(t, 1); lcd.print("C H:"); lcd.print((int)h); lcd.print("%  ");
  lcd.setCursor(0, 1);
  lcd.print(manualMode ? "Man " : "Auto ");
  lcd.print("Soil:"); lcd.print(soilLedState ? "ON " : "OFF");

  delay(100); 
}