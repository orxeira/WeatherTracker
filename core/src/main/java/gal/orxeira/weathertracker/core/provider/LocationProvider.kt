package gal.orxeira.weathertracker.core.provider

import gal.orxeira.weathertracker.core.model.Location
import kotlinx.coroutines.flow.Flow

/**
 * An interface for providing the user's current location.
 */
interface LocationProvider {
    fun getCurrentLocation(): Flow<Location>
}