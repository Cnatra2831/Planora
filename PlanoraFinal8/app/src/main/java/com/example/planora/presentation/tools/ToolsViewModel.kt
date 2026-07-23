package com.example.planora.presentation.tools
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planora.data.backup.BackupManager
import com.example.planora.data.security.AppLockManager
import com.example.planora.domain.model.*
import com.example.planora.domain.repository.Phase8Repository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ToolsUiState(val habits:List<Habit> = emptyList(),val cards:List<KanbanCard> = emptyList(),val focusSeconds:Int=25*60,val focusRunning:Boolean=false,val selectedPlanId:Long=1,val message:String?=null)
@HiltViewModel class ToolsViewModel @Inject constructor(private val repo:Phase8Repository,val backup:BackupManager, val lock:AppLockManager):ViewModel(){
 private val planId=MutableStateFlow(1L); private val _state=MutableStateFlow(ToolsUiState()); val state=_state.asStateFlow(); private var timer:Job?=null
 init { viewModelScope.launch{repo.observeHabits().collect{h->_state.update{it.copy(habits=h)}}}; viewModelScope.launch{planId.flatMapLatest(repo::observeKanban).collect{c->_state.update{it.copy(cards=c,selectedPlanId=planId.value)}}} }
 fun setPlanId(v:String){v.toLongOrNull()?.let{planId.value=it}}
 fun addHabit(title:String){if(title.isBlank())return;viewModelScope.launch{repo.addHabit(Habit(title=title));}}
 fun toggleHabit(id:Long,done:Boolean){viewModelScope.launch{repo.setHabitCheckIn(id,LocalDate.now().toEpochDay(),done)}}
 fun addCard(title:String){if(title.isBlank())return;viewModelScope.launch{repo.addKanbanCard(KanbanCard(planId=planId.value,title=title))}}
 fun moveCard(card:KanbanCard,column:KanbanColumn){viewModelScope.launch{repo.moveKanbanCard(card.id,column,0)}}
 fun startFocus(minutes:Int){timer?.cancel();_state.update{it.copy(focusSeconds=minutes*60,focusRunning=true)};timer=viewModelScope.launch{while(_state.value.focusSeconds>0){delay(1000);_state.update{it.copy(focusSeconds=it.focusSeconds-1)}};repo.logFocusSession(FocusSession(planId=planId.value,startedAtEpochMillis=System.currentTimeMillis()-minutes*60_000L,durationMinutes=minutes,completed=true));_state.update{it.copy(focusRunning=false,message="Focus session saved")}}}
 fun stopFocus(){timer?.cancel();_state.update{it.copy(focusRunning=false)}}
 fun archivePlan(){viewModelScope.launch{repo.archivePlan(planId.value,true);_state.update{it.copy(message="Plan archived")}}}
 fun saveTemplate(title:String){viewModelScope.launch{repo.saveTemplate(PlanTemplate(title=title.ifBlank{"Weekly template"},type=PlanType.PERSONAL,cadence=TargetPeriod.WEEKLY,payloadJson="{}"));_state.update{it.copy(message="Template saved")}}}
 fun setPin(pin:String){runCatching{lock.setPin(pin)};_state.update{it.copy(message="App lock enabled")}}
 fun disableLock(){lock.disable();_state.update{it.copy(message="App lock disabled")}}
 fun clearMessage(){_state.update{it.copy(message=null)}}
}
