package vm.words.ua.exercise.domain.managers

import vm.words.ua.exercise.domain.models.data.LearningSnapshot

/** Keeps the last known [LearningSnapshot] of every user for the exercises without network. */
interface LearningSnapshotStore {

    fun find(userId: String): LearningSnapshot?

    fun save(userId: String, snapshot: LearningSnapshot)

    fun remove(userId: String)
}
