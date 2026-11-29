package com.photerest.app
import androidx.compose.runtime.Composable
import com.photerest.app.guide.GuideConfig
@Composable internal fun alphaGuideConfig(settings: AppSettings=LocalAppAppearance.current ?: AppSettings())=GuideConfig(alpha=true,liquid=false,blur=if(settings.onlineSearchGlass)settings.onlineSearchBlurDp else 0,concentration=if(settings.onlineSearchGlass).41f else 1f)
