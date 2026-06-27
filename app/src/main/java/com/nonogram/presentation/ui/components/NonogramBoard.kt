package com.nonogram.presentation.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nonogram.R
import com.nonogram.domain.model.CellState
import com.nonogram.domain.model.NonogramGame

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NonogramBoard(
    game: NonogramGame,
    reducedMotion: Boolean,
    onCellClick: (row: Int, col: Int) -> Unit,
    onCellLongPress: (row: Int, col: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val level = game.level
    val boardDescription = stringResource(R.string.nonogram_game)
    val clueSize = 28.dp
    val cellSize = when {
        level.width <= 5 -> 44.dp
        level.width <= 9 -> 36.dp
        level.width <= 12 -> 30.dp
        else -> 26.dp
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
            .semantics { contentDescription = boardDescription },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(
                R.string.cells_filled,
                game.cells.count { it == CellState.FILLED },
                level.solution.count { it }
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(verticalAlignment = Alignment.Top) {
            Box(modifier = Modifier.size(clueSize))

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    level.colClues.forEach { clues ->
                        ClueLabel(
                            text = clues.joinToString("\n"),
                            width = cellSize,
                            height = clueSize
                        )
                    }
                }

                level.rowClues.indices.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        ClueLabel(
                            text = level.rowClues[row].joinToString(" "),
                            width = clueSize,
                            height = cellSize,
                            horizontal = false
                        )
                        (0 until level.width).forEach { col ->
                            val index = row * level.width + col
                            val cell = game.cells[index]
                            NonogramCell(
                                state = cell,
                                size = cellSize,
                                onClick = { onCellClick(row, col) },
                                onLongClick = { onCellLongPress(row, col) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NonogramCell(
    state: CellState,
    size: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val background = when (state) {
        CellState.EMPTY -> MaterialTheme.colorScheme.surface
        CellState.FILLED -> MaterialTheme.colorScheme.primary
        CellState.MARKED -> MaterialTheme.colorScheme.surfaceVariant
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(background)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (state == CellState.MARKED) {
            Text(
                text = "×",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = (size.value * 0.55f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ClueLabel(
    text: String,
    width: Dp,
    height: Dp,
    horizontal: Boolean = true
) {
    Box(
        modifier = Modifier
            .size(width, height)
            .padding(1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (horizontal) 10.sp else 9.sp,
                lineHeight = if (horizontal) 12.sp else 10.sp
            ),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 4
        )
    }
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
