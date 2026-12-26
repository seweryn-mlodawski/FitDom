package pl.sewer.cwiczenia.ui.screens.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val ttsStatus by viewModel.ttsStatus.collectAsStateWithLifecycle()

    var showEditGoals by remember { mutableStateOf(false) }
    var showFitnessTest by remember { mutableStateOf(false) }
    var pendingHour by remember { mutableIntStateOf(profile.reminderHour) }
    var pendingMinute by remember { mutableIntStateOf(profile.reminderMinute) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setReminder(true, pendingHour, pendingMinute)
        } else {
            viewModel.setReminder(false, pendingHour, pendingMinute)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Profil i ustawienia", style = MaterialTheme.typography.headlineMedium)

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (profile.name.isBlank()) "Twój cel" else "Cześć, ${profile.name}!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = String.format(
                        Locale.forLanguageTag("pl"),
                        "Wzrost: %d cm • Waga docelowa: %.1f kg • Talia: %.1f cm",
                        profile.heightCm,
                        profile.targetWeightKg,
                        profile.targetWaistCm
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { showEditGoals = true }) {
                        Text("Edytuj cel")
                    }
                    Button(onClick = { showFitnessTest = true }) {
                        Text("Nowy test sprawności")
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Trening i dźwięk", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Lektor głosowy (TTS)", fontWeight = FontWeight.Medium)
                        Text(
                            text = ttsStatus.fallbackMessage
                                ?: if (ttsStatus.polishAvailable) "Język polski (pl-PL) gotowy" else "Sprawdzanie syntezatora...",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.ttsEnabled,
                        onCheckedChange = viewModel::setTtsEnabled
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Sygnał dźwiękowy", fontWeight = FontWeight.Medium)
                        Text(
                            "Krótki sygnał przy zmianie ćwiczenia i końcu przerwy",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.soundBeepEnabled,
                        onCheckedChange = viewModel::setBeepEnabled
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Przypomnienia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Codzienne powiadomienie", fontWeight = FontWeight.Medium)
                        Text(
                            String.format(
                                Locale.forLanguageTag("pl"),
                                "Godzina: %02d:%02d",
                                profile.reminderHour,
                                profile.reminderMinute
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.reminderEnabled,
                        onCheckedChange = { enable ->
                            pendingHour = profile.reminderHour
                            pendingMinute = profile.reminderMinute
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.setReminder(enable, profile.reminderHour, profile.reminderMinute)
                            }
                        }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7 to 30, 12 to 0, 18 to 0, 20 to 0).forEach { (h, m) ->
                        OutlinedButton(
                            onClick = {
                                pendingHour = h
                                pendingMinute = m
                                if (profile.reminderEnabled) {
                                    viewModel.setReminder(true, h, m)
                                } else {
                                    viewModel.setReminder(false, h, m)
                                }
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(String.format("%02d:%02d", h, m), maxLines = 1)
                        }
                    }
                }
                Text(
                    text = "Wskazówka trenera: 18:00 to optymalna pora na trening (rozgrzane ciało, szczyt wydolności i min. 3 h przerwy przed snem). Układ Pn/Śr/Pt + rozciąganie Wt/Cz daje 48 h na bezpieczną regenerację.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Jak skutecznie zmniejszyć oponkę?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    "• Redukcja tkanki tłuszczowej zachodzi w całym ciele dzięki lekkiemu deficytowi kalorycznemu (ok. 300–400 kcal/dzień).\n" +
                        "• Regularne spacery, odpowiednia ilość białka i sen pomagają równie mocno jak trening.\n" +
                        "• Ćwiczenia brzucha i 6 Weidera wzmacniają mięśnie, a kondycyjne obwody podnoszą wydatek energetyczny.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Spacer(Modifier.height(16.dp))
    }

    if (showEditGoals) {
        var name by remember { mutableStateOf(profile.name) }
        var heightText by remember { mutableStateOf(profile.heightCm.toString()) }
        var targetWeightText by remember { mutableStateOf(String.format(Locale.US, "%.1f", profile.targetWeightKg)) }
        var targetWaistText by remember { mutableStateOf(String.format(Locale.US, "%.1f", profile.targetWaistCm)) }

        AlertDialog(
            onDismissRequest = { showEditGoals = false },
            title = { Text("Edytuj profil i cel") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Imię") }, singleLine = true)
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Wzrost (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetWeightText,
                        onValueChange = { targetWeightText = it },
                        label = { Text("Waga docelowa (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetWaistText,
                        onValueChange = { targetWaistText = it },
                        label = { Text("Talia docelowa (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateGoals(
                        name = name,
                        heightCm = heightText.toIntOrNull()?.coerceIn(120, 230) ?: profile.heightCm,
                        targetWeightKg = targetWeightText.replace(",", ".").toFloatOrNull() ?: profile.targetWeightKg,
                        targetWaistCm = targetWaistText.replace(",", ".").toFloatOrNull() ?: profile.targetWaistCm
                    )
                    showEditGoals = false
                }) { Text("Zapisz") }
            },
            dismissButton = {
                TextButton(onClick = { showEditGoals = false }) { Text("Anuluj") }
            }
        )
    }

    if (showFitnessTest) {
        var pushups by remember { mutableStateOf("6") }
        var plank by remember { mutableStateOf("25") }
        var squats by remember { mutableStateOf("20") }

        AlertDialog(
            onDismissRequest = { showFitnessTest = false },
            title = { Text("Test sprawności") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = pushups,
                        onValueChange = { pushups = it },
                        label = { Text("Maks. pompek") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = plank,
                        onValueChange = { plank = it },
                        label = { Text("Deska (sekundy)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = squats,
                        onValueChange = { squats = it },
                        label = { Text("Przysiady w 60 s") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addFitnessTest(
                        pushupsMax = pushups.toIntOrNull() ?: 0,
                        plankSec = plank.toIntOrNull() ?: 0,
                        squats60s = squats.toIntOrNull() ?: 0
                    )
                    showFitnessTest = false
                }) { Text("Zapisz wynik") }
            },
            dismissButton = {
                TextButton(onClick = { showFitnessTest = false }) { Text("Anuluj") }
            }
        )
    }
}
