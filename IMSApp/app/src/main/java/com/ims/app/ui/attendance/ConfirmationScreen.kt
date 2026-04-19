package com.ims.app.ui.attendance

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ims.app.data.repository.AttendanceRepository
import com.ims.app.ui.components.BottomNavBar
import com.ims.app.ui.navigation.Screen
import com.ims.app.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceConfirmationScreen(
    sessionId: String,
    attendanceRepo: AttendanceRepository,
    navController: NavController
) {
    var animTriggered by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue  = if (animTriggered) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "scaleAnim"
    )
    LaunchedEffect(Unit) { animTriggered = true }

    Scaffold(
        bottomBar = { BottomNavBar(navController, Screen.TeacherDashboard.route) },
        containerColor = Background
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(100.dp).scale(scale),
                shape = CircleShape,
                color = SuccessColor.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.CheckCircle, null, tint = SuccessColor, modifier = Modifier.size(64.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Attendance Saved!", style = MaterialTheme.typography.headlineLarge)
            
            Spacer(Modifier.height(16.dp))
            Text("Physics • B1", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
            Text(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

            Spacer(Modifier.height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Present", style = MaterialTheme.typography.labelMedium)
                    Text("27", style = MaterialTheme.typography.headlineMedium, color = SuccessColor)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Absent", style = MaterialTheme.typography.labelMedium)
                    Text("3", style = MaterialTheme.typography.headlineMedium, color = ErrorColor)
                }
            }

            Spacer(Modifier.height(48.dp))
            
            OutlinedButton(
                onClick = { navController.navigate(Screen.AttendanceReport.build("b1")) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("View Report", color = Primary) }

            Spacer(Modifier.height(12.dp))
            
            Button(
                onClick = { navController.navigate(Screen.TeacherDashboard.route) { popUpTo(0) } },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary.copy(0.1f))
            ) { Text("Back to Dashboard", color = Primary) }
        }
    }
}
