package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.PurpleContainer
import com.example.ui.theme.PurplePrimary

@Composable
fun FrostedPurpleBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2C105E),
                        PurplePrimary,
                        PurpleContainer,
                        OffWhite
                    )
                )
            )
    ) {
        // Decorative blurred glow orbs creating frosted depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(80.dp)
        ) {
            // Top glowing circle
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxSize(0.6f)
                    .clip(CircleShape)
                    .background(PurpleAccent.copy(alpha = 0.45f))
            )
            // Bottom glowing circle
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxSize(0.5f)
                    .clip(CircleShape)
                    .background(Color(0xFFB388FF).copy(alpha = 0.40f))
            )
        }

        content()
    }
}
