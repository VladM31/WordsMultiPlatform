package vm.words.ua.exercise

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import vm.words.ua.core.domain.managers.UserCacheManager
import vm.words.ua.core.domain.models.Token
import vm.words.ua.core.domain.models.User

class FakeUser : UserCacheManager {
    var id = "first"
    override val user: User get() = User(id, null, "", "", null, "", 0)
    override val token = Token("token", Long.MAX_VALUE)
    override val isExpired = false
    override val tokenFlow: StateFlow<Token?> = MutableStateFlow(token)
    override fun saveUser(user: User) = Unit
    override fun saveToken(token: Token) = Unit
    override fun clear() = Unit
}
