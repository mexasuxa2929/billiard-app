package org.mexa.clube.domain

import java.awt.BasicStroke
import java.awt.Color
import java.awt.RenderingHints
import java.awt.SystemTray
import java.awt.Toolkit
import java.awt.TrayIcon
import java.awt.image.BufferedImage

/**
 * Tizim tepsisi orqali bildirishnoma ko'rsatadi va ovozli signal beradi.
 * Linux/Windows/macOS da tray mavjud bo'lmasa — faqat ovoz qoladi.
 */
actual fun notifyAlert(title: String, message: String) {
    playBeep()
    sendTrayNotification(title, message)
}

private fun playBeep() {
    runCatching { Toolkit.getDefaultToolkit().beep() }
}

private fun sendTrayNotification(title: String, message: String) {
    runCatching {
        if (!SystemTray.isSupported()) return
        val tray = SystemTray.getSystemTray()
        val size = tray.trayIconSize ?: java.awt.Dimension(16, 16)
        val w = size.width.coerceAtLeast(16)
        val h = size.height.coerceAtLeast(16)
        val icon = TrayIcon(trayIconImage(w, h), "Billiard Club Manager").apply { isImageAutoSize = true }
        tray.add(icon)
        icon.displayMessage(title, message, TrayIcon.MessageType.INFO)
        // Bildirishnoma ko'ringach tray ikonkasini olib tashlaymiz.
        Thread {
            runCatching { Thread.sleep(10_000) }
            runCatching { tray.remove(icon) }
        }.apply { isDaemon = true }.start()
    }
}

/** Kichik qizil doira ichida «!» — tray ikonkasi. */
private fun trayIconImage(w: Int, h: Int): BufferedImage {
    val img = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
    val g = img.createGraphics()
    runCatching {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(0xE5, 0x3E, 0x3E)
        g.fillOval(1, 1, w - 2, h - 2)
        g.color = Color.WHITE
        g.stroke = BasicStroke((h / 8f).coerceAtLeast(1f))
        val cx = w / 2
        g.drawLine(cx, h / 4, cx, (h * 3) / 5)
        g.fillOval(cx - w / 12, (h * 4) / 5 - h / 12, (w / 6).coerceAtLeast(2), (h / 6).coerceAtLeast(2))
    }
    g.dispose()
    return img
}
