package com.swordfish.lemuroid.app.mobile.feature.systems

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.LemuroidEmptyView
import com.swordfish.lemuroid.app.shared.systems.MetaSystemInfo
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun MetaSystemsScreen(
    modifier: Modifier = Modifier,
    topInset: Dp = 0.dp,
    navController: NavController,
    viewModel: MetaSystemsViewModel,
) {
    val metaSystems = viewModel.availableMetaSystems.collectAsState(emptyList())
    MetaSystemsScreen(
        modifier = modifier,
        topInset = topInset,
        metaSystems = metaSystems.value,
        onSystemClicked = { navController.navigate("systems/${it.metaSystem.name}") },
    )
}

private fun systemColor(system: MetaSystemInfo): Color = Color(system.metaSystem.color())

private fun blendedColor(
    pagerState: PagerState,
    systems: List<MetaSystemInfo>,
): Color {
    val page = pagerState.currentPage.coerceIn(0, systems.size - 1)
    val fraction = pagerState.currentPageOffsetFraction
    val target = (if (fraction > 0f) page + 1 else page - 1).coerceIn(0, systems.size - 1)
    return lerp(systemColor(systems[page]), systemColor(systems[target]), fraction.absoluteValue)
}

@Composable
private fun MetaSystemsScreen(
    modifier: Modifier = Modifier,
    topInset: Dp = 0.dp,
    metaSystems: List<MetaSystemInfo>,
    onSystemClicked: (MetaSystemInfo) -> Unit,
) {
    if (metaSystems.isEmpty()) {
        LemuroidEmptyView()
        return
    }

    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { metaSystems.size })
    val scope = rememberCoroutineScope()
    val current = metaSystems[pagerState.currentPage.coerceIn(0, metaSystems.size - 1)]

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .drawBehind {
                    val base = blendedColor(pagerState, metaSystems)
                    drawRect(
                        Brush.verticalGradient(
                            listOf(
                                lerp(base, Color.Black, 0.45f),
                                lerp(base, Color.Black, 0.9f),
                            ),
                        ),
                    )
                },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(topInset + 24.dp))

        Text(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            text = current.getName(context).uppercase(),
            textAlign = TextAlign.Center,
            maxLines = 2,
            color = Color.White,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = 28.sp,
            letterSpacing = 2.sp,
        )
        Text(
            text = stringResource(R.string.system_grid_details, current.count.toString()),
            color = Color.White.copy(alpha = 0.7f),
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp,
        )

        HorizontalPager(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 40.dp),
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
                            val scale = 1f - 0.15f * offset
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - 0.5f * offset
                        },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(28.dp))
                            .background(systemColor(system))
                            .clickable {
                                if (page == pagerState.currentPage) {
                                    onSystemClicked(system)
                                } else {
                                    scope.launch { pagerState.animateScrollToPage(page) }
                                }
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        modifier = Modifier.fillMaxSize(0.75f),
                        painter = painterResource(id = system.metaSystem.imageResId),
                        contentDescription = stringResource(id = system.metaSystem.titleResId),
                        contentScale = ContentScale.FillBounds,
                    )
                }
            }
        }

        Text(
            modifier = Modifier.padding(vertical = 16.dp),
            text = "%02d / %02d".format(pagerState.currentPage + 1, metaSystems.size),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.8f),
            fontFamily = FontFamily.Monospace,
        )
    }
}
