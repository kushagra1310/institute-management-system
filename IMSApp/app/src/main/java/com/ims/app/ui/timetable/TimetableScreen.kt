package com.ims.app.ui.timetable

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ims.app.data.local.entity.TimeSlotEntity
import com.ims.app.data.repository.TimetableRepository
import com.ims.app.ui.components.BottomNavBar
import com.ims.app.ui.components.DragDropContainer
import com.ims.app.ui.components.DragTarget
import com.ims.app.ui.components.DropTarget
import com.ims.app.ui.components.TimetableCell
import com.ims.app.ui.navigation.Screen
import com.ims.app.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherTimetableScreen(repo: TimetableRepository, navController: NavController) {
    val vm: TimetableViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return TimetableViewModel(repo) as T
        }
    })
    val state by vm.state.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedCourse by remember { mutableStateOf("Physics") }
    var selectedBatch by remember { mutableStateOf("B1") }

    LaunchedEffect(state.conflictMessage) {
        state.conflictMessage?.let {
            Toast.makeText(context, "Cannot move: $it", Toast.LENGTH_SHORT).show()
            vm.clearConflict()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Timetable") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.AddEditSlot.withSlot()) }) { 
                        Icon(Icons.Default.Add, "Add Slot") 
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.TeacherTimetable.route) },
        containerColor = Background
    ) { padding ->
        DragDropContainer(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                
                // Dropdowns
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownField("Course", selectedCourse, listOf("Physics", "Math", "CS101")) { selectedCourse = it }
                    DropdownField("Batch", selectedBatch, listOf("B1", "B2")) { selectedBatch = it }
                }

                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
                    Text("< Mon 1 - Sat 6 >", style = MaterialTheme.typography.labelLarge)
                }

                // Grid
                val blockHeight = 72.dp
                val hourRange = 9..14

                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 8.dp)) {
                    
                    // Y-Axis Time Labels
                    Column(Modifier.width(50.dp)) {
                        Spacer(Modifier.height(30.dp)) // Header offset
                        hourRange.forEach { hour ->
                            Box(Modifier.height(blockHeight), contentAlignment = Alignment.TopCenter) {
                                val displayHour = if (hour < 10) "0$hour:00" else "$hour:00"
                                Text(displayHour, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }

                    // Days
                    vm.days.forEach { day ->
                        Column(Modifier.width(100.dp)) {
                            // Header
                            Text(day.take(3), style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp))
                            
                            // Day Grid Space
                            Box(Modifier.fillMaxWidth().height(blockHeight * hourRange.count())) {
                                
                                // 1. Draw Drop Targets (Background Grid Cells)
                                Column(Modifier.fillMaxSize()) {
                                    hourRange.forEach { hour ->
                                        DropTarget<TimeSlotEntity>(
                                            key = "$day-$hour".hashCode(),
                                            modifier = Modifier.fillMaxWidth().height(blockHeight),
                                            onDropped = { slot ->
                                                scope.launch { vm.moveSlot(slot, day, hour) }
                                            }
                                        ) { isHovering ->
                                            Box(
                                                Modifier.fillMaxSize()
                                                    .background(if (isHovering) Primary.copy(alpha = 0.1f) else Color.Transparent)
                                                    .border(0.5.dp, DividerColor.copy(alpha = 0.5f))
                                            )
                                        }
                                    }
                                }

                                // 2. Overlay actual Slots as DragTargets
                                vm.slotsForDay(day).forEach { slot ->
                                    val startParts = slot.startTime.split(":")
                                    val hour = startParts.getOrNull(0)?.toIntOrNull() ?: 9
                                    val min = startParts.getOrNull(1)?.toIntOrNull() ?: 0
                                    
                                    val endParts = slot.endTime.split(":")
                                    val eHour = endParts.getOrNull(0)?.toIntOrNull() ?: (hour + 1)
                                    val eMin = endParts.getOrNull(1)?.toIntOrNull() ?: min
                                    
                                    val minuteOffset = ((hour - 9) * 60) + min
                                    val durationMins = ((eHour * 60) + eMin) - ((hour * 60) + min)
                                    
                                    val yOffset = (minuteOffset / 60f) * blockHeight.value
                                    val height = (durationMins / 60f) * blockHeight.value

                                    Box(Modifier.offset(y = yOffset.dp).height(height.dp).fillMaxWidth().padding(4.dp)) {
                                        DragTarget(dataToDrop = slot) {
                                            val sub = state.subjects.firstOrNull { it.subjectId == slot.subjectId }
                                            TimetableCell(
                                                subjectName = sub?.name ?: slot.subjectId,
                                                room = slot.room,
                                                startTime = slot.startTime,
                                                endTime = slot.endTime,
                                                color = subjectColor(sub?.colorIndex ?: 0),
                                                modifier = Modifier.fillMaxSize()
                                                    .clickable { navController.navigate(Screen.AddEditSlot.withSlot(slot.slotId)) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Legend
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Legend:", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(12.dp).background(Color.DarkGray, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(6.dp))
                    Text("$selectedCourse Batch $selectedBatch", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentTimetableScreen(repo: TimetableRepository, navController: NavController) {
    val vm: TimetableViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return TimetableViewModel(repo) as T
        }
    })
    val state by vm.state.collectAsState()
    var selectedSlot by remember { mutableStateOf<TimeSlotEntity?>(null) }
    
    var selectedCourse by remember { mutableStateOf("Physics") } 
    var selectedBatch by remember { mutableStateOf("B1") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Timetable") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.StudentTimetable.route) },
        containerColor = Background
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            
            // Dropdowns
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DropdownField("Course", selectedCourse, listOf("Physics", "Math", "CS101")) { selectedCourse = it }
                DropdownField("Batch", selectedBatch, listOf("B1", "B2")) { selectedBatch = it }
            }

            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
                Text("< Mon 1 - Sat 6 >", style = MaterialTheme.typography.labelLarge)
            }

            // Grid
            val blockHeight = 72.dp
            val hourRange = 9..14

            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 8.dp)) {
                Column(Modifier.width(50.dp)) {
                    Spacer(Modifier.height(30.dp))
                    hourRange.forEach { hour ->
                        Box(Modifier.height(blockHeight), contentAlignment = Alignment.TopCenter) {
                            val displayHour = if (hour < 10) "0$hour:00" else "$hour:00"
                            Text(displayHour, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
                
                vm.days.forEach { day ->
                    Column(Modifier.width(100.dp)) {
                        Text(day.take(3), style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp))
                        
                        Box(Modifier.fillMaxWidth().height(blockHeight * hourRange.count())) {
                            // Draw empty grid lines for students too for consistency
                            Column(Modifier.fillMaxSize()) {
                                hourRange.forEach {
                                    Box(Modifier.fillMaxWidth().height(blockHeight).border(0.5.dp, DividerColor.copy(alpha = 0.5f)))
                                }
                            }

                            // Overlay slots
                            vm.slotsForDay(day).forEach { slot ->
                                val startParts = slot.startTime.split(":")
                                val hour = startParts.getOrNull(0)?.toIntOrNull() ?: 9
                                val min = startParts.getOrNull(1)?.toIntOrNull() ?: 0
                                
                                val endParts = slot.endTime.split(":")
                                val eHour = endParts.getOrNull(0)?.toIntOrNull() ?: (hour + 1)
                                val eMin = endParts.getOrNull(1)?.toIntOrNull() ?: min
                                
                                val minuteOffset = ((hour - 9) * 60) + min
                                val durationMins = ((eHour * 60) + eMin) - ((hour * 60) + min)
                                
                                val yOffset = (minuteOffset / 60f) * blockHeight.value
                                val height = (durationMins / 60f) * blockHeight.value

                                Box(Modifier.offset(y = yOffset.dp).height(height.dp).fillMaxWidth().padding(4.dp)) {
                                    val sub = state.subjects.firstOrNull { it.subjectId == slot.subjectId }
                                    TimetableCell(
                                        subjectName = sub?.name ?: slot.subjectId,
                                        room = slot.room, startTime = slot.startTime, endTime = slot.endTime,
                                        color = subjectColor(sub?.colorIndex ?: 0),
                                        modifier = Modifier.fillMaxSize()
                                            .clickable { selectedSlot = slot }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Legend
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Legend:", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(12.dp).background(Color.DarkGray, RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(6.dp))
                Text("$selectedCourse Batch $selectedBatch", style = MaterialTheme.typography.labelSmall)
            }
        }
    }

    selectedSlot?.let { slot ->
        val sub = state.subjects.firstOrNull { it.subjectId == slot.subjectId }
        ModalBottomSheet(onDismissRequest = { selectedSlot = null }) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(sub?.name ?: slot.subjectId, style = MaterialTheme.typography.headlineMedium)
                Text("${slot.startTime} – ${slot.endTime}", style = MaterialTheme.typography.bodyLarge)
                Text(slot.room, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
