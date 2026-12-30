package vm.words.ua.exercise.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import vm.words.ua.exercise.domain.managers.ExerciseRecommendationManager
import vm.words.ua.exercise.domain.managers.ExerciseStatisticalManager
import vm.words.ua.exercise.domain.managers.LearningSnapshotStore
import vm.words.ua.exercise.domain.managers.impls.*

internal val managerExerciseModule = DI.Module("managerExerciseModule") {
    bind<ExerciseOutboxSync>() with singleton {
        ExerciseOutboxSync(
            store = instance(),
            statisticalClient = instance(),
            playListClient = instance(),
            userCacheManager = instance(),
            scope = instance("appScope")
        )
    }

    bind<LearningSnapshotStore>() with singleton { KeyValueLearningSnapshotStore() }

    bind<LearningSnapshotProvider>() with singleton {
        LearningSnapshotProvider(
            learningPlanClient = instance(),
            userCacheManager = instance(),
            store = instance()
        )
    }

    bind<ExerciseStatisticalManager>() with singleton {
        ExerciseStatisticalManagerImpl(
            learningSnapshotProvider = instance(),
            outbox = instance()
        )
    }

    bind<ExerciseRecommendationManager>() with singleton {
        ExerciseRecommendationManagerImpl(
            client = instance(),
            userManager = instance()
        )
    }
}