package com.ghayyathai.worldencyclopedia

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import org.json.JSONObject

data class Article(
    val id:String,
    val title:String,
    val category:String,
    val extract:String,
    val url:String
)

private val navy=Color(0xFF56372F)
private val gold=Color(0xFFB56E45)
private val cream=Color(0xFFFFF4E8)
private val muted=Color(0xFF795B4B)

private fun loadArticles(context:Context):List<Article> {
    val raw=context.assets.open("articles.json").bufferedReader().use { it.readText() }
    val a=JSONObject(raw).getJSONArray("articles")
    return List(a.length()) { i ->
        val x=a.getJSONObject(i)
        Article(
            x.getString("id"),
            x.getString("title"),
            x.getString("category"),
            x.getString("extract"),
            x.getString("url")
        )
    }
}

private fun categoryIcon(name:String):Int {
    val n=name.lowercase()
    return when {
        n.contains("قرآن") || n.contains("تفسير") || n.contains("قران") ->
            R.drawable.ic_quran
        n.contains("حديث") || n.contains("سنة") ->
            R.drawable.ic_hadith
        n.contains("فقه") || n.contains("عقيدة") || n.contains("شرع") ->
            R.drawable.ic_scale
        n.contains("تاريخ") || n.contains("حضار") || n.contains("آثار") ->
            R.drawable.ic_history
        n.contains("جغراف") || n.contains("بلدان") ->
            R.drawable.ic_globe
        n.contains("طبيع") || n.contains("أحياء") || n.contains("بيئ") ->
            R.drawable.ic_nature
        n.contains("لغة") || n.contains("أدب") || n.contains("نحو") ->
            R.drawable.ic_language
        n.contains("تقنية") || n.contains("تكنولوجيا") ||
        n.contains("علوم") || n.contains("فيزياء") ||
        n.contains("كيمياء") || n.contains("حاسوب") ||
        n.contains("رياض") || n.contains("فلك") ->
            R.drawable.ic_science
        else -> R.drawable.ic_knowledge
    }
}

class MainActivity:ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme=lightColorScheme(
                        primary=navy,
                        secondary=gold,
                        background=cream,
                        surface=Color.White
                    )
                ) {
                    Screen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)

@Composable
private fun Screen() {
    val context = LocalContext.current
    val articles = remember { loadArticles(context) }
    val prefs = remember { context.getSharedPreferences("world", Context.MODE_PRIVATE) }

    var favorites by remember {
        mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet())
    }
    var query by remember { mutableStateOf("") }
    var openedCategory by remember { mutableStateOf<String?>(null) }
    var onlyFavorites by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Article?>(null) }

    val categoryStats = remember(articles) {
        articles.groupingBy { it.category }.eachCount().toList().sortedBy { it.first }
    }

    BackHandler(enabled = selected != null || openedCategory != null) {
        if (selected != null) selected = null
        else {
            openedCategory = null
            query = ""
            onlyFavorites = false
        }
    }

    val visibleArticles = articles.filter { a ->
        (openedCategory == null || openedCategory == "جميع المقالات" ||
            a.category == openedCategory) &&
        (!onlyFavorites || a.id in favorites) &&
        (query.isBlank() || a.title.contains(query.trim(), true) ||
            a.extract.contains(query.trim(), true))
    }

    Scaffold(
        containerColor = cream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("الموسوعة المختصرة", fontWeight = FontWeight.Bold)
                        Text("المعرفة بين يديك", style = MaterialTheme.typography.labelSmall)
                    }
                },
                navigationIcon = {
                    if (selected != null || openedCategory != null) {
                        TextButton(onClick = {
                            if (selected != null) selected = null
                            else {
                                openedCategory = null
                                query = ""
                                onlyFavorites = false
                            }
                        }) { Text("رجوع", color = Color.White) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = navy, titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 8.dp) {
                Button(
                    onClick = {
                        context.startActivity(Intent(
                            Intent.ACTION_VIEW, Uri.parse("https://wa.me/967778480055")
                        ))
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF218C55))
                ) {
                    Text("تواصل مع المطور عبر واتساب", color = Color.White,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp)) {
            Spacer(Modifier.height(12.dp))
            when {
                selected != null -> {
                    val a = selected!!
                    Text(a.category, color = gold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(a.title, color = navy, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
                        ) {
                            Text(a.extract, color = Color.DarkGray,
                                style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(18.dp))
                            Text("المصدر: ويكيبيديا العربية", color = navy,
                                fontWeight = FontWeight.Bold)
                            Text("النص المعروض هو النص المتاح في بيانات الموسوعة.")
                            TextButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(a.url)))
                            }) { Text("فتح المقالة الأصلية ومؤلفيها") }
                            TextButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW,
                                    Uri.parse("https://creativecommons.org/licenses/by-sa/4.0/")))
                            }) { Text("ترخيص CC BY-SA 4.0") }
                            Spacer(Modifier.height(12.dp))
                            Text("إعداد وتطوير: محمد عبد الرحمن غياث", color = muted)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val updated = favorites.toMutableSet()
                            if (!updated.add(a.id)) updated.remove(a.id)
                            favorites = updated.toSet()
                            prefs.edit().putStringSet("favorites", updated).apply()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = navy)
                    ) {
                        Text(if (a.id in favorites) "★ إزالة من المفضلة" else "☆ أضف إلى المفضلة")
                    }
                }

                openedCategory == null -> {
                    Text("اكتشف عالم المعرفة",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold, color = navy)
                    Text("${articles.size} مقالة معرفية • تعمل دون إنترنت", color = muted)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("ابحث في الموسوعة...") },
                        singleLine = true, shape = RoundedCornerShape(15.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !onlyFavorites,
                            onClick = { onlyFavorites = false }, label = { Text("كل الأقسام") })
                        FilterChip(selected = onlyFavorites,
                            onClick = { onlyFavorites = !onlyFavorites },
                            label = { Text("المفضلة") })
                    }
                    if (query.isNotBlank() || onlyFavorites) {
                        Text("نتائج البحث والمفضلة: ${visibleArticles.size}",
                            color = navy, fontWeight = FontWeight.Bold)
                        LazyColumn(Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                            contentPadding = PaddingValues(vertical = 10.dp)) {
                            items(visibleArticles, key = { it.id }) { a ->
                                ArticleNavigationCard(a, a.id in favorites,
                                    { selected = a }, {
                                        val u = favorites.toMutableSet()
                                        if (!u.add(a.id)) u.remove(a.id)
                                        favorites = u.toSet()
                                        prefs.edit().putStringSet("favorites", u).apply()
                                    })
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("تصفح الأقسام", color = navy,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.weight(1f))
                            Text("${categoryStats.size} قسمًا", color = muted)
                        }
                        Spacer(Modifier.height(7.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                            contentPadding = PaddingValues(bottom = 10.dp)
                        ) {
                            items(listOf("جميع المقالات" to articles.size) + categoryStats,
                                key = { it.first }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().height(108.dp).clickable {
                                        openedCategory = item.first
                                        query = ""
                                        onlyFavorites = false
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(0.5.dp, Color(0xFFE9DCCF)),
                                    elevation = CardDefaults.cardElevation(3.dp)
                                ) {
                                    Row(Modifier.fillMaxSize().padding(9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                        Box(
                                            Modifier.size(49.dp).background(
                                                Color(0xFFFFF0E3), RoundedCornerShape(15.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(painterResource(categoryIcon(item.first)),
                                                contentDescription = item.first,
                                                modifier = Modifier.size(39.dp),
                                                contentScale = ContentScale.Fit)
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Text(item.first, color = navy,
                                                fontWeight = FontWeight.Bold, maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.bodyMedium)
                                            Text("${item.second} مقالة", color = muted,
                                                style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    Text(openedCategory!!, color = navy, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall)
                    Text("${visibleArticles.size} مقالة", color = muted)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("ابحث في هذا القسم...") },
                        singleLine = true, shape = RoundedCornerShape(15.dp)
                    )
                    Spacer(Modifier.height(7.dp))
                    FilterChip(selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites },
                        label = { Text("المفضلة فقط") })
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        items(visibleArticles, key = { it.id }) { a ->
                            ArticleNavigationCard(a, a.id in favorites,
                                { selected = a }, {
                                    val u = favorites.toMutableSet()
                                    if (!u.add(a.id)) u.remove(a.id)
                                    favorites = u.toSet()
                                    prefs.edit().putStringSet("favorites", u).apply()
                                })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArticleNavigationCard(
    article: Article,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onFavorite: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(article.category, color = gold,
                style = MaterialTheme.typography.labelMedium)
            Text(article.title, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium, color = navy)
            Spacer(Modifier.height(5.dp))
            Text(article.extract, maxLines = 3, color = Color.DarkGray)
            TextButton(onClick = onFavorite) {
                Text(if (isFavorite) "★ محفوظة" else "☆ أضف للمفضلة")
            }
        }
    }
}

