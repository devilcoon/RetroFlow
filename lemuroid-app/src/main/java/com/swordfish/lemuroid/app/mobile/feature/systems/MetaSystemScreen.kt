package com.swordfish.lemuroid.app.mobile.feature.systems

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidEmptyView
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidSystemCard
import com.swordfish.lemuroid.app.shared.systems.MetaSystemInfo
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun MetaSystemsScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: MetaSystemsViewModel,
) {
    val metaSystems = viewModel.availableMetaSystems.collectAsState(emptyList())
    MetaSystemsScreen(
        modifier = modifier,
        metaSystems = metaSystems.value,
        onSystemClicked = { navController.navigate("systems/${it.metaSystem.name}") },
    )
}

@Composable
private fun MetaSystemsScreen(
    modifier: Modifier = Modifier,
    metaSystems: List<MetaSystemInfo>,
    onSystemClicked: (MetaSystemInfo) -> Unit,
) {
    if (metaSystems.isEmpty()) {
        LemuroidEmptyView()
        return
    }

    val pagerState = rememberPagerState(pageCount = { metaSystems.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 56.dp),
            pageSpacing = 16.dp,
            key = { metaSystems[it].metaSystem },
        ) { page ->
            val system = metaSystems[page]
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val offset =
                                ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                                    .absoluteValue
                                    .coerceIn(0f, 1f)
                            val scale = 1f - 0.12f * offset
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - 0.5f * offset
                        },
                contentAlignment = Alignment.Center,
            ) {
                LemuroidSystemCard(
                    modifier = Modifier.fillMaxWidth(),
                    system = system,
                    onClick = {
                        if (page == pagerState.currentPage) {
                            onSystemClicked(system)
                        } else {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    },
                )
            }
        }

        Text(
            modifier = Modifier.padding(vertical = 16.dp),
            text = "${pagerState.currentPage + 1} / ${metaSystems.size}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
