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
fun Calc3(navController: NavController, appViewModel: AppViewModel) {
    var p by rememberSaveable { mutableStateOf("") }
    var q by rememberSaveable { mutableStateOf("") }
    var r by rememberSaveable { mutableStateOf("") }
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

        Text("Calc 3 (3 Inputs)", style = MaterialTheme.typography.titleMedium)

        NumField("input P", p) { p = it }
        NumField("Input Q", q) { q = it }
        NumField("Input R", r) { r = it }

        Button(
            onClick = {
                val a = p.toD(); val b = q.toD(); val c = r.toD()
                result = if (a != null && b != null && c != null) {
                    val r0 = a * b * c // tver a formula com o Ros e o B
                    appViewModel.addRecord("Calc3", listOf(a, b, c), r0)
                    "Result: %.4f".format(r0)
                } else "Invalid Inputs."
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue)
        ) { Text("Result") }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Text(text = result ?: "The result will be displayed here.", modifier = Modifier.padding(16.dp))
        }
    }
}
