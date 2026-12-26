package pl.sewer.cwiczenia.ui.screens.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("178") }
    var weightText by remember { mutableStateOf("82") }
    var targetWeightText by remember { mutableStateOf("76") }
    var waistText by remember { mutableStateOf("92") }
    var targetWaistText by remember { mutableStateOf("86") }

    var pushupsText by remember { mutableStateOf("5") }
    var plankText by remember { mutableStateOf("20") }
    var squatsText by remember { mutableStateOf("18") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Witaj w FitDom",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary
        )
        LinearProgressIndicator(
            progress = { if (step == 0) 0.5f else 1f },
            modifier = Modifier.fillMaxWidth()
        )

        if (step == 0) {
            Text(
                text = "Krok 1/2 — Twój cel i pomiary startowe",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Przy niewielkiej oponce obwód talii często pokazuje postęp szybciej niż sama waga.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Imię (opcjonalnie)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it },
                label = { Text("Wzrost (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Waga dziś (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = targetWeightText,
                    onValueChange = { targetWeightText = it },
                    label = { Text("Waga cel (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = waistText,
                    onValueChange = { waistText = it },
                    label = { Text("Talia dziś (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = targetWaistText,
                    onValueChange = { targetWaistText = it },
                    label = { Text("Talia cel (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Ważne: ćwiczenia budują kondycję i siłę, ale redukcja tkanki tłuszczowej z brzucha wymaga też umiarkowanego deficytu kalorycznego. Bezpieczne tempo to ok. 0,3–0,5 kg tygodniowo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Button(
                onClick = { step = 1 },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Dalej — test sprawności", fontWeight = FontWeight.SemiBold)
            }
        } else {
            Text(
                text = "Krok 2/2 — Szybki test sprawności",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Wpisz orientacyjny wynik (możesz zrobić test później w zakładce Profil). Pomoże to mierzyć postępy od dnia 1.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = pushupsText,
                onValueChange = { pushupsText = it },
                label = { Text("Maks. pompek (mogą być na kolanach)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = plankText,
                onValueChange = { plankText = it },
                label = { Text("Deska — czas (sekundy)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = squatsText,
                onValueChange = { squatsText = it },
                label = { Text("Przysiady w 60 sekund") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { step = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Wróć")
                }
                Button(
                    onClick = {
                        viewModel.saveAndFinish(
                            name = name,
                            heightCm = heightText.toIntOrNull()?.coerceIn(120, 230) ?: 178,
                            currentWeightKg = weightText.replace(",", ".").toFloatOrNull() ?: 82f,
                            targetWeightKg = targetWeightText.replace(",", ".").toFloatOrNull() ?: 76f,
                            waistCm = waistText.replace(",", ".").toFloatOrNull(),
                            targetWaistCm = targetWaistText.replace(",", ".").toFloatOrNull() ?: 86f,
                            pushupsMax = pushupsText.toIntOrNull() ?: 0,
                            plankSec = plankText.toIntOrNull() ?: 0,
                            squats60s = squatsText.toIntOrNull() ?: 0,
                            onDone = onFinished
                        )
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Rozpocznij plan", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
