package vm.words.ua.subscribes.domain.managers.impl

import vm.words.ua.subscribes.domain.managers.SubscribeCacheManager

/**
 * Subscriptions are removed from the app: every feature is available, so the subscription is always active.
 */
class AlwaysActiveSubscribeCacheManager : SubscribeCacheManager {

    override suspend fun isActiveSubscribe(): Boolean = true
}
