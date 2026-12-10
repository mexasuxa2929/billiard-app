package org.mexa.clube.domain

/**
 * Stol eslatmasi (budilnik) uchun tizim bildirishnomasi va ovozli signal.
 * Bildirishnoma imkoni bo'lmasa ham dastur ishlashda davom etadi.
 */
expect fun notifyAlert(title: String, message: String)
