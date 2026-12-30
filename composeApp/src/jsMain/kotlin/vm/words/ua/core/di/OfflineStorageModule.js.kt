package vm.words.ua.core.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.singleton
import vm.words.ua.exercise.domain.managers.ExerciseEventStore
import vm.words.ua.exercise.domain.managers.impls.InMemoryExerciseEventStore
import vm.words.ua.media.domain.managers.MediaCache
import vm.words.ua.media.domain.managers.impl.NoOpMediaCache
import vm.words.ua.playlist.domain.managers.OfflinePlayLists
import vm.words.ua.playlist.domain.managers.impl.NoOpOfflinePlayLists

actual val offlineStorageModule: DI.Module = DI.Module("offlineStorageModule") {
    bind<ExerciseEventStore>() with singleton { InMemoryExerciseEventStore() }
    bind<MediaCache>() with singleton { NoOpMediaCache() }
    bind<OfflinePlayLists>() with singleton { NoOpOfflinePlayLists() }
}
