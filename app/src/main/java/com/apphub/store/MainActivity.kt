package com.apphub.store

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.net.URL

// 👇 CAMBIA ESTO por tu usuario/repositorio de GitHub
const val CATALOG_URL = "https://raw.githubusercontent.com/TU_USUARIO/TU_REPO/main/apps.json"

val Violet = Color(0xFF7C4DFF)
val Sky = Color(0xFF00B0FF)
val Bg = Color(0xFF0E0F1A)
val CardBg = Color(0xFF181A2B)

data class AppItem(
    val name: String, val pkg: String, val version: String,
    val versionCode: Long, val apk: String, val desc: String
)

fun installedCode(ctx: Context, pkg: String): Long? = try {
    ctx.packageManager.getPackageInfo(pkg, 0).longVersionCode
} catch (e: Exception) { null }

suspend fun fetchCatalog(): List<AppItem> = withContext(Dispatchers.IO) {
    val arr = JSONArray(URL(CATALOG_URL).readText())
    (0 until arr.length()).map {
        val o = arr.getJSONObject(it)
        AppItem(o.getString("name"), o.getString("package"), o.getString("version"),
            o.getLong("versionCode"), o.getString("apk"), o.optString("description"))
    }
}

suspend fun downloadApk(ctx: Context, app: AppItem, onProgress: (Float) -> Unit): File =
    withContext(Dispatchers.IO) {
        val dir = File(ctx.cacheDir, "apks").apply { mkdirs() }
        val out = File(dir, "${app.pkg}-${app.versionCode}.apk")
        val conn = URL(app.apk).openConnection().apply { connect() }
        val total = conn.contentLengthLong.toFloat()
        conn.getInputStream().use { i ->
            out.outputStream().use { o ->
                val buf = ByteArray(16 * 1024); var done = 0L; var n: Int
                while (i.read(buf).also { n = it } > 0) {
                    o.write(buf, 0, n); done += n
                    if (total > 0) onProgress(done / total)
                }
            }
        }
        out
    }

fun installApk(ctx: Context, file: File) {
    if (!ctx.packageManager.canRequestPackageInstalls()) {
        ctx.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${ctx.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return
    }
    val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
    ctx.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK))
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Violet, background = Bg, surface = CardBg)) {
                HomeScreen()
            }
        }
    }
}

@Composable
fun HomeScreen() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf<List<AppItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(refresh) {
        loading = true; error = null
        try { apps = fetchCatalog() } catch (e: Exception) { error = "No se pudo cargar el catálogo" }
        loading = false
    }

    Scaffold(containerColor = Bg, topBar = {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(Violet, Sky))), contentAlignment = Alignment.Center) {
                Text("⬇", fontSize = 22.sp, color = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("AppHub", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Apps siempre actualizadas", fontSize = 12.sp, color = Color(0xFF9AA0B8))
            }
            TextButton(onClick = { refresh++ }) { Text("Actualizar") }
        }
    }) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when {
                loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                error != null -> Text(error!!, Modifier.align(Alignment.Center), color = Color.LightGray)
                else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(apps) { app -> AppCard(app, ctx, scope) }
                }
            }
        }
    }
}

@Composable
fun AppCard(app: AppItem, ctx: Context, scope: CoroutineScope) {
    var progress by remember { mutableStateOf<Float?>(null) }
    var tick by remember { mutableIntStateOf(0) }
    val installed = remember(tick) { installedCode(ctx, app.pkg) }
    val label = when {
        installed == null -> "Instalar"
        installed < app.versionCode -> "Actualizar"
        else -> "Instalada"
    }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(CardBg).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Violet, Sky))), contentAlignment = Alignment.Center) {
            Text(app.name.take(1).uppercase(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(app.name, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 16.sp)
            Text("v${app.version}", color = Sky, fontSize = 12.sp)
            if (app.desc.isNotBlank()) Text(app.desc, color = Color(0xFF9AA0B8), fontSize = 12.sp, maxLines = 2)
            progress?.let { p -> LinearProgressIndicator(progress = { p }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) }
        }
        Spacer(Modifier.width(10.dp))
        Button(
            enabled = label != "Instalada" && progress == null,
            shape = RoundedCornerShape(14.dp),
            onClick = {
                scope.launch {
                    try {
                        progress = 0f
                        val f = downloadApk(ctx, app) { progress = it }
                        progress = null
                        installApk(ctx, f)
                        tick++
                    } catch (e: Exception) { progress = null }
                }
            }
        ) { Text(label) }
    }
}
