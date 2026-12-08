package ru.investstanko.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri

private val Navy = Color(0xFF142B49)
private val Blue = Color(0xFF1F5B96)
private val Canvas = Color(0xFFF3F6FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { InvestStankoApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestStankoApp() {
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Главная") }
    var selectedSite by remember { mutableStateOf("Все сайты") }
    var pageUrl by remember { mutableStateOf<String?>(null) }
    var favorites by remember { mutableStateOf(setOf<String>()) }

    val categories = listOf(
        "Токарные станки", "Фрезерные станки", "Сверлильные станки",
        "Расточные станки", "Шлифовальные станки", "Обрабатывающие центры",
        "Токарные патроны", "Тиски и оснастка", "Режущий инструмент",
        "Кузнечно-прессовое оборудование", "Ремонт и модернизация"
    )

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Navy, secondary = Blue, background = Canvas)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("ИНВЕСТ-СТАНКО", fontWeight = FontWeight.Black, color = Navy, fontSize = 19.sp)
                            Text("ОБОРУДОВАНИЕ • ОСНАСТКА • ИНСТРУМЕНТ", fontSize = 9.sp, color = Blue)
                        }
                    },
                    actions = {
                        IconButton(onClick = { tab = "Контакты"; pageUrl = null }) {
                            Icon(Icons.Default.Call, contentDescription = "Контакты", tint = Navy)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf(
                        Triple("Главная", Icons.Default.Home, "Главная"),
                        Triple("Каталог", Icons.Default.Category, "Каталог"),
                        Triple("Избранное", Icons.Default.Favorite, "Избранное"),
                        Triple("Контакты", Icons.Default.Call, "Контакты")
                    ).forEach { (label, icon, key) ->
                        NavigationBarItem(
                            selected = tab == key,
                            onClick = { tab = key; pageUrl = null },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            },
            containerColor = Canvas
        ) { padding ->
            if (pageUrl != null) {
                WebsitePage(url = pageUrl!!, modifier = Modifier.padding(padding))
            } else {
                when (tab) {
                    "Главная" -> HomeScreen(
                        query, { query = it }, categories,
                        onSearch = { tab = "Поиск" },
                        onCategory = { query = it; tab = "Поиск" },
                        modifier = Modifier.padding(padding)
                    )
                    "Каталог" -> CatalogScreen(categories, { query = it; tab = "Поиск" }, Modifier.padding(padding))
                    "Избранное" -> SimpleScreen("Избранное", "Сохраняйте интересующие позиции из каталога.", Modifier.padding(padding))
                    "Контакты" -> ContactsScreen(Modifier.padding(padding))
                    "Поиск" -> SearchScreen(
                        query, { query = it }, selectedSite, { selectedSite = it },
                        onOpen = { pageUrl = it }, modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    query: String, onQuery: (String) -> Unit, categories: List<String>,
    onSearch: () -> Unit, onCategory: (String) -> Unit, modifier: Modifier = Modifier
) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item { Spacer(Modifier.height(16.dp)) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Navy), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text("ТЕХНОЛОГИИ ДЛЯ ПРОИЗВОДСТВА", color = Color(0xFFBFD8F2), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Станки. Оснастка. Решения.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Подбор оборудования, поставка, ремонт и модернизация.", color = Color.White.copy(alpha = .86f), fontSize = 13.sp)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
        item {
            OutlinedTextField(
                value = query, onValueChange = onQuery,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Модель, артикул или название") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { IconButton(onClick = onSearch) { Icon(Icons.Default.ArrowForward, null) } },
                singleLine = true, shape = RoundedCornerShape(14.dp)
            )
        }
        item { Spacer(Modifier.height(18.dp)); Text("Каталог продукции", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Navy) }
        items(categories.size) { i ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onCategory(categories[i]) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, null, tint = Blue)
                    Spacer(Modifier.width(12.dp))
                    Text(categories[i], Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Icon(Icons.Default.ChevronRight, null, tint = Blue)
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
        item {
            Text("Быстрый доступ к сайтам", fontWeight = FontWeight.Bold, color = Navy, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text("Каталог и подробные карточки товаров открываются на официальных ресурсах компании.", fontSize = 12.sp, color = Color.Gray)
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun CatalogScreen(categories: List<String>, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("Каталог продукции", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("Выберите направление или найдите конкретную модель.", color = Color.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(categories.size) { i ->
                ListItem(
                    headlineContent = { Text(categories[i], fontWeight = FontWeight.Medium) },
                    leadingContent = { Icon(Icons.Default.Build, null, tint = Blue) },
                    trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                    modifier = Modifier.clickable { onPick(categories[i]) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun SearchScreen(
    query: String, onQuery: (String) -> Unit, site: String, onSite: (String) -> Unit,
    onOpen: (String) -> Unit, modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Text("Поиск по каталогам", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Например: патрон 250 мм, 2С132") },
            leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true
        )
        Spacer(Modifier.height(10.dp))
        Text("Искать на:", fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Все сайты", "investstanok.ru", "investstanko.ru").forEach {
                FilterChip(selected = site == it, onClick = { onSite(it) }, label = { Text(it) })
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                val q = Uri.encode(query.trim())
                val domains = when (site) {
                    "investstanok.ru" -> "site:investstanok.ru"
                    "investstanko.ru" -> "site:investstanko.ru"
                    else -> "(site:investstanok.ru OR site:investstanko.ru)"
                }
                onOpen("https://www.google.com/search?q=" + Uri.encode("$domains $query"))
            },
            enabled = query.isNotBlank(), modifier = Modifier.fillMaxWidth()
        ) { Icon(Icons.Default.Search, null); Spacer(Modifier.width(8.dp)); Text("Найти товары") }
        Spacer(Modifier.height(16.dp))
        Text("Поиск выполняется по индексируемым страницам обоих доменов. Для точного поиска по всем характеристикам потребуется подключить выгрузку каталога/API сайта.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun ContactsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("Связаться с Инвест-Станко", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
        Spacer(Modifier.height(14.dp))
        Text("Официальный сайт", fontWeight = FontWeight.Bold)
        Text("investstanok.ru", color = Blue)
        Spacer(Modifier.height(12.dp))
        Text("Телефон, опубликованный в каталоге выставки «Металлообработка-2026»:", fontSize = 13.sp)
        Text("+7 (967) 051-44-23", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy)
        Spacer(Modifier.height(12.dp))
        Text("Электронная почта: byhovskij@investstanok.ru", fontSize = 14.sp)
        Spacer(Modifier.height(20.dp))
        Button(onClick = {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+79670514423"))
            context.startActivity(intent)
        }, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Call, null); Spacer(Modifier.width(8.dp)); Text("Позвонить") }
        Text("Контактные данные необходимо подтвердить перед публикацией приложения.", color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
fun SimpleScreen(title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Navy)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color.Gray)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebsitePage(url: String, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                loadUrl(url)
            }
        },
        update = { it.loadUrl(url) }
    )
}
