package vm.words.ua.subscribes.domain.managers

interface SubscribeCacheManager {
    suspend fun isActiveSubscribe(): Boolean
}
