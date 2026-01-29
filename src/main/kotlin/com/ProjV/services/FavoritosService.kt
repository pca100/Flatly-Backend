package com.ProjV.services

import com.ProjV.data.FavoritosDAO
import com.ProjV.domain.PropiedadesDTO

object FavoritosService {

    fun addFavorite(userId: Long, propertyId: Long) {
        FavoritosDAO.addFavorite(userId, propertyId)
    }

    fun removeFavorite(userId: Long, propertyId: Long) {
        FavoritosDAO.removeFavorite(userId, propertyId)
    }

    fun getUserFavorites(userId: Long): List<PropiedadesDTO> {
        return FavoritosDAO.getFavoritesByUser(userId)
    }

    fun isFavorite(userId: Long, propertyId: Long): Boolean {
        return FavoritosDAO.isFavorite(userId, propertyId)
    }
}