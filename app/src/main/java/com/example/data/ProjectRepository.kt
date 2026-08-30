package com.example.data

import com.example.R
import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val projectDao: ProjectDao) {

    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    fun getProject(id: Long): Flow<ProjectEntity?> = projectDao.getProjectById(id)

    suspend fun saveProject(project: ProjectEntity): Long {
        return if (project.id == 0L) {
            projectDao.insertProject(project)
        } else {
            projectDao.updateProject(project)
            project.id
        }
    }

    suspend fun deleteProject(id: Long) {
        projectDao.deleteProjectById(id)
    }

    suspend fun seedInitialProjectsIfEmpty() {
        val initialProjects = listOf(
            ProjectEntity(
                title = "Cyberpunk TikTok Edit",
                totalDurationMs = 12000L,
                resolution = "1080P",
                fps = 60,
                aspectRatioName = "RATIO_9_16",
                coverResId = R.drawable.img_project_thumb_1,
                clipsCount = 3,
                lastModified = System.currentTimeMillis() - 3600000L
            ),
            ProjectEntity(
                title = "Summer Travel Vlog 2026",
                totalDurationMs = 18500L,
                resolution = "4K UHD",
                fps = 60,
                aspectRatioName = "RATIO_9_16",
                coverResId = R.drawable.img_project_thumb_2,
                clipsCount = 5,
                lastModified = System.currentTimeMillis() - 86400000L
            ),
            ProjectEntity(
                title = "Street Dance Velocity Drop",
                totalDurationMs = 8000L,
                resolution = "1080P",
                fps = 60,
                aspectRatioName = "RATIO_9_16",
                coverResId = R.drawable.img_project_thumb_3,
                clipsCount = 4,
                lastModified = System.currentTimeMillis() - 172800000L
            )
        )
        for (project in initialProjects) {
            projectDao.insertProject(project)
        }
    }
}
