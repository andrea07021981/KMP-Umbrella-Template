package com.example.umbrellatemplate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.umbrellatemplate.shared.di.AndroidDependencyGraphFactory
import com.example.umbrellatemplate.shared.di.BaseDependencyGraph

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val graph: BaseDependencyGraph = AndroidDependencyGraphFactory.createGraph()

        setContent {
            App(
                onTrackSampleEvent = {
                    graph.analyticsLogger.track(SampleAnalyticsEvent)
                },
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
