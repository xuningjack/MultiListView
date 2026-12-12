package com.example.multilistview.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.multilistview.R
import com.example.multilistview.domain.CatalogNode
import com.example.multilistview.domain.FirstColumnRow
import com.example.multilistview.domain.LinkageLevel
import com.example.multilistview.domain.firstColumnRows
import com.example.multilistview.ui.theme.LinkageColors

@Composable
fun LinkageScreen(viewModel: LinkageViewModel = viewModel()) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val rows = remember(state.roots) { firstColumnRows(state.roots) }
    val firstListState = rememberLazyListState()
    val secondListState = rememberLazyListState()
    val thirdListState = rememberLazyListState()

    LaunchedEffect(state.announcementSerial) {
        val names = state.announcement ?: return@LaunchedEffect
        val text = context.getString(R.string.selected_result, names.joinToString(" / "))
        viewModel.consumeAnnouncement()
        snackbarHostState.showSnackbar(text)
    }
    LaunchedEffect(state.scrollSerial) {
        val letter = state.scrollLetter ?: return@LaunchedEffect
        val index = rows.indexOfFirst { row ->
            when (row) {
                is FirstColumnRow.Header -> row.letter == letter
                is FirstColumnRow.Entry -> row.node.sortLetter == letter
            }
        }
        if (index >= 0) {
            firstListState.scrollToItem(index)
        }
    }
    LaunchedEffect(state.selectedFirstId) {
        if (secondListState.layoutInfo.totalItemsCount > 0) {
            secondListState.scrollToItem(0)
        }
    }
    LaunchedEffect(state.selectedSecondId) {
        if (thirdListState.layoutInfo.totalItemsCount > 0) {
            thirdListState.scrollToItem(0)
        }
    }

    val first = state.roots.firstOrNull { it.id == state.selectedFirstId }
    val second = first?.children?.firstOrNull { it.id == state.selectedSecondId }
    val firstWeight = animateFloatAsState(
        targetValue = when {
            state.showThird -> 4f
            state.showSecond -> 4f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 280),
        label = "firstWeight",
    ).value
    val secondWeight = animateFloatAsState(
        targetValue = if (state.showThird) 5f else 6f,
        animationSpec = tween(durationMillis = 280),
        label = "secondWeight",
    ).value

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Header(level = state.level, onLevel = viewModel::setLevel)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Box(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxSize()) {
                    FirstColumn(
                        rows = rows,
                        selectedId = state.selectedFirstId,
                        onSelect = viewModel::selectFirst,
                        listState = firstListState,
                        modifier = Modifier.weight(firstWeight),
                    )
                    if (state.showSecond && first != null) {
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NodeColumn(
                            nodes = first.children,
                            selectedId = state.selectedSecondId,
                            onSelect = viewModel::selectSecond,
                            listState = secondListState,
                            modifier = Modifier
                                .weight(secondWeight)
                                .enterFromEnd(),
                        )
                    }
                    if (state.showThird && second != null) {
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NodeColumn(
                            nodes = second.children,
                            selectedId = state.selectedThirdId,
                            onSelect = viewModel::selectThird,
                            listState = thirdListState,
                            modifier = Modifier
                                .weight(3.5f)
                                .enterFromEnd(),
                        )
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    AlphabetSideBar(
                        activeLetter = state.activeLetter,
                        onLetter = viewModel::focusLetter,
                        onRelease = viewModel::releaseLetter,
                        contentDescription = stringResource(R.string.alphabet_index),
                        modifier = Modifier.width(40.dp),
                    )
                }
                state.activeLetter?.let { letter ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(LinkageColors.accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = letter,
                            color = Color.White,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(level: LinkageLevel, onLevel: (LinkageLevel) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.screen_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            LevelSwitch(level = level, onLevel = onLevel)
        }
        Text(
            text = stringResource(R.string.screen_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun LevelSwitch(level: LinkageLevel, onLevel: (LinkageLevel) -> Unit) {
    Row(
        modifier = Modifier
            .padding(start = 12.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(3.dp),
    ) {
        LevelChip(
            text = stringResource(R.string.level_two),
            selected = level == LinkageLevel.Two,
            onClick = { onLevel(LinkageLevel.Two) },
        )
        LevelChip(
            text = stringResource(R.string.level_three),
            selected = level == LinkageLevel.Three,
            onClick = { onLevel(LinkageLevel.Three) },
        )
    }
}

@Composable
private fun LevelChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        color = if (selected) LinkageColors.accent else MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
private fun FirstColumn(
    rows: List<FirstColumnRow>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val selectedColor = LinkageColors.selected()
    LazyColumn(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface),
        state = listState,
        contentPadding = PaddingValues(bottom = 12.dp),
    ) {
        items(
            items = rows,
            key = { it.key },
            contentType = { row ->
                when (row) {
                    is FirstColumnRow.Header -> "header"
                    is FirstColumnRow.Entry -> "entry"
                }
            },
        ) { row ->
            when (row) {
                is FirstColumnRow.Header -> SectionHeader(row.letter)
                is FirstColumnRow.Entry -> CatalogRow(
                    name = row.node.name,
                    selected = row.node.id == selectedId,
                    selectedColor = selectedColor,
                    onClick = { onSelect(row.node.id) },
                )
            }
        }
    }
}

@Composable
private fun NodeColumn(
    nodes: List<CatalogNode>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val selectedColor = LinkageColors.selected()
    LazyColumn(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface),
        state = listState,
        contentPadding = PaddingValues(bottom = 12.dp),
    ) {
        items(items = nodes, key = { it.id }) { node ->
            CatalogRow(
                name = node.name,
                selected = node.id == selectedId,
                selectedColor = selectedColor,
                onClick = { onSelect(node.id) },
            )
        }
    }
}

@Composable
private fun SectionHeader(letter: String) {
    Text(
        text = letter,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        color = LinkageColors.accent,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
    )
}

@Composable
private fun CatalogRow(
    name: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (selected) selectedColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 18.dp)
                .background(if (selected) LinkageColors.accent else Color.Transparent),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = name,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Modifier.enterFromEnd(): Modifier {
    val entered = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered.value = true }
    val shift = animateDpAsState(
        targetValue = if (entered.value) 0.dp else 56.dp,
        animationSpec = tween(durationMillis = 280),
        label = "enterOffset",
    ).value
    val alpha = animateFloatAsState(
        targetValue = if (entered.value) 1f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "enterAlpha",
    ).value
    return offset(x = shift).graphicsLayer { this.alpha = alpha }
}
