package com.ims.app.ui.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ims.app.data.repository.*
import com.ims.app.ui.components.BottomNavBar
import com.ims.app.ui.navigation.Screen
import com.ims.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarkAttendanceScreen(
    batchId: String,
    subjectId: String,
    repo: AttendanceRepository,
    timetableRepo: TimetableRepository,
    navController: NavController
) {
    val vm: AttendanceViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return AttendanceViewModel(repo, timetableRepo) as T
        }
    })

    LaunchedEffect(Unit) {
        vm.selectBatch(batchId)
        vm.selectSubject(subjectId)
    }

    val state by vm.state.collectAsState()

    LaunchedEffect(state.lastSessionId) {
        if (state.lastSessionId.isNotEmpty()) {
            navController.navigate(Screen.AttendanceConfirmation.build(state.lastSessionId)) {
                popUpTo(Screen.TeacherDashboard.route)
            }
        }
    }

    val subjectName = state.subjects.firstOrNull { it.subjectId == subjectId }?.name ?: subjectId
    val progress    = if (vm.totalCount > 0) vm.markedCount.toFloat() / vm.totalCount else 0f

    // Remark state
    var selectedStudentForRemark by remember { mutableStateOf<String?>(null) }
    var remarkText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mark Attendance") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                actions = { Text("${vm.markedCount}/${vm.totalCount}", modifier = Modifier.padding(end = 16.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.TeacherDashboard.route) },
        containerColor = Background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Header
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = Primary, trackColor = DividerColor
                )
                Spacer(Modifier.height(8.dp))
                Text(subjectName, style = MaterialTheme.typography.titleMedium)
                Text(state.batches.firstOrNull { it.batchId == batchId }?.name ?: batchId, style = MaterialTheme.typography.labelMedium)
            }

            LazyColumn(
                Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.students) { student ->
                    val mark = state.marks[student.userId] ?: ""
                    AttendanceRow(
                        name   = student.name,
                        status = mark,
                        onMark = { vm.mark(student.userId, it) },
                        onRemark = { 
                            selectedStudentForRemark = student.name
                            remarkText = ""
                        }
                    )
                }

                // Remark section at bottom
                if (selectedStudentForRemark != null) {
                    item {
                        Card(Modifier.fillMaxWidth().padding(vertical = 16.dp), colors = CardDefaults.cardColors(containerColor = SurfaceColor)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add Remark for $selectedStudentForRemark", style = MaterialTheme.typography.labelMedium)
                                OutlinedTextField(
                                    value = remarkText, onValueChange = { remarkText = it },
                                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                                )
                                OutlinedButton(
                                    onClick = { selectedStudentForRemark = null },
                                    modifier = Modifier.align(Alignment.End), shape = RoundedCornerShape(12.dp)
                                ) { Text("Save Remark") }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = vm::submitAttendance,
                        enabled = vm.allMarked,
                        modifier = Modifier.fillMaxWidth().height(52.dp).padding(bottom = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) { Text("Submit", color = SurfaceColor) }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun AttendanceRow(name: String, status: String, onMark: (String) -> Unit, onRemark: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusChip("P", status == "PRESENT", SuccessColor) { onMark("PRESENT") }
                StatusChip("A", status == "ABSENT",  ErrorColor)   { onMark("ABSENT") }
                StatusChip("R", false, TextSecondary)              { onRemark() }
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    val bg = if (selected) color.copy(alpha = 0.15f) else DividerColor.copy(0.5f)
    val fg = if (selected) color else TextSecondary
    Surface(onClick = onClick, shape = RoundedCornerShape(8.dp), color = bg) {
        Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = fg)
        }
    }
}
