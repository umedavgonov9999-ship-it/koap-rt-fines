package com.example.tajikistanfines

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Fine(
    val id: String,
    val carNumber: String,
    val date: String,
    val location: String,
    val articleCode: String,
    val title: String,
    val amountTjs: Double,
    val isPaid: Boolean,
    val hasDiscount50: Boolean
)

data class KoapArticle(
    val code: String,
    val title: String,
    val description: String,
    val penaltyText: String
)

object MockData {
    val fines = listOf(
        Fine(
            id = "F-1001",
            carNumber = "1234AB01",
            date = "18.12.2026 14:22",
            location = "г. Душанбе, пр. Рудаки",
            articleCode = "ст. 328 ч. 1",
            title = "Превышение скорости движения",
            amountTjs = 150.0,
            isPaid = false,
            hasDiscount50 = true
        ),
        Fine(
            id = "F-1002",
            carNumber = "1234AB01",
            date = "05.12.2026 09:10",
            location = "г. Душанбе, ул. Исмоили Сомони",
            articleCode = "ст. 319 ч. 1",
            title = "Непристёгнутый ремень безопасности",
            amountTjs = 75.0,
            isPaid = true,
            hasDiscount50 = false
        )
    )

    val koapArticles = listOf(
        KoapArticle(
            code = "ст. 319",
            title = "Ремень безопасности",
            description = "Управление транспортным средством водителем, не пристёгнутым ремнём безопасности.",
            penaltyText = "1 показатель для расчётов (75 сомони в 2026 г.)"
        ),
        KoapArticle(
            code = "ст. 328",
            title = "Превышение скорости",
            description = "Превышение установленной скорости движения транспортного средства.",
            penaltyText = "От 2 показателей для расчётов"
        ),
        KoapArticle(
            code = "ст. 331",
            title = "Красный сигнал светофора",
            description = "Проезд на запрещающий сигнал светофора или невыполнение требования знака «Стоп».",
            penaltyText = "Зависит от текущего показателя для расчётов"
        )
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContent {
                MaterialTheme(colorScheme = lightColorScheme()) {
                    FinesApp()
                }
            }
        } catch (e: Throwable) {
            val tv = TextView(this).apply {
                text = "Ошибка запуска:\n\n${e.javaClass.simpleName}: ${e.message}"
                textSize = 16f
                setPadding(40, 120, 40, 40)
            }
            setContentView(tv)
        }
    }
}

@Composable
fun FinesApp() {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Штрафы") },
                    icon = { Text("🚗") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("КоАП РТ") },
                    icon = { Text("📚") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (selectedTab == 0) {
                SearchFinesScreen()
            } else {
                KoapScreen()
            }
        }
    }
}

@Composable
fun SearchFinesScreen() {
    val context = LocalContext.current
    var carNumber by remember { mutableStateOf("1234AB01") }
    var searchResults by remember { mutableStateOf<List<Fine>>(emptyList()) }
    var hasSearched by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Проверка штрафов ПДД РТ",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = carNumber,
            onValueChange = { carNumber = it.uppercase().take(8) },
            label = { Text("Госномер (напр. 1234AB01)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val query = carNumber.trim().uppercase()
                searchResults = MockData.fines.filter { it.carNumber == query }
                hasSearched = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Проверить номер")
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (hasSearched && searchResults.isEmpty()) {
            Text(
                text = "Штрафы для номера $carNumber не найдены.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(searchResults) { fine ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(fine.articleCode, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (fine.isPaid) "Оплачен" else "Не оплачен",
                                    color = if (fine.isPaid) Color(0xFF2E7D32) else Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(fine.title, style = MaterialTheme.typography.titleMedium)
                            Text("Дата: ${fine.date}", style = MaterialTheme.typography.bodySmall)
                            Text("Место: ${fine.location}", style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))

                            val finalAmount = if (!fine.isPaid && fine.hasDiscount50) fine.amountTjs / 2 else fine.amountTjs
                            Text(
                                text = "Сумма: $finalAmount сомони" + if (!fine.isPaid && fine.hasDiscount50) " (скидка 50%)" else "",
                                fontWeight = FontWeight.SemiBold
                            )

                            if (!fine.isPaid) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        Toast.makeText(
                                            context,
                                            "Переход к оплате $finalAmount сомони (Alif / DC Next)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Оплатить штраф")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KoapScreen() {
    var search by remember { mutableStateOf("") }
    val filtered = MockData.koapArticles.filter {
        it.code.contains(search, ignoreCase = true) ||
            it.title.contains(search, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Справочник КоАП РТ",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Поиск по статье или слову") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filtered) { article ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${article.code} — ${article.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(article.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Штраф: ${article.penaltyText}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
