package lumon.com.lumoncalculations.calcs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import lumon.com.lumoncalculations.AppViewModel
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun Calc2(navController: NavController, appViewModel: AppViewModel) {
    var x by rememberSaveable { mutableStateOf("") }
    var y by rememberSaveable { mutableStateOf("") }
    var z by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }

    // Lumon blue color
    val lumonBlue = Color(0xFF003B73)

    fun String.sanitize() = replace(',', '.').filter { it.isDigit() || it in ".-+eE" }
    fun String.toD() = runCatching { if (isBlank()) null else toDouble() }.getOrNull()

    @Composable
    fun NumField(label: String, value: String, onChange: (String)->Unit) {
        OutlinedTextField(
            value = value,
            onValueChange = { onChange(it.sanitize()) },
            label = { Text(label) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { navController.popBackStack() }) { Text("◀ Back") }
            TextButton(onClick = { navController.navigate("last") }) { Text("Last Calculations") }
        }

        Text("Calc 2 (3 inputs)", style = MaterialTheme.typography.titleMedium)

        NumField("Input 1", x) { x = it }
        NumField("Input 2", y) { y = it }
        NumField("Input 3", z) { z = it }

        Button(
            onClick = {
                val a = x.toD(); val b = y.toD(); val c = z.toD()
                result = if (a != null && b != null && c != null) {
                    val r = a + b + c // formula preciso trocar de acordo com o Wez
                    appViewModel.addRecord("Calc2", listOf(a, b, c), r)
                    "Result: %.4f".format(r)
                } else "Invalid."
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue)
        ) { Text("Result") }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Text(text = result ?: "The result will be displayed here.", modifier = Modifier.padding(16.dp))
        }
    }
}
