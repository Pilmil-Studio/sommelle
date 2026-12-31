package fr.sommelle.shared

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import fr.sommelle.core.data.SommelleRepository
import fr.sommelle.core.data.create
import fr.sommelle.shared.ui.SommelleSharedApp
import platform.UIKit.UIViewController

/**
 * Point d'entrée UIKit/SwiftUI pour la coque iOS de Sommelle.
 */
fun MainViewController(appVersion: String = "?"): UIViewController = ComposeUIViewController {
    val repository = remember { SommelleRepository.create() }
    val platform = remember { createSommellePlatform() }
    val pdfExporter = remember { IosSleepReportPdfExporter() }
    SommelleSharedApp(
        repository = repository,
        platform = platform,
        pdfExporter = pdfExporter,
        appVersion = appVersion,
    )
}
