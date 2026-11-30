package com.nmanojlovski.briefing.feature.briefing

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nmanojlovski.briefing.ui.components.BackButton
import com.nmanojlovski.briefing.ui.components.brandTopBarColors
import com.nmanojlovski.briefing.ui.theme.Navy
import com.nmanojlovski.briefing.ui.theme.NavyLight
import com.nmanojlovski.briefing.ui.theme.Sun
import java.time.LocalDate
import java.util.Locale

// ===================== Screen 2: all briefings =====================

// Every briefing as a card, grouped by month. Pull down to reload the list.
// The ★ in the top bar switches between all briefings and only the archived ones.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(
    state: IndexState,
    archived: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpen: (BriefingEntry) -> Unit,
    onBack: () -> Unit
) {
    // The ★ in the top bar switches this. rememberSaveable keeps the choice when the phone is rotated.
    var onlyArchived by rememberSaveable { mutableStateOf(false) }
    // The big title shrinks into a normal top bar as you scroll down.
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(if (onlyArchived) "Archive" else "All briefings") },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    IconButton(onClick = { onlyArchived = !onlyArchived }) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = if (onlyArchived) "Show all briefings" else "Show only archived",
                            tint = if (onlyArchived) Sun else Color.White.copy(alpha = 0.6f)
                        )
                    }
                },
                colors = brandTopBarColors(),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        IndexContent(state, onRetry = onRefresh, Modifier.padding(innerPadding)) { loaded ->
            val shown = if (onlyArchived) {
                loaded.entries.filter { briefingFileName(it.url) in archived }
            } else {
                loaded.entries
            }
            PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = onRefresh) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)
                ) {
                    if (onlyArchived && shown.isEmpty()) {
                        item {
                            Text(
                                "No archived briefings yet.\nOpen a briefing and tap ★ to keep it on the phone for good. " +
                                    "Others are deleted from the phone after $KEEP_DAYS days.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp, top = 24.dp)
                            )
                        }
                    }
                    item {
                        Text(
                            "${countText(shown.size)} · updated ${loaded.updatedAt.format(UPDATED_FORMAT)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, top = 16.dp)
                        )
                    }
                    // One group per month; the month name stays on top while you scroll through it.
                    shown
                        .groupBy { parseDate(it.date)?.format(MONTH_YEAR) ?: "Other" }
                        .forEach { (month, entries) ->
                            stickyHeader { MonthHeader(month) }
                            items(entries) { entry ->
                                BriefingCard(
                                    entry,
                                    archived = briefingFileName(entry.url) in archived,
                                    onClick = { onOpen(entry) }
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(month: String) {
    Text(
        month.uppercase(Locale.ENGLISH),
        style = MaterialTheme.typography.labelLarge,
        letterSpacing = 1.5.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 4.dp, top = 20.dp, bottom = 10.dp)
    )
}

// A briefing in the list: calendar-style date, title, "Today"/"Yesterday"/weekday.
// Today's briefing gets a sun-coloured border and a NEW tag; archived ones get a ★.
@Composable
private fun BriefingCard(entry: BriefingEntry, archived: Boolean, onClick: () -> Unit) {
    val date = parseDate(entry.date)
    val isToday = date == LocalDate.now()
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = if (isToday) BorderStroke(2.dp, Sun) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            DateBadge(date)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    friendlyDate(entry.date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (archived) {
                Icon(Icons.Default.Star, contentDescription = "Archived", tint = Sun, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
            }
            if (isToday) Pill("NEW", highlighted = true)
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Day number and month in a small navy square, like a calendar page.
@Composable
private fun DateBadge(date: LocalDate?) {
    Column(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Navy, NavyLight))),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            date?.dayOfMonth?.toString() ?: "?",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            lineHeight = 24.sp
        )
        Text(
            date?.format(SHORT_MONTH)?.uppercase(Locale.ENGLISH) ?: "",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Sun
        )
    }
}

// ===================== Screen 3: one briefing =====================

// ★ archives the briefing: it then stays on the phone for good instead of KEEP_DAYS days.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    title: String,
    url: String,
    archived: Boolean,
    loadPage: suspend (String) -> String?,
    onToggleArchive: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    IconButton(onClick = {
                        onToggleArchive()
                        val message = if (archived) {
                            "Removed from the archive"
                        } else {
                            "Archived: kept on the phone for good"
                        }
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = if (archived) "Remove from archive" else "Archive",
                            tint = if (archived) Sun else Color.White.copy(alpha = 0.6f)
                        )
                    }
                    IconButton(onClick = { shareBriefing(context, title, url) }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                },
                colors = brandTopBarColors()
            )
        }
    ) { innerPadding ->
        BriefingWebView(url = url, loadPage = loadPage, modifier = Modifier.padding(innerPadding))
    }
}

// ===================== Shared pieces =====================

// Shows a spinner while loading, or an error with "Try again", or "No briefings yet".
// Once there's a list it shows `content`, with an "Offline" banner above it when needed.
@Composable
fun IndexContent(
    state: IndexState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (IndexState.Loaded) -> Unit
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (state) {
            IndexState.Loading -> CircularProgressIndicator()
            is IndexState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.message, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
                Button(onClick = onRetry) { Text("Try again") }
            }
            is IndexState.Loaded -> Column(modifier = Modifier.fillMaxSize()) {
                if (state.offline) OfflineBanner()
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (state.entries.isEmpty()) Text("No briefings yet.") else content(state)
                }
            }
        }
    }
}

@Composable
private fun OfflineBanner() {
    Text(
        "Offline – showing briefings saved on the phone",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onTertiaryContainer,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(8.dp)
    )
}

// A small rounded label, e.g. "NEW" or "TODAY'S BRIEFING".
@Composable
private fun Pill(text: String, highlighted: Boolean) {
    val colors = MaterialTheme.colorScheme
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = if (highlighted) colors.onTertiaryContainer else colors.onSecondaryContainer,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (highlighted) colors.tertiaryContainer else colors.secondaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

// Opens Android's share sheet (Viber, Gmail, ...) with the briefing's title and link.
private fun shareBriefing(context: Context, title: String, url: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, title)
        .putExtra(Intent.EXTRA_TEXT, "$title\n$url")
    context.startActivity(Intent.createChooser(send, null))
}
