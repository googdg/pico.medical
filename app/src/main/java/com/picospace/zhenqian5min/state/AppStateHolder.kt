package com.picospace.zhenqian5min.state

import com.picospace.zhenqian5min.data.SampleData
import com.picospace.zhenqian5min.model.AudioState
import com.picospace.zhenqian5min.model.GrowthRecord
import com.picospace.zhenqian5min.model.MedicationItem
import com.picospace.zhenqian5min.model.PanelFocus
import com.picospace.zhenqian5min.model.QuestionCard
import com.picospace.zhenqian5min.model.QuestionState
import com.picospace.zhenqian5min.model.VaccineRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 应用核心状态机（PRD §8.2）。
 * 比赛版本只用内存状态，退出即重置，不持久化用户信息。
 */
class AppStateHolder {

    private val _questions = MutableStateFlow(SampleData.questions)
    val questions: StateFlow<List<QuestionCard>> = _questions.asStateFlow()

    private val _panelFocus = MutableStateFlow(PanelFocus.FRONT)
    val panelFocus: StateFlow<PanelFocus> = _panelFocus.asStateFlow()

    private val _audioState = MutableStateFlow(AudioState.STOPPED)
    val audioState: StateFlow<AudioState> = _audioState.asStateFlow()

    val growth: GrowthRecord = SampleData.growth
    val medications: List<MedicationItem> = SampleData.medications
    val vaccine: VaccineRecord = SampleData.vaccine

    /** 归档一张待问卡；已问卡不可重复归档。返回本次是否真的发生归档。 */
    fun archiveQuestion(id: String): Boolean {
        var changed = false
        _questions.update { list ->
            list.map { q ->
                if (q.id == id && q.state == QuestionState.PENDING) {
                    changed = true
                    q.copy(state = QuestionState.ASKED)
                } else {
                    q
                }
            }
        }
        return changed
    }

    fun allAsked(): Boolean = _questions.value.all { it.state == QuestionState.ASKED }

    fun setPanelFocus(focus: PanelFocus) {
        _panelFocus.value = focus
    }

    fun setAudioState(state: AudioState) {
        _audioState.value = state
    }

    /** 演示复位：三张卡恢复待问、面板回正、音频停止。 */
    fun reset() {
        _questions.value = SampleData.questions
        _panelFocus.value = PanelFocus.FRONT
        _audioState.value = AudioState.STOPPED
    }
}
