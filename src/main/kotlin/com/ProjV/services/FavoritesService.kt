package com.ProjV.services

import com.ProjV.data.FavoritesDAO
import com.ProjV.domain.PropertiesDTO

object FavoritesService {

    fun addFavorite(userId: Long, propertyId: Long) {
        FavoritesDAO.addFavorite(userId, propertyId)
    }

    fun removeFavorite(userId: Long, propertyId: Long) {
        FavoritesDAO.removeFavorite(userId, propertyId)
    }

    fun getUserFavorites(userId: Long): List<PropertiesDTO> {
        return FavoritesDAO.getFavoritesByUser(userId)
    }

    fun isFavorite(userId: Long, propertyId: Long): Boolean {
        return FavoritesDAO.isFavorite(userId, propertyId)
    }
}