package dev.samandar.walletapp.core.designsystem.components.drawer.drawableMenu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(DrawerHeaderShape)
            .background(accentColor)
            .border(1.dp, accentColor.copy(alpha = 0.14f), DrawerHeaderShape),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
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
                            color = Color.White,
                        ),
                    )
                    Text(
                        text = stringResource(R.string.drawer_header_tagline),
                        style = TextStyle(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.58f),
                        ),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(9.dp),
                color = accentColor.copy(alpha = 0.12f),
                border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.18f)),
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
                            .background(accentColor),
                    )
                    Text(
                        text = stringResource(R.string.drawer_header_version, BuildConfig.VERSION_NAME),
                        style = TextStyle(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.25.sp,
                            color = Color.White.copy(alpha = 0.68f),
                        ),
                    )
                }
            }
        }
    }
}
