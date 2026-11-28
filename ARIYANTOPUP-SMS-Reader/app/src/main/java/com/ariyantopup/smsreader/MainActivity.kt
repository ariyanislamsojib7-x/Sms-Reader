package com.ariyantopup.smsreader

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF101B3D)
private val Blue = Color(0xFF1769E0)
private val Pale = Color(0xFFF2F6FF)

class MainActivity : ComponentActivity() {
    private val askSms = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        getSharedPreferences("payment_sms", MODE_PRIVATE).edit().putBoolean("capture_enabled", granted).apply()
        recreate()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("payment_sms", MODE_PRIVATE)
        setContent {
            var enabled by remember { mutableStateOf(prefs.getBoolean("capture_enabled", false)) }
            var refresh by remember { mutableIntStateOf(0) }
            val rows = remember(refresh) {
                val arr = JSONArray(prefs.getString("items", "[]"))
                (0 until arr.length()).map { arr.getJSONObject(arr.length() - 1 - it) }
            }
            MaterialTheme {
                Column(Modifier.fillMaxSize().background(Pale).padding(18.dp)) {
                    Text("ARIYANTOPUP", color = Blue, fontSize = 25.sp)
                    Text("SMS READER", color = Navy, fontSize = 14.sp)
                    Spacer(Modifier.height(18.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp)) {
                            Text("Payment SMS Detection", color = Color.White, fontSize = 18.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(if (enabled) "শুধু bKash / Nagad সম্পর্কিত নতুন SMS লোকালি সংরক্ষণ হচ্ছে" else "SMS detection বন্ধ আছে", color = Color.White)
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = {
                                if (!enabled) {
                                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED) {
                                        prefs.edit().putBoolean("capture_enabled", true).apply(); enabled = true
                                    } else askSms.launch(Manifest.permission.RECEIVE_SMS)
                                } else { prefs.edit().putBoolean("capture_enabled", false).apply(); enabled = false }
                            }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy)) {
                                Text(if (enabled) "পজ করুন" else "SMS Permission দিন ও চালু করুন")
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("Payment SMS History", color = Navy, fontSize = 19.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { refresh++ }) { Text("Refresh") }
                    }
                    if (rows.isEmpty()) Text("এখনো কোনো bKash/Nagad SMS ধরা পড়েনি।", color = Color.Gray)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(rows) { item -> SmsCard(item) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("গোপনীয়তা: SMS ফোনেই থাকে; কোনো সার্ভারে পাঠানো হয় না। SMS-এর তথ্য পেমেন্টের চূড়ান্ত প্রমাণ নয়।", color = Color.Gray, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable private fun SmsCard(item: JSONObject) {
    val method = item.optString("method")
    val stamp = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(item.optLong("time")))
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(method, color = Blue, fontSize = 17.sp, modifier = Modifier.weight(1f))
                Text(item.optString("status"), color = if (item.optString("status") == "Matched") Color(0xFF16834A) else Color(0xFFB36B00), fontSize = 12.sp)
            }
            Text("৳ ${item.optString("amount", "—")}", color = Navy, fontSize = 23.sp)
            Text("TrxID: ${item.optString("trxId").ifBlank { "শনাক্ত হয়নি" }}", color = Color.DarkGray)
            Text("From: ${item.optString("sender")}  •  $stamp", color = Color.Gray, fontSize = 11.sp)
            Text(item.optString("body"), color = Color.DarkGray, fontSize = 12.sp, maxLines = 4)
        }
    }
}
