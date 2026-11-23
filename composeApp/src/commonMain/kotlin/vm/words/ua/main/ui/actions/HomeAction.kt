package vm.words.ua.main.ui.actions

sealed interface HomeAction {

    /** Повторная загрузка плана (кнопка retry) */
    data object Refresh : HomeAction

    /**
     * Home снова показан, например после возврата с экрана плана.
     * Обновляет план, только если первая загрузка уже завершилась.
     */
    data object Resume : HomeAction
}
