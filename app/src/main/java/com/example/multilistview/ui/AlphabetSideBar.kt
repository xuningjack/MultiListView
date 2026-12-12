package com.example.multilistview.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.multilistview.ui.theme.LinkageColors

private val AlphabetLetters: List<String> = ('A'..'Z').map { it.toString() } + "#"

@Composable
fun AlphabetSideBar(
    activeLetter: String?,
    onLetter: (String) -> Unit,
    onRelease: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(AlphabetLetters) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun letterAt(y: Float): String {
                        val height = size.height.toFloat().coerceAtLeast(1f)
                        val index = (y / height * AlphabetLetters.size)
                            .toInt()
                            .coerceIn(0, AlphabetLetters.lastIndex)
                        return AlphabetLetters[index]
                    }
                    onLetter(letterAt(down.position.y))
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        change.consume()
                        onLetter(letterAt(change.position.y))
                    }
                    onRelease()
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val sidebarColor = LinkageColors.sidebar()
        AlphabetLetters.forEach { letter ->
            val selected = letter == activeLetter
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter,
                    color = if (selected) LinkageColors.accent else sidebarColor,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
