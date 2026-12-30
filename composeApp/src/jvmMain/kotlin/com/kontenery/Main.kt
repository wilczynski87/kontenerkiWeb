package com.kontenery

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import javax.imageio.ImageIO

fun main() {
    System.setProperty("kotlinx.coroutines.fast.service.loader", "false")
    val icon = ImageIO.read(
        checkNotNull(Thread.currentThread().contextClassLoader.getResource("icon.png")),
    ).toPainter()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Kontenerki",
            icon = icon,
            state = rememberWindowState(width = 1280.dp, height = 800.dp),
        ) {
            // Na Linuksie płótno Compose bywa przesunięte w górę pod pasek tytułu.
            // Odsuwamy treść o wysokość dekoracji, żeby „Menu” i lista były w całości widoczne.
            var titleBarInsetPx by remember { mutableIntStateOf(window.insets.top) }
            DisposableEffect(window) {
                val listener = object : ComponentAdapter() {
                    override fun componentResized(e: ComponentEvent?) {
                        titleBarInsetPx = window.insets.top
                    }

                    override fun componentShown(e: ComponentEvent?) {
                        titleBarInsetPx = window.insets.top
                    }
                }
                window.addComponentListener(listener)
                titleBarInsetPx = window.insets.top
                onDispose { window.removeComponentListener(listener) }
            }
            val titleBarInset = with(LocalDensity.current) { titleBarInsetPx.toDp() }
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(top = titleBarInset),
            ) {
                App()
            }
        }
    }
}
