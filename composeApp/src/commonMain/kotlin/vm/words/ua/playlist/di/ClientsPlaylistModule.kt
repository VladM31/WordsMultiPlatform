package vm.words.ua.playlist.di

import io.ktor.client.HttpClient
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton
import vm.words.ua.playlist.net.clients.PinPlayListClient
import vm.words.ua.playlist.net.clients.PinWordPlayListClient
import vm.words.ua.playlist.net.clients.PlayListClient
import vm.words.ua.playlist.net.clients.impls.KrotPinPlayListClient
import vm.words.ua.playlist.net.clients.impls.KtorPinWordPlayListClient
import vm.words.ua.playlist.net.clients.impls.KtorPlayListClient
import vm.words.ua.playlist.net.clients.impls.OfflinePlayListClient


internal val clientsPlaylistModule = DI.Module("clientsPlaylistModule"){
    bind<PlayListClient>() with singleton {
        OfflinePlayListClient(
            delegate = KtorPlayListClient(client = instance<HttpClient>()),
            offline = instance(),
        )
    }

    bind<PinWordPlayListClient>() with singleton {
        KtorPinWordPlayListClient(client = instance<HttpClient>())
    }

    bind<PinPlayListClient>() with singleton {
        KrotPinPlayListClient(client = instance<HttpClient>())
    }
}