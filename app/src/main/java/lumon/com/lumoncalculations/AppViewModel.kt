package lumon.com.lumoncalculations

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

data class CalculationRecord(
    val type: String,
    val inputs: List<Double>,
    val result: Double,
    val timestamp: Long = System.currentTimeMillis()
)

class AppViewModel : ViewModel() {
    val history = mutableStateListOf<CalculationRecord>()

    fun addRecord(type: String, inputs: List<Double>, result: Double) {
        history.add(0, CalculationRecord(type = type, inputs = inputs, result = result)) // mais recente no topo
    }
}
