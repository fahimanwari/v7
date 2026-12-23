package af.techhub.fahimassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val vm: AssistantViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val state by vm.state.collectAsStateWithLifecycle()
                Scaffold(topBar = { TopAppBar(title = { Text("Fahim Assistant V8") }) }) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                        Text("وضعیت: ${state.status}", style=MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = state.backendUrl,
                                onValueChange = vm::updateBackendUrl,
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                label = { Text("نشانی Backend") },
                                placeholder = { Text("https://example.com") }
                            )
                            TextButton(onClick = vm::saveBackendUrl) { Text("ذخیره") }
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(Modifier.weight(1f), reverseLayout=false) {
                            items(state.turns, key={it.id}) { turn ->
                                Card(Modifier.fillMaxWidth().padding(vertical=4.dp)) {
                                    Column(Modifier.padding(10.dp)) {
                                        Text(if (turn.role=="user") "شما" else "فهیم", style=MaterialTheme.typography.labelSmall)
                                        Text(turn.content)
                                    }
                                }
                            }
                        }
                        state.pendingConfirmation?.let {
                            Card(Modifier.fillMaxWidth().padding(vertical=8.dp)) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("تأیید عملیات")
                                    Text("این عملیات حساس است: ${it.originalText}")
                                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                        Button(onClick={vm.confirmPending(true)}) { Text("تأیید") }
                                        OutlinedButton(onClick={vm.confirmPending(false)}) { Text("لغو") }
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value=state.input, onValueChange=vm::updateInput,
                                modifier=Modifier.weight(1f), placeholder={Text("پیام خود را بنویسید")}, maxLines=3)
                            Button(onClick=vm::send, enabled=!state.busy) { Text("ارسال") }
                        }
                    }
                }
            }
        }
    }
}
