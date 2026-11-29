package com.photerest.app

import android.app.Application
import android.net.Uri
import com.photerest.ai.ModelSpec
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

internal enum class LocalSearchEngineState {
    UNSUPPORTED, NEEDS_DOWNLOAD, DOWNLOADED, DOWNLOADING, LOADING, READY, FAILED
}

internal data class LocalSearchMatch(val uri: String, val similarity: Float)

internal data class LocalSearchUiState(
    val supported: Boolean = false,
    val engine: LocalSearchEngineState = LocalSearchEngineState.UNSUPPORTED,
    val downloadPercent: Int = 0,
    val accelerator: String? = null,
    val analyzing: Boolean = false,
    val analysisScope: String? = null,
    val analysisDone: Int = 0,
    val analysisTotal: Int = 0,
    val analyzedScope: String? = null,
    val analyzedCount: Int = 0,
    val searching: Boolean = false,
    val results: List<LocalSearchMatch> = emptyList(),
    val hasLegacyModel: Boolean = false,
    val sharedVerified: Boolean = false,
    val indexedUris: Set<String> = emptySet(),
    val checking: Boolean = false,
    val sharedChecked: Int = 0,
    val sharedTotal: Int = 0,
    val error: String? = null,
)

/**
 * Coordinates this app's search UI. The AI Hub owns the engine and shared vectors;
 * this app keeps only its permissions, scopes and a small content-digest cache.
 */
internal class LocalSearchViewModel(application: Application): AndroidViewModel(application) {
 private val app=application;private val index=LocalSearchIndex(app)
 private val repo=SharedPhotoRepository(app,legacy=index::readForMigration,decode={LocalSearchEmbedder.loadTga(app,it)})
 val connection=repo.connection
 @Volatile private var lastConnectionFailure=false
 private val io=Dispatchers.IO.limitedParallelism(1)
 private val supported=LocalSearchModel.supported()
 private val _state=MutableStateFlow(LocalSearchUiState(supported=supported,hasLegacyModel=LocalSearchModel.downloaded(app),
  sharedVerified=app.getSharedPreferences("shared_ai",0).getString("proof","")==ModelSpec.SHA,
  engine=if(supported)LocalSearchEngineState.DOWNLOADED else LocalSearchEngineState.UNSUPPORTED))
 val state: StateFlow<LocalSearchUiState> = _state.asStateFlow()
 private var watchJob: Job?=null
 private var loadJob: Job?=null;private var refreshJob: Job?=null;private var analysisJob: Job?=null;private var searchJob: Job?=null
 @Volatile private var analysisGeneration=0
 @Volatile private var refreshGeneration=0
 private var lastPhotos=emptyList<Photo>();private var lastScope: String?=null;private var token=0
 private fun enabled()=app.getSharedPreferences("appearance",0).getBoolean("fi_enabled",false)
 fun setSearchVisible(visible: Boolean) {if(visible && enabled())repo.keepWarm() else repo.disconnect()}
 private fun observe() {
  repo.keepWarm()
  if(watchJob?.isActive==true)return
  watchJob=viewModelScope.launch {
   launch {repo.connection.collect {status ->if(status.phase==com.photerest.ai.HubConnectionPhase.READY && lastConnectionFailure) {lastConnectionFailure=false;loadModel()}}}
   repo.changes.collect {
   if(lastPhotos.isNotEmpty() && analysisJob?.isActive!=true)refreshIndex(lastPhotos,lastScope)
  }}
 }
 fun autoLoad() {if(!enabled())return;observe();if(_state.value.engine!=LocalSearchEngineState.READY)loadModel() else if(lastPhotos.isNotEmpty())refreshIndex(lastPhotos,lastScope)}
 fun downloadAndLoad()=openCenter()
 fun openCenter() {runCatching {ModelSpec.openCenter(app)}.onFailure {e ->_state.update {it.copy(error=e.message)}}}
 fun migrateModel() {runCatching {check(LocalSearchModel.downloaded(app));ModelSpec.importFromAlpha(app,Uri.parse("content://${app.packageName}.models/model"))}.onFailure {e ->_state.update {it.copy(error=e.message)}}}
 fun cleanupLegacyModel() {viewModelScope.launch(io) {
  try {val status=repo.status();check(_state.value.sharedVerified && status.getBoolean("modelReady") && status.getString("sha256")==ModelSpec.SHA);val old=LocalSearchModel.file(app);check(!old.exists() || old.delete());_state.update {it.copy(hasLegacyModel=false)}}
  catch(e: CancellationException) {throw e} catch(e: Exception) {_state.update {it.copy(error=e.message)}}
 }}
 fun loadModel() {
  if(!enabled() || !supported || loadJob?.isActive==true)return
  observe()
  loadJob=viewModelScope.launch(io) {
   _state.update {it.copy(engine=LocalSearchEngineState.LOADING,error=null)}
   try {
    val status=repo.status();check(status.getInt("sharedIndexVersion")>=2) {"请先更新 AI 中心到 0.3.2，以使用共享分析库"}
    val result=repo.load();lastConnectionFailure=false;check(result.metadata.getString("sha256")==ModelSpec.SHA) {"中心模型不匹配"}
    app.getSharedPreferences("shared_ai",0).edit().putString("proof",ModelSpec.SHA).apply()
    _state.update {it.copy(engine=LocalSearchEngineState.READY,accelerator=result.metadata.getString("backend"),sharedVerified=true)}
    if(lastPhotos.isNotEmpty())refreshIndex(lastPhotos,lastScope)
   } catch(e: CancellationException) {throw e} catch(e: Exception) {lastConnectionFailure=e is com.photerest.ai.HubConnectionException;_state.update {it.copy(engine=LocalSearchEngineState.FAILED,error=e.message)}}
  }
 }
 fun retry()=loadModel()
 fun refreshIndex(photos: List<Photo>,scope: String?) {
  lastPhotos=photos.toList();lastScope=scope
  if(!enabled() || analysisJob?.isActive==true)return
  refreshJob?.cancel();val generation=++refreshGeneration;refreshJob=viewModelScope.launch(io) {
   _state.update {it.copy(indexedUris=repo.cached(photos),checking=true,sharedChecked=0,sharedTotal=photos.size)}
   try {
    val found=repo.refresh(photos,coverage={found ->if(generation==refreshGeneration)_state.update {it.copy(indexedUris=found)}}) {done,total,_ ->if(generation==refreshGeneration)_state.update {it.copy(sharedChecked=done,sharedTotal=total)}}
    if(generation==refreshGeneration)_state.update {it.copy(indexedUris=found,checking=false,error=null,analyzedScope=if(found.size==photos.size)scope else null,analyzedCount=found.size)}
   } catch(e: CancellationException) {throw e} catch(e: Exception) {if(generation==refreshGeneration)_state.update {it.copy(checking=false,error=e.message)}}
   finally {if(generation==refreshGeneration)_state.update {it.copy(checking=false)}}
  }
 }
 fun analyze(photos: List<Photo>,scope: String?) {
  if(!enabled()) {_state.update {it.copy(error="φ 智能尚未开启")};return}
  if(photos.isEmpty() || analysisJob?.isActive==true)return
  refreshGeneration++;refreshJob?.cancel();lastPhotos=photos.toList();lastScope=scope
  val analysis=++analysisGeneration;analysisJob=viewModelScope.launch(io) {
   _state.update {it.copy(analyzing=true,checking=false,analysisScope=scope,analysisDone=0,analysisTotal=photos.size,error=null)}
   try {
    val found=repo.analyze(photos) {indexed,done,total ->if(analysis==analysisGeneration)_state.update {it.copy(indexedUris=indexed,analysisDone=done,analysisTotal=total)}}
    _state.update {it.copy(indexedUris=found,analyzedScope=scope,analyzedCount=found.size)}
   } catch(e: CancellationException) {throw e} catch(e: Exception) {_state.update {it.copy(error=e.message)}}
   finally {if(analysis==analysisGeneration)_state.update {it.copy(analyzing=false)}}
  }
 }
 fun cancelAnalysis() {analysisGeneration++;analysisJob?.cancel();analysisJob=null;_state.update {it.copy(analyzing=false)}}
 fun search(query: String,photos: List<Photo>) {
  token++;searchJob?.cancel();if(!enabled() || query.isBlank()) {clearResults();return}
  val serial=token
  searchJob=viewModelScope.launch(io) {
   _state.update {it.copy(searching=true,error=null)}
   try {
    val matches=repo.search(query,photos) {found ->if(serial==token)_state.update {it.copy(indexedUris=found)}}
    if(serial==token)_state.update {it.copy(results=matches.map {m ->LocalSearchMatch(m.uri,m.similarity)})}
   } catch(e: CancellationException) {throw e} catch(e: Exception) {if(serial==token)_state.update {it.copy(error=e.message)}}
   finally {if(serial==token)_state.update {it.copy(searching=false)}}
  }
 }
 fun clearResults() {token++;searchJob?.cancel();searchJob=null;_state.update {it.copy(searching=false,results=emptyList())}}
 fun clearIndex() {cancelAnalysis();clearResults();refreshGeneration++;refreshJob?.cancel();viewModelScope.launch(io) {index.clear();repo.clearLocal();_state.update {it.copy(indexedUris=emptySet(),analyzedScope=null)};refreshIndex(lastPhotos,lastScope)}}
 fun clearError() {_state.update {it.copy(error=null)}}
 fun pause() {watchJob?.cancel();watchJob=null;refreshGeneration++;loadJob?.cancel();refreshJob?.cancel();cancelAnalysis();clearResults();repo.disconnect();_state.update {it.copy(checking=false,engine=if(supported)LocalSearchEngineState.DOWNLOADED else LocalSearchEngineState.UNSUPPORTED)}}
 override fun onCleared() {pause();repo.close();index.close();super.onCleared()}
}
