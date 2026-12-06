package com.facefirst.applock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Rakam tuş takımı. `resetKey` değişince girilen rakamlar silinir. PIN tamamlanınca onComplete çağrılır. */
@Composable
fun PinPad(length: Int, resetKey: Int, enabled: Boolean, onComplete: (String) -> Unit) {
    var pin by remember(resetKey) { mutableStateOf("") }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(20.dp)) {
            repeat(length) { i ->
                val c by animateColorAsState(
                    if (i < pin.length) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, label = "dot",
                )
                Box(Modifier.size(if (i < pin.length) 18.dp else 14.dp).background(c, CircleShape))
            }
        }
        Spacer(Modifier.height(28.dp))
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "⌫").chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(vertical = 7.dp)) {
                row.forEach { k ->
                    if (k.isEmpty()) Spacer(Modifier.size(76.dp)) else {
                        val del = k == "⌫"
                        Box(
                            Modifier.size(76.dp).clip(CircleShape)
                                .background(if (del) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer)
                                .clickable(enabled = enabled) {
                                    if (del) pin = pin.dropLast(1)
                                    else if (pin.length < length) {
                                        val np = pin + k
                                        pin = np
                                        if (np.length == length) onComplete(np)
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                k, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold,
                                color = if (del) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
