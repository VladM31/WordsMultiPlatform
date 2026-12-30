package vm.words.ua.exercise

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.exercise.domain.managers.LearningSnapshotStore
import vm.words.ua.exercise.domain.managers.impls.LearningSnapshotProvider
import vm.words.ua.exercise.domain.models.data.LearningSnapshot
import vm.words.ua.learning.domain.models.enums.LearningHistoryType
import vm.words.ua.learning.net.clients.LearningPlanClient
import vm.words.ua.learning.net.requests.LearningPlanRequest
import vm.words.ua.learning.net.responds.LearningPlanDetailsResponse
import vm.words.ua.learning.net.responds.LearningProgressResponse
import kotlin.test.Test
import kotlin.test.assertEquals

class LearningSnapshotProviderTest {

    private val details = LearningPlanDetailsResponse(
        wordsPerDay = 5,
        nativeLang = Language.entries.first(),
        learningLang = Language.entries.last(),
        createdAt = Instant.fromEpochMilliseconds(0),
        updatedAt = Instant.fromEpochMilliseconds(0),
        progress = LearningProgressResponse(createdTotal = 7, repeatedTotal = 3),
    )
    private var isOnline = true

    private val plans = object : LearningPlanClient {
        override suspend fun getPlan(token: String) = error("not used")

        override suspend fun getPlanDetails(
            token: String,
            zoneId: String,
            utcOffsetMinutes: Int
        ): LearningPlanDetailsResponse {
            check(isOnline) { "no network" }
            return details
        }

        override suspend fun createPlan(token: String, learningPlan: LearningPlanRequest) = error("not used")

        override suspend fun updatePlan(token: String, learningPlan: LearningPlanRequest) = Unit
    }

    private val store = object : LearningSnapshotStore {
        val saved = mutableMapOf<String, LearningSnapshot>()

        override fun find(userId: String) = saved[userId]

        override fun save(userId: String, snapshot: LearningSnapshot) {
            saved[userId] = snapshot
        }

        override fun remove(userId: String) {
            saved.remove(userId)
        }
    }

    private val user = FakeUser()
    private val provider = LearningSnapshotProvider(plans, user, store)

    @Test
    fun usesTheSavedPlanAndCountsWithoutNetwork() = runTest {
        provider.load()
        isOnline = false

        val snapshot = provider.load()

        assertEquals(details.wordsPerDay, snapshot.plan?.wordsPerDay)
        assertEquals(
            mapOf(LearningHistoryType.CREATE to 7, LearningHistoryType.UPDATE to 3),
            snapshot.counts
        )
    }

    @Test
    fun doesNotShareTheCopyBetweenUsers() = runTest {
        provider.load()
        isOnline = false
        user.id = "second"

        assertEquals(LearningSnapshot(), provider.load())
    }
}
