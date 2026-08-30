package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.viewmodel.ActiveModalSheet
import com.example.viewmodel.CapCutViewModel

enum class MainNavTab(val label: String, val icon: ImageVector) {
    EDIT("Edit", Icons.Default.ContentCut),
    TEMPLATES("Templates", Icons.Default.AutoAwesomeMotion),
    ME("Me", Icons.Default.Person)
}

@Composable
fun MainScreen(
    viewModel: CapCutViewModel,
    modifier: Modifier = Modifier
) {
    var currentNavTab by remember { mutableStateOf(MainNavTab.EDIT) }
    var isEditorOpen by remember { mutableStateOf(false) }

    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val trendingTemplates by viewModel.trendingTemplates.collectAsStateWithLifecycle()

    if (isEditorOpen) {
        EditorScreen(
            viewModel = viewModel,
            onBackToHome = {
                viewModel.pausePlayback()
                isEditorOpen = false
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = CapCutSurface,
                    contentColor = CapCutCyan,
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MainNavTab.values().forEach { tab ->
                        val isSelected = tab == currentNavTab
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentNavTab = tab },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = if (isSelected) CapCutCyan else CapCutTextTertiary
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    color = if (isSelected) CapCutCyan else CapCutTextTertiary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = CapCutSurfaceLight
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name}")
                        )
                    }
                }
            },
            containerColor = CapCutBackground
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (currentNavTab) {
                    MainNavTab.EDIT -> {
                        HomeScreen(
                            projects = projects,
                            onNewProject = {
                                viewModel.createNewProject()
                                isEditorOpen = true
                            },
                            onOpenProject = { project ->
                                viewModel.openProject(project)
                                isEditorOpen = true
                            },
                            onDeleteProject = { id -> viewModel.deleteProject(id) },
                            onOpenAutoCaptionsTool = {
                                viewModel.createNewProject("Auto-Captions Project")
                                isEditorOpen = true
                                viewModel.openModal(ActiveModalSheet.AUTO_CAPTIONS_AI)
                            },
                            onOpenTeleprompterTool = {
                                viewModel.createNewProject("Teleprompter Recording")
                                isEditorOpen = true
                                viewModel.openModal(ActiveModalSheet.TELEPROMPTER_AI)
                            },
                            onOpenTemplatesTab = { currentNavTab = MainNavTab.TEMPLATES }
                        )
                    }
                    MainNavTab.TEMPLATES -> {
                        TemplatesScreen(
                            templates = trendingTemplates,
                            onUseTemplate = { template ->
                                viewModel.useTemplate(template)
                                isEditorOpen = true
                            }
                        )
                    }
                    MainNavTab.ME -> {
                        ProfileScreen()
                    }
                }
            }
        }
    }
}
