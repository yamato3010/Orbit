package com.yamato3010.vrchattools.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yamato3010.vrchattools.BuildConfig
import kotlinx.coroutines.launch

@Composable
internal fun AppUpdateSettings(state: AppUpdateState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val toggleAutomaticChecks = withToggleHaptics(state.preferences.automaticChecks,
        state.preferences::updateAutomaticChecks)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("アプリの更新", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("現在のバージョン ${state.versionName}", style = MaterialTheme.typography.bodyMedium)
        if (BuildConfig.DEBUG) {
            Text("アプリ内更新を利用するには、GitHub Releasesの配布版をインストールしてください。", style = MaterialTheme.typography.bodySmall)
            return@Column
        }

        Row(
            Modifier.fillMaxWidth()
                .toggleable(value = state.preferences.automaticChecks, role = Role.Switch,
                    onValueChange = toggleAutomaticChecks)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("自動で更新を確認", style = MaterialTheme.typography.titleSmall)
                Text("起動時に新しいバージョンを確認して通知します。", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = state.preferences.automaticChecks, onCheckedChange = null)
        }
        state.message?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        OutlinedButton(enabled = !state.busy, onClick = { scope.launch { state.check() } }) {
            Text("更新を確認")
        }
        if (state.update != null) {
            OutlinedButton(enabled = !state.busy, onClick = { scope.launch { state.install(context) } }) {
                Text("ダウンロードしてインストール")
            }
        }
    }
}
