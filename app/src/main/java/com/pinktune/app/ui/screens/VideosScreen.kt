@file:OptIn(ExperimentalMaterial3Api::class)

package com.pinktune.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pinktune.app.data.DemoData
import com.pinktune.app.ui.Actions
import com.pinktune.app.ui.components.*
import com.pinktune.app.ui.theme.PinkColors

/** Video library: category chips + big thumbnail cards. Tapping a card opens the video player. */
@Composable
fun VideosScreen(a: Actions) {
    var category by rememberSaveable { mutableStateOf<String?>(null) } // null = all
    val videos = DemoData.videos.filter { category == null || it.category == category }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Videos", style = MaterialTheme.typography.headlineMedium, color = PinkColors.Text,
                modifier = Modifier.padding(start = 20.dp, top = 16.dp))
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { PinkChip("All", category == null, { category = null }) }
                items(DemoData.videoCategories) { c -> PinkChip(c, category == c, { category = c }) }
            }
        }
        item {
            SectionHeader(if (category == null) "Recommended for you" else category!!)
        }
        items(videos) { v ->
            VideoCard(v, onClick = { a.openVideo(v.id) }, showDescription = true,
                modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}
