package com.example.lesson_complexnavigation.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.core.net.toUri
import com.example.lesson_complexnavigation.activity.StudentCardActivity
import com.example.lesson_complexnavigation.model.Course

object IntentActions {

    // Шаг 1 — Формируем неявный Intent с действием ACTION_SEND (тип text/plain) и оборачиваем его
    // в Intent.createChooser, чтобы открыть системную шторку «Поделиться».
    // Можно перейти в AppScreens.kt (функция CourseDetailsScreen) для просмотра вызова этой кнопки
    fun shareCourse(context: Context, course: Course) {
        val shareText = buildString {
            appendLine("Рекомендую курс: «${course.title}»")
            appendLine("Категория: ${course.category} (${course.durationHours} ч.)")
            appendLine(course.description)
            append("Подробнее: ${course.docUrl}")
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, course.title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }

        val chooserIntent = Intent.createChooser(sendIntent, "Поделиться курсом через...")
        safeStartActivity(context, chooserIntent)
    }

    // Шаг 2 — Открываем внешнюю веб-ссылку в браузере телефона через неявный Intent ACTION_VIEW (схема https://)
    fun openWebPage(context: Context, url: String) {
        val webIntent = Intent(Intent.ACTION_VIEW, url.toUri())
        safeStartActivity(context, webIntent)
    }

    // Шаг 3 — Передаём номер телефона в системное приложение «Телефон» через ACTION_DIAL (схема tel:).
    // В отличие от ACTION_CALL, этот вариант безопасен и не требует запроса разрешения CALL_PHONE
    fun dialPhone(context: Context, phoneNumber: String) {
        val dialIntent = Intent(Intent.ACTION_DIAL, "tel:$phoneNumber".toUri())
        safeStartActivity(context, dialIntent)
    }

    // Шаг 4 — Создаём письмо через ACTION_SENDTO со схемой mailto:, чтобы система предложила только почтовые клиенты,
    // и заранее подставляем адрес получателя, тему и имя студента из DataStore
    fun sendSupportEmail(context: Context, studentName: String) {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = "mailto:".toUri()
            putExtra(Intent.EXTRA_EMAIL, arrayOf("dean-office@university.edu"))
            putExtra(Intent.EXTRA_SUBJECT, "Вопрос от студента: $studentName")
            putExtra(
                Intent.EXTRA_TEXT,
                "Здравствуйте!\nМеня зовут $studentName, пишу из учебного приложения по Android.\n\n"
            )
        }
        safeStartActivity(
            context = context,
            intent = emailIntent,
            errorMessage = "На устройстве не найден почтовый клиент"
        )
    }

    // Шаг 5 — Кодируем адрес в URI со схемой geo:0,0?q=... и запускаем поиск точки в приложении карт через ACTION_VIEW
    fun openCampusOnMap(context: Context, addressQuery: String) {
        val encodedQuery = Uri.encode(addressQuery)
        val geoUri = "geo:0,0?q=$encodedQuery".toUri()
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
        safeStartActivity(
            context = context,
            intent = mapIntent,
            errorMessage = "Приложение карт не установлено"
        )
    }

    // Шаг 6 — Открываем системный экран настроек именно нашего приложения по его packageName
    // через действие Settings.ACTION_APPLICATION_DETAILS_SETTINGS
    fun openAppSystemSettings(context: Context) {
        val settingsIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
        safeStartActivity(context, settingsIntent)
    }

    // Шаг 7 — Создаём ЯВНЫЙ Intent с указанием конкретного класса StudentCardActivity::class.java
    // и упаковываем имя студента и счётчик курсов в Bundle через putExtra.
    // Можно перейти в StudentCardActivity.kt для просмотра чтения этих аргументов во второй Activity
    fun openStudentCardActivity(
        context: Context,
        studentName: String,
        favoritesCount: Int
    ) {
        val explicitIntent = Intent(context, StudentCardActivity::class.java).apply {
            putExtra(StudentCardActivity.EXTRA_STUDENT_NAME, studentName)
            putExtra(StudentCardActivity.EXTRA_FAVORITES_COUNT, favoritesCount)
        }
        context.startActivity(explicitIntent)
    }

    // Шаг 8 — Запускаем внешний Intent внутри блока try-catch (актуальная практика Google для Android 11+):
    // если подходящего приложения на телефоне нет, показываем Toast вместо аварийного закрытия
    private fun safeStartActivity(
        context: Context,
        intent: Intent,
        errorMessage: String = "Не найдено приложение для выполнения действия"
    ) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }
}
