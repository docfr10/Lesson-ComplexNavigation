package com.example.lesson_complexnavigation.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lesson_complexnavigation.ui.theme.LessonComplexNavigationTheme

class StudentCardActivity : ComponentActivity() {

    // Шаг 1 — Объявляем константы ключей для передачи данных через Intent.
    // Можно перейти в IntentActions.kt (функция openStudentCardActivity) для просмотра записи значений по этим ключам
    companion object {
        const val EXTRA_STUDENT_NAME = "extra_student_name"
        const val EXTRA_FAVORITES_COUNT = "extra_favorites_count"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Шаг 2 — Извлекаем присланные из первой Activity данные с помощью getStringExtra и getIntExtra
        val studentName = intent.getStringExtra(EXTRA_STUDENT_NAME) ?: "Студент"
        val favoritesCount = intent.getIntExtra(EXTRA_FAVORITES_COUNT, 0)

        // Шаг 3 — Отрисовываем Compose-экран второй Activity и передаём системный метод finish() для её закрытия.
        // Можно перейти в AndroidManifest.xml для просмотра регистрации StudentCardActivity
        setContent {
            LessonComplexNavigationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StudentPassContent(
                        studentName = studentName,
                        favoritesCount = favoritesCount,
                        onCloseClick = { finish() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Шаг 4 — Отображаем карточку электронного студенческого билета с полученными через явный Intent параметрами
@Composable
private fun StudentPassContent(
    studentName: String,
    favoritesCount: Int,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Вторая Activity (Явный Intent)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ЭЛЕКТРОННЫЙ СТУДЕНЧЕСКИЙ",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = studentName,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Выбрано курсов к изучению: $favoritesCount",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Button(
            onClick = onCloseClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Закрыть пропуск (finish)")
        }
    }
}
