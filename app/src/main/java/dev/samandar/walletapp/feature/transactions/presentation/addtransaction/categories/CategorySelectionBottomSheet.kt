package dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories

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
import dev.samandar.walletapp.core.common.Strings
import dev.samandar.walletapp.core.designsystem.components.bottom_sheets.BaseBottomSheet
import dev.samandar.walletapp.feature.transactions.domain.model.Category
import dev.samandar.walletapp.feature.transactions.presentation.addtransaction.categories.helper.getSafeIconId
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySelectionBottomSheet(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategorySelect: (Category) -> Unit,
    onDismiss: () -> Unit,
    accentColor: Color
) {
    var searchQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(true) } // Rejimni boshqarish

    val filteredCategories = remember(searchQuery, categories) {
        categories.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    BaseBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
        title = stringResource(Strings.category_label_placeholder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.9f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            SearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(Strings.search_placeholder),
                accentColor = accentColor,
                onSearch = { /* qidiruvni boshlash */ },
            )

            Spacer(modifier = Modifier.height(12.dp))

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
    categories: List<Category>,
    selectedId: String?,
    accentColor: Color,
    onSelect: (dev.samandar.walletapp.feature.transactions.domain.model.Category) -> kotlin.Unit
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
                    text = getTranslatedName(cat.name).toString(),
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
    categories: kotlin.collections.List<dev.samandar.walletapp.feature.transactions.domain.model.Category>,
    selectedId: kotlin.String?,
    accentColor: androidx.compose.ui.graphics.Color,
    onSelect: (dev.samandar.walletapp.feature.transactions.domain.model.Category) -> kotlin.Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(categories, key = { it.id }) { cat ->
            val isSelected = cat.id == selectedId
            val displayName =
                getTranslatedName(
                    cat.name
                )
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



private val FieldHeight = 44.dp
private val FieldRadius = 20.dp
private val ClearSize = 28.dp
private const val BORDER_WIDTH_DP = 1f

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onSearch: () -> Unit = {},
) {
    val tint = MaterialTheme.colorScheme.onTertiary
    val containerColor = remember(tint) { tint.copy(alpha = 0.04f) }
    val placeholderColor = remember(tint) { tint.copy(alpha = 0.5f) }
    val textColor = remember(tint) { tint.copy(alpha = 0.8f) }
    val textStyle = remember(textColor) {
        androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = textColor)
    }
    val focusedBorder = remember(accentColor) { accentColor.copy(alpha = 0.5f) }

    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) focusedBorder else Color.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "search_border",
    )

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(FieldHeight)
            .drawBehind {
                val radius = CornerRadius(FieldRadius.toPx())
                drawRoundRect(color = containerColor, cornerRadius = radius)
                // Border rangi faqat draw fazasida o'qiladi: recomposition yo'q.
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = radius,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(BORDER_WIDTH_DP.dp.toPx()),
                )
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))

        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            textStyle = textStyle,
            singleLine = true,
            cursorBrush = SolidColor(accentColor),
            interactionSource = interactionSource,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    onSearch()
                    focusManager.clearFocus()
                },
            ),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = placeholderColor),
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
            },
        )

        AnimatedVisibility(
            visible = query.isNotEmpty(),
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.8f),
            exit = fadeOut(tween(90)) + scaleOut(targetScale = 0.8f),
        ) {
            Box(
                modifier = Modifier
                    .size(ClearSize)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) {
                        onQueryChange("")
                        focusRequester.requestFocus()
                    }
                    .semantics { contentDescription = "Tozalash" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = placeholderColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
