package com.hisab.assistant.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class VoiceChatMessage(
    val id: String,
    val text: String,
    val fromUser: Boolean,
    val time: String
)

data class VoiceDraftSummaryRow(val label: String, val value: String)

private val VoiceChatGreenDark = Color(0xFF157A3D)
private val VoiceChatRedDark = Color(0xFFC82828)
private val VoiceChatUserBubble = Color(0xFFE7EFFE)
private val VoiceChatBotBubble = Color(0xFFDCF5E4)

@Composable
fun VoiceChatPanel(
    messages: List<VoiceChatMessage>,
    isAssistantSpeaking: Boolean,
    draftSummaryRows: List<VoiceDraftSummaryRow>,
    draftReady: Boolean,
    draftIsNewParty: Boolean,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onStop: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.id) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6FBF7)),
        border = BorderStroke(1.5.dp, VoiceChatGreenDark),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Filled.Mic,
                        contentDescription = null,
                        tint = VoiceChatGreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isAssistantSpeaking) "এসিস্ট্যান্ট বলছি..." else "শুনছি...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = VoiceChatGreenDark
                    )
                }

                IconButton(onClick = onStop, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Filled.Stop,
                        contentDescription = "বন্ধ কর",
                        tint = VoiceChatRedDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (message.fromUser) Arrangement.Start else Arrangement.End
                    ) {
                        Column(
                            horizontalAlignment = if (message.fromUser) Alignment.Start else Alignment.End
                        ) {
                            Surface(
                                color = if (message.fromUser) VoiceChatUserBubble else VoiceChatBotBubble,
                                shape = RoundedCornerShape(
                                    topStart = 12.dp,
                                    topEnd = 12.dp,
                                    bottomStart = if (message.fromUser) 2.dp else 12.dp,
                                    bottomEnd = if (message.fromUser) 12.dp else 2.dp
                                )
                            ) {
                                Text(
                                    text = message.text,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                            Text(
                                text = message.time,
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (draftReady && draftSummaryRows.isNotEmpty()) {
                HorizontalDivider(color = VoiceChatGreenDark.copy(alpha = 0.25f), thickness = 1.dp)

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    draftSummaryRows.forEachIndexed { index, row ->
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                row.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                row.value,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (draftIsNewParty) {
                    Text(
                        "এই নাম তালিকায় নেই — কনফার্ম করলে নতুন নাম হিসেবে যুক্ত হবে।",
                        fontSize = 11.sp,
                        color = Color(0xFFB45309)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = VoiceChatGreenDark),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("কনফার্ম ও সংরক্ষণ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onCancel) {
                        Text("বাতিল", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
