package com.jetbrains.task.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jetbrains.task.helpers.*
import com.jetbrains.task.model.ErrorLocation
import com.jetbrains.task.resources.Strings

@Composable
fun OutputPaneHeader(modifier: Modifier = Modifier) {
        Surface(
                modifier = modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondaryContainer
        ) {
                Text(
                        text = Strings.Output.TITLE,
                        modifier = Modifier.padding(8.dp),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                )
        }
}

@Composable
fun OutputTextContent(
        annotatedOutput: AnnotatedString,
        hasErrorAnnotations: Boolean,
        onErrorLocationClick: ((ErrorLocation) -> Unit)?,
        modifier: Modifier = Modifier
) {
        if (hasErrorAnnotations && onErrorLocationClick != null) {
                ClickableText(
                        text = annotatedOutput,
                        modifier = modifier.fillMaxWidth().pointerHoverIcon(PointerIcon.Hand),
                        style =
                                MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp
                                ),
                        onClick = { offset ->
                                findErrorLocationAtOffset(annotatedOutput, offset)?.let { annotation
                                        ->
                                        parseErrorLocationFromAnnotation(annotation)?.let {
                                                (line, column) ->
                                                onErrorLocationClick(ErrorLocation(line, column))
                                        }
                                }
                        }
                )
        } else {
                SelectionContainer {
                        Text(
                                text = annotatedOutput,
                                modifier = modifier.fillMaxWidth(),
                                style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 12.sp
                                        )
                        )
                }
        }
}

@Composable
fun OutputInputField(
        inputText: String,
        onInputTextChange: (String) -> Unit,
        onInputSubmit: (String) -> Unit,
        focusRequester: FocusRequester,
        modifier: Modifier = Modifier
) {
        Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
                Text(
                        text = "> ",
                        style =
                                MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                )
                )
                OutlinedTextField(
                        value = inputText,
                        onValueChange = onInputTextChange,
                        modifier = Modifier.weight(1f).focusRequester(focusRequester),
                        textStyle =
                                MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp
                                ),
                        singleLine = true,
                        keyboardOptions =
                                KeyboardOptions(
                                        imeAction = androidx.compose.ui.text.input.ImeAction.Send
                                ),
                        keyboardActions =
                                KeyboardActions(
                                        onSend = {
                                                if (inputText.isNotEmpty()) {
                                                        onInputSubmit(inputText)
                                                        onInputTextChange("")
                                                }
                                        },
                                        onDone = {
                                                if (inputText.isNotEmpty()) {
                                                        onInputSubmit(inputText)
                                                        onInputTextChange("")
                                                }
                                        }
                                ),
                        colors =
                                OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor =
                                                MaterialTheme.colorScheme.primary.copy(
                                                        alpha = 0.5f
                                                ),
                                        unfocusedBorderColor =
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                )
        }
}

@Composable
fun OutputPane(
        outputContent: String,
        modifier: Modifier = Modifier,
        onErrorLocationClick: ((ErrorLocation) -> Unit)? = null,
        waitingForInput: Boolean = false,
        onInputSubmit: ((String) -> Unit)? = null
) {
        var inputText by remember { mutableStateOf("") }
        val scrollState = rememberScrollState()
        val focusRequester = remember { FocusRequester() }
        val errorColor = MaterialTheme.colorScheme.error
        val linkColor = MaterialTheme.colorScheme.primary
        val annotatedOutput =
                remember(outputContent, errorColor, linkColor, onErrorLocationClick != null) {
                        buildAnnotatedOutputString(
                                outputContent = outputContent,
                                errorColor = errorColor,
                                linkColor = linkColor,
                                enableClickableLocations = onErrorLocationClick != null
                        )
                }
        val hasErrorAnnotations = remember(annotatedOutput) { hasErrorAnnotations(annotatedOutput) }

        LaunchedEffect(outputContent, waitingForInput) {
                kotlinx.coroutines.delay(50)
                scrollState.animateScrollTo(scrollState.maxValue)
                if (waitingForInput) {
                        kotlinx.coroutines.delay(100)
                        focusRequester.requestFocus()
                }
        }

        Card(
                modifier = modifier.fillMaxSize(),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
                Column(modifier = Modifier.fillMaxSize()) {
                        OutputPaneHeader()

                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .padding(8.dp)
                                                .verticalScroll(scrollState)
                        ) {
                                OutputTextContent(
                                        annotatedOutput = annotatedOutput,
                                        hasErrorAnnotations = hasErrorAnnotations,
                                        onErrorLocationClick = onErrorLocationClick
                                )

                                if (waitingForInput && onInputSubmit != null) {
                                        OutputInputField(
                                                inputText = inputText,
                                                onInputTextChange = { inputText = it },
                                                onInputSubmit = onInputSubmit,
                                                focusRequester = focusRequester
                                        )
                                }
                        }
                }
        }
}
