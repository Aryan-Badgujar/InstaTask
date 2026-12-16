package com.instatask.feature.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import com.instatask.core.database.ChatMessageEntity
import com.instatask.core.database.InstaTaskDao
import com.instatask.core.worker.FeedOrdering
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TalkViewModel @Inject constructor(
    app: Application,
    private val dao: InstaTaskDao,
) : AndroidViewModel(app) {
    val messages = dao.observeChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun send(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dao.insertChatMessage(
                ChatMessageEntity(
                    messageId = UUID.randomUUID().toString(),
                    isFromUser = true,
                    text = text,
                    createdAtEpochMs = System.currentTimeMillis(),
                ),
            )
            FeedOrdering.enqueueBatch(WorkManager.getInstance(getApplication()))
        }
    }
}