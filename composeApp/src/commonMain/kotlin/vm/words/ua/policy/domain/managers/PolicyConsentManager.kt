package vm.words.ua.policy.domain.managers

/** Remembers on this device that the user has accepted the privacy policy before signing in. */
interface PolicyConsentManager {
    val isAccepted: Boolean

    fun accept()
}
