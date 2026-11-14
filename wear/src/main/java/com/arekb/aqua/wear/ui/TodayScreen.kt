package com.arekb.aqua.wear.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ConfirmationDialog
import androidx.wear.compose.material3.ConfirmationDialogDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import com.arekb.aqua.domain.model.LiquidUnit
import com.arekb.aqua.wear.domain.TodayState
import com.arekb.aqua.wear.ui.theme.AquaWearTheme
import java.util.Locale.getDefault

@Composable
fun TodayScreen(
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    TodayScreenContent(
        state = state,
        onLogDrink = { amountMl ->
            viewModel.logDrink(amountMl)
        }
    )
}

@Composable
fun TodayScreenContent(
    state: TodayState?,
    onLogDrink: (Int) -> Unit
) {
    val columnState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()
    var showConfirmation by remember { mutableStateOf(false) }

    ScreenScaffold(
        scrollState = columnState
    ) { contentPadding ->
        if (state == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.wear.compose.material3.CircularProgressIndicator()
            }
        } else {
            TransformingLazyColumn(
                state = columnState,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    val totalDisplay = if (state.liquidUnit == LiquidUnit.OZ) {
                        (state.totalMl / 29.5735f).toInt()
                    } else {
                        state.totalMl
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec)
                    ) {
                        Text(
                            text = totalDisplay.toString(),
                            style = androidx.wear.compose.material3.MaterialTheme.typography.displayMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = state.liquidUnit.name.lowercase(getDefault()),
                            style = androidx.wear.compose.material3.MaterialTheme.typography.labelLarge,
                            color = androidx.wear.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                val presets = state.presetsMl.take(3)
                if (presets.isNotEmpty()) {
                    item {
                        val view = LocalView.current
                        val ml = presets[0]
                        val displayVal = if (state.liquidUnit == LiquidUnit.OZ) {
                            (ml / 29.5735f).toInt()
                        } else {
                            ml
                        }

                        val colorScheme = androidx.wear.compose.material3.MaterialTheme.colorScheme
                        val containerColor = colorScheme.primaryContainer
                        val contentColor = colorScheme.onPrimaryContainer

                        Button(
                            modifier = Modifier
                                .width(94.dp)
                                .transformedHeight(this, transformationSpec),
                            transformation = SurfaceTransformation(transformationSpec),
                            colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
                            onClick = {
                                view.performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM)
                                onLogDrink(ml)
                                showConfirmation = true
                            },
                            label = {
                                Text(
                                    text = "$displayVal",
                                    style = androidx.wear.compose.material3.MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            }
                        )
                    }
                }

                if (presets.size > 1) {
                    item {
                        val view = LocalView.current
                        val interactionSource1 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        val interactionSource2 = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        val sources = listOf(interactionSource1, interactionSource2)
                        val colorScheme = androidx.wear.compose.material3.MaterialTheme.colorScheme

                        androidx.wear.compose.material3.ButtonGroup(
                            modifier = Modifier
                                .fillMaxWidth()
                                .transformedHeight(this, transformationSpec)
                        ) {
                            presets.drop(1).forEachIndexed { index, ml ->
                                val displayVal = if (state.liquidUnit == LiquidUnit.OZ) {
                                    (ml / 29.5735f).toInt()
                                } else {
                                    ml
                                }
                                
                                val containerColor = if (index == 0) colorScheme.secondaryContainer else colorScheme.tertiaryContainer
                                val contentColor = if (index == 0) colorScheme.onSecondaryContainer else colorScheme.onTertiaryContainer

                                Button(
                                    interactionSource = sources[index],
                                    colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
                                    onClick = {
                                        view.performHapticFeedback(android.view.HapticFeedbackConstants.CONFIRM)
                                        onLogDrink(ml)
                                        showConfirmation = true
                                    },
                                    label = {
                                        Text(
                                            text = "$displayVal",
                                            style = androidx.wear.compose.material3.MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    ConfirmationDialog(
        visible = showConfirmation,
        onDismissRequest = { showConfirmation = false },
        text = { Text("Logged!") }
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Success",
            modifier = Modifier.size(ConfirmationDialogDefaults.IconSize)
        )
    }
}

@WearPreviewDevices
@Composable
fun TodayScreenPreview() {
    AquaWearTheme {
        TodayScreenContent(
            state = TodayState(
                totalMl = 400,
                goalMl = 2000,
                presetsMl = listOf(200, 350, 500),
                liquidUnit = LiquidUnit.ML,
                isSyncNeeded = false
            ),
            onLogDrink = {}
        )
    }
}

