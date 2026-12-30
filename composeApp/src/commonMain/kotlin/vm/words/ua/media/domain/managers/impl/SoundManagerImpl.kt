package vm.words.ua.media.domain.managers.impl

import vm.words.ua.media.domain.managers.SoundManager
import vm.words.ua.media.domain.models.enums.SoundCategory

/** [volumeOf] returns the 0..1 volume of a category at the moment a sound starts. */
expect class SoundManagerImpl(volumeOf: (SoundCategory) -> Float) : SoundManager
