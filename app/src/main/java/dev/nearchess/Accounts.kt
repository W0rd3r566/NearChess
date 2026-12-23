package dev.nearchess

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.io.File

/** Активный аккаунт лежит там же, где раньше был профиль, остальные рядом. */
class Accounts(private val context: Context) {
    private val prefs = context.getSharedPreferences("profile", 0)
    private val active = File(context.filesDir, "profile-avatar.jpg")
    val current: String get() = prefs.getString("account", "0") ?: "0"

    fun ids(): List<String> =
        ((prefs.getStringSet("accounts", emptySet()) ?: emptySet()) + current).sorted()

    fun name(id: String): String =
        prefs.getString(if (id == current) "nickname" else "nick_$id", "Игрок") ?: "Игрок"

    private fun avatar(id: String) = File(context.filesDir, "avatar_$id.jpg")

    private fun stash() {
        val id = current
        if (active.exists()) active.copyTo(avatar(id), overwrite = true) else avatar(id).delete()
        prefs.edit().putString("nick_$id", name(id)).putStringSet("accounts", ids().toSet()).apply()
    }

    fun switchTo(id: String) {
        if (id == current) return
        stash()
        val nick = name(id)
        if (avatar(id).exists()) avatar(id).copyTo(active, overwrite = true) else active.delete()
        prefs.edit().putString("account", id).putString("nickname", nick).apply()
    }

    fun create() {
        stash()
        val id = System.currentTimeMillis().toString()
        val nick = "Игрок ${ids().size + 1}"
        active.delete()
        prefs.edit().putStringSet("accounts", (ids() + id).toSet())
            .putString("account", id).putString("nickname", nick).apply()
    }

    fun remove(id: String) {
        if (id == current) return
        avatar(id).delete()
        prefs.edit().putStringSet("accounts", (ids() - id).toSet()).remove("nick_$id").apply()
    }
}

@Composable
fun AccountsSection(onChanged: () -> Unit) {
    val context = LocalContext.current
    val accounts = remember { Accounts(context) }
    var version by remember { mutableStateOf(0) }
    var doomed by remember { mutableStateOf<String?>(null) }

    fun refresh() {
        version++
        onChanged()
    }

    Text("Аккаунты", style = MaterialTheme.typography.titleMedium)
    key(version) {
        accounts.ids().forEach { id ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = id == accounts.current, onClick = { accounts.switchTo(id); refresh() })
                Text(accounts.name(id), Modifier.weight(1f))
                if (id != accounts.current) TextButton(onClick = { doomed = id }) { Text("Удалить") }
            }
        }
    }
    OutlinedButton(onClick = { accounts.create(); refresh() }) { Text("Новый аккаунт") }

    doomed?.let { id ->
        AlertDialog(
            onDismissRequest = { doomed = null },
            title = { Text("Удалить аккаунт ${accounts.name(id)}?") },
            confirmButton = {
                TextButton(onClick = { accounts.remove(id); doomed = null; refresh() }) { Text("Удалить") }
            },
            dismissButton = { TextButton(onClick = { doomed = null }) { Text("Отмена") } }
        )
    }
}
