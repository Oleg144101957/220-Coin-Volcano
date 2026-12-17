package com.vocoinvo.nolcano.ui.elements

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.vocoinvo.nolcano.R

@Composable
fun Background(imgRes: Int = R.drawable.cv_bg) {
    Image(
        painter = painterResource(imgRes),
        contentDescription = imgRes.toString(),
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.FillBounds
    )
}

@Composable
fun BoardBackground(modifier: Modifier = Modifier, imgRes: Int = R.drawable.cv_board) {
    Image(
        painter = painterResource(imgRes),
        contentDescription = imgRes.toString(),
        modifier = modifier,
        contentScale = ContentScale.FillBounds
    )
}
