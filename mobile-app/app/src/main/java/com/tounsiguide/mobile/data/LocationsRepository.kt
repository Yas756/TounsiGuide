package com.tounsiguide.mobile.data

import com.tounsiguide.mobile.model.Location
import com.tounsiguide.mobile.network.TounsiGuideApiService

/** Repository for places. */
interface LocationsRepository {
    suspend fun searchLocations(query: String): List<Location>
    suspend fun getLocation(locationId: Long): Location
}

class NetworkLocationsRepository(
    private val apiService: TounsiGuideApiService
) : LocationsRepository {
    override suspend fun searchLocations(query: String): List<Location> = apiService.searchLocations(query)
    override suspend fun getLocation(locationId: Long): Location = apiService.getLocation(locationId)
}
