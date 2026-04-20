package com.ims.app.ui.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ims.app.data.repository.*
import com.ims.app.ui.components.BottomNavBar
import com.ims.app.ui.navigation.Screen
import com.ims.app.ui.timetable.DropdownField
import com.ims.app.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectBatchScreen(timetableRepo: TimetableRepository, navController: NavController) {
    val vm: AttendanceViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return AttendanceViewModel(
                navController.context.let {
                    AttendanceRepository(
                        com.ims.app.data.local.AppDatabase.getInstance(it).attendanceDao(),
                        com.ims.app.data.local.AppDatabase.getInstance(it).userDao()
                    )
                }, timetableRepo
            ) as T
        }
    })
    val state by vm.state.collectAsState()

    val currentDate = remember { LocalDate.now() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM dd, yyyy") }
    val formattedDate = currentDate.format(dateFormatter)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mark Attendance") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.SelectBatch.route) },
        containerColor = Background
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedTextField(
                value = formattedDate,
                onValueChange = {},
                readOnly = true,
                label = { Text("Date") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Current Date",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            val subjectsForBatch = vm.subjectsForSelectedBatch()
            val subjectNames = subjectsForBatch.map { it.name }
            val subjectIds   = subjectsForBatch.map { it.subjectId }
            val subjectIdx   = subjectIds.indexOf(state.selectedSubjectId).takeIf { it >= 0 } ?: 0

            DropdownField(
                "Course",
                subjectNames.getOrElse(subjectIdx) { "Select subject" },
                subjectNames
            ) { name -> vm.selectSubject(subjectIds[subjectNames.indexOf(name)]) }

            val batchNames = state.batches.map { it.name }
            val batchIds   = state.batches.map { it.batchId }
            val batchIdx   = batchIds.indexOf(state.selectedBatchId).takeIf { it >= 0 } ?: 0

            DropdownField(
                "Batch",
                batchNames.getOrElse(batchIdx) { "Select batch" },
                batchNames
            ) { name -> vm.selectBatch(batchIds[batchNames.indexOf(name)]) }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    navController.navigate(
                        Screen.MarkAttendance.build(state.selectedBatchId, state.selectedSubjectId)
                    )
                },
                enabled = state.selectedBatchId.isNotEmpty() && state.selectedSubjectId.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) { Text("Continue", color = SurfaceColor) }

            OutlinedButton(
                onClick = { navController.navigate(Screen.AttendanceReport.build(state.selectedBatchId)) },
                enabled = state.selectedBatchId.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Get Report") }
        }
    }
}