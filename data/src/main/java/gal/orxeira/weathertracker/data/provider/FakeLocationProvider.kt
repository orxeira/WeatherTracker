package gal.orxeira.weathertracker.data.provider

import gal.orxeira.weathertracker.core.model.Location
import gal.orxeira.weathertracker.core.provider.LocationProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * A fake implementation of the [LocationProvider] that always returns a fixed location.
 */
class FakeLocationProvider : LocationProvider {
    override fun getCurrentLocation(): Flow<Location> {
        return flowOf(Location(latitude = 40.4983, longitude = -3.5676))
    }
}