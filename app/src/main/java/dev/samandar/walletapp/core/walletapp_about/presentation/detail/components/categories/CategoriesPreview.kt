package dev.samandar.walletapp.core.walletapp_about.presentation.detail.components.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.designsystem.theme.walletTypography

@Composable
fun CategoriesPreview(accentColor: Color) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedName by rememberSaveable { mutableStateOf("Dining out") }
    val categories = remember(query) {
        categoryPreviewItems.filter { category ->
            category.name.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.about_categories_title),
            style = MaterialTheme.walletTypography.title,
        )
        CategoryPreviewSearch(
            query = query,
            accentColor = accentColor,
            onQueryChange = { query = it },
        )
        CategoryPreviewGrid(
            categories = categories,
            selectedName = selectedName,
            accentColor = accentColor,
            onCategorySelected = { selectedName = it.name },
        )
    }
}
