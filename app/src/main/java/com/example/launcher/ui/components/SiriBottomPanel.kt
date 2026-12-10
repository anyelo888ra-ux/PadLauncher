package com.example.launcher.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.launcher.domain.model.SiriMessage
import com.example.launcher.domain.model.SiriTrainingRule
import com.example.launcher.domain.model.SystemResourcesInfo
import com.example.ui.theme.AppleBlueDark
import com.example.ui.theme.AppleBlueLight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class SiriTab {
    ASK,
    TRAIN,
}

/**
 * Panel inferior funcional de Siri con el motor local PadAI Core (< 5 MB, 100% CPU).
 * Incluye chips inteligentes (clima, cálculos, apps) y pestaña "Entrenar IA" con exportar/importar JSON.
 */
@Composable
fun SiriBottomPanel(
    isDarkMode: Boolean,
    messages: List<SiriMessage>,
    trainedRules: List<SiriTrainingRule>,
    systemResources: SystemResourcesInfo,
    onSubmitQuery: (String) -> Unit,
    onTrainRule: (String, String) -> Unit,
    onDeleteRule: (String) -> Unit,
    onExportRulesJson: () -> String,
    onImportRulesJson: (String) -> Int?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(SiriTab.ASK) }
    var queryInput by remember { mutableStateOf("") }
    var trainQuestion by remember { mutableStateOf("") }
    var trainAnswer by remember { mutableStateOf("") }
    var trainStatusMsg by remember { mutableStateOf<String?>(null) }

    val exportSuccessMsg = stringResource(R.string.siri_export_done)
    val importErrorMsg = stringResource(R.string.siri_import_error)
    val savedToastMsg = stringResource(R.string.siri_train_saved_toast)

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val json = onExportRulesJson()
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                }.onSuccess {
                    withContext(Dispatchers.Main) { trainStatusMsg = exportSuccessMsg }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val content = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                withContext(Dispatchers.Main) {
                    val count = if (content != null) onImportRulesJson(content) else null
                    trainStatusMsg = if (count != null) {
                        context.getString(R.string.siri_import_done, count)
                    } else {
                        importErrorMsg
                    }
                }
            }
        }
    }

    val panelShape = RoundedCornerShape(32.dp)
    val panelBackground = if (isDarkMode) Color(0xF0151822) else Color(0xF21A2236)
    val borderColor = Color.White.copy(alpha = 0.25f)
    val accentBlue = if (isDarkMode) AppleBlueDark else AppleBlueLight
    val ramBudgetMb = systemResources.availableRamMb.coerceIn(30L, 1024L)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
            .testTag("siri_bottom_panel"),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 700.dp)
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .shadow(24.dp, panelShape)
                .clip(panelShape)
                .background(panelBackground)
                .border(1.dp, borderColor, panelShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(horizontal = 22.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GlowingSiriSphere(modifier = Modifier.size(44.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.siri_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Text(
                            text = "${stringResource(R.string.siri_subtitle)} · $ramBudgetMb MB disp.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF93C5FD),
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .testTag("siri_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.siri_close),
                        tint = Color.White,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SiriSegmentedTab(
                    label = stringResource(R.string.siri_tab_ask),
                    selected = activeTab == SiriTab.ASK,
                    accentColor = accentBlue,
                    testTag = "siri_tab_ask",
                    onClick = { activeTab = SiriTab.ASK },
                    modifier = Modifier.weight(1f),
                )
                SiriSegmentedTab(
                    label = stringResource(R.string.siri_tab_train),
                    selected = activeTab == SiriTab.TRAIN,
                    accentColor = accentBlue,
                    testTag = "siri_tab_train",
                    onClick = {
                        trainStatusMsg = null
                        activeTab = SiriTab.TRAIN
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (activeTab) {
                SiriTab.ASK -> {
                    SiriAskContent(
                        messages = messages,
                        queryInput = queryInput,
                        accentBlue = accentBlue,
                        onQueryChange = { queryInput = it },
                        onSend = { text ->
                            onSubmitQuery(text)
                            queryInput = ""
                        },
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }

                SiriTab.TRAIN -> {
                    SiriTrainContent(
                        question = trainQuestion,
                        answer = trainAnswer,
                        statusMessage = trainStatusMsg,
                        rules = trainedRules,
                        accentBlue = accentBlue,
                        onQuestionChange = {
                            trainQuestion = it
                            trainStatusMsg = null
                        },
                        onAnswerChange = {
                            trainAnswer = it
                            trainStatusMsg = null
                        },
                        onSaveRule = {
                            onTrainRule(trainQuestion, trainAnswer)
                            trainQuestion = ""
                            trainAnswer = ""
                            trainStatusMsg = savedToastMsg
                        },
                        onDeleteRule = onDeleteRule,
                        onExportClick = { exportLauncher.launch("padai_training.json") },
                        onImportClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }
        }
    }
}

@Composable
private fun SiriSegmentedTab(
    label: String,
    selected: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accentColor else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
        )
    }
}

@Composable
private fun SiriAskContent(
    messages: List<SiriMessage>,
    queryInput: String,
    accentBlue: Color,
    onQueryChange: (String) -> Unit,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickCommands = listOf(
        "¿Qué tiempo hace?",
        "Cuánto es 25 * 4",
        "Abre Cámara",
        "¿Qué hora es?",
        "Modo oscuro",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            quickCommands.forEach { cmd ->
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                        .clickable { onSend(cmd) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF67E8F9),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = cmd,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GlowingSiriSphere(modifier = Modifier.size(72.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.siri_welcome),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 110.dp, max = 210.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start,
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 460.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (msg.isFromUser) accentBlue
                                    else Color.White.copy(alpha = 0.12f)
                                )
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = queryInput,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.siri_input_hint),
                        color = Color.White.copy(alpha = 0.55f),
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (queryInput.isNotBlank()) onSend(queryInput)
                    }
                ),
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.White.copy(alpha = 0.10f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.07f),
                    focusedBorderColor = accentBlue,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    cursorColor = Color(0xFF38BDF8),
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("siri_query_input"),
            )

            IconButton(
                onClick = { if (queryInput.isNotBlank()) onSend(queryInput) },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accentBlue)
                    .testTag("siri_send_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = stringResource(R.string.siri_send),
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun SiriTrainContent(
    question: String,
    answer: String,
    statusMessage: String?,
    rules: List<SiriTrainingRule>,
    accentBlue: Color,
    onQuestionChange: (String) -> Unit,
    onAnswerChange: (String) -> Unit,
    onSaveRule: () -> Unit,
    onDeleteRule: (String) -> Unit,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = question,
            onValueChange = onQuestionChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = stringResource(R.string.siri_train_question_hint),
                    color = Color.White.copy(alpha = 0.55f),
                )
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.White.copy(alpha = 0.10f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.07f),
                focusedBorderColor = accentBlue,
                unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("siri_train_question_input"),
        )

        OutlinedTextField(
            value = answer,
            onValueChange = onAnswerChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = stringResource(R.string.siri_train_answer_hint),
                    color = Color.White.copy(alpha = 0.55f),
                )
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = Color.White.copy(alpha = 0.10f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.07f),
                focusedBorderColor = accentBlue,
                unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("siri_train_answer_input"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExportClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("siri_export_json_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Upload,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.siri_export_json),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                OutlinedButton(
                    onClick = onImportClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("siri_import_json_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.siri_import_json),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            Button(
                onClick = onSaveRule,
                enabled = question.isNotBlank() && answer.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("siri_train_save_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.siri_train_save))
            }
        }

        if (statusMessage != null) {
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF4ADE80),
            )
        }

        if (rules.isEmpty()) {
            Text(
                text = stringResource(R.string.siri_train_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.68f),
                modifier = Modifier.padding(vertical = 8.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 145.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items = rules, key = { it.id }) { rule ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.09f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.question,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF93C5FD),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = rule.answer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onDeleteRule(rule.id) },
                            modifier = Modifier.testTag("delete_siri_rule_${rule.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_rule),
                                tint = Color.White.copy(alpha = 0.72f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlowingSiriSphere(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "siriOrb")

    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "siriRotation",
    )

    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "siriPulse",
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.36f
        val rad = angle * (PI / 180.0)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.45f),
                    Color(0xFFA855F7).copy(alpha = 0.25f),
                    Color.Transparent,
                ),
                center = center,
                radius = baseRadius * 1.55f * pulse,
            ),
            radius = baseRadius * 1.55f * pulse,
            center = center,
        )

        drawCircle(
            color = Color(0xFF090D1A),
            radius = baseRadius,
            center = center,
        )

        val cyanCenter = Offset(
            x = center.x + (cos(rad) * baseRadius * 0.28f).toFloat(),
            y = center.y + (sin(rad) * baseRadius * 0.28f).toFloat(),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF22D3EE).copy(alpha = 0.92f),
                    Color(0xFF3B82F6).copy(alpha = 0.35f),
                    Color.Transparent,
                ),
                center = cyanCenter,
                radius = baseRadius * 0.85f,
            ),
            radius = baseRadius * 0.95f,
            center = center,
        )

        val pinkCenter = Offset(
            x = center.x + (cos(rad + PI) * baseRadius * 0.26f).toFloat(),
            y = center.y + (sin(rad + PI) * baseRadius * 0.26f).toFloat(),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF472B6).copy(alpha = 0.88f),
                    Color(0xFFA855F7).copy(alpha = 0.40f),
                    Color.Transparent,
                ),
                center = pinkCenter,
                radius = baseRadius * 0.82f,
            ),
            radius = baseRadius * 0.95f,
            center = center,
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f),
                    Color.White.copy(alpha = 0f),
                ),
                center = center,
                radius = baseRadius * 0.45f * pulse,
            ),
            radius = baseRadius * 0.45f * pulse,
            center = center,
        )
    }
}
