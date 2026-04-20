package com.ims.app.ui.dashboard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ims.app.data.repository.*
import com.ims.app.ui.components.*
import com.ims.app.ui.navigation.Screen
import com.ims.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboardScreen(
    timetableRepo: TimetableRepository,
    attendanceRepo: AttendanceRepository,
    navController: NavController,
    onLogout: () -> Unit
) {
    val vm: DashboardViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return DashboardViewModel(timetableRepo, attendanceRepo) as T
        }
    })
    val state by vm.state.collectAsState()

    // State for Search / Quick Actions Dropdown
    var searchQuery by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(false) }

    // Map of Action Labels to their corresponding navigation logic
    val quickActions = listOf(
        "View Full Schedule" to { navController.navigate(Screen.StudentTimetable.route) },
        "View My Attendance" to { navController.navigate(Screen.StudentAttendanceSummary.route) } // Assuming this route exists based on previous files
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Greetings, ${state.userName.split(" ").first()}", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.Notifications, "Notifications") }
                    IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Logout") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.StudentDashboard.route) },
        containerColor = Background
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Search Bar with Exposed Dropdown
            ExposedDropdownMenuBox(
                expanded = searchExpanded,
                onExpandedChange = { searchExpanded = it }
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { 
                        searchQuery = it
                        searchExpanded = true
                    },
                    placeholder = { Text("Search...") },
                    modifier = Modifier.fillMaxWidth().height(52.dp).menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = SurfaceColor,
                        focusedContainerColor = SurfaceColor,
                        unfocusedBorderColor = DividerColor
                    ),
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = TextSecondary) },
                    trailingIcon = { 
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = ""; searchExpanded = false }) {
                                Icon(Icons.Default.Close, "Clear search", modifier = Modifier.size(20.dp))
                            }
                        } else {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = searchExpanded)
                        }
                    }
                )

                val filteredActions = quickActions.filter { it.first.contains(searchQuery, ignoreCase = true) }

                if (filteredActions.isNotEmpty()) {
                    ExposedDropdownMenu(
                        expanded = searchExpanded,
                        onDismissRequest = { searchExpanded = false }
                    ) {
                        filteredActions.forEach { (label, action) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    searchQuery = ""
                                    searchExpanded = false
                                    action()
                                }
                            )
                        }
                    }
                }
            }

            // Stat cards
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Default.CheckCircle, "Attendance", "${state.overallAttendancePct}%", if (state.overallAttendancePct < 85) WarningColor else SuccessColor, Modifier.weight(1f))
                StatCard(Icons.Default.CalendarToday, "Classes Today", "${state.todaySlots.size}", Accent, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Default.Warning, "Low Attendance Courses", "${state.lowAttendanceSubjects.size}", ErrorColor, Modifier.weight(1f))
                StatCard(Icons.Default.Notifications, "Unread Announcements", "2", Primary, Modifier.weight(1f))
            }

            // Today's schedule (vertical list of classes as per wireframe)
            SectionHeader("Today's Schedule", "View Full Schedule →") {
                navController.navigate(Screen.StudentTimetable.route)
            }
            if (state.todaySlots.isEmpty()) {
                Text("No classes today", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            } else {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = SurfaceColor)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.todaySlots.forEach { (slot, subject) ->
                            Text("${slot.startTime}   ${subject?.name ?: slot.subjectId} (${slot.room})", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            // Attendance Alerts
            SectionHeader("Attendance Alerts")
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = SurfaceColor)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.lowAttendanceSubjects.isEmpty()) {
                        Text("No low attendance alerts.", style = MaterialTheme.typography.bodyLarge)
                    } else {
                        state.lowAttendanceSubjects.forEach { sub ->
                            Text("$sub (Low)", style = MaterialTheme.typography.bodyLarge, color = WarningColor)
                        }
                    }
                }
            }

            // News
            SectionHeader("News")
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = SurfaceColor)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Assignment 3 deadline extended", style = MaterialTheme.typography.bodyLarge)
                    Text("• End-Semester schedule released", style = MaterialTheme.typography.bodyLarge)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingDropdownItem(
                        label = "Language",
                        options = listOf("English", "Hindi"),
                        initialValue = "English"
                    )
                    SettingDropdownItem(
                        label = "Currency",
                        options = listOf("INR", "USD"),
                        initialValue = "INR"
                    )
                    SettingDropdownItem(
                        label = "Time-zone",
                        options = listOf("IST", "UTC"),
                        initialValue = "IST"
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}