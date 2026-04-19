package com.ims.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ims.app.data.local.AppDatabase
import com.ims.app.ui.navigation.NavGraph
import com.ims.app.ui.theme.IMSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = AppDatabase.getInstance(applicationContext)
        setContent {
            IMSTheme {
                NavGraph(db = db)
            }
        }
    }
}
