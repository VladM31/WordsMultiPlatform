package vm.words.ua.words.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.factory
import org.kodein.di.instance
import vm.words.ua.words.ui.vms.*

internal val viewModelWordsModule = DI.Module("viewModelWordsModule") {
    bind<WordDetailsViewModel>() with factory {
        WordDetailsViewModel(
            byteContentManager = instance(),
            fileStatusManager = instance(),
            soundManager = instance(),
            hapticFeedbackManager = instance(),
            subscribeManager = instance(),
            userWordManager = instance()
        )
    }

    bind<WordsViewModel>() with factory {
        WordsViewModel(
            wordManager = instance(),
            userCacheManager = instance()
        )
    }

    bind<WordLookupViewModel>() with factory {
        WordLookupViewModel(wordManager = instance())
    }

    bind<WordFilterViewModel>() with factory {
        WordFilterViewModel()
    }

    bind<UserWordsViewModel>() with factory {
        UserWordsViewModel(
            userWordManager = instance(),
            pinWordPlayListManager = instance(),
            playListManager = instance()
        )
    }

    bind<UserWordFilterViewModel>() with factory {
        UserWordFilterViewModel()
    }

    bind<PinUserWordsViewModel>() with factory {
        PinUserWordsViewModel(
            userWordManager = instance(),
            subscribeCacheManager = instance(),
            byteContentManager = instance(),
            soundManager = instance(),
            hapticFeedbackManager = instance(),
            pinWordPlayListManager = instance()
        )
    }

    bind<DefaultAddWordViewModel>() with factory {
        DefaultAddWordViewModel(
            wordManager = instance(),
            subscribeCacheManager = instance(),
            soundManager = instance(),
            hapticFeedbackManager = instance(),
            translationManager = instance()
        )
    }

    bind<WordEditViewModel>() with factory {
        WordEditViewModel(
            userWordManager = instance(),
            subscribeCacheManager = instance(),
            soundManager = instance(),
            hapticFeedbackManager = instance(),
            translationManager = instance()
        )
    }

    bind<TextTranslationViewModel>() with factory {
        TextTranslationViewModel(translationManager = instance())
    }
}
