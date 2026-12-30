package vm.words.ua.core.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.singleton


val coreModule = DI.Module("core") {
    // Lives as long as the process, for background work that no screen owns
    bind<CoroutineScope>(tag = "appScope") with singleton { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    import(networkCoreModule)
    import(managerCoreModule)
    import(analyticsCoreModule)
}