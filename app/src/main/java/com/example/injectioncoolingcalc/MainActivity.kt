package com.example.injectioncoolingcalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.pow

data class PolymerMaterial(
    val name: String,
    val thermalDiffusivity: Double,
    val defaultMeltTemp: Double
)

val polymersList = listOf(
    PolymerMaterial("PP (پلی‌پروپیلن)", 0.096, 230.0),
    PolymerMaterial("PE-HD (پلی‌اتیلن سنگین)", 0.110, 220.0),
    PolymerMaterial("PE-LD (پلی‌اتیلن سبک)", 0.115, 200.0),
    PolymerMaterial("ABS (ای‌بی‌اس)", 0.105, 240.0),
    PolymerMaterial("PS (پلی‌استایرن)", 0.090, 210.0),
    PolymerMaterial("PC (پلی‌کربنات)", 0.108, 300.0),
    PolymerMaterial("PA6 (پلی‌آمید ۶ / نایلون)", 0.112, 260.0),
    PolymerMaterial("PA66 (پلی‌آمید ۶۶)", 0.115, 285.0),
    PolymerMaterial("POM (پلی‌استال / دلرین)", 0.118, 205.0),
    PolymerMaterial("PMMA (آکریلیک / پلکسی)", 0.102, 240.0),
    PolymerMaterial("PVC سخت", 0.085, 190.0)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = lightColorScheme(
                        primary = Color(0xFF1565C0),
                        secondary = Color(0xFF00897B)
                    )
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        CoolingTimeCalculatorScreen()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoolingTimeCalculatorScreen() {
    var selectedPolymer by remember { mutableStateOf(polymersList[0]) }
    var expandedDropdown by remember { mutableStateOf(false) }

    var thicknessInput by remember { mutableStateOf("2.5") }
    var meltTempInput by remember { mutableStateOf(selectedPolymer.defaultMeltTemp.toString()) }
    var moldTempInput by remember { mutableStateOf("40") }
    var ejectionTempInput by remember { mutableStateOf("85") }

    var resultText by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "محاسبه‌گر زمان خنک‌کاری قالب",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "تزریق پلاستیک (Injection Molding)",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        ExposedDropdownMenuBox(
            expanded = expandedDropdown,
            onExpandedChange = { expandedDropdown = !expandedDropdown },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedPolymer.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("جنس پلیمر") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedDropdown,
                onDismissRequest = { expandedDropdown = false }
            ) {
                polymersList.forEach { polymer ->
                    DropdownMenuItem(
                        text = {
                            Text("${polymer.name} (α = ${polymer.thermalDiffusivity})")
                        },
                        onClick = {
                            selectedPolymer = polymer
                            meltTempInput = polymer.defaultMeltTemp.toString()
                            expandedDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = thicknessInput,
            onValueChange = { thicknessInput = it },
            label = { Text("حداکثر ضخامت قطعه (mm)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = meltTempInput,
            onValueChange = { meltTempInput = it },
            label = { Text("دمای مذاب پلیمر (°C)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = moldTempInput,
            onValueChange = { moldTempInput = it },
            label = { Text("دمای قالب (°C)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = ejectionTempInput,
            onValueChange = { ejectionTempInput = it },
            label = { Text("دمای قطعه در زمان پران (°C)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                errorText = null
                resultText = null

                val h = thicknessInput.toDoubleOrNull()
                val tm = meltTempInput.toDoubleOrNull()
                val tw = moldTempInput.toDoubleOrNull()
                val te = ejectionTempInput.toDoubleOrNull()
                val alpha = selectedPolymer.thermalDiffusivity

                when {
                    h == null || tm == null || tw == null || te == null -> {
                        errorText = "لطفاً تمامی مقادیر عددی را به درستی وارد کنید."
                    }
                    h <= 0 -> {
                        errorText = "ضخامت قطعه باید بزرگتر از صفر باشد."
                    }
                    te <= tw -> {
                        errorText = "دمای پران باید بیشتر از دمای قالب باشد!"
                    }
                    tm <= te -> {
                        errorText = "دمای مذاب باید بیشتر از دمای پران باشد!"
                    }
                    else -> {
                        val ratio = (4.0 / PI) * ((tm - tw) / (te - tw))
                        if (ratio <= 1.0) {
                            errorText = "نسبت دماها برای محاسبه لگاریتم معتبر نیست."
                        } else {
                            val coolingTime = (h.pow(2) / (PI.pow(2) * alpha)) * ln(ratio)
                            resultText = String.format(Locale.US, "%.2f ثانیه", coolingTime)
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(text = "محاسبه زمان خنک‌کاری", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        errorText?.let { error ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = error,
                    color = Color(0xFFC62828),
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        resultText?.let { result ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "زمان تخمینی خنک‌کاری:",
                        fontSize = 16.sp,
                        color = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = result,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "ضریب نفوذ حرارتی (${selectedPolymer.name}): ${selectedPolymer.thermalDiffusivity} mm²/s",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}
