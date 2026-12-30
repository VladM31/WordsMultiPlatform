package vm.words.ua.core.di

import org.kodein.di.DI

/** Binds the storage behind the offline mode; on the web the bindings do nothing. */
expect val offlineStorageModule: DI.Module
