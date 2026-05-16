package com.zero.profile004

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.util.fastForEachIndexed
import com.zero.profile004.ui.theme.Profile004Theme
import com.zero.profile004.util.px
import com.zero.profile004.util.textPx
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Profile004Theme {
                ProfileScreen()
            }
        }
    }
}

@Preview(
    uiMode = UI_MODE_NIGHT_YES
)
@Preview(
    uiMode = UI_MODE_NIGHT_NO
)
@Composable
fun ProfileScreen() {
    val isDark = isSystemInDarkTheme()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isDark) {
                    Modifier.background(
                        brush = Brush.linearGradient(
                            0f to Color(0xFF343646),
                            1f to Color(0xFF0E0E0F)
                        )
                    )
                } else {
                    Modifier.background(Color.White)
                }
            )
    ) {
        ProfileTopBar(
            modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(54.px())
        ) {
            item {
                UserProfile(
                    modifier = Modifier
                        .padding(horizontal = 77.px())
                        .fillMaxWidth()
                )
            }
            item {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth(),
                    thickness = 1.px(),
                    color = if (isDark) Color.White.copy(0.15f)
                    else Color(0xFF333333).copy(0.15f)
                )
            }
            item {
                TabRow(
                    modifier = Modifier
                        .padding(horizontal = 77.px())
                        .fillMaxWidth(),
                )
            }
            items(notes) { note ->
                NoteCard(
                    modifier = Modifier
                        .padding(horizontal = 77.px())
                        .fillMaxWidth(),
                    noteItem = note
                )
            }
        }
    }
}

data class TabItem(val label: String, val count: Int? = null)

@Composable
private fun TabRow(
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val tabs = remember {
        listOf(
            TabItem("故事", 120),
            TabItem("收藏"),
            TabItem("喜欢"),
            TabItem("评论"),
        )
    }
    var selectedIndex by remember { mutableIntStateOf(0) }
    val indicatorWidth = 26.px()
    val indicatorHeight = 6.px()
    val textOffsetInsideTab = remember { FloatArray(tabs.size) }

    SecondaryTabRow(
        modifier = modifier,
        selectedTabIndex = selectedIndex,
        containerColor = Color.Transparent,
        indicator = {
            Box(
                Modifier
                    .tabIndicatorOffset(selectedIndex)
            ) {
                Layout(
                    content = {
                        Box(
                            modifier = Modifier
                                .width(indicatorWidth)
                                .height(indicatorHeight)
                                .clip(CircleShape)
                                .background(
                                    if (isDark) Color(0xFFFFD31C)
                                    else Color(0xFF333333)
                                )
                        )
                    }
                ) { measurables, constraints ->
                    val indicatorPlaceable = measurables[0].measure(constraints)
                    val tabWidth = constraints.maxWidth
                    val textCenterX =
                        textOffsetInsideTab.getOrNull(selectedIndex) ?: (tabWidth / 2f)
                    val lineLeftX = textCenterX - (indicatorPlaceable.width / 2f)

                    layout(tabWidth, indicatorPlaceable.height) {
                        indicatorPlaceable.placeRelative(lineLeftX.roundToInt(), 0)
                    }
                }
            }
        },
        divider = {}
    ) {
        tabs.fastForEachIndexed { index, tab ->
            val selected = selectedIndex == index
            Tab(
                selected = selected,
                onClick = { selectedIndex = index }
            ) {
                Layout(
                    content = {
                        Text(
                            text = tab.label,
                            color = if (selected) {
                                if (isDark) Color(0xFFFFD31C)
                                else Color(0xFF333333)
                            } else {
                                Color(0xFF7C7C7C)
                            }
                        )
                        if (tab.count != null) {
                            Text(
                                text = tab.count.toString(),
                                color = Color(0xFF7C7C7C)
                            )
                        }
                    }
                ) { measurables, constraints ->
                    val textPlaceable = measurables[0].measure(constraints)
                    val countPlaceable = measurables.getOrNull(1)?.measure(constraints)
                    val totalWidth = textPlaceable.width + (countPlaceable?.width ?: 0)
                    val totalHeight = maxOf(textPlaceable.height, countPlaceable?.height ?: 0)
                    val isWidthInfinite = constraints.maxWidth == Constraints.Infinity
                    val parentWidth = if (isWidthInfinite) totalWidth else constraints.maxWidth
                    val startPadding = (parentWidth - totalWidth) / 2f
                    val textInternalCenterX = startPadding + (textPlaceable.width / 2f)
                    textOffsetInsideTab[index] = textInternalCenterX

                    layout(parentWidth, (totalHeight * 1.5f).toInt()) {
                        textPlaceable.placeRelative(startPadding.toInt(), 0)
                        countPlaceable?.placeRelative(
                            (startPadding + textPlaceable.width * 1.1f).toInt(),
                            (textPlaceable.height * 0.3).toInt()
                        )
                    }

                }
            }
        }
    }
}

data class NoteItem(
    val date: String,
    val content: String,
    @param:DrawableRes val poster: Int
)

val notes = listOf(
    NoteItem(
        date = "23/3月",
        content = "食物千千万 唯独莓你不行～",
        poster = R.mipmap.img_1
    ),
    NoteItem(
        date = "15/3月",
        content = "“真诚而不失浪漫的热爱着自己所爱的”",
        poster = R.mipmap.img_2
    ),
)

@Composable
private fun NoteCard(
    modifier: Modifier = Modifier,
    noteItem: NoteItem
) {
    val isDark = isSystemInDarkTheme()
    val dateList = remember {
        noteItem.date.split("/")
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(56.px())
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontSize = 52.textPx(),
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(dateList.first())
                }
                append(" / ")
                append(dateList.last())
            },
            fontSize = 36.textPx(),
            color = if (isDark) Color.White else Color.Black
        )
        Column(
            modifier = Modifier
                .padding(start = 29.px())
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(30.px())
        ) {
            Text(
                text = noteItem.content,
                fontSize = 42.textPx(),
                color = if (isDark) Color(0xFF7C7C7C) else Color(0xFF666666)
            )
            Image(
                painter = painterResource(noteItem.poster),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileTopBar(
    modifier: Modifier = Modifier
) {
    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
        ),
        title = {},
        navigationIcon = {
            ThemeButton(
                lightIcon = R.mipmap.btn_back_black,
                darkIcon = R.mipmap.btn_back_white
            ) { }
        },
        actions = {
            ThemeButton(
                lightIcon = R.mipmap.btn_message_black,
                darkIcon = R.mipmap.btn_message_white
            ) { }
            ThemeButton(
                lightIcon = R.mipmap.btn_sign_in_black,
                darkIcon = R.mipmap.btn_sign_in_white
            ) { }
            ThemeButton(
                lightIcon = R.mipmap.btn_setting_black,
                darkIcon = R.mipmap.btn_setting_white
            ) { }
        }
    )
}

@Composable
private fun UserProfile(modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(60.px())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier,
                verticalArrangement = Arrangement.spacedBy(20.px())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "蒸汽火车的茄子",
                        fontWeight = FontWeight.Bold,
                        fontSize = 45.textPx(),
                        color = if (isDark) Color.White else Color.Black
                    )

                    Image(
                        painter = painterResource(R.mipmap.icon_crown),
                        contentDescription = null,
                    )
                    Image(
                        painter = painterResource(R.mipmap.icon_level_3),
                        contentDescription = null,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.px())
                ) {
                    Image(
                        painter = painterResource(R.mipmap.icon_location),
                        contentDescription = null,
                    )
                    Text(
                        text = "海南-三亚",
                        fontSize = 36.textPx(),
                        color = Color(0xFFBDBFC7)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(17.px())
                ) {
                    Text(
                        text = "编辑个人信息",
                        fontSize = 36.textPx(),
                        color = Color(0xFFBDBFC7)
                    )
                    Image(
                        painter = painterResource(R.mipmap.icon_arrow_right),
                        contentDescription = null,
                    )
                }
            }
            Image(
                painter = painterResource(R.mipmap.user_avatar),
                contentDescription = null,
                modifier = Modifier.size(180.px())
            )
        }

        Row(
            modifier = Modifier
                .padding(end = 83.px())
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DataItem(
                data = "35.2k",
                label = "粉丝"
            )
            DataItem(
                data = "158",
                label = "关注"
            )
            DataItem(
                data = "12.5W",
                label = "获赞"
            )
        }
    }
}

@Composable
private fun DataItem(
    modifier: Modifier = Modifier,
    data: String,
    label: String
) {
    val isDark = isSystemInDarkTheme()
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.px())
    ) {
        Text(
            text = data,
            fontSize = 52.textPx(),
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color.White else Color.Black
        )
        Text(
            text = label,
            fontSize = 36.textPx(),
            color = if (isDark) Color.White else Color.Black
        )
    }
}

@Composable
private fun ThemeButton(
    modifier: Modifier = Modifier,
    @DrawableRes lightIcon: Int,
    @DrawableRes darkIcon: Int,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    IconButton(
        modifier = modifier,
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = Color.Transparent
        )
    ) {
        if (isDark) {
            Image(
                painter = painterResource(darkIcon),
                contentDescription = null
            )
        } else {
            Image(
                painter = painterResource(lightIcon),
                contentDescription = null
            )
        }
    }

}