package vm.words.ua.words.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import vm.words.ua.core.domain.models.ByteContent
import vm.words.ua.core.domain.models.enums.Language
import vm.words.ua.core.platform.AppPlatform
import vm.words.ua.core.platform.currentOrientation
import vm.words.ua.core.platform.currentPlatform
import vm.words.ua.core.platform.isLandscape
import vm.words.ua.core.ui.AppTheme
import vm.words.ua.core.ui.components.*
import vm.words.ua.core.utils.*
import vm.words.ua.di.rememberInstance
import vm.words.ua.media.ui.components.ZoomableImageDialog
import vm.words.ua.navigation.Screen
import vm.words.ua.navigation.SimpleNavController
import vm.words.ua.navigation.rememberParamOrThrow
import vm.words.ua.words.domain.models.UserWord
import vm.words.ua.utils.net.hasInternet
import vm.words.ua.words.domain.models.Word
import vm.words.ua.words.ui.actions.UserWordsAction
import vm.words.ua.words.ui.actions.WordDetailsAction
import vm.words.ua.words.ui.bundles.ReloadWordDetailsBundle
import vm.words.ua.words.ui.bundles.WordDetailsBundle
import vm.words.ua.words.ui.bundles.WordEditBundle
import vm.words.ua.words.ui.components.*
import vm.words.ua.words.ui.states.WordDetailsState
import vm.words.ua.words.ui.states.WordImageIssue
import vm.words.ua.words.ui.vms.WordDetailsViewModel
import wordsmultiplatform.composeapp.generated.resources.Res
import wordsmultiplatform.composeapp.generated.resources.image_icon

private const val TOOLBAR_HEIGHT = 40
private val ScreenPadding = 16.dp
private val CardSpacing = 12.dp
private val ImageShape = RoundedCornerShape(24.dp)
private const val IMAGE_PLACEHOLDER_ALPHA = 0.08f
private const val WIDE_CONTENT_WIDTH_FACTOR = 2 // image + details side by side get twice the single-column width
private const val PHONE_IMAGE_HEIGHT = 220
private const val WIDE_IMAGE_WEIGHT = 1f
private const val WIDE_DETAILS_WEIGHT = 1f

@Composable
fun WordDetailsScreen(
    navController: SimpleNavController,
    modifier: Modifier = Modifier
) {
    val bundle = navController.rememberParamOrThrow<WordDetailsBundle>()

    val viewModel = rememberInstance<WordDetailsViewModel>()
    val state by viewModel.state.collectAsState()

    val isReadOnly = !hasInternet() || bundle.isReadOnly

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            navController.popBackStack(UserWordsAction.ReFetch)
        }
    }

    LaunchedEffect(Unit) {
        val userWord: UserWord? = bundle.userWord
        val word: Word = bundle.word
        viewModel.sent(WordDetailsAction.Init(userWord, word))
    }

    LaunchedEffect(navController.currentRoute) {
        val returnValue = navController.getReturnParam<Any>(Screen.WordDetails)
        (returnValue as? ReloadWordDetailsBundle)?.let {
            viewModel.sent(WordDetailsAction.Reload)
        }
    }

    var lookupQuery by remember { mutableStateOf<String?>(null) }
    var textToTranslate by remember { mutableStateOf<String?>(null) }
    val source = state.word
    val query = lookupQuery
    val selectedText = textToTranslate

    if (query != null && source != null) {
        WordLookup(query, source, navController, onDismiss = { lookupQuery = null })
    }

    val target = state.targetLanguage

    if (selectedText != null && source != null && target != null) {
        TextTranslation(selectedText, source.lang, target, onDismiss = { textToTranslate = null })
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.PrimaryBack)
    ) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            TopBar(state, isReadOnly, navController, viewModel)

            if (state.isLoading) {
                LoadingContent()
                return@Column
            }

            Content(
                state = state,
                viewModel = viewModel,
                onSearch = { lookupQuery = it },
                onTranslate = { textToTranslate = it }
            )
        }

        state.errorMessage?.let { error ->
            ErrorMessageBox(error)
        }
    }
}

@Composable
private fun Content(
    state: WordDetailsState,
    viewModel: WordDetailsViewModel,
    onSearch: (String) -> Unit,
    onTranslate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val word = state.word ?: return

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isPhone = getWidthDeviceFormat(maxWidth).isPhone
        val isNotMobile = remember {
            setOf(AppPlatform.IOS, AppPlatform.ANDROID).contains(currentPlatform()).not()
        }
        val isNotLandscape = remember { currentOrientation().isLandscape.not() }
        val isCompact = isPhone && (isNotLandscape || isNotMobile)

        val details: @Composable (Modifier) -> Unit = { detailsModifier ->
            WordDetails(
                word = word,
                state = state,
                onPlaySound = { viewModel.sent(WordDetailsAction.PlaySound) },
                onSearch = onSearch,
                onTranslate = onTranslate,
                onTranslationLanguageChange = { viewModel.sent(WordDetailsAction.SetTranslationLanguage(it)) },
                modifier = detailsModifier
            )
        }

        val image: (@Composable (Modifier) -> Unit)? = imageSlot(state)

        if (isCompact) {
            CompactLayout(image = image, details = details)
            return@BoxWithConstraints
        }

        WideLayout(image = image, maxWidth = maxWidth, details = details)
    }
}

@Composable
private fun TopBar(
    state: WordDetailsState,
    isReadOnly: Boolean,
    navController: SimpleNavController,
    viewModel: WordDetailsViewModel
) {
    Box(
        modifier = Modifier
            .widthIn(max = rememberInterfaceMaxWidth())
            .fillMaxWidth()
            .height(TOOLBAR_HEIGHT.dp * rememberScaleFactor())
    ) {
        AppToolBar(
            title = "Word",
            showBackButton = true,
            showAdditionalButton = false,
            onBackClick = {
                if (state.isReloaded) {
                    navController.popBackStack(UserWordsAction.ReFetch)
                } else {
                    navController.popBackStack()
                }
            }
        )

        val userWord = state.userWord ?: return@Box
        if (isReadOnly) return@Box

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(end = 10.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            PopupMenuButton(
                buttonVector = Icons.Filled.Settings,
                items = listOf(
                    PopupMenuItem(
                        text = "Edit",
                        icon = Icons.Filled.Edit,
                        onClick = {
                            navController.navigate(
                                Screen.WordEdit,
                                WordEditBundle(userWord = userWord)
                            )
                        }
                    ),
                    PopupMenuItem(
                        text = "Delete",
                        icon = Icons.Filled.Delete,
                        onClick = { viewModel.sent(WordDetailsAction.Delete) }
                    )
                )
            )
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = AppTheme.PrimaryColor,
                strokeWidth = 3.dp,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = "Loading...",
                color = AppTheme.SecondaryText,
                fontSize = 14.sp
            )
        }
    }
}

/** Phone layout: the image (if any) on top, then the cards, all in one scrollable column. */
@Composable
private fun CompactLayout(
    image: (@Composable (Modifier) -> Unit)?,
    details: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(CardSpacing)
    ) {
        image?.invoke(
            Modifier
                .fillMaxWidth()
                .height(PHONE_IMAGE_HEIGHT.dp)
        )
        details(Modifier.fillMaxWidth())
    }
}

/** Tablet / desktop layout: the image on the left, the cards on the right; a single column without an image. */
@Composable
private fun WideLayout(
    image: (@Composable (Modifier) -> Unit)?,
    maxWidth: Dp,
    details: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier
) {
    if (image == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(ScreenPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            details(Modifier.widthIn(max = rememberInterfaceMaxWidth()))
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(ScreenPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = rememberInterfaceMaxWidth() * WIDE_CONTENT_WIDTH_FACTOR)
                .fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(ScreenPadding)
        ) {
            image(
                Modifier
                    .weight(WIDE_IMAGE_WEIGHT)
                    .fillMaxHeight()
            )
            details(
                Modifier
                    .weight(WIDE_DETAILS_WEIGHT)
                    .verticalScroll(rememberScrollState())
            )
        }
    }
}

@Composable
private fun WordDetails(
    word: Word,
    state: WordDetailsState,
    onPlaySound: () -> Unit,
    onSearch: (String) -> Unit,
    onTranslate: (String) -> Unit,
    onTranslationLanguageChange: (Language) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(CardSpacing)
    ) {
        OriginalWordCard(
            word = word.original,
            language = word.lang,
            hasSound = state.sound != null,
            isPlayingSound = state.isPlayingSound,
            onPlaySound = onPlaySound,
            modifier = Modifier.fillMaxWidth()
        )

        TranslationCard(
            translation = word.translate,
            language = word.translateLang,
            modifier = Modifier.fillMaxWidth()
        )

        word.description
            ?.takeIf { it.isNotBlank() }
            ?.let {
                DescriptionCard(
                    description = it,
                    onSearch = onSearch,
                    onTranslate = onTranslate,
                    translationLanguage = state.targetLanguage ?: word.translateLang,
                    translationLanguages = state.targetLanguages,
                    onTranslationLanguageChange = onTranslationLanguageChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }

        LevelAndCategory(word = word)

        state.userWord?.let { UserWordDates(userWord = it) }
    }
}

@Composable
private fun LevelAndCategory(
    word: Word,
    modifier: Modifier = Modifier
) {
    val category = word.category?.takeIf { it.isNotBlank() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(CardSpacing)
    ) {
        LevelCard(
            cefr = word.cefr,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )

        category?.let {
            CategoryCard(
                category = it,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun UserWordDates(
    userWord: UserWord,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(CardSpacing)
    ) {
        CreatedDateCard(
            date = userWord.createdAt.toFormatDate(),
            time = userWord.createdAt.toFormatTime(),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        LastReadDateCard(
            date = userWord.lastReadDate.toFormatDate(),
            time = userWord.lastReadDate.toFormatTime(),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }
}

/** The image, or a placeholder while it is validated / after it was rejected; null when the word has no image. */
private fun imageSlot(state: WordDetailsState): (@Composable (Modifier) -> Unit)? {
    val image = state.image
    if (image != null) {
        return { slotModifier -> WordImage(image = image, modifier = slotModifier) }
    }
    val issue = state.imageIssue ?: return null
    return { slotModifier -> ImageIssuePlaceholder(issue = issue, modifier = slotModifier) }
}

@Composable
private fun ImageIssuePlaceholder(
    issue: WordImageIssue,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(ImageShape)
            .background(AppTheme.PrimaryColor.copy(alpha = IMAGE_PLACEHOLDER_ALPHA)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(ScreenPadding)
        ) {
            if (issue == WordImageIssue.PENDING) {
                CircularProgressIndicator(
                    color = AppTheme.PrimaryColor,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(36.dp)
                )
            }
            Text(
                text = issue.message(),
                color = AppTheme.SecondaryText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun WordImageIssue.message(): String = when (this) {
    WordImageIssue.PENDING -> "Checking the image..."
    WordImageIssue.REJECTED -> "The image did not pass the check. Please choose another one."
    WordImageIssue.FAILED -> "The image check failed. Please upload the image again."
}

@Composable
private fun WordImage(
    image: ByteContent,
    modifier: Modifier = Modifier
) {
    var isZoomed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(ImageShape)
            .background(AppTheme.PrimaryColor.copy(alpha = IMAGE_PLACEHOLDER_ALPHA))
            .clickable { isZoomed = true },
        contentAlignment = Alignment.Center
    ) {
        ImageFromBytes(
            imageBytes = image.bytes,
            defaultPaint = painterResource(Res.drawable.image_icon),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
            contentDescription = "Word image"
        )
    }

    if (isZoomed) {
        ZoomableImageDialog(image = image, onDismiss = { isZoomed = false })
    }
}
