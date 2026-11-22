@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.newsappeuclid.presentation.screens.settngs

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.newsappeuclid.R
import com.example.newsappeuclid.domain.entity.Interval
import com.example.newsappeuclid.domain.entity.Language
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onNavigateToBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val permissionDeniedText = stringResource(R.string.notification_permission_denied)
    val settingsLabel = stringResource(R.string.settings)

    var openedSystemSettings by remember { mutableStateOf(false) }

    fun showPermissionDeniedSnackbar() {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = permissionDeniedText,
                actionLabel = settingsLabel
            )
            if (result == SnackbarResult.ActionPerformed) {
                openedSystemSettings = true
                openNotificationSettings(context)
            }
        }
    }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            val systemEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            if (openedSystemSettings) {
                openedSystemSettings = false
                viewModel.processCommands(SettingCommands.SwitchNotification(systemEnabled))
            } else if (!systemEnabled && state.notificationEnabled) {
                viewModel.processCommands(SettingCommands.SwitchNotification(false))
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            viewModel.processCommands(SettingCommands.SwitchNotification(isGranted))
            if (!isGranted) {
                showPermissionDeniedSnackbar()
            }
        }
    )

    Scaffold(
        modifier = modifier,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = MaterialTheme.shapes.medium,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    actionColor = MaterialTheme.colorScheme.primary
                )
            }

        },
        topBar = {
            SettingsTopBar(onNavigateToBack = onNavigateToBack)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsCard(
                title = stringResource(R.string.search_language),
                subtitle = stringResource(R.string.select_language_for_news_search)
            ) {
                SettingsMenu(
                    options = Language.entries,
                    selectedOption = state.language,
                    onOptionSelected = { language ->
                        viewModel.processCommands(SettingCommands.UpdateLanguage(language))
                    },
                    optionLabel = { it.toDisplayName() }
                )
            }

            SettingsCard(
                title = stringResource(R.string.update_interval),
                subtitle = stringResource(R.string.how_often_to_update_news)
            ) {
                SettingsMenu(
                    options = Interval.entries,
                    selectedOption = state.interval,
                    onOptionSelected = { interval ->
                        viewModel.processCommands(SettingCommands.UpdateInterval(interval.min))
                    },
                    optionLabel = { it.toDisplayName() }
                )
            }

            SettingsCard(
                title = stringResource(R.string.notifications),
                subtitle = stringResource(R.string.show_notifications_about_new_articles)
            ) {
                Switch(
                    checked = state.notificationEnabled,
                    onCheckedChange = { enabled ->
                        if (!enabled) {
                            viewModel.processCommands(SettingCommands.SwitchNotification(false))
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else if (NotificationManagerCompat.from(context)
                                .areNotificationsEnabled()
                        ) {
                            viewModel.processCommands(SettingCommands.SwitchNotification(true))
                        } else {
                            showPermissionDeniedSnackbar()
                        }
                    }
                )
            }

            SettingsCard(
                title = stringResource(R.string.update_only_via_wi_fi),
                subtitle = stringResource(R.string.save_mobile_data)
            ) {
                Switch(
                    checked = state.wifiOnly,
                    onCheckedChange = {
                        viewModel.processCommands(SettingCommands.SwitchWifiOnly(it))
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun <T> SettingsMenu(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    optionLabel: @Composable (T) -> String,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        modifier = modifier,
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        TextField(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            value = optionLabel(selectedOption),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = optionLabel(option)) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@Composable
fun SettingsTopBar(
    modifier: Modifier = Modifier,
    onNavigateToBack: () -> Unit
) {
    TopAppBar(
        modifier = modifier,
        title = { Text(text = stringResource(R.string.settings)) },
        navigationIcon = {
            IconButton(onClick = onNavigateToBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.button_to_navigate_back)
                )
            }
        }
    )
}

private fun openNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
    }
    context.startActivity(intent)
}

@Composable
private fun Language.toDisplayName(): String = when (this) {
    Language.ENGLISH -> stringResource(R.string.language_english)
    Language.RUSSIAN -> stringResource(R.string.language_russian)
    Language.FRENCH -> stringResource(R.string.language_french)
    Language.GERMAN -> stringResource(R.string.language_german)
}

@Composable
private fun Interval.toDisplayName(): String {
    return if (min >= 60 && min % 60 == 0) {
        stringResource(R.string.interval_hours, min / 60)
    } else {
        stringResource(R.string.interval_minutes, min)
    }
}