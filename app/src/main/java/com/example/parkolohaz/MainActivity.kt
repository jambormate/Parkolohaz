package com.example.parkolohaz

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.parkolohaz.ui.theme.ParkolohazTheme
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParkolohazTheme {
                ParkingScreen()
            }
        }
    }
}

@Composable
fun ParkingScreen() {
    val context = LocalContext.current
    val db = remember { CarDatabaseHelper(context.applicationContext) }

    var activeCars by remember { mutableStateOf(db.getActiveCars()) }
    var historyCars by remember { mutableStateOf(db.getHistoryCars()) }

    var plateInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var currentView by remember { mutableStateOf("active") } // "active", "history", "settings"

    val prefs = remember {
        context.getSharedPreferences("parking_prefs", Context.MODE_PRIVATE)
    }
    var hourlyRateStr by remember {
        mutableStateOf(prefs.getInt("hourly_rate", 600).toString())
    }
    var settingsMessage by remember { mutableStateOf<String?>(null) }

    fun refreshData() {
        activeCars = db.getActiveCars()
        historyCars = db.getHistoryCars()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Parkolóház",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        HorizontalDivider(
            modifier = Modifier.padding(bottom = 16.dp),
            thickness = DividerDefaults.Thickness,
            color = DividerDefaults.color
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { currentView = "active"; refreshData() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentView == "active") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Aktív")
            }
            Button(
                onClick = { currentView = "history"; refreshData() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentView == "history") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Előzmények")
            }
            Button(
                onClick = { currentView = "settings" },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentView == "settings") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Beállítások")
            }
        }

        when (currentView) {
            "active" -> {
                Text(
                    text = "Jelenleg parkoló autók száma: ${activeCars.size}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Új autó beléptetése",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = plateInput,
                            onValueChange = {
                                plateInput = it
                                errorMessage = null
                            },
                            label = { Text("Autó rendszáma") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val trimmedPlate = plateInput.trim().uppercase()
                                if (trimmedPlate.isEmpty()) {
                                    errorMessage = "A rendszám nem lehet üres!"
                                } else if (db.isCarParked(trimmedPlate)) {
                                    errorMessage = "Ilyen rendszámmal már parkol autó!"
                                } else {
                                    db.addCar(trimmedPlate, System.currentTimeMillis())
                                    plateInput = ""
                                    errorMessage = null
                                    refreshData()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Behajtás")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Parkoló autók listája",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (activeCars.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Nincs jelenleg parkoló autó.")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(activeCars) { car ->
                            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                            val arrivalStr = timeFormat.format(Date(car.arrivalTime))

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = car.plate,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            text = "Érkezés: $arrivalStr",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            val departureTime = System.currentTimeMillis()
                                            val durationMillis = departureTime - car.arrivalTime
                                            val durationMinutes = durationMillis / (1000 * 60)
                                            val hours = ceil(durationMinutes / 60.0).toInt().coerceAtLeast(1)
                                            val hourlyRate = prefs.getInt("hourly_rate", 600)
                                            val fee = hours * hourlyRate

                                            db.departCar(car.id, departureTime, fee)
                                            refreshData()

                                            val intent = Intent(context, ReceiptActivity::class.java).apply {
                                                putExtra("PLATE", car.plate)
                                                putExtra("ARRIVAL_TIME", car.arrivalTime)
                                                putExtra("DEPARTURE_TIME", departureTime)
                                                putExtra("FEE", fee)
                                            }
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    ) {
                                        Text("Távozás")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "history" -> {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "Előzmények (Távozott autók)",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (historyCars.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Nincsenek még előzmények.")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(historyCars) { car ->
                                val dateFormat = SimpleDateFormat("yyyy.MM.dd. HH:mm", Locale.getDefault())
                                val arrivalStr = dateFormat.format(Date(car.arrivalTime))
                                val departureStr = car.departureTime?.let { dateFormat.format(Date(it)) } ?: ""

                                Card(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = car.plate,
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "${car.fee ?: 0} Ft",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "Érkezés: $arrivalStr",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "Távozás: $departureStr",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            "settings" -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Parkolási díj beállítása",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = hourlyRateStr,
                        onValueChange = {
                            hourlyRateStr = it
                            settingsMessage = null
                        },
                        label = { Text("Óradíj (Ft/óra)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (settingsMessage != null) {
                        Text(
                            text = settingsMessage!!,
                            color = if (settingsMessage!!.contains("Siker")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Button(
                        onClick = {
                            val rate = hourlyRateStr.toIntOrNull()
                            if (rate == null || rate <= 0) {
                                settingsMessage = "Kérjük, adjon meg egy pozitív egész számot!"
                            } else {
                                prefs.edit().putInt("hourly_rate", rate).apply()
                                settingsMessage = "Sikeres mentés! Az új óradíj: $rate Ft/óra"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mentés")
                    }
                }
            }
        }
    }
}