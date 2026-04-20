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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ims.app.data.repository.*
import com.ims.app.ui.components.*
import com.ims.app.ui.navigation.Screen
import com.ims.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    timetableRepo: TimetableRepository,
    navController: NavController,
    onLogout: () -> Unit
) {
    val vm: DashboardViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(c: Class<T>): T {
            @Suppress("UNCHECKED_CAST") return DashboardViewModel(timetableRepo) as T
        }
    })
    val state by vm.state.collectAsState()

    // State for Search / Quick Actions Dropdown
    var searchQuery by remember { mutableStateOf("") }
    var searchExpanded by remember { mutableStateOf(false) }
    
    // Map of Action Labels to their corresponding navigation logic
    val quickActions = listOf(
        "Mark Attendance" to { navController.navigate(Screen.SelectBatch.route) },
        "View Report" to { navController.navigate(Screen.AttendanceReport.build("b1")) }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Greetings, Prof. ${state.userName.split(" ").first()}", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.Notifications, "Notifications") }
                    IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, "Logout") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.TeacherDashboard.route) },
        containerColor = Background
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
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
                        searchExpanded = true // Keep menu open while typing
                    },
                    placeholder = { Text("Search Modules...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .menuAnchor(), // Connects the text field to the dropdown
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

                // Filter actions based on what the user types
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
                                    searchQuery = "" // Reset search
                                    searchExpanded = false // Close menu
                                    action() // Trigger navigation
                                }
                            )
                        }
                    }
                }
            }

            // Stat cards
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Default.CalendarToday, "Classes Today",
                    state.todaySlots.size.toString(), Primary, Modifier.weight(1f))
                StatCard(Icons.Default.Assignment, "Pending",
                    "2", Accent, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(Icons.Default.CheckCircle, "Weekly Attendance", "86%", SuccessColor, Modifier.weight(1f))
                StatCard(Icons.Default.Notifications, "Unread Updates", "3", WarningColor, Modifier.weight(1f))
            }

            // Quick actions
            SectionHeader("Quick Actions")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { navController.navigate(Screen.SelectBatch.route) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary.copy(0.1f), contentColor = Primary)
                ) { Text("Mark Attendance") }

                Button(
                    onClick = { navController.navigate(Screen.AttendanceReport.build("b1")) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary.copy(0.1f), contentColor = Primary)
                ) { Text("View Report") }
            }

            // News
            SectionHeader("News")
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor)
            ) {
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
                        label = "Country",
                        options = listOf("India", "USA"),
                        initialValue = "India"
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

@Composable
fun SettingDropdownItem(
    label: String,
    options: List<String>,
    initialValue: String
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedOption by remember { mutableStateOf(initialValue) }

    Box(modifier = Modifier.wrapContentSize(Alignment.TopStart)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { expanded = true }
        ) {
            Text(
                text = "$label: $selectedOption",
                style = MaterialTheme.typography.bodySmall
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Select $label",
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { selection ->
                DropdownMenuItem(
                    text = { Text(selection) },
                    onClick = {
                        selectedOption = selection
                        expanded = false
                    }
                )
            }
        }
    }
}
