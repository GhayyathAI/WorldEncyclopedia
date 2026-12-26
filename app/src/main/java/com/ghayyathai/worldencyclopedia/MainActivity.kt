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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONObject

data class Article(val id:String,val title:String,val category:String,val extract:String,val url:String)

private val navy=Color(0xFF56372F)
private val gold=Color(0xFFB56E45)
private val cream=Color(0xFFFFF4E8)

private fun loadArticles(context:Context):List<Article> {
 val raw=context.assets.open("articles.json").bufferedReader().use { it.readText() }
 val a=JSONObject(raw).getJSONArray("articles")
 return List(a.length()) { i ->
  val x=a.getJSONObject(i)
  Article(x.getString("id"),x.getString("title"),x.getString("category"),
   x.getString("extract"),x.getString("url"))
 }
}
class MainActivity:ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  setContent {
   CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(colorScheme=lightColorScheme(primary=navy,secondary=gold,
      background=cream,surface=Color.White)) { Screen() }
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
 var favorites by remember { mutableStateOf(prefs.getStringSet("favorites",emptySet())?.toSet() ?: emptySet()) }
 var query by remember { mutableStateOf("") }
 var category by remember { mutableStateOf("الكل") }
 var onlyFavorites by remember { mutableStateOf(false) }
 var selected by remember { mutableStateOf<Article?>(null) }
 val categories=remember { listOf("الكل")+articles.map { it.category }.distinct() }
 val filtered=articles.filter {
  (category=="الكل" || it.category==category) &&
  (!onlyFavorites || it.id in favorites) &&
  (query.isBlank() || it.title.contains(query.trim(),true) || it.extract.contains(query.trim(),true))
 }
 Scaffold(containerColor=cream,topBar={
  TopAppBar(title={ Column {
   Text("الموسوعة المختصرة",fontWeight=FontWeight.Bold)
   Text("المعرفة بين يديك",style=MaterialTheme.typography.labelSmall)
  }},colors=TopAppBarDefaults.topAppBarColors(containerColor=Color(0xFF754536),titleContentColor=Color.White))
 }) { padding ->
  Column(Modifier.fillMaxSize().padding(padding).padding(horizontal=14.dp)) {
   Spacer(Modifier.height(12.dp))
   Text("اكتشف عالم المعرفة",style=MaterialTheme.typography.headlineSmall,
    fontWeight=FontWeight.Bold,color=navy)
   Text("${articles.size} مقالة معرفية • تعمل دون إنترنت",color=Color(0xFF795B4B))
   Spacer(Modifier.height(10.dp))
   OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),
    placeholder={Text("ابحث في الموسوعة...")},singleLine=true,shape=RoundedCornerShape(15.dp))
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    FilterChip(selected=!onlyFavorites,onClick={onlyFavorites=false},label={Text("كل المقالات")})
    FilterChip(selected=onlyFavorites,onClick={onlyFavorites=true},label={Text("المفضلة")})
   }
   LazyRow(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
    items(categories) { item ->
     FilterChip(selected=category==item,onClick={category=item},label={Text(item)})
    }
   }
   Text("النتائج: \${filtered.size}",color=Color.Gray,style=MaterialTheme.typography.labelMedium)
   Spacer(Modifier.height(7.dp))
   LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp),contentPadding=PaddingValues(bottom=24.dp)) {
    items(filtered,key={it.id}) { article ->
     Card(modifier=Modifier.fillMaxWidth().clickable { selected=article },
      shape=RoundedCornerShape(17.dp),colors=CardDefaults.cardColors(containerColor=Color.White),
      elevation=CardDefaults.cardElevation(2.dp)) {
      Column(Modifier.padding(15.dp)) {
       Text(article.category,color=gold,style=MaterialTheme.typography.labelMedium)
       Text(article.title,fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleMedium,color=navy)
       Spacer(Modifier.height(6.dp))
       Text(article.extract,maxLines=3,color=Color.DarkGray)
       TextButton(onClick={
        val updated=favorites.toMutableSet()
        if (!updated.add(article.id)) updated.remove(article.id)
        favorites=updated.toSet()
        prefs.edit().putStringSet("favorites",updated).apply()
       }) { Text(if(article.id in favorites) "★ محفوظة" else "☆ أضف للمفضلة") }
      }
     }
    }
   }
  }
 }
 selected?.let { a ->
  AlertDialog(onDismissRequest={selected=null},title={Text(a.title,fontWeight=FontWeight.Bold)},
   text={
    Column(Modifier.heightIn(max=440.dp).verticalScroll(rememberScrollState())) {
     Text(a.category,color=gold)
     Spacer(Modifier.height(10.dp))
     Text(a.extract)
     Spacer(Modifier.height(14.dp))
     Text("المصدر: ويكيبيديا العربية")
     Text("النص مقتطف من مقدمة المقالة؛ المؤلفون في سجل الصفحة الأصلية.")
     TextButton(onClick={context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(a.url)) )}) {
      Text("المقالة ومؤلفوها")
     }
     TextButton(onClick={context.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://creativecommons.org/licenses/by-sa/4.0/")))}) {
      Text("ترخيص CC BY-SA 4.0")
     }
     Text("إعداد وتطوير: محمد عبد الرحمن غياث")
    }
   },confirmButton={TextButton(onClick={selected=null}) { Text("إغلاق") }})
 }
}
