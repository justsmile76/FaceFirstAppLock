package com.facefirst.applock.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.facefirst.applock.R
import com.facefirst.applock.data.InstalledApps
import com.facefirst.applock.lock.Policy
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
private fun SectionCard(title: String, accent: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
            content()
        }
    }
}

@Composable
private fun SwitchRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun AppsScreen(
    protectionOn: Boolean,
    faceEnrolled: Boolean,
    challengeOn: Boolean,
    onEnrollFace: () -> Unit,
    onDeleteFace: () -> Unit,
    onToggleChallenge: (Boolean) -> Unit,
    onOpenA11ySettings: () -> Unit,
    onChangePin: () -> Unit,
    hasRecoveryCode: Boolean,
    onNewCode: () -> Unit,
    onRequestDisable: () -> Unit,
    guardOn: Boolean,
    onToggleGuard: (Boolean) -> Unit,
    adminOn: Boolean,
    onToggleAdmin: (Boolean) -> Unit,
    vm: AppsViewModel = viewModel(),
) {
    val s by vm.state.collectAsState()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
      item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LockBadge(56.dp)
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    pluralStringResource(R.plurals.locked_count, s.totalLocked, s.totalLocked),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        SectionCard(stringResource(R.string.sec_status), accent = if (protectionOn && s.enabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error) {
            if (protectionOn) {
                Text(stringResource(R.string.protection_on), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
            } else {
                Text(stringResource(R.string.protection_off), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.error)
                Text(stringResource(R.string.a11y_disclosure), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(R.string.restricted_hint), style = MaterialTheme.typography.bodySmall)
                Button(onClick = onOpenA11ySettings) { Text(stringResource(R.string.open_a11y_settings)) }
            }
            if (s.enabled) {
                OutlinedButton(onClick = onRequestDisable, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.protection_disable)) }
            } else {
                Text(stringResource(R.string.protection_paused), color = MaterialTheme.colorScheme.error)
                Button(onClick = vm::enable) { Text(stringResource(R.string.protection_resume)) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.policy_global_label), style = MaterialTheme.typography.bodyMedium)
                PolicyMenu(current = s.global, allowDefault = false, onPick = { vm.setGlobal(it!!) })
            }
            Text(stringResource(R.string.limits_info), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SectionCard(stringResource(R.string.sec_face)) {
            Text(
                stringResource(if (faceEnrolled) R.string.face_status_on else R.string.face_status_off),
                fontWeight = FontWeight.SemiBold,
                color = if (faceEnrolled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
            )
            Button(onClick = onEnrollFace, modifier = Modifier.fillMaxWidth()) { Text(stringResource(if (faceEnrolled) R.string.face_reenroll else R.string.face_enroll)) }
            if (faceEnrolled) OutlinedButton(onClick = onDeleteFace, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.face_delete)) }
            SwitchRow(stringResource(R.string.challenge_title), stringResource(R.string.challenge_desc), challengeOn, onToggleChallenge)
            Text(stringResource(R.string.face_rules), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SectionCard(stringResource(R.string.sec_pin)) {
            Text(
                stringResource(if (hasRecoveryCode) R.string.rc_status_on else R.string.rc_status_off),
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedButton(onClick = onChangePin, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.change_pin)) }
            OutlinedButton(onClick = onNewCode, modifier = Modifier.fillMaxWidth()) { Text(stringResource(if (hasRecoveryCode) R.string.rc_renew else R.string.rc_create)) }
        }
        SectionCard(stringResource(R.string.sec_security)) {
            SwitchRow(stringResource(R.string.guard_title), stringResource(R.string.guard_desc), guardOn, onToggleGuard)
            SwitchRow(stringResource(R.string.da_title), stringResource(R.string.da_desc), adminOn, onToggleAdmin)
        }
        if (com.facefirst.applock.BuildConfig.DEBUG) {
            val d by com.facefirst.applock.lock.LockRuntime.diag.collectAsState()
            SectionCard(stringResource(R.string.sec_diag)) {
                Text(
                    "servis ${if (d.connected) "bağlı" else "BAĞLI DEĞİL"} · olay ${d.events} · kilitli ${d.lockedCount}\nson: ${d.lastPkg}\nkarar: ${d.decision}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary,
                )
            }
        }
        Text(stringResource(R.string.sec_apps), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        OutlinedTextField(
            value = s.query, onValueChange = vm::setQuery, singleLine = true,
            label = { Text(stringResource(R.string.search_hint)) },
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { vm.setAllVisible(true) }) { Text(stringResource(R.string.lock_all_visible)) }
            TextButton(onClick = { vm.setAllVisible(false) }) { Text(stringResource(R.string.unlock_all_visible)) }
        }
      }
      }
        if (s.loading) {
            item { CircularProgressIndicator() }
        } else if (s.apps.isEmpty()) {
            item { Text(stringResource(R.string.no_apps)) }
        } else {
            run {
                items(s.apps, key = { it.packageName }) { app ->
                    val ctx = LocalContext.current
                    val icon by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, app.packageName) {
                        value = InstalledApps.icon(ctx, app.packageName)?.asImageBitmap()
                    }
                    val isLocked = app.packageName in s.locked
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isLocked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            icon?.let { Image(it, null, Modifier.size(44.dp).clip(MaterialTheme.shapes.medium)) } ?: Column(Modifier.size(44.dp)) {}
                            Text(app.label, Modifier.weight(1f).padding(horizontal = 12.dp), fontWeight = FontWeight.Medium, maxLines = 2)
                            if (isLocked) {
                                PolicyMenu(current = s.overrides[app.packageName], allowDefault = true, onPick = { vm.setOverride(app.packageName, it) })
                            }
                            Switch(
                                checked = isLocked,
                                onCheckedChange = { vm.toggle(app.packageName, it) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun policyLabel(p: Policy?): String = stringResource(
    when (p) {
        null -> R.string.policy_default
        Policy.EVERY_ENTRY -> R.string.policy_every
        Policy.SCREEN_OFF -> R.string.policy_screen_off
        Policy.T30 -> R.string.policy_30s
        Policy.T60 -> R.string.policy_1m
        Policy.T300 -> R.string.policy_5m
        Policy.T600 -> R.string.policy_10m
    }
)

/** current == null: uygulamaya özel ayar yok (genel geçerli). */
@Composable
private fun PolicyMenu(current: Policy?, allowDefault: Boolean, onPick: (Policy?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }) { Text(policyLabel(current), style = MaterialTheme.typography.bodySmall) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            if (allowDefault) DropdownMenuItem(text = { Text(policyLabel(null)) }, onClick = { open = false; onPick(null) })
            Policy.entries.forEach { p -> DropdownMenuItem(text = { Text(policyLabel(p)) }, onClick = { open = false; onPick(p) }) }
        }
    }
}
