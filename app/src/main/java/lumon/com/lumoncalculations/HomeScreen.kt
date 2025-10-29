package lumon.com.lumoncalculations

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun HomeScreen(navController: NavController) {
    val activity = (LocalContext.current as? Activity)

    // Lumon blue color
    val lumonBlue = Color(0xFF003B73)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Top),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Logo ---
        Image(
            painter = painterResource(id = R.drawable.lumon_logo),
            contentDescription = "Lumon Logo",
            modifier = Modifier
                .size(200.dp)
                .padding(top = 5.dp)
        )

        Spacer(modifier = Modifier.height(5.dp))

        // --- Titulo ---
        Text(
            text = "Choose a Calculation",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        // --- Botoes ---
        Button(
            onClick = { navController.navigate("calc1") },
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Right Triangle", color = Color.White)
        }

        Button(
            onClick = { navController.navigate("calc2") },
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calc 2", color = Color.White)
        }

        Button(
            onClick = { navController.navigate("calc3") },
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calc 3", color = Color.White)
        }

        Button(
            onClick = { navController.navigate("calc3") },
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calc 4", color = Color.White)
        }

        Button(
            onClick = { navController.navigate("calc3") },
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calc 5", color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("last") },
            colors = ButtonDefaults.buttonColors(containerColor = lumonBlue),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Last Calculations", color = Color.White)
        }

        Button(
            onClick = { activity?.finishAffinity() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB00020)), // red tone for exit
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Exit App", color = Color.White)
        }
    }
}
