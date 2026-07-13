package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.DashboardScreen
import com.example.ui.PdfEditorScreen
import com.example.ui.ImageUpscalerScreen
import com.example.ui.BgRemoverScreen
import com.example.ui.OfficeConverterScreen
import com.example.ui.PptSlidesScreen
import com.example.ui.OcrScannerScreen
import com.example.ui.BatchProcessorScreen
import com.example.ui.PdfCabinetScreen
import com.example.viewmodel.SuiteViewModel

import androidx.activity.compose.BackHandler
import com.example.ui.PdfViewerScreen

class MainActivity : ComponentActivity() {
    private val viewModel: SuiteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle opening external PDF on initial launch
        handleIntent(intent)

        setContent {
            val themeMode by viewModel.theme.collectAsStateWithLifecycle()
            val isDarkTheme = when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            MyApplicationTheme(darkTheme = isDarkTheme) {
                val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

                // Intercept system back gestures & hardware buttons when not on DASHBOARD
                BackHandler(enabled = currentScreen != "DASHBOARD") {
                    val handled = viewModel.navigateBack()
                    if (!handled) {
                        viewModel.navigateTo("DASHBOARD")
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    // To respect edge-to-edge guidelines, the screens manage their own inner system paddings
                    when (currentScreen) {
                        "DASHBOARD" -> DashboardScreen(viewModel)
                        "PDF_EDITOR" -> PdfEditorScreen(viewModel)
                        "IMAGE_UPSCALER" -> ImageUpscalerScreen(viewModel)
                        "BG_REMOVER" -> BgRemoverScreen(viewModel)
                        "OFFICE_CONVERTER" -> OfficeConverterScreen(viewModel)
                        "PPT_SLIDES" -> PptSlidesScreen(viewModel)
                        "OCR_SCANNER" -> OcrScannerScreen(viewModel)
                        "BATCH_PROCESSOR" -> BatchProcessorScreen(viewModel)
                        "PDF_CABINET" -> PdfCabinetScreen(viewModel)
                        "PDF_VIEWER" -> PdfViewerScreen(viewModel)
                        "SETTINGS" -> com.example.ui.SettingsScreen(viewModel)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: android.content.Intent?) {
        if (intent == null) return
        val action = intent.action
        val type = intent.type

        if (android.content.Intent.ACTION_VIEW == action && type == "application/pdf") {
            intent.data?.let { uri ->
                viewModel.loadExternalPdf(this, uri)
            }
        } else if (android.content.Intent.ACTION_SEND == action && type == "application/pdf") {
            (intent.getParcelableExtra<android.os.Parcelable>(android.content.Intent.EXTRA_STREAM) as? android.net.Uri)?.let { uri ->
                viewModel.loadExternalPdf(this, uri)
            }
        }
    }
}
