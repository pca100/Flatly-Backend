package com.ProjV.services

import com.ProjV.data.HouseholdDAO
import com.ProjV.domain.HouseholdsDTO
import kotlin.collections.any
import com.ProjV.data.HouseholdMemberDAO
import com.ProjV.data.UsersDAO

/**
 * Capa de Servicio: Aquí reside la lógica de negocio.
 * Se encarga de validar datos y coordinar las llamadas al DAO.
 */
object HouseholdService {

    /**
     * Obtiene todos los Hogares. Podría aplicar filtros o lógica adicional.
     */
    fun listarHogares(): List<HouseholdsDTO> {
        return HouseholdDAO.getAllHouseholds()
    }

    /**
     * Busca un Hogares por ID.
     */
    fun buscarHogarPorId(id: Long): HouseholdsDTO? {
        return HouseholdDAO.getHouseholdById(id)
    }

    /**
     * Lógica para crear un Hogar.
     * Aquí podríamos verificar si el alguien ya ha registrado ese piso antes.
     */

    fun registrarHogar(hogar: HouseholdsDTO): Long {
        return HouseholdDAO.insertHousehold(hogar)
    }


    /**
     * Valida las credenciales de un prpiedad.
     */
    /*
    fun buscarPorEmail(email: String, pass: String): UsuariosDTO? {
        val usuario = UsuariosDAO.seleccionarPorEmail(email)
        // Comparamos el email y la contraseña antes de dar el OK
        return if (usuario != null && usuario.password_hash == pass) usuario else null
    }

    /**
     * Actualiza un usuario existente.
     */
    fun actualizarUsuario(id: Long, usuario: UsuariosDTO): Int {
        return UsuariosDAO.actualizar(id, usuario)
    }

    /**
     * Elimina un usuario.
     */
    fun borrarUsuario(id: Long): Int {
        return UsuariosDAO.eliminar(id)
    }

     */

    fun addMember(householdId: Long, userId: Long) {
        HouseholdMemberDAO.addMember(householdId, userId)
    }

    fun removeMember(householdId: Long, userId: Long) {
        HouseholdMemberDAO.removeMember(householdId, userId)
    }

    fun getMembers(householdId: Long) = HouseholdMemberDAO.getMembersByHousehold(householdId)

    fun getUserHouseholds(userId: Long) = HouseholdMemberDAO.getHouseholdsByUser(userId)

    fun buscarHogarPorPropiedad(propertyId: Long): HouseholdsDTO? {
        return HouseholdDAO.getHouseholdByPropertyId(propertyId)
    }
}

