package com.zarbiqo.app.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zarbiqo.app.R
import com.zarbiqo.app.domain.Fact
import com.zarbiqo.app.domain.FactProgress
import com.zarbiqo.app.domain.LearningStatus
import com.zarbiqo.app.domain.NumberFormatter
import com.zarbiqo.app.presentation.AppUiState

@Composable
internal fun PageContent(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val horizontalPadding = if (maxWidth >= 600.dp) {
            ZarbiqoTokens.pageHorizontalWide
        } else {
            ZarbiqoTokens.pageHorizontal
        }
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = ZarbiqoTokens.pageVertical),
            verticalArrangement = Arrangement.spacedBy(ZarbiqoTokens.pageSpacing),
            content = content,
        )
    }
}

@Composable
internal fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun LearningCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val friendly = LocalFriendlyPresentation.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = ZarbiqoTokens.cardShape(friendly),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (friendly) 2.dp else 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(ZarbiqoTokens.cardPadding),
            verticalArrangement = Arrangement.spacedBy(ZarbiqoTokens.cardSpacing),
            content = content,
        )
    }
}

@Composable
internal fun PrimaryAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().sizeIn(minHeight = ZarbiqoTokens.primaryActionHeight),
        enabled = enabled,
        shape = ZarbiqoTokens.controlShape,
        colors = ButtonDefaults.buttonColors(),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun SecondaryAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().sizeIn(minHeight = ZarbiqoTokens.secondaryActionHeight),
        enabled = enabled,
        shape = ZarbiqoTokens.controlShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun EquationDisplay(
    equation: String,
    accessibilityLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    val isolated = if ('\u2066' in equation) equation else "\u2066$equation\u2069"
    Text(
        text = isolated,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                if (accessibilityLabel != null) contentDescription = accessibilityLabel
            },
        style = MaterialTheme.typography.displaySmall.copy(
            fontSize = 32.sp,
            lineHeight = 42.sp,
            textDirection = TextDirection.Ltr,
        ),
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
internal fun EquationCard(
    equation: String,
    accessibilityLabel: String? = null,
) {
    LearningCard {
        EquationDisplay(equation = equation, accessibilityLabel = accessibilityLabel)
    }
}

@Composable
internal fun FactStatusText(
    progress: FactProgress?,
    nowMillis: Long,
    state: AppUiState,
) {
    if (progress == null) return
    val label = when (progress.status(nowMillis)) {
        LearningStatus.NEW -> R.string.state_new
        LearningStatus.LEARNING -> R.string.state_learning
        LearningStatus.PRACTICING -> R.string.state_practicing
        LearningStatus.NEEDS_REVIEW -> R.string.state_needs_review
        LearningStatus.MASTERED -> R.string.state_mastered
    }
    Text(
        text = androidx.compose.ui.res.stringResource(label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
    )
}

@Composable
internal fun ProgressLine(progress: Float, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        androidx.compose.material3.LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(9.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Composable
internal fun StatValue(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun SpacerHeight(height: Int = 4) {
    Spacer(Modifier.height(height.dp))
}

internal fun formatNumber(state: AppUiState, value: Int): String = NumberFormatter.format(
    value = value,
    languageCode = state.preferences.languageCode,
    style = state.preferences.numberStyle,
)

internal fun formatNumberLong(state: AppUiState, value: Long): String = NumberFormatter.format(
    value = value,
    languageCode = state.preferences.languageCode,
    style = state.preferences.numberStyle,
)

internal fun formatNumerals(state: AppUiState, text: String): String {
    val usePersian = when (state.preferences.numberStyle) {
        com.zarbiqo.app.domain.NumberStyle.AUTOMATIC -> state.preferences.languageCode == "fa"
        com.zarbiqo.app.domain.NumberStyle.LATIN -> false
        com.zarbiqo.app.domain.NumberStyle.PERSIAN -> true
    }
    if (!usePersian) return text
    return buildString(text.length) {
        text.forEach { character ->
            append(if (character in '0'..'9') ('۰'.code + character.code - '0'.code).toChar() else character)
        }
    }
}

internal fun equationText(state: AppUiState, fact: Fact, result: Int? = fact.product): String {
    val first = formatNumber(state, fact.first)
    val second = formatNumber(state, fact.second)
    return if (result == null) {
        "\u2066$first × $second = ?\u2069"
    } else {
        "\u2066$first × $second = ${formatNumber(state, result)}\u2069"
    }
}

@Composable
internal fun accessibleEquation(state: AppUiState, fact: Fact): String {
    val context = androidx.compose.ui.platform.LocalContext.current
    return context.getString(
        R.string.table_fact_accessibility,
        formatNumber(state, fact.first),
        formatNumber(state, fact.second),
        formatNumber(state, fact.product),
    )
}
