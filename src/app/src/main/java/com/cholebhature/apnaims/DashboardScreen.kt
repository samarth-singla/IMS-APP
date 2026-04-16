package com.cholebhature.apnaims

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cholebhature.apnaims.ui.theme.GrayPlaceholder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(onModuleClick: (String) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = "",
                        onValueChange = {},
                        placeholder = { Text("Search...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = GrayPlaceholder,
                            unfocusedContainerColor = GrayPlaceholder,
                            disabledContainerColor = GrayPlaceholder,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text(
                    "All Modules",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                val modules = listOf(
                    "Admission", "HR", "Attendance", "Finance",
                    "Timetable", "Exams", "Messages", "News"
                )
                
                // Using a Column with rows to simulate a grid inside LazyColumn or just fixed height grid
                // For simplicity in a scrollable list, we can use a Box with fixed height or a custom layout
                ModuleGrid(modules, onModuleClick)
            }

            item {
                Text(
                    "Latest News",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                repeat(2) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .padding(bottom = 8.dp)
                            .background(GrayPlaceholder, RoundedCornerShape(12.dp))
                    )
                }
            }

            item {
                Text(
                    "Recent Activity",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .padding(bottom = 8.dp)
                            .background(GrayPlaceholder, RoundedCornerShape(12.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun ModuleGrid(modules: List<String>, onModuleClick: (String) -> Unit) {
    // 4x2 grid
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (i in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (j in 0 until 4) {
                    val index = i * 4 + j
                    if (index < modules.size) {
                        val module = modules[index]
                        ModuleCard(
                            name = module,
                            modifier = Modifier.weight(1f),
                            onClick = { onModuleClick(module) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModuleCard(name: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .background(GrayPlaceholder, RoundedCornerShape(12.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(name, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}
