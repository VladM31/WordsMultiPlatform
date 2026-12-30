package vm.words.ua.media.ui.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vm.words.ua.media.domain.managers.ByteContentManager
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.managers.downloadByteContentOrNull
import vm.words.ua.media.domain.models.enums.SoundCategory

fun ViewModel.runSound(
    soundLink: String?,
    soundManager: SoundManager,
    contentManager: ByteContentManager,
    category: SoundCategory
) {
    if (soundLink.isNullOrBlank()){
        return
    }
    viewModelScope.launch(Dispatchers.Default) {
        val content = contentManager.downloadByteContentOrNull(soundLink) ?: return@launch
        withContext(Dispatchers.Main) {
            soundManager.playSound(content, category)
        }
    }
}