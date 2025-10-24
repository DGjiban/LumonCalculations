package lumon.com.lumoncalculations

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import lumon.com.lumoncalculations.calcs.Calc1
import lumon.com.lumoncalculations.calcs.Calc2
import lumon.com.lumoncalculations.calcs.Calc3

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel = viewModel<AppViewModel>()
            MaterialTheme {
                MainApp(appViewModel)
            }
        }
    }
}

@Composable
fun MainApp(appViewModel: AppViewModel) {
    val navController = rememberNavController()

    Scaffold { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") { HomeScreen(navController) }
            composable("calc1") { Calc1(navController, appViewModel) }
            composable("calc2") { Calc2(navController, appViewModel) }
            composable("calc3") { Calc3(navController, appViewModel) }
            composable("last")  { LastCalcsScreen(navController, appViewModel) }
        }
    }
}
