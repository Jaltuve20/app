package com.remember.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

val Rose = Color(0xFFFF4D79)
val Coral = Color(0xFFFF9A5B)
val Bg = Color(0xFF140D12)
val CardC = Color(0xFF211620)
val Muted = Color(0xFFB8A5AE)
val Grad = Brush.linearGradient(listOf(Rose, Coral))
val BgGrad = Brush.verticalGradient(listOf(Color(0xFF2E1223), Bg, Color(0xFF0D080B)))

fun fmt(ms: Long): String = SimpleDateFormat("d 'de' MMMM yyyy", Locale("es")).format(ms)
fun short(ms: Long): String = SimpleDateFormat("d MMM", Locale("es")).format(ms)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Rose, background = Bg, surface = CardC,
                onSurface = Color.White, onBackground = Color.White, surfaceContainerHigh = CardC)) {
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
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
    focusedBorderColor = Rose, unfocusedBorderColor = Color(0x33FFFFFF),
    focusedLabelColor = Rose, unfocusedLabelColor = Muted, cursorColor = Rose,
    focusedLeadingIconColor = Rose, unfocusedLeadingIconColor = Muted)

@Composable
fun GradButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(modifier.height(54.dp).clip(RoundedCornerShape(27.dp)).background(Grad).alpha(if (enabled) 1f else 0.4f)
        .clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 28.dp))
    }
}

@Composable
fun Ring(size: Dp, content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.size(size).border(2.dp, Grad, CircleShape).padding(4.dp).clip(CircleShape),
        contentAlignment = Alignment.Center, content = content)
}

@Composable
fun LoginScreen(onLogin: (String) -> Unit) {
    var u by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(BgGrad)) {
        Box(Modifier.offset((-110).dp, (-70).dp).size(340.dp)
            .background(Brush.radialGradient(listOf(Rose.copy(0.38f), Color.Transparent)), CircleShape))
        Box(Modifier.align(Alignment.BottomEnd).offset(110.dp, 90.dp).size(340.dp)
            .background(Brush.radialGradient(listOf(Coral.copy(0.28f), Color.Transparent)), CircleShape))
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState())
            .padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Spacer(Modifier.height(30.dp))
            Box(Modifier.size(100.dp).shadow(28.dp, RoundedCornerShape(34.dp), ambientColor = Rose, spotColor = Rose)
                .clip(RoundedCornerShape(34.dp)).background(Grad), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Favorite, null, tint = Color.White, modifier = Modifier.size(54.dp))
            }
            Spacer(Modifier.height(22.dp))
            Text("Remember", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = 1.sp)
            Text("Nuestros momentos, para siempre", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(36.dp))
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color(0x14FFFFFF))
                .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(28.dp)).padding(20.dp)) {
                OutlinedTextField(u, { u = it; error = false }, label = { Text("Usuario") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Person, null) }, colors = fieldColors(),
                    shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(p, { p = it; error = false }, label = { Text("Contraseña") }, singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Lock, null) }, colors = fieldColors(),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
                if (error) Text("Usuario o contraseña incorrectos", color = Color(0xFFFF8A80), fontSize = 13.sp,
                    modifier = Modifier.padding(top = 10.dp))
                Spacer(Modifier.height(20.dp))
                GradButton("Entrar", Modifier.fillMaxWidth()) {
                    val key = u.trim().lowercase()
                    if (USERS[key]?.first == p) onLogin(key) else error = true
                }
            }
            Spacer(Modifier.height(28.dp))
            Text("Hecho con 💕 para dos", color = Muted, fontSize = 12.sp)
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

    Box(Modifier.fillMaxSize().background(BgGrad)) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 130.dp)) {
            item {
                Row(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Hola, $me 👋", color = Muted, fontSize = 14.sp)
                        Text("Nuestros recuerdos", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(Modifier.size(44.dp).clip(CircleShape).background(Grad), contentAlignment = Alignment.Center) {
                        Text(me.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
            item {
                Row(Modifier.padding(horizontal = 22.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("❤️ ${posts.size} recuerdos", "📸 ${posts.count { it.imagePath != null }} fotos").forEach {
                        Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0x14FFFFFF)).padding(horizontal = 12.dp, vertical = 7.dp)) {
                            Text(it, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { creating = true }) {
                            Box(Modifier.size(68.dp).border(2.dp, Color(0x55FFFFFF), CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Add, null, tint = Rose, modifier = Modifier.size(30.dp))
                            }
                            Text("Nuevo", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                        }
                    }
                    items(posts.filter { it.imagePath != null }.take(12), key = { "s${it.id}" }) { p ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Ring(68.dp) { AsyncImage(File(p.imagePath!!), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
                            Text(short(p.dateMillis), color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                        }
                    }
                }
            }
            if (posts.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📸", fontSize = 60.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Aún no hay recuerdos", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                    Text("Toca + para subir el primero", color = Muted, fontSize = 13.sp)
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
        // Barra flotante inferior
        Row(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 18.dp)
            .shadow(20.dp, RoundedCornerShape(36.dp)).clip(RoundedCornerShape(36.dp)).background(Color(0xF22A1A24))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(36.dp)).padding(horizontal = 26.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(34.dp)) {
            Icon(Icons.Filled.Home, null, tint = Rose, modifier = Modifier.size(28.dp))
            Box(Modifier.size(58.dp).shadow(14.dp, CircleShape, ambientColor = Rose, spotColor = Rose)
                .clip(CircleShape).background(Grad).clickable { creating = true }, contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(32.dp))
            }
            Icon(Icons.Filled.ExitToApp, null, tint = Muted, modifier = Modifier.size(28.dp).clickable(onClick = onLogout))
        }
    }
}

@Composable
fun PostCard(post: Post, me: String, onLike: () -> Unit, onDelete: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    var burst by remember { mutableStateOf(false) }
    val liked = me in post.likes
    val heartScale by animateFloatAsState(if (liked) 1.15f else 1f, spring(Spring.DampingRatioHighBouncy), label = "h")
    LaunchedEffect(burst) { if (burst) { delay(700); burst = false } }

    Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth()
        .clip(RoundedCornerShape(30.dp)).background(CardC).border(1.dp, Color(0x14FFFFFF), RoundedCornerShape(30.dp))) {
        Row(Modifier.padding(start = 14.dp, end = 8.dp, top = 14.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(Grad), contentAlignment = Alignment.Center) {
                Text(post.author.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(post.author, fontWeight = FontWeight.Bold, color = Color.White)
                Text(fmt(post.dateMillis), fontSize = 12.sp, color = Muted)
            }
            if (post.author == me) IconButton(onClick = { confirm = true }) {
                Icon(Icons.Filled.Delete, null, tint = Muted, modifier = Modifier.size(20.dp))
            }
        }
        Box(Modifier.fillMaxWidth().aspectRatio(0.85f).pointerInput(liked) {
            detectTapGestures(onDoubleTap = { burst = true; if (!liked) onLike() })
        }) {
            if (post.imagePath != null)
                AsyncImage(File(post.imagePath), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Box(Modifier.fillMaxSize().background(Grad), contentAlignment = Alignment.Center) {
                Text(post.mood, fontSize = 90.sp)
            }
            Box(Modifier.align(Alignment.TopEnd).padding(12.dp).size(42.dp).clip(CircleShape).background(Color(0x66000000)),
                contentAlignment = Alignment.Center) { Text(post.mood, fontSize = 22.sp) }
            if (post.activity.isNotBlank()) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
                .padding(start = 16.dp, end = 16.dp, top = 44.dp, bottom = 14.dp)) {
                Text("✨ Hoy hicimos: ${post.activity}", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            androidx.compose.animation.AnimatedVisibility(burst, Modifier.align(Alignment.Center),
                enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)), exit = fadeOut()) {
                Icon(Icons.Filled.Favorite, null, tint = Color.White, modifier = Modifier.size(100.dp))
            }
        }
        Row(Modifier.padding(start = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Favorite, null, tint = if (liked) Rose else Color(0x66FFFFFF),
                modifier = Modifier.size(30.dp).scale(heartScale).clickable(onClick = onLike))
            Spacer(Modifier.width(8.dp))
            Text(if (post.likes.size == 1) "1 me gusta" else "${post.likes.size} me gusta", color = Color.White,
                fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
        if (post.text.isNotBlank()) Text(buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(post.author + "  ") }
            append(post.text)
        }, color = Color(0xFFEFE3E8), fontSize = 15.sp, lineHeight = 21.sp,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp))
        else Spacer(Modifier.height(14.dp))
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("¿Eliminar recuerdo?") }, text = { Text("Esta acción no se puede deshacer.") },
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
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { if (it != null) uri = it }

    Column(Modifier.fillMaxSize().background(BgGrad).statusBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, null, tint = Color.White) }
            Text("Nuevo recuerdo", Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Color.White,
                fontSize = 18.sp, textAlign = TextAlign.Center)
            GradButton("Publicar", Modifier.height(42.dp), enabled = uri != null || text.isNotBlank()) {
                val path = uri?.let { repo.storeImage(it) }
                onPublish(Post(System.currentTimeMillis(), me, text.trim(), activity.trim(), mood, date, path))
            }
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 8.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(0.85f).clip(RoundedCornerShape(28.dp)).background(Color(0x14FFFFFF))
                .border(1.5.dp, if (uri == null) Rose.copy(0.6f) else Color.Transparent, RoundedCornerShape(28.dp))
                .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center) {
                if (uri != null) AsyncImage(uri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(70.dp).clip(CircleShape).background(Grad), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Elegir una foto", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("de vuestra galería", color = Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            OutlinedTextField(text, { text = it }, label = { Text("Cuéntalo con cariño…") }, minLines = 3,
                colors = fieldColors(), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(activity, { activity = it }, label = { Text("¿Qué hicimos hoy?") }, singleLine = true,
                colors = fieldColors(), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(18.dp))
            Text("¿Cómo nos sentimos?", color = Muted, fontSize = 13.sp)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("❤️", "🥰", "😊", "😂", "🌅", "🍕").forEach { m ->
                    Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0x14FFFFFF))
                        .border(2.dp, if (m == mood) Rose else Color.Transparent, CircleShape)
                        .clickable { mood = m }, contentAlignment = Alignment.Center) { Text(m, fontSize = 22.sp) }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0x14FFFFFF)).clickable { showDate = true }
                .padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DateRange, null, tint = Rose, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(fmt(date), color = Color.White, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(30.dp))
        }
    }
    if (showDate) {
        val st = rememberDatePickerState(initialSelectedDateMillis = date)
        DatePickerDialog(onDismissRequest = { showDate = false },
            confirmButton = { TextButton(onClick = { st.selectedDateMillis?.let { date = it }; showDate = false }) { Text("OK", color = Rose) } }) {
            DatePicker(st)
        }
    }
}
