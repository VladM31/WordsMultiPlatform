package vm.words.ua.policy.domain.managers.impls

import vm.words.ua.policy.domain.managers.PolicyConsentManager
import vm.words.ua.utils.storage.AppStorage
import vm.words.ua.utils.storage.managers.KeyValueStorage
import vm.words.ua.utils.storage.models.StorageSecurity

internal class PolicyConsentManagerImpl : PolicyConsentManager {

    private val storage: KeyValueStorage by lazy {
        AppStorage.create(STORAGE_NAME, StorageSecurity.NON_SECURITY)
    }

    override val isAccepted: Boolean
        get() = runCatching { storage.getBoolean(ACCEPTED_KEY) }.getOrDefault(false)

    override fun accept() {
        runCatching { storage.putBoolean(ACCEPTED_KEY, true) }
    }

    private companion object {
        const val STORAGE_NAME = "policy_consent"
        const val ACCEPTED_KEY = "privacy_policy_accepted"
    }
}
