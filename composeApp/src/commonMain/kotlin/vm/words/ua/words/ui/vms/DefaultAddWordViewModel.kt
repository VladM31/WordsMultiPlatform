package vm.words.ua.words.ui.vms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.core.ui.models.ErrorMessage
import vm.words.ua.features.translation.domain.managers.TranslationManager
import vm.words.ua.features.translation.domain.mappers.TRANSLATION_FAILED_MESSAGE
import vm.words.ua.features.translation.domain.mappers.toMessage
import vm.words.ua.features.translation.domain.models.TranslationResult
import vm.words.ua.media.domain.managers.HapticFeedbackManager
import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.HapticEvent
import vm.words.ua.media.domain.models.enums.SoundCategory
import vm.words.ua.subscribes.domain.managers.SubscribeCacheManager
import vm.words.ua.utils.validation.schemes.length
import vm.words.ua.utils.validation.schemes.notBlank
import vm.words.ua.words.domain.managers.UserWordManager
import vm.words.ua.words.domain.models.SaveWord
import vm.words.ua.words.ui.actions.DefaultAddWordAction
import vm.words.ua.words.ui.bundles.DefaultAddWordBundle
import vm.words.ua.words.ui.states.DefaultAddWordState
import vm.words.ua.words.ui.validations.defaultAddWordValidator

class DefaultAddWordViewModel(
    private val wordManager: UserWordManager,
    private val subscribeCacheManager: SubscribeCacheManager,
    private val soundManager: SoundManager,
    private val hapticFeedbackManager: HapticFeedbackManager,
    private val translationManager: TranslationManager
) : ViewModel() {

    private val mutableState = MutableStateFlow(DefaultAddWordState())

    private val validator = defaultAddWordValidator(mutableState)
    val state: StateFlow<DefaultAddWordState> = mutableState

    init {
        observePlayback()
    }


    private fun checkSubscribe(action: DefaultAddWordAction.Init) {
        viewModelScope.launch(Dispatchers.Default) {
            mutableState.value =
                mutableState.value.copy(isSubscribe = subscribeCacheManager.isActiveSubscribe())

            val schema = validator.getSchema<String>("Translation")

            state.value.isSubscribe?.let {
                if (it) {
                    schema?.notBlank(canBeEmpty = true)
                } else {
                    schema?.notBlank()?.length(min = 2, max = 255)
                }
            }
            handleInit(action)
        }
    }

    fun sent(action: DefaultAddWordAction) {

        if (state.value.isInited.not()) {
            if (action is DefaultAddWordAction.Init) {
                checkSubscribe(action)
            }
            return
        }

        when (action) {
            is DefaultAddWordAction.Add -> handleAdd()
            is DefaultAddWordAction.Translate -> translate()
            is DefaultAddWordAction.SetOriginalLang -> setLanguage(action)
            is DefaultAddWordAction.SetTranslationLanguage -> setTranslationLanguage(action)
            is DefaultAddWordAction.SetOriginalWord -> setWord(action)
            is DefaultAddWordAction.SetTranslation -> setTranslation(action)
            is DefaultAddWordAction.SetDescription -> setDescription(action)
            is DefaultAddWordAction.SetCategory -> setCategory(action)
            is DefaultAddWordAction.SetCefr -> setCefr(action)
            is DefaultAddWordAction.SetNeedSound -> setNeedSound(action)
            is DefaultAddWordAction.SetSound -> setSound(action)
            is DefaultAddWordAction.SetImage -> setImage(action)
            is DefaultAddWordAction.PlaySound -> {
                handlePlaySound()
            }
            else -> {}
        }
    }

    private fun handlePlaySound() {
        val soundUri = state.value.sound ?: return
        hapticFeedbackManager.perform(HapticEvent.UI_TAP)

        viewModelScope.launch(Dispatchers.Default) {
            try {
                // The play button is a toggle: a second tap while the sound is playing stops it
                if (soundManager.isPlaying.value) {
                    withContext(Dispatchers.Main) { soundManager.stopSound() }
                    return@launch
                }
                val content = soundUri.readBytes()

                withContext(Dispatchers.Main) {
                    soundManager.playSound(ByteContent(content), SoundCategory.WORD)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("DefaultAddWordViewModel - handlePlaySound: ${e.message}")
            }
        }
    }

    /** The flag follows the real playback, so the button can turn into "stop" until the sound ends. */
    private fun observePlayback() {
        viewModelScope.launch {
            soundManager.isPlaying.collect { isPlaying ->
                mutableState.update { it.copy(isPlaying = isPlaying) }
            }
        }
    }

    private fun DefaultAddWordState.toInsertWord() = SaveWord(
        word = originalWord,
        language = language,
        translationLanguage = translationLanguage,
        translation = translation,
        category = category.ifBlank { null },
        description = description.ifBlank { null },
        cefr = cefr,
        image = image,
        // a picked file is kept in the state but is not sent while the generated sound is selected
        sound = sound.takeUnless { needSound },
        needSound = needSound
    )

    private fun handleAdd() {
        val message = validator.validate(" - ")

        if (message.isNotBlank()) {
            mutableState.value =
                mutableState.value.copy(errorMessage = ErrorMessage(message = message))
            return
        }

        viewModelScope.launch(Dispatchers.Default) {
            val insertWord = mutableState.value.toInsertWord()
            mutableState.value = mutableState.value.copy(isLoading = true)
            try {
                wordManager.save(listOf(insertWord))
                mutableState.value = mutableState.value.copy(isEnd = true)
            } catch (e: Exception) {
                println("DefaultAddWordVm - handleAdd: " + e.message)
                mutableState.value = mutableState.value.copy(
                    errorMessage = ErrorMessage(message = e.message ?: "Unknown error"),
                    isLoading = false
                )
            }
        }
    }

    private fun translate() {
        val requested = state.value
        if (requested.canTranslate.not()) {
            return
        }
        // the previous error is dropped, so the same message is shown again after the next attempt
        mutableState.update { it.copy(isTranslating = true, errorMessage = null) }

        viewModelScope.launch(Dispatchers.Default) {
            try {
                val result = translationManager.translate(
                    text = requested.originalWord,
                    from = requested.language,
                    to = requested.translationLanguage
                )
                mutableState.update { it.withTranslation(requested, result) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("DefaultAddWordViewModel - translate: ${e.message}")
                mutableState.update {
                    it.copy(isTranslating = false, errorMessage = ErrorMessage(TRANSLATION_FAILED_MESSAGE))
                }
            }
        }
    }

    private fun DefaultAddWordState.withTranslation(
        requested: DefaultAddWordState,
        result: TranslationResult
    ): DefaultAddWordState = when (result) {
        is TranslationResult.LimitReached -> copy(
            isTranslating = false,
            errorMessage = ErrorMessage(result.toMessage())
        )

        is TranslationResult.Success -> copy(
            isTranslating = false,
            translationUsage = result.usage,
            // the answer is outdated if the source was edited while the request was running
            translation = result.text.takeIf { isSameSource(requested) } ?: translation
        )
    }

    private fun DefaultAddWordState.isSameSource(other: DefaultAddWordState): Boolean =
        originalWord == other.originalWord &&
                language == other.language &&
                translationLanguage == other.translationLanguage

    private fun setLanguage(action: DefaultAddWordAction.SetOriginalLang) {
        mutableState.value = mutableState.value.copy(language = action.language)
    }

    private fun setTranslationLanguage(action: DefaultAddWordAction.SetTranslationLanguage) {
        mutableState.value = mutableState.value.copy(translationLanguage = action.language)
    }

    private fun setWord(action: DefaultAddWordAction.SetOriginalWord) {
        mutableState.value = mutableState.value.copy(originalWord = action.word)
    }

    private fun setTranslation(action: DefaultAddWordAction.SetTranslation) {
        mutableState.value = mutableState.value.copy(translation = action.translation)
    }

    private fun setDescription(action: DefaultAddWordAction.SetDescription) {
        mutableState.value = mutableState.value.copy(description = action.description)
    }

    private fun setCategory(action: DefaultAddWordAction.SetCategory) {
        mutableState.value = mutableState.value.copy(category = action.category)
    }

    private fun setCefr(action: DefaultAddWordAction.SetCefr) {
        mutableState.value = mutableState.value.copy(cefr = action.cefr)
    }

    private fun setNeedSound(action: DefaultAddWordAction.SetNeedSound) {
        mutableState.value = mutableState.value.copy(needSound = action.needSound)
    }

    private fun setSound(action: DefaultAddWordAction.SetSound) {
        mutableState.value = mutableState.value.copy(sound = action.sound)
    }

    private fun setImage(action: DefaultAddWordAction.SetImage) {
        mutableState.value = mutableState.value.copy(image = action.image)
    }

    private fun prefill(bundle: DefaultAddWordBundle?) {
        if (bundle == null) {
            return
        }
        mutableState.value = state.value.copy(
            originalWord = bundle.original,
            language = bundle.language,
            translationLanguage = bundle.translationLanguage
        )
    }

    private fun handleInit(action: DefaultAddWordAction.Init) {
        if (action.word == null) {
            prefill(action.prefill)
            mutableState.value = mutableState.value.copy(isInited = true)
            return
        }
        mutableState.value = state.value.copy(
            originalWord = action.word.original,
            language = action.word.lang,
            translationLanguage = action.word.translateLang,
            translation = action.word.translate,
            category = action.word.category ?: "",
            description = action.word.description ?: "",
            cefr = action.word.cefr,
            isInited = true
        )
    }
}