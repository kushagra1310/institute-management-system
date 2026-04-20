package com.ims.app.ui.timetable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ims.app.data.repository.TimetableRepository
import com.ims.app.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSlotScreen(slotId: String, repo: TimetableRepository, navController: NavController) {
    val vm: TimetableViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return TimetableViewModel(repo) as T
        }
    })
    val state by vm.state.collectAsState()
    val scope  = rememberCoroutineScope()
    val isNew  = slotId.isEmpty()

    val existingSlot = remember(slotId, state.slots) { state.slots.firstOrNull { it.slotId == slotId } }

    var selectedDay     by remember { mutableStateOf(existingSlot?.day ?: "MON") }
    var startTime       by remember { mutableStateOf(existingSlot?.startTime ?: "09:00") }
    var endTime         by remember { mutableStateOf(existingSlot?.endTime   ?: "10:00") }
    var selectedSubject by remember { mutableStateOf(existingSlot?.subjectId ?: "") }
    var selectedBatch   by remember { mutableStateOf(existingSlot?.batchId ?: "b1") }
    var room            by remember { mutableStateOf(existingSlot?.room ?: "H-201") }

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) { vm.clearSuccess(); navController.popBackStack() }
    }

    val subjectsForBatch = remember(state.batches, state.subjects, selectedBatch) {
        vm.subjectsForBatch(selectedBatch)
    }
    val selectedStillValid = subjectsForBatch.any { it.subjectId == selectedSubject }
    LaunchedEffect(subjectsForBatch, selectedSubject) {
        if (!selectedStillValid) {
            selectedSubject = subjectsForBatch.firstOrNull()?.subjectId.orEmpty()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Add Slot" else "Edit Slot") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        containerColor = Background
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DropdownField("Day", selectedDay, vm.days) { selectedDay = it }
            
            val times = (8..17).flatMap { h -> listOf("$h:00","$h:30") }.map {
                if (it.length == 4) "0$it" else it
            }
            DropdownField("Start Time", startTime, times) { startTime = it }
            DropdownField("End Time",   endTime,   times.filter { it > startTime }) { endTime = it }

            val subjectNames = subjectsForBatch.map { it.name }
            val subjectIds   = subjectsForBatch.map { it.subjectId }
            val subjectIdx   = subjectIds.indexOf(selectedSubject).takeIf { it >= 0 } ?: 0
            DropdownField("Subject", subjectNames.getOrNull(subjectIdx) ?: "Select subject", subjectNames.ifEmpty { listOf("No subject") }) { name ->
                if(subjectNames.isNotEmpty()) selectedSubject = subjectIds[subjectNames.indexOf(name)]
            }

            val batchNames = state.batches.map { it.name }
            val batchIds   = state.batches.map { it.batchId }
            val batchIdx   = batchIds.indexOf(selectedBatch).takeIf { it >= 0 } ?: 0
            DropdownField("Batch", batchNames.getOrNull(batchIdx) ?: "B1", batchNames.ifEmpty { listOf("B1") }) { name ->
                if(batchNames.isNotEmpty()) selectedBatch = batchIds[batchNames.indexOf(name)]
            }

            DropdownField("Room", room, listOf("H-201", "H-202", "Lab 1")) { room = it }

            if (state.conflictMessage != null) {
                Text("Alerts:", style = MaterialTheme.typography.labelMedium)
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ErrorColor.copy(0.1f))
                ) {
                    Text(
                        text = state.conflictMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorColor,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    scope.launch {
                        val slot = if (isNew)
                            vm.buildNewSlot(selectedBatch, selectedDay, selectedSubject.ifEmpty { subjectIds.firstOrNull().orEmpty() }, startTime, endTime, room)
                        else
                            existingSlot!!.copy(day = selectedDay, startTime = startTime, endTime = endTime,
                                subjectId = selectedSubject, batchId = selectedBatch, room = room)
                        vm.checkAndSave(slot, isNew)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                if (state.isLoading) CircularProgressIndicator(Modifier.size(20.dp), color = SurfaceColor, strokeWidth = 2.dp)
                else Text("Save Slot", color = SurfaceColor)
            }

            if (!isNew && existingSlot != null) {
                OutlinedButton(
                    onClick = { scope.launch { vm.deleteSlot(existingSlot); navController.popBackStack() } },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorColor)
                ) { Text("Delete Slot") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected, onValueChange = {},
            readOnly = true, label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false })
            }
        }
    }
}
