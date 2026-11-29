package com.photerest.app.guide
import androidx.compose.ui.graphics.Color
internal const val HOLD_MILLIS=550L
internal const val FLOW_MILLIS=220L
internal const val PANEL_MILLIS=240L
internal data class GuideConfig(val alpha: Boolean,val liquid: Boolean=false,val blur: Int=14,val liquidBlur: Int=6,val refraction: Int=9,val mask: Color?=null,val concentration: Float=.41f,val brightness: Float=0f)
internal class EffectPreferences(val config: GuideConfig) {val alpha get()=config.alpha;val liquid get()=config.liquid}
