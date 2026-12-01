package com.remember.app

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Usuarios de la demo. Para agregar a tu novia: "ella" to ("clave", "Nombre") */
val USERS = mapOf(
    "mayodi" to ("1234" to "Mayodi")
)

data class Post(
    val id: Long,
    val author: String,
    val text: String,
    val activity: String,
    val mood: String,
    val dateMillis: Long,
    val imagePath: String?,
    val likes: Set<String> = emptySet()
)

/**
 * Capa de datos. Hoy: almacenamiento local (demo).
 * Mañana: crea FirebaseRepository : PostRepository (Firestore + Storage) y cámbialo en MainActivity.
 */
interface PostRepository {
    fun load(): List<Post>
    fun save(posts: List<Post>)
    fun storeImage(uri: Uri): String
}

class LocalRepository(private val ctx: Context) : PostRepository {
    private val prefs = ctx.getSharedPreferences("remember", Context.MODE_PRIVATE)

    override fun load(): List<Post> {
        val raw = prefs.getString("posts", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            val likes = o.optJSONArray("likes")?.let { a -> (0 until a.length()).map(a::getString).toSet() } ?: emptySet()
            Post(o.getLong("id"), o.getString("author"), o.optString("text"), o.optString("activity"),
                o.optString("mood", "❤️"), o.getLong("date"),
                if (o.isNull("image")) null else o.getString("image"), likes)
        }
    }

    override fun save(posts: List<Post>) {
        val arr = JSONArray()
        posts.forEach { p ->
            arr.put(JSONObject().put("id", p.id).put("author", p.author).put("text", p.text)
                .put("activity", p.activity).put("mood", p.mood).put("date", p.dateMillis)
                .put("image", p.imagePath ?: JSONObject.NULL).put("likes", JSONArray(p.likes.toList())))
        }
        prefs.edit().putString("posts", arr.toString()).apply()
    }

    override fun storeImage(uri: Uri): String {
        val f = File(ctx.filesDir, "img_${System.currentTimeMillis()}.jpg")
        ctx.contentResolver.openInputStream(uri)!!.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
        return f.absolutePath
    }
}

fun getSession(ctx: Context): String? =
    ctx.getSharedPreferences("remember", Context.MODE_PRIVATE).getString("session", null)

fun setSession(ctx: Context, user: String?) {
    ctx.getSharedPreferences("remember", Context.MODE_PRIVATE).edit().putString("session", user).apply()
}
