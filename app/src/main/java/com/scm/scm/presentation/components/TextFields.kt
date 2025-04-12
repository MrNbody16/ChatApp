package com.scm.scm.presentation.components

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Logger
import com.scm.scm.utils.ext.chatTextFieldColors
import com.scm.scm.utils.ext.lesserAlpha
import kotlinx.coroutines.launch


@Composable
fun ErrorText(
    modifier: Modifier = Modifier,
    text: String
) {
    Text(
        text,
        modifier = modifier.padding(horizontal = 24.dp),
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
fun ErrorText(
    modifier: Modifier = Modifier,
    text: AnnotatedString
) {
    Text(
        text,
        modifier = modifier.padding(horizontal = 24.dp),
        style = MaterialTheme.typography.bodySmall
    )
}

fun TextFieldColors.textColor(
    enabled: Boolean,
    isError: Boolean,
    focused: Boolean,
): Color =
    when {
        !enabled -> disabledTextColor
        isError -> errorTextColor
        focused -> focusedTextColor
        else -> unfocusedTextColor
    }


@SuppressLint("UnrememberedMutableState")
@Composable
fun ChatInputEditText(
    modifier : Modifier,
    input : TextFieldValue ,
    onInputChanged : (TextFieldValue) -> Unit ,
) {
    val textEmpty: Boolean by derivedStateOf { input.text.isEmpty() }
    val interactionSource = remember { MutableInteractionSource() }
    // If color is not provided via the text style, use content color as a default
    val textStyle = LocalTextStyle.current
    val colors = TextFieldDefaults.chatTextFieldColors()
    val textColor =
        textStyle.color.takeOrElse {
            val focused = interactionSource.collectIsFocusedAsState().value
            colors.textColor(true, false, focused)
        }
    val mergedTextStyle = textStyle.merge(TextStyle(color = textColor))
    val inputTextScrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val desiredHeight = with(LocalDensity.current) {
        // Approximation: Adjust based on text length and line height
        val lineHeight = textStyle.lineHeight.value.dp
        val lineCount = (input.text.length / 40) + 1 // Assuming 40 chars per line
        (lineHeight * lineCount).coerceIn(24.dp, 170.dp)
    }

    // Animate the height
    val animatedHeight by animateDpAsState(targetValue = desiredHeight)
    Box(
        modifier = Modifier
            .then(
                modifier
            )
            .height(animatedHeight)
            .verticalScroll(inputTextScrollState)
    ) {
        BasicTextField(
            modifier = Modifier.fillMaxSize(),
            textStyle = mergedTextStyle,
            interactionSource = interactionSource,
            value = input,
            onValueChange = {
                onInputChanged(it)
                scope.launch{
                    inputTextScrollState.animateScrollTo(inputTextScrollState.maxValue)
                }
            },
            cursorBrush = SolidColor(colors.cursorColor),
            decorationBox = { innerTextField ->
                if (textEmpty) {
                    Text(
                        "Message",
                        color = MaterialTheme.colorScheme.onSurface.lesserAlpha(
                            0.5f
                        )
                    )
                }
                innerTextField()
            }
        )
    }
    // Use LaunchedEffect to scroll to the bottom when input changes
    LaunchedEffect(input.text) {
        scope.launch{
            inputTextScrollState.animateScrollTo(inputTextScrollState.maxValue)
        }
    }
    val density = LocalDensity.current
    LaunchedEffect(input.selection) {
        Logger.i("LaunchedEffect" , "selection start : ${input.selection.start}" +
                " end ${input.selection.end}")
        val selectionStart = input.selection.start
        val selectionEnd = input.selection.end
        val textLength = input.text.length

        // Calculate the position of the selection
        if (selectionStart < 0 || selectionEnd < 0 || selectionStart >= textLength || selectionEnd >= textLength) return@LaunchedEffect

        // Get the height of the visible area in pixels
        val visibleHeightPx = with(density) { 200.dp.toPx() }
        val scrollOffset = inputTextScrollState.value.toFloat()

        // Scroll to the start of the selection if it's out of view
        if (selectionStart < scrollOffset) {
            scope.launch {
                inputTextScrollState.scrollTo(selectionStart)
            }
        }

        // Scroll to the end of the selection if it's out of view
        if (selectionEnd > scrollOffset + visibleHeightPx) {
            scope.launch {
                inputTextScrollState.scrollTo((selectionEnd - visibleHeightPx).toInt()) // Adjust to keep the selection in view
            }
        }
    }

}

@Composable
fun SearchTextField(modifier: Modifier = Modifier , value : String ,
                   onValueChange : (String) -> Unit  ,
                    focusRequester : FocusRequester ,
                    keyboardController : SoftwareKeyboardController? ,
                    focusManager : FocusManager) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange ,
        modifier = Modifier
            .focusRequester(focusRequester)
            .padding(16.dp),
        textStyle = TextStyle(color = Color.White, fontSize = 18.sp),
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(
            onDone = {
                keyboardController?.hide()
                focusManager.clearFocus()}),
        cursorBrush = SolidColor(IconsColor),
        decorationBox = { innerTextField ->
            if (value.isEmpty()) {
                Text(
                    text = "Search",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 18.sp),) }
            innerTextField() })
}


