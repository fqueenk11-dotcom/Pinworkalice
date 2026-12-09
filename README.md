PinBoard - доска с листочками и почасовыми напоминаниями.
Kotlin, Jetpack Compose, Material 3. minSdk 33 (Android 13+), без интернета.

Сборка APK: GitHub Actions (файл .github/workflows/build.yml), команда `gradle assembleDebug`.
Данные: JSON-файл во внутренней памяти (notes.json).
Напоминания: один AlarmManager.setAndAllowWhileIdle на ближайшее время + пересчёт при загрузке,
смене времени, обновлении приложения. Точность не гарантируется системой (Doze может сдвинуть на минуты).
