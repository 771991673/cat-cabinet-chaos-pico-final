package com.catcabinet.chaos

import android.app.Application
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.Toolbar
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Stage
import com.pico.spatial.ui.foundation.dsl.launch
import com.pico.spatial.ui.platform.containers.LocalSpatialNavigator
import com.pico.spatial.ui.platform.containers.OpenStageResult
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.stub.SpatialLaunchActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private const val INPUT_STAGE = "CatCabinetControllers"

class LaunchActivity : SpatialLaunchActivity()

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val controllers = Controllers()
        launch {
            DefaultWindowContainer {
                PicoTheme {
                    GameWindow(controllers)
                    ControlsToolbar(controllers)
                }
            }

            // Only the input provider requires Full Space. The window and
            // its WebGL context stay alive when the mixed Stage opens.
            Stage(id = INPUT_STAGE) {
                val navigator = LocalSpatialNavigator.current
                DisposableEffect(controllers) {
                    controllers.start()
                    onDispose { controllers.stop() }
                }
                LaunchedEffect(controllers.windowOpen, controllers.failed) {
                    if (!controllers.windowOpen || controllers.failed) navigator.closeStage()
                }
            }
        }
    }
}

@Composable
private fun ControlsToolbar(controllers: Controllers) {
    val navigator = LocalSpatialNavigator.current
    val scope = rememberCoroutineScope()
    var switching by remember { mutableStateOf(false) }
    Toolbar {
        if (controllers.failed) Text(stringResource(R.string.gamepad_unavailable))
        if (controllers.active) Text(stringResource(R.string.gamepad_help))
        Button(enabled = !switching, onClick = {
            if (switching) return@Button
            switching = true
            controllers.failed = false
            scope.launch {
                try {
                    if (controllers.active) {
                        navigator.closeStage()
                    } else if (navigator.openStage(INPUT_STAGE, StageStyle.Mixed) != OpenStageResult.Allowed) {
                        controllers.failed = true
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w("CatCabinet", "Cannot switch controller mode", e)
                    controllers.failed = true
                } finally {
                    switching = false
                }
            }
        }) {
            Text(stringResource(when {
                switching -> R.string.switching
                controllers.active -> R.string.exit_gamepad
                else -> R.string.enter_gamepad
            }))
        }
    }
}
