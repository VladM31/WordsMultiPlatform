package vm.words.ua.media.domain.mappers

import vm.words.ua.media.domain.models.enums.SoundCategory
import vm.words.ua.settings.domain.models.FeedbackSettings

private const val PERCENT_IN_FULL = 100f

/** Volume of [category] as the 0..1 factor the players expect. */
fun FeedbackSettings.volumeOf(category: SoundCategory): Float {
    val percent = when (category) {
        SoundCategory.WORD -> wordVolumePercent
        SoundCategory.EXERCISE -> exerciseVolumePercent
    }
    return percent / PERCENT_IN_FULL
}
