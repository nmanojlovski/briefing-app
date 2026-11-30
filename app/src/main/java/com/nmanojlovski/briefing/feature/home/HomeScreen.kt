package com.nmanojlovski.briefing.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nmanojlovski.briefing.R
import com.nmanojlovski.briefing.feature.briefing.IndexState
import com.nmanojlovski.briefing.feature.briefing.UPDATED_FORMAT
import com.nmanojlovski.briefing.feature.briefing.WEEKDAY_DATE
import com.nmanojlovski.briefing.feature.briefing.countText
import com.nmanojlovski.briefing.feature.budget.formatMkd
import com.nmanojlovski.briefing.ui.theme.Navy
import com.nmanojlovski.briefing.ui.theme.NavyLight
import com.nmanojlovski.briefing.ui.theme.Sun
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

// Greeting and date on a dark blue band, then the menu.
@Composable
fun HomeScreen(
    state: IndexState,
    isDark: Boolean,
    budgetSpent: Long,
    onShowAll: () -> Unit,
    onOpenWheel: () -> Unit,
    onOpenBudget: () -> Unit,
    onToggleTheme: () -> Unit
) {
    // Surface paints the background and sets the matching text colour (light text in dark mode).
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            HomeHeader(
                offline = (state as? IndexState.Loaded)?.offline == true,
                isDark = isDark,
                onToggleTheme = onToggleTheme
            )
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(20.dp)) // a little room between the blue band and the tiles
                MenuTile(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "Briefings",
                    subtitle = when (state) {
                        is IndexState.Loaded ->
                            "${countText(state.entries.size)} · updated ${state.updatedAt.format(UPDATED_FORMAT)}"
                        IndexState.Loading -> "Loading…"
                        is IndexState.Error -> "Browse all briefings"
                    },
                    onClick = onShowAll
                )
                Spacer(Modifier.height(12.dp))
                MenuTile(
                    icon = Icons.Default.Refresh,
                    title = "Spin the wheel",
                    subtitle = "Let the wheel pick a name",
                    onClick = onOpenWheel
                )
                Spacer(Modifier.height(12.dp))
                MenuTile(
                    icon = Icons.Default.ShoppingCart,
                    title = "Budget",
                    subtitle = if (budgetSpent > 0) {
                        "Spent this month: ${formatMkd(budgetSpent)}"
                    } else {
                        "Track deposits and spending"
                    },
                    onClick = onOpenBudget
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// The dark blue band with the sun or the moon (see Sky.kt), and the light/dark button top-left.
@Composable
private fun HomeHeader(offline: Boolean, isDark: Boolean, onToggleTheme: () -> Unit) {
    // Worked out again every minute while the menu is open, so the sun moves and the moon comes out.
    val sky by produceState(initialValue = skyAt(LocalDateTime.now())) {
        while (true) {
            delay(60_000)
            value = skyAt(LocalDateTime.now())
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind { drawSky(sky) }
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        // The small light/dark button. The offset lines its circle up with the text below
        // (the button's touch area is a bit bigger than the circle you see).
        ThemeToggle(isDark, onToggleTheme, Modifier.offset(x = (-8).dp))
        Text(
            "PERSONAL APP",
            style = MaterialTheme.typography.labelLarge,
            color = Sun,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(greeting(), style = MaterialTheme.typography.displaySmall, color = Color.White)
        Text(
            LocalDate.now().format(WEEKDAY_DATE),
            style = MaterialTheme.typography.titleMedium,
            fontFamily = FontFamily.Default,
            color = Color.White.copy(alpha = 0.8f)
        )
        if (offline) {
            Spacer(Modifier.height(12.dp))
            Text(
                "Offline · showing saved briefings",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

// Light/dark switch: a sun while the app is light, a moon while it's dark. Tap to switch.
@Composable
private fun ThemeToggle(isDark: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onToggle, modifier = modifier) {
        Icon(
            painter = painterResource(if (isDark) R.drawable.ic_moon else R.drawable.ic_sun),
            contentDescription = if (isDark) "Switch to light mode" else "Switch to dark mode",
            tint = Color.White,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
                .padding(7.dp)
        )
    }
}

// The curtain shown while switching between light and dark: navy with a sun or moon.
// It fades in, the colours change behind it, and it fades out (see MainActivity).
@Composable
fun ThemeCurtain(alpha: Float, moon: Boolean) {
    if (alpha == 0f) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha }
            .background(Navy),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(if (moon) R.drawable.ic_moon else R.drawable.ic_sun),
            contentDescription = null,
            tint = Sun,
            modifier = Modifier.size(56.dp)
        )
    }
}

// One row of the menu: coloured icon, title, subtitle and an arrow.
@Composable
private fun MenuTile(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(Navy, NavyLight))),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Sun)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Good morning"
    in 12..17 -> "Good afternoon"
    else -> "Good evening"
}
