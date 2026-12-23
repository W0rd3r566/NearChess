package dev.nearchess

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private const val INF = 200000

private fun value(c: Char) = when (c.uppercaseChar()) {
    'P' -> 100
    'N' -> 320
    'B' -> 330
    'R' -> 500
    'Q' -> 900
    else -> 0
}

private fun evaluate(p: Position): Int = p.board.withIndex().sumOf { (sq, c) ->
    if (c == '.') 0 else {
        val center = 7 - kotlin.math.abs(sq % 8 * 2 - 7) - kotlin.math.abs(sq / 8 * 2 - 7)
        val bonus = if (c.uppercaseChar() in "NBP") center * 3 else 0
        (value(c) + bonus) * if (c.isUpperCase() == p.white) 1 else -1
    }
}

private fun score(p: Position, depth: Int, low: Int, high: Int, ctx: CoroutineContext): Int {
    ctx.ensureActive()
    val moves = p.legal()
    if (moves.isEmpty()) return if (p.check()) -100000 - depth else 0
    var alpha = low
    if (depth <= 0) {
        val stand = evaluate(p)
        if (stand >= high) return high
        alpha = maxOf(alpha, stand)
    }
    val tries = if (depth > 0) moves else moves.filter { p.board[it.to] != '.' }
    for (m in tries.sortedByDescending { value(p.board[it.to]) }) {
        val v = -score(p.play(m), depth - 1, -high, -alpha, ctx)
        if (v >= high) return high
        alpha = maxOf(alpha, v)
    }
    return alpha
}

private fun judge(before: Position, after: Position, ctx: CoroutineContext): String {
    var best = -INF
    var bestMove: Move? = null
    for (m in before.legal()) {
        val v = -score(before.play(m), 2, -INF, -best, ctx)
        if (v > best) {
            best = v
            bestMove = m
        }
    }
    val top = bestMove ?: return ""
    if (before.play(top) == after) return "Лучший ★"
    val loss = best + score(after, 2, -INF, INF, ctx)
    val label = when {
        loss < 60 -> "Хороший"
        loss < 120 -> "Неточность ?!"
        loss < 250 -> "Ошибка ?"
        else -> "Зевок ??"
    }
    return "$label (лучше ${before.san(top)})"
}

@Composable
fun GameReviewButton(history: List<Position>, notation: List<String>) {
    var open by remember { mutableStateOf(false) }
    TextButton(enabled = notation.isNotEmpty(), onClick = { open = true }) { Text("Разбор партии") }
    if (!open) return
    val lines = remember(history) { mutableStateListOf<String>() }
    LaunchedEffect(history) {
        lines.clear()
        for (i in notation.indices) {
            val verdict = withContext(Dispatchers.Default) {
                judge(history[i], history[i + 1], coroutineContext)
            }
            val number = "${history[i].full}${if (history[i].white) "." else "..."}"
            lines.add("$number ${notation[i]}: $verdict")
        }
    }
    AlertDialog(
        onDismissRequest = { open = false },
        title = { Text("Разбор: ${lines.size} из ${notation.size}") },
        text = {
            LazyColumn(Modifier.heightIn(max = 400.dp)) {
                items(lines) { Text(it, Modifier.padding(vertical = 4.dp)) }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text("Закрыть") } }
    )
}
