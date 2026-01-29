package com.ProjV.data

import com.ProjV.domain.FavoritoDTO
import com.ProjV.domain.PropiedadesDTO
import `import org`.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

object FavoritosDAO {

    // Añadir propiedad a favoritos
    fun addFavorite(userId: Long, propertyId: Long) = transaction {
        Favoritos.insert {
            it[Favoritos.userId] = userId
            it[Favoritos.propertyId] = propertyId
        }
    }

    // Eliminar de favoritos
    fun removeFavorite(userId: Long, propertyId: Long) = transaction {
        Favoritos.deleteWhere {
            (Favoritos.userId eq userId) and (Favoritos.propertyId eq propertyId)
        }
    }

    // Verificar si es favorito
    fun isFavorite(userId: Long, propertyId: Long): Boolean = transaction {
        Favoritos.select {
            (Favoritos.userId eq userId) and (Favoritos.propertyId eq propertyId)
        }.count() > 0
    }

    // Obtener todos los favoritos de un usuario
    fun getFavoritesByUser(userId: Long): List<PropiedadesDTO> = transaction {
        (Favoritos innerJoin Propiedades)
            .selectAll().where { Favoritos.userId eq userId }
            .map { PropiedadesDAO.resultRowToDTO(it) }
    }

    // Obtener cuántos usuarios tienen esta propiedad en favoritos
    fun getFavoriteCount(propertyId: Long): Long = transaction {
        Favoritos.select { Favoritos.propertyId eq propertyId }.count()
    }


}