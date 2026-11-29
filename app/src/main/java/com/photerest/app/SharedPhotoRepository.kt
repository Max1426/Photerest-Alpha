package com.photerest.app
import android.content.Context
import com.photerest.ai.*
import kotlinx.coroutines.*

internal class SharedPhotoRepository(context: Context,private val legacy: (Photo)->LegacyVector?,private val decode: (Photo)->ByteArray): AutoCloseable {
 val session=SharedIndexSession.shared(context)
 private val owner=java.util.UUID.randomUUID().toString()
 val changes get()=session.changes
 val connection get()=session.client.connectionState
 private val app=context.applicationContext
 private fun enabled()=app.getSharedPreferences("appearance",0).getBoolean("fi_enabled",false)
 private fun Photo.shared()=SharedPhoto(uri,name,added,size)
 fun keepWarm() {if(enabled())session.retain(owner)}
 fun cached(photos: List<Photo>)=session.peek(photos.filter {!it.isVideo}.map {it.shared()})?.indexed.orEmpty()
 private suspend fun scope(photos: List<Photo>,coverage: (Set<String>)->Unit={},progress: (Int,Int,Int)->Unit={_,_,_->}): SharedScope {
  val byUri=photos.associateBy {it.uri}
  return session.prepare(photos.filter {!it.isVideo}.map {it.shared()},::enabled,legacy={p ->byUri[p.uri]?.let(legacy)},coverage=coverage,progress=progress)
 }
 suspend fun refresh(photos: List<Photo>,coverage: (Set<String>)->Unit={},progress: (Int,Int,Int)->Unit={_,_,_->}): Set<String> {
  return scope(photos,coverage,progress).indexed
 }
 suspend fun analyze(photos: List<Photo>,progress: (Set<String>,Int,Int)->Unit): Set<String> {
  keepWarm()
  val selected=photos.filter {!it.isVideo}.distinctBy {it.uri}
  val current=scope(selected);val indexed=current.indexed.toMutableSet()
  check(current.keys.size==selected.size) {"部分照片已删除或读取权限失效，请刷新图库或重新授权后再分析"}
  progress(indexed.toSet(),indexed.size,selected.size)
  for(photo in selected) {
   currentCoroutineContext().ensureActive();check(enabled()) {"φ 智能尚未开启"}
   if(photo.uri !in indexed) {
    val tga=decode(photo)
    currentCoroutineContext().ensureActive();check(enabled()) {"φ 智能尚未开启"}
    session.image(current,photo.shared(),tga);indexed+=photo.uri
   }
   progress(indexed.toSet(),indexed.size,selected.size)
  }
  return indexed
 }
 suspend fun search(query: String,photos: List<Photo>,coverage: (Set<String>)->Unit): List<SharedHit> {
  check(enabled()) {"φ 智能尚未开启"}
  return session.query(photos.filter {!it.isVideo}.map {it.shared()},query,coverage)
 }
 suspend fun status()=session.client.status()
 suspend fun load()=session.client.load()
 fun disconnect()=session.release(owner)
 fun clearLocal()=session.clearLocalCache()
 override fun close()=disconnect()
}
