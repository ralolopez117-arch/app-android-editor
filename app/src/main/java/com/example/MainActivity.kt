package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.model.ProjectEntity
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.ProjectsListScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.VideoEditorViewModel

class MainActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      MyApplicationTheme {
        val viewModel: VideoEditorViewModel = viewModel()
        NovaCutApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun NovaCutApp(
  viewModel: VideoEditorViewModel,
  navController: NavHostController = rememberNavController(),
  modifier: Modifier = Modifier
) {
  val projects by viewModel.projects.collectAsState()

  NavHost(
    navController = navController,
    startDestination = "projects_list",
    modifier = modifier.fillMaxSize(),
    enterTransition = { fadeIn(animationSpec = tween(250)) },
    exitTransition = { fadeOut(animationSpec = tween(200)) }
  ) {
    composable("projects_list") {
      ProjectsListScreen(
        projects = projects,
        onCreateNewProject = {
          viewModel.createNewProject("NovaCut Project ${System.currentTimeMillis() % 1000}")
          navController.navigate("editor")
        },
        onOpenProject = { project ->
          viewModel.openProject(project)
          navController.navigate("editor")
        },
        onDeleteProject = { projectId ->
          viewModel.deleteProject(projectId)
        }
      )
    }

    composable("editor") {
      EditorScreen(
        viewModel = viewModel,
        onNavigateBack = {
          viewModel.closeProject()
          navController.popBackStack()
        }
      )
    }
  }
}
