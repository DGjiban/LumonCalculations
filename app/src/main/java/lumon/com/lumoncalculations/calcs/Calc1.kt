package lumon.com.lumoncalculations.calcs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import lumon.com.lumoncalculations.AppViewModel
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
fun Calc1(navController: NavController, appViewModel: AppViewModel) {
    var widthTxt  by rememberSaveable { mutableStateOf("") }
    var heightTxt by rememberSaveable { mutableStateOf("") }
    var resultX   by rememberSaveable { mutableStateOf<Double?>(null) }
    var error     by rememberSaveable { mutableStateOf<String?>(null) }

    fun String.sanitize() = replace(',', '.').filter { it.isDigit() || it in ".-+eE" }
    fun String.toD() = runCatching { if (isBlank()) null else toDouble() }.getOrNull()

    fun clearFields() {
        widthTxt = ""
        heightTxt = ""
        resultX = null
    }

    @Composable
    fun NumField(label: String, v: String, set: (String)->Unit) =
        OutlinedTextField(
            value = v,
            onValueChange = { set(it.sanitize()) },
            label = { Text(label) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { navController.popBackStack() }) { Text("◀ Back") }
            TextButton(onClick = { navController.navigate("last") }) { Text("Last Calculations") }
        }

        Text("Right Triangle Calculator", style = MaterialTheme.typography.titleMedium)

        // Inputs
        NumField("Width", widthTxt)  { widthTxt  = it }
        NumField("Height", heightTxt) { heightTxt = it }

        // Calculate
        Button(
            onClick = {
                error = null; resultX = null
                val w = widthTxt.toD()
                val h = heightTxt.toD()
                if (w == null || h == null) { error = "Please enter valid numbers for Width and Height."; return@Button }
                if (w <= 0 || h <= 0)       { error = "Width and Height must be > 0."; return@Button }

                val x = sqrt(w.pow(2) + h.pow(2))
                resultX = x
                appViewModel.addRecord("Right Triangle", listOf(w, h), x)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Calculate") }

        // Clear
        Button(
            onClick = {
                clearFields()
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Clear fields") }

        // --- Diagram (Canvas) with overlaid labels ---
        RightTriangleDiagram(
            widthLabel  = widthTxt.ifBlank { "Width" },
            heightLabel = heightTxt.ifBlank { "Height" },
            xLabel      = resultX?.let { "X = %.2f".format(it) } ?: "X"
        )

        // Result card (2 decimal places)
        ElevatedCard(Modifier.fillMaxWidth()) {
            Text(
                text = when {
                    error != null   -> error!!
                    resultX != null -> "X: %.2f".format(resultX)
                    else            -> "The result will appear here."
                },
                modifier = Modifier.padding(16.dp),
                textAlign = TextAlign.Center,
                color = if (error != null) MaterialTheme.colorScheme.error else Color.Unspecified
            )
        }
    }
}

/* ===== Helpers / UI bits ===== */

@Composable
private fun RightTriangleDiagram(
    widthLabel: String,
    heightLabel: String,
    xLabel: String
) {
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    val strokeColor = MaterialTheme.colorScheme.primary

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp) // adjust as you like
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.matchParentSize()) {
            // Triangle: bottom-left -> top-left -> bottom-right
            val path = Path().apply {
                moveTo(0f, hPx)   // bottom-left
                lineTo(0f, 0f)    // top-left
                lineTo(wPx, hPx)  // bottom-right (hypotenuse closes the triangle)
                close()
            }
            drawPath(path = path, color = fillColor)
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Height -> middle of the left side
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 2.dp)
        ) { Chip(heightLabel) }

        // Width -> center of the base
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        ) { Chip(widthLabel) }

        // X -> mid-point of the hypotenuse (between (0,0) and (w,h))
        val xMidPx = wPx * 0.5f
        val yMidPx = hPx * 0.5f
        Box(
            modifier = Modifier
                .absoluteOffset(x = xMidPx.toDp() - 24.dp, y = yMidPx.toDp() - 12.dp) // small visual offset
        ) { Chip(xLabel) }
    }
}

@Composable
private fun Chip(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        fontWeight = FontWeight.SemiBold
    )
}

// px -> dp helper
@Composable
private fun Float.toDp(): Dp = with(LocalDensity.current) { this@toDp.toDp() }
