package dev.samandar.walletapp.feature.onboarding.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.walletapp.feature.onboarding.presentation.viewmodel.OnboardingStep
import dev.samandar.walletapp.feature.onboarding.presentation.viewmodel.OnboardingViewModel


@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = hiltViewModel(),
    onFinish: () -> Unit,
) {
    val currentStep = viewModel.currentStep

    BackHandler(enabled = currentStep != OnboardingStep.LANGUAGE) {
        viewModel.navigateBack()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                val forward = targetState.ordinal > initialState.ordinal
                val enter = if (forward)
                    slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f),
                        initialOffsetX = { it }
                    ) + fadeIn(tween(320))
                else
                    slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 380f),
                        initialOffsetX = { -it }
                    ) + fadeIn(tween(320))

                val exit = if (forward)
                    slideOutHorizontally(
                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                        targetOffsetX = { -(it / 3) }
                    ) + fadeOut(tween(200))
                else
                    slideOutHorizontally(
                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                        targetOffsetX = { it / 3 }
                    ) + fadeOut(tween(200))

                enter with exit
            },
            label = "onboarding_step"
        ) { step ->
            when (step) {
                OnboardingStep.LANGUAGE -> LanguageSelectionStep(
                    onLanguageSelected = viewModel::onLanguageSelected
                )

                OnboardingStep.PAGER -> OnboardingPagerStep(
                    onFinish = { viewModel.completeOnboarding(onFinish) },
                    onBack = viewModel::navigateBack
                )
            }
        }
    }
}