package com.vocoinvo.nolcano.ui.screens.campaign

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vocoinvo.nolcano.ui.elements.Background
import com.vocoinvo.nolcano.ui.elements.DefaultButton
import com.vocoinvo.nolcano.ui.theme.DefFont
import com.vocoinvo.nolcano.ui.theme.TextGradient

@Composable
fun ResultScreen(
    isW: Boolean?,
    text: String,
    onClickNewGame: () -> Unit,
    onClickMainMenu: () -> Unit
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Background()
        Box(
            Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isW == null)
                    Text(
                        "GAME OVER!",
                        fontSize = 32.sp,
                        textAlign = TextAlign.Center,
                        fontFamily = DefFont,
                        modifier = Modifier.fillMaxWidth(0.6f),
                        style = TextStyle(TextGradient)
                    )
                else
                    Text(
                        if (isW) "YOU WON!" else "GAME OVER!",
                        fontSize = 32.sp,
                        textAlign = TextAlign.Center,
                        fontFamily = DefFont,
                        modifier = Modifier.fillMaxWidth(0.6f),
                        style = TextStyle(TextGradient)
                    )
                Spacer(Modifier.height(32.dp))
                Text(
                    text,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                    fontFamily = DefFont,
                    modifier = Modifier.fillMaxWidth(0.6f),
                    style = TextStyle(TextGradient)
                )
                Spacer(Modifier.height(32.dp))
                DefaultButton(text = "NEW GAME") {
                    onClickNewGame()
                }
                Spacer(Modifier.height(16.dp))
                DefaultButton(text = "MAIN MENU") {
                    onClickMainMenu()
                }
            }
        }
    }
}
