package com.example.ui.screens.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesomeMosaic
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.state.PlayerTab

@Composable
fun PlayerShellScaffold(
    activeTab: PlayerTab,
    selectedCategoryId: Long?,
    onSelectTab: (PlayerTab) -> Unit,
    onCreatePersonalCategory: () -> Unit,
    onCreateTopicInSelectedCategory: (Long) -> Unit,
    onCreatePersonalTopic: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    BackHandler(enabled = activeTab != PlayerTab.Explore) {
        onSelectTab(PlayerTab.Explore)
    }

    val navItems = listOf(
        Triple(PlayerTab.Explore, Icons.Rounded.Explore, Icons.Outlined.Explore),
        Triple(PlayerTab.Categories, Icons.Rounded.AutoAwesomeMosaic, Icons.Outlined.AutoAwesomeMosaic),
        Triple(PlayerTab.Library, Icons.Rounded.FolderCopy, Icons.Outlined.FolderCopy),
        Triple(PlayerTab.Profile, Icons.Rounded.Person, Icons.Outlined.Person)
    )

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            when (activeTab) {
                PlayerTab.Categories -> {
                    if (selectedCategoryId != null) {
                        ExtendedFloatingActionButton(
                            onClick = { onCreateTopicInSelectedCategory(selectedCategoryId) },
                            modifier = Modifier.testTag("player_fab_add_topic_in_category"),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text(stringResource(R.string.action_add_topic), style = MaterialTheme.typography.labelLarge) }
                        )
                    } else {
                        ExtendedFloatingActionButton(
                            onClick = onCreatePersonalCategory,
                            modifier = Modifier.testTag("player_fab_add_category"),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = { Text(stringResource(R.string.action_create_category), style = MaterialTheme.typography.labelLarge) }
                        )
                    }
                }
                PlayerTab.Library -> {
                    ExtendedFloatingActionButton(
                        onClick = onCreatePersonalTopic,
                        modifier = Modifier.testTag("player_fab_add_topic"),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_create_topic), style = MaterialTheme.typography.labelLarge) }
                    )
                }
                else -> Unit
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                navItems.forEach { (tab, selectedIcon, unselectedIcon) ->
                    val selected = activeTab == tab
                    val label = stringResource(tabLabelRes(tab))
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.testTag("player_tab_${tab.name.lowercase()}"),
                        icon = {
                            Icon(
                                imageVector = if (selected) selectedIcon else unselectedIcon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        },
        content = content
    )
}

private fun tabLabelRes(tab: PlayerTab): Int = when (tab) {
    PlayerTab.Explore -> R.string.tab_explore
    PlayerTab.Categories -> R.string.tab_categories
    PlayerTab.Library -> R.string.tab_library
    PlayerTab.Profile -> R.string.tab_profile
}
