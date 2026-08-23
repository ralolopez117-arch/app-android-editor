package com.example.data.repository

import com.example.data.PresetsCatalog
import com.example.data.db.ProjectDao
import com.example.data.model.AspectRatio
import com.example.data.model.ExportResolution
import com.example.data.model.ProjectEntity
import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val projectDao: ProjectDao) {

    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    suspend fun getProject(id: String): ProjectEntity? = projectDao.getProjectById(id)

    suspend fun saveProject(project: ProjectEntity) {
        projectDao.insertProject(project.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProject(id: String) {
        projectDao.deleteProjectById(id)
    }

    suspend fun ensureInitialData() {
        if (projectDao.getProjectCount() == 0) {
            val starterClips = PresetsCatalog.createDefaultProjectClips()
            val initialProject = ProjectEntity(
                id = "project_starter_1",
                title = "Cyberpunk TikTok Reel 🔥",
                aspectRatio = AspectRatio.NINE_SIXTEEN.name,
                resolution = ExportResolution.FHD_1080P.name,
                fps = 60,
                durationMs = 11000L,
                thumbnailRes = "sample_cyber_city",
                clipsJson = PresetsCatalog.serializeClips(starterClips)
            )

            val starterClips2 = PresetsCatalog.createDefaultProjectClips()
            val secondProject = ProjectEntity(
                id = "project_starter_2",
                title = "Golden Sunset Vlog 4K ✨",
                aspectRatio = AspectRatio.NINE_SIXTEEN.name,
                resolution = ExportResolution.UHD_4K.name,
                fps = 30,
                durationMs = 12000L,
                thumbnailRes = "sample_vlog_sunset",
                clipsJson = PresetsCatalog.serializeClips(starterClips2)
            )

            projectDao.insertProject(initialProject)
            projectDao.insertProject(secondProject)
        }
    }
}
