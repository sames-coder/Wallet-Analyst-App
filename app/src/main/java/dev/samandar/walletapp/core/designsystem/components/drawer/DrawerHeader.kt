package dev.samandar.walletapp.core.designsystem.components.drawer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.walletapp.BuildConfig
import dev.samandar.walletapp.R
import dev.samandar.walletapp.core.common.Strings

private val DrawerHeaderShape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
private val AppIconShape = RoundedCornerShape(14.dp)

@Composable
fun DrawerHeader(
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val onAccent = if (accentColor.luminance() > 0.55f) Color(0xFF101114) else Color.White
    val density = LocalDensity.current
    val statusBarPadding = with(density) {
        WindowInsets.statusBars.getTop(this).toDp()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp + statusBarPadding)
            .clip(DrawerHeaderShape)
            .background(accentColor)
            .border(1.dp, accentColor.copy(alpha = 0.14f), DrawerHeaderShape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 20.dp,
                    top = statusBarPadding + 18.dp,
                    end = 20.dp,
                    bottom = 18.dp,
                ),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = AppIconShape,
                    color = Color.White,
                    contentColor = onAccent,
                    shadowElevation = 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_wallet_2),
                            contentDescription = null,
                            modifier = Modifier.size(34.dp),
                            tint = accentColor,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(Strings.app_name),
                        style = TextStyle(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.45).sp,
                            color = onAccent,
                        ),
                    )
                    Text(
                        text = stringResource(R.string.drawer_header_tagline),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = onAccent.copy(alpha = 0.64f),
                        ),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(9.dp),
                color = onAccent.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, onAccent.copy(alpha = 0.18f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(onAccent),
                    )
                    Text(
                        text = stringResource(R.string.drawer_header_version, BuildConfig.VERSION_NAME),
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.25.sp,
                            color = onAccent.copy(alpha = 0.72f),
                        ),
                    )
                }
            }
        }
    }
}
