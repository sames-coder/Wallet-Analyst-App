package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.categories

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R

@Composable
internal fun CategoryPreviewSearch(
    query: String,
    accentColor: Color,
    onQueryChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        placeholder = {
            Text(text = stringResource(R.string.about_preview_search_categories))
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = accentColor,
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor.copy(alpha = 0.55f),
            unfocusedBorderColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.08f),
            focusedContainerColor = accentColor.copy(alpha = 0.04f),
            unfocusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.025f),
        ),
    )
}
