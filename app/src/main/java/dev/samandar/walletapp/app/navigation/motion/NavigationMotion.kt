package dev.samandar.walletapp.app.navigation.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import dev.samandar.walletapp.app.navigation.Screen

/** Navigation oqimlari uchun yagona motion tizimi. */
internal object NavigationMotion {
    private const val FadeDuration = 180

    private val enterEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    private val exitEasing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    private val modalSlideSpec = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )
    private val modalRoutePrefixes = setOf(
        Screen.addTransaction.route,
        Screen.addAccound.route,
        Screen.editAccount.route,
        Screen.budjetAdd.route,
        Screen.AddEditDebt.route,
        Screen.SplitBill.route,
        Screen.PayWallScreen.route,
        Screen.SCANNER.route,
        Screen.REVIEW.route,
    )

    /** Nav3 namunasi bilan bir xil: yangi screen o'ngdan kiradi, avvalgisi chapga chiqadi. */
    val screenEnter: EnterTransition = slideInHorizontally(
        initialOffsetX = { width -> width },
    ) + fadeIn()

    val screenExit: ExitTransition = slideOutHorizontally(
        targetOffsetX = { width -> -width },
    ) + fadeOut()

    val screenPopEnter: EnterTransition = slideInHorizontally(
        initialOffsetX = { width -> -width },
    ) + fadeIn()

    val screenPopExit: ExitTransition = slideOutHorizontally(
        targetOffsetX = { width -> width },
    ) + fadeOut()

    val detailEnter: EnterTransition = screenEnter
    val detailPopExit: ExitTransition = screenPopExit

    // Modal ekrani ko'tarilayotganda ostidagi screen joyida qoladi.
    // Shu bilan ikki xil yo'nalishdagi transition bir-biriga xalaqit qilmaydi.
    private val modalBackgroundExit: ExitTransition = ExitTransition.None

    /** Form modal uchun faqat GPU-friendly translation va alpha ishlatiladi. */
    val modalEnter: EnterTransition = slideInVertically(
        initialOffsetY = { height -> height },
        animationSpec = modalSlideSpec,
    ) + fadeIn(
        initialAlpha = 0.04f,
        animationSpec = tween(
            durationMillis = FadeDuration,
            easing = enterEasing,
        ),
    )

    val modalExit: ExitTransition = slideOutVertically(
        targetOffsetY = { height -> -height / 10 },
        animationSpec = modalSlideSpec,
    ) + fadeOut(
        animationSpec = tween(
            durationMillis = FadeDuration,
            easing = exitEasing,
        ),
    )

    val modalPopEnter: EnterTransition = EnterTransition.None

    val modalPopExit: ExitTransition = slideOutVertically(
        targetOffsetY = { height -> height },
        animationSpec = modalSlideSpec,
    ) + fadeOut(
        animationSpec = tween(
            durationMillis = FadeDuration,
            easing = exitEasing,
        ),
    )

    /** Modal yopilganda ostidagi screen yon tomondan emas, joyida fade bilan qaytadi. */
    fun popEnterFor(initialRoute: String?): EnterTransition {
        return if (initialRoute.isModalRoute()) modalPopEnter else screenPopEnter
    }

    fun exitFor(targetRoute: String?): ExitTransition {
        return if (targetRoute.isModalRoute()) modalBackgroundExit else screenExit
    }

    private fun String?.isModalRoute(): Boolean {
        return modalRoutePrefixes.any { prefix ->
            this?.startsWith(prefix) == true
        }
    }
}
