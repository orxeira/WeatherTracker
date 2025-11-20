package gal.orxeira.weathertracker.core.ui

/**
 * A generic class that represents the state of a view.
 * It can be in one of three states: Loading, Success, or Error.
 */
sealed class ViewState<out T> {
    /**
     * Represents the loading state.
     */
    data object Loading : ViewState<Nothing>()

    /**
     * Represents the success state with the given [data].
     */
    data class Success<out T>(val data: T) : ViewState<T>()

    /**
     * Represents the error state with the given [message].
     */
    data class Error(val message: String) : ViewState<Nothing>()
}