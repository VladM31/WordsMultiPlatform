package vm.words.ua.exercise

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Instant
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.net.responds.PagedRespond
import vm.words.ua.exercise.domain.managers.LearningSnapshotStore
import vm.words.ua.exercise.domain.managers.impls.LearningSnapshotProvider
import vm.words.ua.exercise.domain.models.data.LearningSnapshot
import vm.words.ua.learning.net.clients.LearningHistoryClient
import vm.words.ua.learning.net.clients.LearningPlanClient
import vm.words.ua.learning.net.requests.LearningPlanRequest
import vm.words.ua.learning.net.responds.CountLearningHistoryResponse
import vm.words.ua.learning.net.responds.LearningPlanResponse
import kotlin.test.Test
import kotlin.test.assertEquals

class LearningSnapshotProviderTest {

    private val plan = LearningPlanResponse(
        wordsPerDay = 5,
        nativeLang = Language.entries.first(),
        learningLang = Language.entries.last(),
        createdAt = Instant.fromEpochMilliseconds(0),
        updatedAt = Instant.fromEpochMilliseconds(0),
    )
    private var isOnline = true

    private val plans = object : LearningPlanClient {
        override suspend fun getPlan(token: String): LearningPlanResponse {
            check(isOnline) { "no network" }
            return plan
        }

        override suspend fun getPlanDetails(token: String, zoneId: String, utcOffsetMinutes: Int) = error("not used")

        override suspend fun createPlan(token: String, learningPlan: LearningPlanRequest) = error("not used")

        override suspend fun updatePlan(token: String, learningPlan: LearningPlanRequest) = Unit
    }

    private val history = object : LearningHistoryClient {
        override suspend fun getLearningHistory(token: String, query: Map<String, String>) = error("not used")

        override suspend fun getLearningHistoryStatistic(token: String, query: Map<String, String>) =
            error("not used")

        override suspend fun getCount(token: String): PagedRespond<CountLearningHistoryResponse> {
            check(isOnline) { "no network" }
            error("the counts are not a part of this test")
        }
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
    private val provider = LearningSnapshotProvider(plans, history, user, store)

    @Test
    fun usesTheSavedPlanWithoutNetwork() = runTest {
        provider.load()
        isOnline = false

        assertEquals(plan, provider.load().plan)
    }

    @Test
    fun doesNotShareTheCopyBetweenUsers() = runTest {
        provider.load()
        isOnline = false
        user.id = "second"

        assertEquals(LearningSnapshot(), provider.load())
    }
}
