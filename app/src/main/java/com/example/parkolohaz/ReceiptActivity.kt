package com.example.parkolohaz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.parkolohaz.ui.theme.ParkolohazTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReceiptActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val plate = intent.getStringExtra("PLATE") ?: ""
        val arrivalTime = intent.getLongExtra("ARRIVAL_TIME", 0L)
        val departureTime = intent.getLongExtra("DEPARTURE_TIME", 0L)
        val fee = intent.getIntExtra("FEE", 0)

        val dateFormat = SimpleDateFormat("yyyy.MM.dd. HH:mm", Locale.getDefault())
        val arrivalStr = dateFormat.format(Date(arrivalTime))
        val departureStr = dateFormat.format(Date(departureTime))

        val durationMillis = departureTime - arrivalTime
        val durationMinutes = durationMillis / (1000 * 60)
        val hours = durationMinutes / 60
        val minutes = durationMinutes % 60
        val durationStr = if (hours > 0) "$hours óra $minutes perc" else "$minutes perc"

        setContent {
            ParkolohazTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Fizetési Bizonylat",
                            style = MaterialTheme.typography.headlineLarge,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ReceiptRow("Rendszám:", plate)
                                ReceiptRow("Érkezés:", arrivalStr)
                                ReceiptRow("Távozás:", departureStr)
                                ReceiptRow("Parkolási idő:", durationStr)
                                HorizontalDivider()
                                ReceiptRow("Fizetendő összeg:", "$fee Ft", isBold = true)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { finish() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Vissza a parkolóhoz")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(label: String, value: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge
        )
        Text(
            text = value,
            style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge
        )
    }
}
