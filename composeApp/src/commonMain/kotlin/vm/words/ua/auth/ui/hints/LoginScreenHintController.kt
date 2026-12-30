package vm.words.ua.auth.ui.hints

import androidx.compose.runtime.Composable
import vm.words.ua.core.ui.hints.DefaultHintController
import vm.words.ua.core.ui.hints.createDefaultHintController
import vm.words.ua.utils.hints.ui.utils.ViewHintStep

private const val LAST_INDEX = 0
private const val VALUE_KEY = "login_screen_v2"

enum class LoginScreenHintStep(
    override val title: String,
    override val text: String,
) : ViewHintStep {
    PHONE_NUMBER_OR_EMAIL(
        title = "Phone or email",
        text = "Input your phone number with country code. E.g., 11234567890, 3801234567890 or your email address.",
    ),
    PASSWORD(
        title = "Password",
        text = "Password must be between 8 and 60 characters long and include a mix of letters and numbers.",
    ),
    LOGIN_BUTTON(
        title = "Log in",
        text = "Tap here to log in to your account after entering your credentials.",
    ),
    SIGN_UP_LINK(
        title = "Sign up",
        text = "Don't have an account? Click here to sign up and create a new account.",
    ),
    TELEGRAM_LOGIN_BUTTON(
        title = "Telegram",
        text = "You can also log in using your Telegram account for quick access.",
    ),
    GMAIL_LOGIN_BUTTON(
        title = "Gmail",
        text = "Alternatively, log in with your Gmail account for convenience.",
    ),

    UNDEFINED(
        title = "",
        text = "",
    );
}

@Composable
fun createLoginScreenHintController(): DefaultHintController {
    return createDefaultHintController(
        key = VALUE_KEY,
        lastIndex = LAST_INDEX,
        undefinedStep = LoginScreenHintStep.UNDEFINED,
    ) {
        LoginScreenHintStep.entries[it]
    }
}
