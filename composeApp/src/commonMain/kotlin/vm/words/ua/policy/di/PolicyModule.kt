package vm.words.ua.policy.di

import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.singleton
import vm.words.ua.policy.domain.managers.PolicyConsentManager
import vm.words.ua.policy.domain.managers.impls.PolicyConsentManagerImpl

val policyModule = DI.Module("policy") {
    bind<PolicyConsentManager>() with singleton { PolicyConsentManagerImpl() }
}
