package com.cholebhature.apnaims.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.QueryBuilder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.West
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.cholebhature.apnaims.R
import com.cholebhature.apnaims.data.ModuleOrderStorage

private data class ModuleItem(
    val titleRes: Int,
    val icon: ImageVector
)

private data class NewsItem(
    val tagRes: Int,
    val dateRes: Int,
    val titleRes: Int,
    val descRes: Int
)

private data class ActivityItem(
    val titleRes: Int,
    val descRes: Int,
    val timeRes: Int,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun AdminDashboardScreen(
    modifier: Modifier = Modifier,
    onSignOut: () -> Unit,
    onOpenSettings: () -> Unit,
    onAdmissionClick: () -> Unit,
    onHrClick: () -> Unit,
    onUnsupportedModuleClick: (Int) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val normalizedQuery = query.trim().lowercase()
    var draggedModuleTitleRes by remember { mutableStateOf<Int?>(null) }
    var draggedOffsetX by remember { mutableStateOf(0f) }
    var draggedOffsetY by remember { mutableStateOf(0f) }
    val moduleBounds = remember { mutableStateMapOf<Int, androidx.compose.ui.geometry.Rect>() }

    val defaultModules = remember {
        listOf(
            ModuleItem(R.string.module_admission, Icons.Outlined.AccountCircle),
            ModuleItem(R.string.module_hr, Icons.Outlined.Groups),
            ModuleItem(R.string.module_attendance, Icons.Outlined.CalendarMonth),
            ModuleItem(R.string.module_finance, Icons.Outlined.MonetizationOn),
            ModuleItem(R.string.module_timetable, Icons.Outlined.QueryBuilder),
            ModuleItem(R.string.module_exams, Icons.Outlined.Assignment),
            ModuleItem(R.string.module_messages, Icons.Outlined.ChatBubbleOutline),
            ModuleItem(R.string.module_news, Icons.Outlined.Newspaper)
        )
    }

    val modules = remember {
        val savedOrder = ModuleOrderStorage.load(context)
        val byTitle = defaultModules.associateBy { it.titleRes }

        val ordered = buildList {
            savedOrder.forEach { titleRes ->
                byTitle[titleRes]?.let { add(it) }
            }
            defaultModules.forEach { item ->
                if (none { it.titleRes == item.titleRes }) add(item)
            }
        }

        mutableStateListOf<ModuleItem>().apply { addAll(ordered) }
    }

    val latestNews = listOf(
        NewsItem(
            tagRes = R.string.news_tag_academics,
            dateRes = R.string.news_date_1,
            titleRes = R.string.news_title_1,
            descRes = R.string.news_desc_1
        ),
        NewsItem(
            tagRes = R.string.news_tag_events,
            dateRes = R.string.news_date_2,
            titleRes = R.string.news_title_2,
            descRes = R.string.news_desc_2
        )
    )

    val activities = listOf(
        ActivityItem(
            titleRes = R.string.activity_title_1,
            descRes = R.string.activity_desc_1,
            timeRes = R.string.activity_time_1,
            icon = Icons.Outlined.Badge,
            tint = Color(0xFF5C738A)
        ),
        ActivityItem(
            titleRes = R.string.activity_title_2,
            descRes = R.string.activity_desc_2,
            timeRes = R.string.activity_time_2,
            icon = Icons.Outlined.MonetizationOn,
            tint = Color(0xFFAE4F4B)
        ),
        ActivityItem(
            titleRes = R.string.activity_title_3,
            descRes = R.string.activity_desc_3,
            timeRes = R.string.activity_time_3,
            icon = Icons.Outlined.Article,
            tint = Color(0xFF767676)
        )
    )

    val filteredModules = modules.filter { module ->
        normalizedQuery.isBlank() || stringResource(module.titleRes).lowercase().contains(normalizedQuery)
    }

    val filteredNews = latestNews.filter { item ->
        normalizedQuery.isBlank() ||
            stringResource(item.titleRes).lowercase().contains(normalizedQuery) ||
            stringResource(item.descRes).lowercase().contains(normalizedQuery) ||
            stringResource(item.tagRes).lowercase().contains(normalizedQuery)
    }

    val filteredActivities = activities.filter { item ->
        normalizedQuery.isBlank() ||
            stringResource(item.titleRes).lowercase().contains(normalizedQuery) ||
            stringResource(item.descRes).lowercase().contains(normalizedQuery)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F0))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {}, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = null,
                    tint = Color(0xFF595959)
                )
            }

            Text(
                text = stringResource(R.string.dashboard_title),
                fontSize = 33.sp,
                lineHeight = 37.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2F363A),
                modifier = Modifier.padding(start = 4.dp)
            )

            IconButton(onClick = onOpenSettings, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = null,
                    tint = Color(0xFF5B6472)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onSignOut,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF666668)),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = stringResource(R.string.sign_out),
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = Color(0xFF7A7A7A)
                )
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.search_placeholder),
                    color = Color(0xFF6D6D6D),
                    fontSize = 14.sp
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedBorderColor = Color(0xFF83B7FF),
                unfocusedBorderColor = Color(0xFF83B7FF),
                focusedTextColor = Color(0xFF1C232D),
                unfocusedTextColor = Color(0xFF1C232D),
                cursorColor = Color(0xFF1C232D)
            ),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF6B6D72), Color(0xFF5F6268), Color(0xFF777A80))
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.admin_name),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.admin_role_badge),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .background(Color(0xFF8A8D93), RoundedCornerShape(3.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.admin_campus),
                            color = Color(0xFFE6E6E6),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        SectionCard(title = stringResource(R.string.section_all_modules)) {
            val canReorder = normalizedQuery.isBlank()

            if (canReorder) {
                Text(
                    text = "Long press and drag modules to change order",
                    color = Color(0xFF6A7078),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
            } else {
                Text(
                    text = "Clear search to reorder modules",
                    color = Color(0xFF6A7078),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (filteredModules.isEmpty()) {
                Text(
                    text = "No modules found for this search.",
                    color = Color(0xFF6A7078),
                    fontSize = 12.sp
                )
            }

            filteredModules.chunked(4).forEachIndexed { rowIndex, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { module ->
                        val moduleTitleRes = module.titleRes
                        val isBeingDragged = draggedModuleTitleRes == moduleTitleRes
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .zIndex(if (isBeingDragged) 1f else 0f)
                                .graphicsLayer {
                                    if (isBeingDragged) {
                                        translationX = draggedOffsetX
                                        translationY = draggedOffsetY
                                        scaleX = 1.07f
                                        scaleY = 1.07f
                                        alpha = 0.96f
                                        shadowElevation = 22f
                                    }
                                }
                                .onGloballyPositioned { coordinates ->
                                    moduleBounds[moduleTitleRes] = coordinates.boundsInRoot()
                                }
                                .pointerInput(canReorder, moduleTitleRes, modules.size) {
                                    if (!canReorder) return@pointerInput

                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            draggedModuleTitleRes = moduleTitleRes
                                            draggedOffsetX = 0f
                                            draggedOffsetY = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            draggedOffsetX += dragAmount.x
                                            draggedOffsetY += dragAmount.y
                                        },
                                        onDragEnd = {
                                            val fromIndex = modules.indexOfFirst { it.titleRes == moduleTitleRes }
                                            val sourceRect = moduleBounds[moduleTitleRes]
                                            if (fromIndex != -1 && sourceRect != null) {
                                                val droppedCenter = Offset(
                                                    x = sourceRect.center.x + draggedOffsetX,
                                                    y = sourceRect.center.y + draggedOffsetY
                                                )

                                                val targetTitleRes = moduleBounds
                                                    .minByOrNull { (_, rect) ->
                                                        val dx = rect.center.x - droppedCenter.x
                                                        val dy = rect.center.y - droppedCenter.y
                                                        dx * dx + dy * dy
                                                    }
                                                    ?.key

                                                if (targetTitleRes != null) {
                                                    val toIndex = modules.indexOfFirst { it.titleRes == targetTitleRes }
                                                    if (toIndex != -1 && toIndex != fromIndex) {
                                                        val moving = modules.removeAt(fromIndex)
                                                        modules.add(toIndex, moving)
                                                        ModuleOrderStorage.save(context, modules.map { it.titleRes })
                                                    }
                                                }
                                            }
                                            draggedModuleTitleRes = null
                                            draggedOffsetX = 0f
                                            draggedOffsetY = 0f
                                        },
                                        onDragCancel = {
                                            draggedModuleTitleRes = null
                                            draggedOffsetX = 0f
                                            draggedOffsetY = 0f
                                        }
                                    )
                                }
                                .clickable {
                                    if (module.titleRes == R.string.module_admission) {
                                        onAdmissionClick()
                                    } else if (module.titleRes == R.string.module_hr) {
                                        onHrClick()
                                    } else {
                                        onUnsupportedModuleClick(module.titleRes)
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(Color(0xFFF4F4F4), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = module.icon,
                                    contentDescription = null,
                                    tint = Color(0xFF5B6D82)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(module.titleRes),
                                color = Color(0xFF4C4C4C),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                if (rowIndex == 0) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(title = stringResource(R.string.section_latest_news)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredNews.isEmpty()) {
                    Text(
                        text = "No news items match your search.",
                        color = Color(0xFF6A7078),
                        fontSize = 12.sp
                    )
                }

                filteredNews.forEach { item ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F4F4)),
                        modifier = Modifier.width(260.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = stringResource(item.tagRes),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .background(Color(0xFF56657A), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(item.dateRes),
                                color = Color(0xFF5E636A),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(item.titleRes),
                                color = Color(0xFF2E3337),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(item.descRes),
                                color = Color(0xFF5D5D5D),
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SectionCard(title = stringResource(R.string.section_recent_activity), endIcon = Icons.Outlined.West) {
            if (filteredActivities.isEmpty()) {
                Text(
                    text = "No recent activities match your search.",
                    color = Color(0xFF6A7078),
                    fontSize = 12.sp
                )
            }

            filteredActivities.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFF4F4F4), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = item.tint
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(item.titleRes),
                            color = Color(0xFF33393E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(item.descRes),
                            color = Color(0xFF606060),
                            fontSize = 14.sp,
                            lineHeight = 18.sp
                        )
                    }
                    Text(
                        text = stringResource(item.timeRes),
                        color = Color(0xFF7A7A7A),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (index != filteredActivities.lastIndex) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun SectionCard(
    title: String,
    endIcon: ImageVector? = null,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF83B7FF), RoundedCornerShape(8.dp))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = Color(0xFF2F363A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                if (endIcon != null) {
                    Icon(
                        imageVector = endIcon,
                        contentDescription = null,
                        tint = Color(0xFF7A7A7A),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
