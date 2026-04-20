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
import com.ims.app.data.local.entity.SubjectEntity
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
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

private data class FilterOption(val id: String, val label: String)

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

    var weekOffset by remember { mutableStateOf(0) }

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
            TimetableBody(
                vm = vm,
                state = state,
                weekOffset = weekOffset,
                onPrevWeek = { weekOffset = weekOffset - 1 },
                onNextWeek = { weekOffset = weekOffset + 1 },
                onSlotDropped = { slot, day, hour -> scope.launch { vm.moveSlot(slot, day, hour) } },
                onSlotClick = { slot -> navController.navigate(Screen.AddEditSlot.withSlot(slot.slotId)) },
                editable = true
            )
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
    var weekOffset by remember { mutableStateOf(0) }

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
        TimetableBody(
            vm = vm,
            state = state,
            weekOffset = weekOffset,
            onPrevWeek = { weekOffset = weekOffset - 1 },
            onNextWeek = { weekOffset = weekOffset + 1 },
            onSlotDropped = { _, _, _ -> },
            onSlotClick = { slot -> selectedSlot = slot },
            editable = false,
            modifier = Modifier.padding(padding)
        )
    }

    selectedSlot?.let { slot ->
        val sub = state.subjects.firstOrNull { it.subjectId == slot.subjectId }
        ModalBottomSheet(onDismissRequest = { selectedSlot = null }) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(sub?.name ?: slot.subjectId, style = MaterialTheme.typography.headlineMedium)
                Text("${slot.startTime} - ${slot.endTime}", style = MaterialTheme.typography.bodyLarge)
                Text(slot.room, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TimetableBody(
    vm: TimetableViewModel,
    state: TimetableUiState,
    weekOffset: Int,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onSlotDropped: (TimeSlotEntity, String, Int) -> Unit,
    onSlotClick: (TimeSlotEntity) -> Unit,
    editable: Boolean,
    modifier: Modifier = Modifier,
) {
    val batchOptions = remember(state.batches) {
        listOf(FilterOption("ALL", "All Batches")) + state.batches.map { FilterOption(it.batchId, it.name) }
    }
    val allowedBatches = remember(state.batches, state.selectedSubjectId) {
        listOf(FilterOption("ALL", "All Batches")) + vm.batchesForSubject(state.selectedSubjectId).map { FilterOption(it.batchId, it.name) }
    }

    val subjectOptions = remember(state.subjects, state.selectedBatchId) {
        listOf(FilterOption("ALL", "All Subjects")) + vm.subjectsForBatch(state.selectedBatchId).map { FilterOption(it.subjectId, it.name) }
    }

    val selectedBatchOption = allowedBatches.firstOrNull { it.id == state.selectedBatchId }
        ?: batchOptions.firstOrNull { it.id == state.selectedBatchId }
        ?: batchOptions.first()

    val selectedSubjectOption = subjectOptions.firstOrNull { it.id == state.selectedSubjectId } ?: subjectOptions.first()

    val visibleSlots = remember(state.allSlots, state.selectedBatchId, state.selectedSubjectId) {
        vm.filteredSlots()
    }

    val legendSubjects = remember(visibleSlots, state.subjects) {
        val visibleIds = visibleSlots.map { it.subjectId }.toSet()
        state.subjects.filter { it.subjectId in visibleIds }.sortedBy { it.name }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownField(
                "Subject",
                selectedSubjectOption.label,
                subjectOptions.map { it.label }
            ) { picked ->
                val id = subjectOptions.firstOrNull { it.label == picked }?.id ?: "ALL"
                vm.selectSubject(id)
            }
            DropdownField(
                "Batch",
                selectedBatchOption.label,
                allowedBatches.map { it.label }
            ) { picked ->
                val id = allowedBatches.firstOrNull { it.label == picked }?.id ?: "ALL"
                vm.selectBatch(id)
            }
        }

        WeekSwitcher(weekOffset = weekOffset, onPrevWeek = onPrevWeek, onNextWeek = onNextWeek)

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
                    Text(
                        day.take(3),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 14.dp)
                    )

                    Box(Modifier.fillMaxWidth().height(blockHeight * hourRange.count())) {
                        Column(Modifier.fillMaxSize()) {
                            hourRange.forEach { hour ->
                                if (editable) {
                                    DropTarget<TimeSlotEntity>(
                                        key = "$day-$hour".hashCode(),
                                        modifier = Modifier.fillMaxWidth().height(blockHeight),
                                        onDropped = { slot -> onSlotDropped(slot, day, hour) }
                                    ) { isHovering ->
                                        Box(
                                            Modifier.fillMaxSize()
                                                .background(if (isHovering) Primary.copy(alpha = 0.1f) else Color.Transparent)
                                                .border(0.5.dp, DividerColor.copy(alpha = 0.5f))
                                        )
                                    }
                                } else {
                                    Box(Modifier.fillMaxWidth().height(blockHeight).border(0.5.dp, DividerColor.copy(alpha = 0.5f)))
                                }
                            }
                        }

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
                                if (editable) {
                                    DragTarget(dataToDrop = slot) {
                                        val sub = state.subjects.firstOrNull { it.subjectId == slot.subjectId }
                                        TimetableCell(
                                            subjectName = sub?.name ?: slot.subjectId,
                                            room = slot.room,
                                            startTime = slot.startTime,
                                            endTime = slot.endTime,
                                            color = subjectColor(sub?.colorIndex ?: 0),
                                            modifier = Modifier.fillMaxSize().clickable { onSlotClick(slot) }
                                        )
                                    }
                                } else {
                                    val sub = state.subjects.firstOrNull { it.subjectId == slot.subjectId }
                                    TimetableCell(
                                        subjectName = sub?.name ?: slot.subjectId,
                                        room = slot.room,
                                        startTime = slot.startTime,
                                        endTime = slot.endTime,
                                        color = subjectColor(sub?.colorIndex ?: 0),
                                        modifier = Modifier.fillMaxSize().clickable { onSlotClick(slot) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        TimetableLegend(subjects = legendSubjects)
    }
}

@Composable
private fun WeekSwitcher(weekOffset: Int, onPrevWeek: () -> Unit, onNextWeek: () -> Unit) {
    val today = LocalDate.now().plusWeeks(weekOffset.toLong())
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val saturday = monday.plusDays(5)
    val formatter = DateTimeFormatter.ofPattern("dd MMM")

    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OutlinedButton(onClick = onPrevWeek, shape = RoundedCornerShape(10.dp)) { Text("Prev") }
        Text(
            "Week ${if (weekOffset >= 0) "+$weekOffset" else "$weekOffset"} (${monday.format(formatter)} - ${saturday.format(formatter)})",
            style = MaterialTheme.typography.labelLarge
        )
        OutlinedButton(onClick = onNextWeek, shape = RoundedCornerShape(10.dp)) { Text("Next") }
    }
}

@Composable
private fun TimetableLegend(subjects: List<SubjectEntity>) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Legend", style = MaterialTheme.typography.labelMedium)
        if (subjects.isEmpty()) {
            Text("No subjects for selected filters", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            return
        }

        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            subjects.forEach { subject ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(12.dp).background(subjectColor(subject.colorIndex), RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(6.dp))
                    Text(subject.name, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
