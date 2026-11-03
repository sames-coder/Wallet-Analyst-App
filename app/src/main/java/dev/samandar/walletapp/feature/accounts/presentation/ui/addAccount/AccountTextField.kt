package dev.samandar.walletapp.feature.accounts.presentation.ui.addAccount

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.core.designsystem.theme.walletTypography
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Shared account form field. Values are always kept raw; formatting is visual only. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun AccountTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String? = null,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val contentColor = MaterialTheme.colorScheme.onTertiary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.56f)
            .bringIntoViewRequester(bringIntoViewRequester),
    ) {
        Text(
            text = label,
            style = MaterialTheme.walletTypography.label,
            color = if (isError) MaterialTheme.colorScheme.error else contentColor.copy(alpha = 0.62f),
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .onFocusEvent { focusState ->
                    if (focusState.isFocused) {
                        scope.launch {
                            delay(180)
                            bringIntoViewRequester.bringIntoView()
                        }
                    }
                },
            placeholder = placeholder?.let { hint ->
                {
                    Text(
                        text = hint,
                        style = MaterialTheme.walletTypography.body,
                        color = contentColor.copy(alpha = 0.34f),
                    )
                }
            },
            singleLine = true,
            enabled = enabled,
            isError = isError,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.065f),
                unfocusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.035f),
                disabledContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.025f),
                errorContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.07f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                focusedTextColor = contentColor,
                unfocusedTextColor = contentColor,
                disabledTextColor = contentColor,
                cursorColor = MaterialTheme.colorScheme.primary,
            ),
        )
        if (isError && errorText != null) {
            Text(
                text = errorText,
                style = MaterialTheme.walletTypography.label,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 6.dp, top = 5.dp),
            )
        }
    }
}
