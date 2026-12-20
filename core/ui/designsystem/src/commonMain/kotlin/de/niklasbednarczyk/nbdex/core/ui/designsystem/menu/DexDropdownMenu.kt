package de.niklasbednarczyk.nbdex.core.ui.designsystem.menu

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.DropdownMenuPopupPositionProvider
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorPosition
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.window.PopupProperties
import de.niklasbednarczyk.nbdex.core.ui.designsystem.text.DexTextSingleLine
import de.niklasbednarczyk.nbdex.core.ui.resource.icon.DexIcons
import de.niklasbednarczyk.nbdex.core.ui.resource.icon.material.ArrowRight
import de.niklasbednarczyk.nbdex.core.ui.resource.icon.material.Check
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet

@Composable
fun <T : Any> DexDropdownMenuSingleSelectionWithNull(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: ImmutableList<T>,
    selectedItem: T?,
    onClick: (T?) -> Unit,
    getContentText: @Composable (T) -> String,
    getTrailingIcon: ((T) -> ImageVector?)? = null,
) {
    DexDropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
    ) {
        DexDropdownMenuGroup {
            items.fastForEachIndexed { index, item ->
                DexDropdownMenuItemSingleSelection(
                    index = index,
                    count = items.size,
                    text = getContentText(item),
                    selected = item == selectedItem,
                    onClick = {
                        if (item == selectedItem) onClick(null) else onClick(item)
                        onDismissRequest()
                    },
                    trailingIcon = getTrailingIcon?.invoke(item),
                )
            }
        }
    }
}

@Composable
fun <Group : Any, Item : Any> DexDropdownMenuSingleSelectionGroupNullable(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    map: ImmutableMap<Group?, List<Item>>,
    selectedItem: Item,
    onClick: (Item) -> Unit,
    getGroupText: @Composable (Group?) -> String,
    getContentText: @Composable (Item) -> String,
    modifier: Modifier = Modifier,
    getSupportingContent: @Composable ((Item) -> Unit)? = null,
    getTrailingIcon: ((Item) -> ImageVector?)? = null,
) {
    val density = LocalDensity.current
    var menuWidth by remember { mutableStateOf(0.dp) }

    DexDropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
    ) {
        DexDropdownMenuGroup(
            modifier = modifier.onSizeChanged { size ->
                with(density) {
                    menuWidth = size.width.toDp()
                }
            },
        ) {
            val entries = map.entries.toList()
            var selectedGroup by remember {
                val group = entries
                    .firstOrNull { (_, items) -> items.contains(selectedItem) }
                    ?.key
                mutableStateOf(group)
            }

            entries.fastForEachIndexed { _, (group, items) ->
                Box {
                    val groupInteractionSource = remember { MutableInteractionSource() }

                    val isGroupHovered by groupInteractionSource.collectIsHoveredAsState()
                    SideEffect(isGroupHovered) {
                        if (isGroupHovered) {
                            selectedGroup = group
                        }
                    }

                    DexDropdownMenuItemSingleAction(
                        text = getGroupText(group),
                        onClick = { selectedGroup = group },
                        trailingIcon = DexIcons.Material.ArrowRight,
                        interactionSource = groupInteractionSource,
                    )

                    DexDropdownMenuPopup(
                        expanded = selectedGroup == group,
                        onDismissRequest = onDismissRequest,
                        popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(
                            dropdownMenuAnchorPosition = MenuAnchorPosition.End,
                        ),
                        properties = PopupProperties(
                            focusable = false,
                        ),
                    ) {
                        DexDropdownMenuGroup(
                            interactionSource = groupInteractionSource,
                        ) {
                            items.fastForEachIndexed { itemIndex, item ->
                                DexDropdownMenuItemSingleSelection(
                                    index = itemIndex,
                                    count = items.size,
                                    text = getContentText(item),
                                    supportingContent = { getSupportingContent?.invoke(item) },
                                    selected = item == selectedItem,
                                    onClick = { onClick(item) },
                                    trailingIcon = getTrailingIcon?.invoke(item),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun <T : Any> DexDropdownMenuMultiSelection(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: ImmutableList<T>,
    selectedItems: ImmutableSet<T>,
    onClick: (T) -> Unit,
    getContentText: @Composable (T) -> String,
    getTrailingIcon: ((T) -> ImageVector?)? = null,
) {
    DexDropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
    ) {
        DexDropdownMenuGroup {
            items.fastForEachIndexed { index, item ->
                DexDropdownMenuItemMultiSelection(
                    index = index,
                    count = items.size,
                    text = getContentText(item),
                    checked = selectedItems.contains(item),
                    onCheckedChange = { onClick(item) },
                    trailingIcon = getTrailingIcon?.invoke(item),
                )
            }
        }
    }
}

@Composable
private fun DexDropdownMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    popupPositionProvider: DropdownMenuPopupPositionProvider =
        MenuDefaults.rememberDropdownMenuPopupPositionProvider(dropdownMenuAnchorPosition = MenuAnchorPosition.Below),
    properties: PopupProperties = PopupProperties(focusable = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenuPopup(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.verticalScroll(rememberScrollState()),
        popupPositionProvider = popupPositionProvider,
        properties = properties,
        content = content,
    )
}

@Composable
private fun DexDropdownMenuGroup(
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenuGroup(
        modifier = modifier,
        shapes = MenuDefaults.groupShape(
            index = 0,
            count = 1,
        ),
        interactionSource = interactionSource,
        content = content,
    )
}

@Composable
private fun DexDropdownMenuItemSingleAction(
    text: String,
    onClick: () -> Unit,
    trailingIcon: ImageVector?,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null,
) {
    DropdownMenuItem(
        modifier = modifier,
        text = {
            DexTextSingleLine(
                text = text,
            )
        },
        onClick = onClick,
        trailingIcon = trailingIcon?.let { imageVector ->
            {
                Icon(
                    imageVector = imageVector,
                    modifier = Modifier.size(MenuDefaults.TrailingIconSize),
                    contentDescription = null,
                )
            }
        },
        interactionSource = interactionSource,
    )
}

@Composable
private fun DexDropdownMenuItemSingleSelection(
    index: Int,
    count: Int,
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    trailingIcon: ImageVector?,
    modifier: Modifier = Modifier,
    supportingContent: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val leadingIconModifier = Modifier.size(MenuDefaults.LeadingIconSize)

    SelectableDropdownMenuItem(
        modifier = modifier,
        shapes = MenuDefaults.itemShape(
            index = index,
            count = count,
        ),
        text = {
            DexTextSingleLine(
                text = text,
            )
        },
        supportingText = supportingContent,
        selected = selected,
        onClick = onClick,
        leadingIcon = {
            Spacer(
                modifier = leadingIconModifier,
            )
        },
        selectedLeadingIcon = {
            Icon(
                imageVector = DexIcons.Material.Check,
                modifier = leadingIconModifier,
                contentDescription = null,
            )
        },
        trailingContent = trailingIcon?.let { imageVector ->
            {
                Icon(
                    imageVector = imageVector,
                    modifier = Modifier.size(MenuDefaults.TrailingIconSize),
                    contentDescription = null,
                )
            }
        },
        interactionSource = interactionSource,
    )
}

@Composable
private fun DexDropdownMenuItemMultiSelection(
    index: Int,
    count: Int,
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    trailingIcon: ImageVector?,
    modifier: Modifier = Modifier,
    supportingContent: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
) {
    val leadingIconModifier = Modifier.size(MenuDefaults.LeadingIconSize)

    CheckableDropdownMenuItem(
        modifier = modifier,
        shapes = MenuDefaults.itemShape(
            index = index,
            count = count,
        ),
        text = {
            DexTextSingleLine(
                text = text,
            )
        },
        supportingText = supportingContent,
        checked = checked,
        onCheckedChange = onCheckedChange,
        leadingIcon = {
            Spacer(
                modifier = leadingIconModifier,
            )
        },
        checkedLeadingIcon = {
            Icon(
                imageVector = DexIcons.Material.Check,
                modifier = leadingIconModifier,
                contentDescription = null,
            )
        },
        trailingContent = trailingIcon?.let { imageVector ->
            {
                Icon(
                    imageVector = imageVector,
                    modifier = Modifier.size(MenuDefaults.TrailingIconSize),
                    contentDescription = null,
                )
            }
        },
        interactionSource = interactionSource,
    )
}
