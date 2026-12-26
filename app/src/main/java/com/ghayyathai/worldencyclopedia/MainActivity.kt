package com.ghayyathai.worldencyclopedia

import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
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
    val context=LocalContext.current
    val articles=remember { loadArticles(context) }
    val prefs=remember { context.getSharedPreferences("world",Context.MODE_PRIVATE) }

    var favorites by remember {
        mutableStateOf(prefs.getStringSet("favorites",emptySet())?.toSet() ?: emptySet())
    }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("الكل") }
    var onlyFavorites by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Article?>(null) }

    val categoryStats=remember(articles) {
        articles.groupingBy { it.category }.eachCount()
            .toList().sortedBy { it.first }
    }

    val filtered=articles.filter {
        (category=="الكل" || category=="جميع المقالات" || it.category==category) &&
        (!onlyFavorites || it.id in favorites) &&
        (query.isBlank() ||
            it.title.contains(query.trim(),true) ||
            it.extract.contains(query.trim(),true))
    }

    Scaffold(
        containerColor=cream,
        topBar={
            TopAppBar(
                title={
                    Column {
                        Text("الموسوعة المختصرة",fontWeight=FontWeight.Bold)
                        Text("المعرفة بين يديك",style=MaterialTheme.typography.labelSmall)
                    }
                },
                colors=TopAppBarDefaults.topAppBarColors(
                    containerColor=navy,
                    titleContentColor=Color.White
                )
            )
        },
        bottomBar={
            Surface(color=Color.White,shadowElevation=8.dp) {
                Button(
                    onClick={
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://wa.me/967778480055")
                            )
                        )
                    },
                    modifier=Modifier.fillMaxWidth().padding(horizontal=14.dp, vertical=9.dp),
                    shape=RoundedCornerShape(15.dp),
                    colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF218C55))
                ) {
                    Text(
                        "تواصل مع المطور عبر واتساب",
                        color=Color.White,
                        fontWeight=FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize()
                .padding(padding)
                .padding(horizontal=14.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            Text(
                "اكتشف عالم المعرفة",
                style=MaterialTheme.typography.headlineSmall,
                fontWeight=FontWeight.Bold,
                color=navy
            )
            Text(
                "${articles.size} مقالة معرفية • تعمل دون إنترنت",
                color=muted
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value=query,
                onValueChange={query=it},
                modifier=Modifier.fillMaxWidth(),
                placeholder={Text("ابحث في الموسوعة...")},
                singleLine=true,
                shape=RoundedCornerShape(15.dp)
            )

            Spacer(Modifier.height(7.dp))

            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected=category=="الكل" && !onlyFavorites,
                    onClick={
                        category="الكل"
                        onlyFavorites=false
                    },
                    label={Text("كل الأقسام")}
                )
                FilterChip(
                    selected=onlyFavorites,
                    onClick={onlyFavorites=!onlyFavorites},
                    label={Text("المفضلة")}
                )
            }

            if(category=="الكل" && !onlyFavorites && query.isBlank()) {
            Row(
                modifier=Modifier.fillMaxWidth(),
                verticalAlignment=Alignment.CenterVertically
            ) {
                Text(
                    "تصفح الأقسام",
                    color=navy,
                    fontWeight=FontWeight.Bold,
                    style=MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.weight(1f))
                Text("${categoryStats.size} تصنيفًا",color=muted,
                    style=MaterialTheme.typography.labelSmall)
            }

            Spacer(Modifier.height(6.dp))

            LazyVerticalGrid(
                columns=GridCells.Fixed(2),
                modifier=Modifier.fillMaxWidth().height(390.dp),
                horizontalArrangement=Arrangement.spacedBy(9.dp),
                verticalArrangement=Arrangement.spacedBy(9.dp),
                contentPadding=PaddingValues(bottom=5.dp)
            ) {
                items(listOf("جميع المقالات" to articles.size) + categoryStats,key={it.first}) { item ->
                    val name=item.first
                    val count=item.second
                    val active=false

                    Card(
                        modifier=Modifier.fillMaxWidth()
                            .height(108.dp)
                            .clickable {
                                category=name
                                onlyFavorites=false
                            },
                        shape=RoundedCornerShape(16.dp),
                        colors=CardDefaults.cardColors(
                            containerColor=if(active) Color(0xFFF0DDCC) else Color.White
                        ),
                        border=BorderStroke(
                            if(active) 1.5.dp else 0.5.dp,
                            if(active) gold else Color(0xFFE9DCCF)
                        ),
                        elevation=CardDefaults.cardElevation(3.dp)
                    ) {
                        Row(
                            modifier=Modifier.fillMaxSize().padding(9.dp),
                            verticalAlignment=Alignment.CenterVertically,
                            horizontalArrangement=Arrangement.spacedBy(9.dp)
                        ) {
                            Box(
                                modifier=Modifier.size(49.dp)
                                    .background(
                                        Color(0xFFFFF0E3),
                                        RoundedCornerShape(15.dp)
                                    ),
                                contentAlignment=Alignment.Center
                            ) {
                                Image(
                                    painter=painterResource(categoryIcon(name)),
                                    contentDescription=name,
                                    modifier=Modifier.size(39.dp),
                                    contentScale=ContentScale.Fit
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    name,
                                    color=navy,
                                    fontWeight=FontWeight.Bold,
                                    maxLines=2,
                                    overflow=TextOverflow.Ellipsis,
                                    style=MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "$count مقالة",
                                    color=muted,
                                    style=MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            } else {
                TextButton(onClick={
                    category="الكل"
                    onlyFavorites=false
                    query=""
                }) { Text("← العودة إلى الأقسام") }
            }

            if(category!="الكل" || onlyFavorites || query.isNotBlank()) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text(
                        if(category=="الكل") "جميع المقالات" else category,
                        color=navy,
                        fontWeight=FontWeight.Bold
                    )
                    Spacer(Modifier.weight(1f))
                    Text("النتائج: ${filtered.size}",color=muted,
                        style=MaterialTheme.typography.labelMedium)
                }

                Spacer(Modifier.height(6.dp))

                LazyColumn(
                    modifier=Modifier.weight(1f),
                    verticalArrangement=Arrangement.spacedBy(9.dp),
                    contentPadding=PaddingValues(bottom=12.dp)
                ) {
                    items(filtered,key={it.id}) { article ->
                        Card(
                            modifier=Modifier.fillMaxWidth()
                                .clickable { selected=article },
                            shape=RoundedCornerShape(17.dp),
                            colors=CardDefaults.cardColors(containerColor=Color.White),
                            elevation=CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(
                                    article.category,
                                    color=gold,
                                    style=MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    article.title,
                                    fontWeight=FontWeight.Bold,
                                    style=MaterialTheme.typography.titleMedium,
                                    color=navy
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    article.extract,
                                    maxLines=3,
                                    color=Color.DarkGray
                                )
                                TextButton(
                                    onClick={
                                        val updated=favorites.toMutableSet()
                                        if(!updated.add(article.id)) updated.remove(article.id)
                                        favorites=updated.toSet()
                                        prefs.edit().putStringSet("favorites",updated).apply()
                                    }
                                ) {
                                    Text(
                                        if(article.id in favorites) "★ محفوظة" else "☆ أضف للمفضلة"
                                    )
                                }
                            }
                        }
                    }
                }
            }

        }
    }

    selected?.let { a ->
        AlertDialog(
            onDismissRequest={selected=null},
            title={Text(a.title,fontWeight=FontWeight.Bold)},
            text={
                Column(
                    Modifier.heightIn(max=440.dp).verticalScroll(rememberScrollState())
                ) {
                    Text(a.category,color=gold)
                    Spacer(Modifier.height(10.dp))
                    Text(a.extract)
                    Spacer(Modifier.height(14.dp))
                    Text("المصدر: ويكيبيديا العربية")
                    Text("النص مقتطف من مقدمة المقالة؛ المؤلفون في سجل الصفحة الأصلية.")
                    TextButton(
                        onClick={
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW,Uri.parse(a.url))
                            )
                        }
                    ) { Text("المقالة ومؤلفوها") }
                    TextButton(
                        onClick={
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://creativecommons.org/licenses/by-sa/4.0/")
                                )
                            )
                        }
                    ) { Text("ترخيص CC BY-SA 4.0") }
                    Text("إعداد وتطوير: محمد عبد الرحمن غياث")
                }
            },
            confirmButton={
                TextButton(onClick={selected=null}) { Text("إغلاق") }
            }
        )
    }
}
