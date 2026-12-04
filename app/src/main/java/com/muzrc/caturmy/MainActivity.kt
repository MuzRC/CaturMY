package com.muzrc.caturmy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.muzrc.caturmy.ui.CaturMyApp
import com.muzrc.caturmy.ui.theme.CaturMyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CaturMyTheme {
                CaturMyApp()
            }
        }
    }
}
