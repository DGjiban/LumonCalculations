package lumon.com.lumoncalculations.calcs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import lumon.com.lumoncalculations.AppViewModel
import androidx.compose.ui.text.input.KeyboardType
import kotlin.math.PI
import kotlin.math.acos

@Composable
fun Calc1(navController: NavController, appViewModel: AppViewModel) {
    var a by rememberSaveable { mutableStateOf("") }
    var b by rememberSaveable { mutableStateOf("") }
    var c by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    var error  by rememberSaveable { mutableStateOf<String?>(null) }

    // Lumon blue color
    val lumonBlue = Color(0xFF003B73)

    fun String.sanitize() = replace(',', '.').filter { it.isDigit() || it in ".-+eE" }
    fun String.toD() = runCatching { if (isBlank()) null else toDouble() }.getOrNull()
    fun Double.radToDeg() = this * 180.0 / PI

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

        Text("Calc 1)", style = MaterialTheme.typography.titleMedium)

        NumField("Side a", a) { a = it }
        NumField("Side b", b) { b = it }
        NumField("Side c", c) { c = it }

        Button(
            onClick = {
                error = null; result = null
                val av = a.toD(); val bv = b.toD(); val cv = c.toD()
                if (av == null || bv == null || cv == null) { error = "Fill all values."; return@Button }
                if (av <= 0 || bv <= 0 || cv <= 0) { error = "Values must be > 0."; return@Button }
                if (!(av + bv > cv && av + cv > bv && bv + cv > av)) { error = "Invalid input (inequality)."; return@Button }

                val cosA = (bv*bv + cv*cv - av*av) / (2*bv*cv)
                val alpha = acos(cosA.coerceIn(-1.0, 1.0)).radToDeg()
                result = "α = %.4f°".format(alpha)
                appViewModel.addRecord("Calc1", listOf(av, bv, cv), alpha)
            },
            modifier = Modifier.fillMaxWidth() ,
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue)
        ) { Text("Result") }

        ElevatedCard(Modifier.fillMaxWidth()) {
            Text(
                text = result ?: (error ?: "The result will be displayed here."),
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
