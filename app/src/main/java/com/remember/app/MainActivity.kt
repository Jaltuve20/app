package com.remember.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

val Rose = Color(0xFFFF4D79)
val Coral = Color(0xFFFF9A5B)
val Cream = Color(0xFFFFF6F3)
val Ink = Color(0xFF2B1B22)
val Soft = Color(0xFF9B8790)
val Grad = Brush.linearGradient(listOf(Rose, Coral))

fun fmt(ms: Long): String = SimpleDateFormat("d 'de' MMMM yyyy", Locale("es")).format(ms)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Rose, background = Cream, surface = Color.White)) {
                val ctx = LocalContext.current
                val repo = remember { LocalRepository(ctx) }   // 👈 aquí cambiarás a FirebaseRepository
                var user by remember { mutableStateOf(getSession(ctx)) }
                if (user == null) LoginScreen { user = it; setSession(ctx, it) }
                else AppScreen(repo, USERS[user]!!.second) { user = null; setSession(ctx, null) }
            }
        }
    }
}

@Composable
fun LoginScreen(onLogin: (String) -> Unit) {
    var u by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Spacer(Modifier.height(40.dp))
        Box(Modifier.size(96.dp).clip(RoundedCornerShape(30.dp)).background(Grad), contentAlignment = Alignment.Center) {
            Text("❤", fontSize = 48.sp, color = Color.White)
        }
        Spacer(Modifier.height(18.dp))
        Text("Remember", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Nuestros momentos, para siempre", color = Soft, fontSize = 14.sp)
        Spacer(Modifier.height(36.dp))
        OutlinedTextField(u, { u = it; error = false }, label = { Text("Usuario") }, singleLine = true,
            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(p, { p = it; error = false }, label = { Text("Contraseña") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
        if (error) Text("Usuario o contraseña incorrectos", color = Color(0xFFD32F2F), fontSize = 13.sp,
            modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(22.dp))
        Box(Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(18.dp)).background(Grad)
            .clickable {
                val key = u.trim().lowercase()
                if (USERS[key]?.first == p) onLogin(key) else error = true
            }, contentAlignment = Alignment.Center) {
            Text("Entrar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
    }
}

@Composable
fun AppScreen(repo: PostRepository, me: String, onLogout: () -> Unit) {
    val posts = remember { mutableStateListOf<Post>().apply { addAll(repo.load().sortedByDescending { it.dateMillis }) } }
    var creating by remember { mutableStateOf(false) }

    fun persist() = repo.save(posts.toList())

    if (creating) {
        NewPostScreen(repo, me, onCancel = { creating = false }) { post ->
            posts.add(post); posts.sortByDescending { it.dateMillis }; persist(); creating = false
        }
        return
    }

    Scaffold(containerColor = Cream,
        floatingActionButton = {
            Box(Modifier.size(60.dp).clip(CircleShape).background(Grad).clickable { creating = true },
                contentAlignment = Alignment.Center) { Text("+", color = Color.White, fontSize = 32.sp) }
        }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(bottom = 100.dp)) {
            item {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Grad), contentAlignment = Alignment.Center) {
                        Text("❤", color = Color.White, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Remember", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("${posts.size} recuerdos juntos", fontSize = 12.sp, color = Soft)
                    }
                    TextButton(onClick = onLogout) { Text("Salir", color = Rose) }
                }
            }
            if (posts.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📸", fontSize = 56.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Aún no hay recuerdos", fontWeight = FontWeight.SemiBold, color = Ink)
                    Text("Toca + para subir el primero", color = Soft, fontSize = 13.sp)
                }
            }
            items(posts, key = { it.id }) { post ->
                PostCard(post, me,
                    onLike = {
                        val i = posts.indexOfFirst { it.id == post.id }
                        val l = if (me in post.likes) post.likes - me else post.likes + me
                        posts[i] = post.copy(likes = l); persist()
                    },
                    onDelete = { posts.remove(post); persist() })
            }
        }
    }
}

@Composable
fun PostCard(post: Post, me: String, onLike: () -> Unit, onDelete: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth()
        .clip(RoundedCornerShape(24.dp)).background(Color.White)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Grad), contentAlignment = Alignment.Center) {
                Text(post.author.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(post.author, fontWeight = FontWeight.SemiBold, color = Ink)
                Text(fmt(post.dateMillis), fontSize = 12.sp, color = Soft)
            }
            Text(post.mood, fontSize = 24.sp)
            if (post.author == me) TextButton(onClick = { confirm = true }) { Text("🗑", fontSize = 16.sp) }
        }
        post.imagePath?.let {
            AsyncImage(model = File(it), contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(Color(0xFFFFE3EA)))
        }
        Row(Modifier.padding(start = 8.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onLike) {
                Text(if (me in post.likes) "❤️" else "🤍", fontSize = 24.sp)
                Spacer(Modifier.width(6.dp))
                Text("${post.likes.size}", color = Ink)
            }
        }
        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            if (post.text.isNotBlank()) Text(post.text, color = Ink, fontSize = 15.sp)
            if (post.activity.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFEDEF)).padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("✨ Hoy hicimos: ${post.activity}", color = Rose, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("¿Eliminar recuerdo?") },
        confirmButton = { TextButton(onClick = { confirm = false; onDelete() }) { Text("Eliminar", color = Rose) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPostScreen(repo: PostRepository, me: String, onCancel: () -> Unit, onPublish: (Post) -> Unit) {
    var uri by remember { mutableStateOf<android.net.Uri?>(null) }
    var text by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("❤️") }
    var date by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDate by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri = it }

    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onCancel) { Text("Cancelar", color = Soft) }
            Text("Nuevo recuerdo", Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Ink,
                fontSize = 17.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            TextButton(enabled = uri != null || text.isNotBlank(), onClick = {
                val path = uri?.let { repo.storeImage(it) }
                onPublish(Post(System.currentTimeMillis(), me, text.trim(), activity.trim(), mood, date, path))
            }) { Text("Publicar", color = Rose, fontWeight = FontWeight.Bold) }
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFFFE3EA))
                .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center) {
                if (uri != null) AsyncImage(uri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📷", fontSize = 48.sp)
                    Text("Toca para elegir una foto", color = Rose, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(text, { text = it }, label = { Text("Descripción") }, minLines = 3,
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(activity, { activity = it }, label = { Text("¿Qué hicimos hoy?") }, singleLine = true,
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            Text("¿Cómo nos sentimos?", color = Soft, fontSize = 13.sp)
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("❤️", "🥰", "😊", "😂", "🌅", "🍕").forEach { m ->
                    Box(Modifier.size(46.dp).clip(CircleShape)
                        .background(if (m == mood) Color(0xFFFFE3EA) else Color.White)
                        .clickable { mood = m }, contentAlignment = Alignment.Center) { Text(m, fontSize = 22.sp) }
                }
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(onClick = { showDate = true }, shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Rose)) { Text("📅  ${fmt(date)}", color = Rose) }
        }
    }
    if (showDate) {
        val st = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(onDismissRequest = { showDate = false },
            confirmButton = { TextButton(onClick = { st.selectedDateMillis?.let { date = it }; showDate = false }) { Text("OK") } }) {
            DatePicker(st)
        }
    }
}
