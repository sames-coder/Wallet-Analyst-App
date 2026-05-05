package dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.categories

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.R
import dev.samandar.walletapp.utils.Strings
import dev.samandar.walletapp.wallet.domain.model.Category
import dev.samandar.walletapp.wallet.presentation.ui.home.addTransaction.premiumAddTransaction.categories.helper.getSafeIconId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySelectionBottomSheet(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelect: (Category) -> Unit,
    onDismiss: () -> Unit,
    accentColor: Color
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(true) } // Rejimni boshqarish

    val filteredCategories = remember(searchQuery, categories) {
        categories.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer, // Deep Dark Canvas
        scrimColor = Color.Black.copy(0.7f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(40.dp, 4.dp)
                    .background(MaterialTheme.colorScheme.onTertiary.copy(0.1f), CircleShape)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.9f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // HEADER: Title + View Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Strings.category_label_placeholder),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    )
                )

                IconButton(
                    onClick = { isGridView = !isGridView },
                    modifier = Modifier.background(MaterialTheme.colorScheme.onTertiary.copy(0.03f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isGridView) Icons.Rounded.List else Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SEARCH FIELD (Minimalist)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(Strings.search_placeholder), color = MaterialTheme.colorScheme.onTertiary.copy(0.5f)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = accentColor) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, null, tint = MaterialTheme.colorScheme.onTertiary.copy(0.5f))
                        }
                    }
                },
                shape = RoundedCornerShape(20.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(0.04f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.onTertiary.copy(0.04f),
                    focusedIndicatorColor = accentColor.copy(0.5f),
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    unfocusedTextColor = MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // CONTENT: Grid or List with Animation
            AnimatedContent(
                targetState = isGridView,
                transitionSpec = { fadeIn(spring()) togetherWith fadeOut(spring()) },
                label = "ViewToggle"
            ) { gridMode ->
                if (gridMode) {
                    CategoryGridView(
                        categories = filteredCategories,
                        selectedId = selectedCategory?.id,
                        accentColor = accentColor,
                        onSelect = {
                            onCategorySelect(it)
                            onDismiss()
                        }
                    )
                } else {
                    CategoryListView(
                        categories = filteredCategories,
                        selectedId = selectedCategory?.id,
                        accentColor = accentColor,
                        onSelect = {
                            onCategorySelect(it)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryGridView(
    categories: kotlin.collections.List<dev.samandar.walletapp.wallet.domain.model.Category>,
    selectedId: kotlin.String?,
    accentColor: androidx.compose.ui.graphics.Color,
    onSelect: (dev.samandar.walletapp.wallet.domain.model.Category) -> kotlin.Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(categories, key = { it.id }) { cat ->
            val isSelected = cat.id == selectedId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(cat) }
                    .padding(vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) accentColor.copy(0.1f)
                            else MaterialTheme.colorScheme.onTertiary.copy(0.03f)
                        )
                        .then(if (isSelected) Modifier.background(accentColor.copy(0.1f)) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    CategoryIconLoader(cat = cat, isSelected = isSelected, accentColor = accentColor)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = cat.name,
                    fontSize = 11.sp,
                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(0.8f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun CategoryListView(
    categories: kotlin.collections.List<dev.samandar.walletapp.wallet.domain.model.Category>,
    selectedId: kotlin.String?,
    accentColor: androidx.compose.ui.graphics.Color,
    onSelect: (dev.samandar.walletapp.wallet.domain.model.Category) -> kotlin.Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(categories, key = { it.id }) { cat ->
            val isSelected = cat.id == selectedId
            val displayName = getTranslatedName(cat.name)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isSelected) accentColor.copy(0.1f) else MaterialTheme.colorScheme.onTertiary.copy(0.03f))
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) { accentColor.copy(0.1f) } else MaterialTheme.colorScheme.onTertiary.copy(0.03f)),
                    contentAlignment = Alignment.Center
                ) {
                    CategoryIconLoader(cat = cat, isSelected = isSelected, accentColor = accentColor)
                }

                Text(
                    text = displayName.toString(),
                    modifier = Modifier.weight(1f),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(0.8f)
                    )
                )

                if (isSelected) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = accentColor, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun CategoryIconLoader(cat: Category, isSelected: Boolean, accentColor: Color) {
    val context = LocalContext.current
    val safeIconId = remember(cat.iconResId) {
        val id = cat.iconResId ?: 0
        if (id != 0) getSafeIconId(context, id) else R.drawable.default_category
    }

    Icon(
        painter = painterResource(id = safeIconId),
        contentDescription = null,
        tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onTertiary.copy(0.5f),
        modifier = Modifier.size(24.dp)
    )
}