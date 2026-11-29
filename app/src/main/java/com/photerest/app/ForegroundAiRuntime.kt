package com.photerest.app

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.photerest.ai.ModelSpec
import com.photerest.ai.SharedIndexSession
import com.photerest.app.guide.guideActivity

/** One application-visible lease, independent of the selected page and photo detail. */
@Composable internal fun ForegroundAiRuntime(enabled: Boolean) {
 if(!ModelSpec.supported())return
 val context=LocalContext.current
 val activity=context.guideActivity()
 val session=remember(context.applicationContext) {SharedIndexSession.shared(context.applicationContext)}
 val owner=remember(activity) {"foreground:${java.util.UUID.randomUUID()}"}
 val enabledNow by rememberUpdatedState(enabled)
 DisposableEffect(activity,session,owner) {
  val lifecycle=activity.lifecycle
  val observer=LifecycleEventObserver {_,event ->
   when(event) {
    Lifecycle.Event.ON_START -> if(enabledNow)session.retainRuntime(owner)
    Lifecycle.Event.ON_STOP -> session.releaseRuntime(owner)
    else -> Unit
   }
  }
  lifecycle.addObserver(observer)
  if(enabledNow && lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))session.retainRuntime(owner)
  onDispose {lifecycle.removeObserver(observer);session.releaseRuntime(owner)}
 }
 LaunchedEffect(enabled,activity) {
  if(enabled && activity.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))session.retainRuntime(owner)
  else session.releaseRuntime(owner)
 }
}
