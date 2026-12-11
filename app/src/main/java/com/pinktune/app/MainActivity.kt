package com.pinktune.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.pinktune.app.ui.PinkApp
import com.pinktune.app.ui.theme.PinkTuneTheme

/** The only Activity: it just hosts the Compose UI. */
class MainActivity : ComponentActivity() {
    private val vm: PinkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PinkTuneTheme { PinkApp(vm) } }
    }
}
