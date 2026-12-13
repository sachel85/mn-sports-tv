package com.mnsportstv.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.mnsportstv.app.ui.MnSportsTvApp
import com.mnsportstv.app.ui.SportsViewModel
import com.mnsportstv.app.widget.WidgetRefreshWorker

class MainActivity : ComponentActivity() {
    private val viewModel: SportsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WidgetRefreshWorker.schedulePeriodic(applicationContext)
        setContent {
            MnSportsTvApp(viewModel = viewModel)
        }
    }
}
