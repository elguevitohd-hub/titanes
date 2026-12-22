package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicPanel
import com.example.ui.components.ViceGradientTitle
import com.example.ui.theme.ComicInk
import com.example.ui.theme.EmeraldHero
import com.example.ui.theme.NovaViolet
import com.example.ui.theme.SolarGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ViceCoral
import com.example.ui.theme.ViceHotPink
import com.example.ui.theme.ViceSunsetGold
import com.example.ui.theme.VoltCyan
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp

@Composable
fun HeroGuideDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        ComicPanel(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = SurfaceCard,
            borderColor = SolarGold,
            borderWidth = 2.5.dp,
            shadowOffset = 5.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ViceGradientTitle(
                    text = stringResource(R.string.guide_title),
                    style = MaterialTheme.typography.headlineLarge,
                    fontSize = 30.sp,
                    brush = Brush.verticalGradient(listOf(Color.White, ViceSunsetGold, ViceCoral, ViceHotPink)),
                    shadowOffset = 2.dp
                )

                GuideStep(Icons.Filled.PanTool, VoltCyan, stringResource(R.string.guide_step_move))
                GuideStep(Icons.Filled.Shield, EmeraldHero, stringResource(R.string.guide_step_dash))
                GuideStep(Icons.Filled.Bolt, NovaViolet, stringResource(R.string.guide_step_super))
                GuideStep(Icons.Filled.Star, SolarGold, stringResource(R.string.guide_step_missions))

                ComicButton(
                    text = stringResource(R.string.guide_close),
                    onClick = onDismiss,
                    containerColor = SolarGold,
                    contentColor = ComicInk,
                    height = 48.dp,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "close_guide_button"
                )
            }
        }
    }
}

@Composable
private fun GuideStep(icon: ImageVector, color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}
