package com.example.gemma4chatbot.test

import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.noties.markwon.Markwon

@Composable
fun UserMessageBubble(text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Box(
            Modifier
                .background(Color(0xFF0084FF), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Text(text, color = Color.White)
        }
    }
}

@Composable
fun AgentMessageBubble(markdown: String) {
    val context = LocalContext.current
    val markwon = remember(context) { Markwon.create(context) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Icon(Icons.Default.Face, contentDescription = "Gemma")
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier
                .background(Color(0xFFEAEAEA), RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            AndroidView(
                factory = { ctx -> TextView(ctx) },
                update = { tv -> markwon.setMarkdown(tv, markdown) }
            )
        }
    }
}