package com.ProjV.services

import com.ProjV.data.BillsDAO
import com.ProjV.domain.BillsDTO

object BillsService {

    fun getMyHouseholdBills(userId: Long): List<BillsDTO> {
        return BillsDAO.getBillsByMemberUser(userId)
    }

/*
    fun createBillWithSplits(
        factura: FacturasDTO,
        splits: List<BillSplitDTO>
    ): Long {
        val billId = FacturasDAO.crearFactura(factura)

        val splitsWithId = splits.map { it.copy(billId = billId) }
        BillSplitsDAO.createSplits(splitsWithId)

        return billId
    }

    fun getBillWithSplits(billId: Long): FacturasDTO? {
        val bill = FacturasDAO.seleccionarFacturaPorId(billId) ?: return null
        val splits = BillSplitsDAO.getSplitsByBill(billId)
        return bill.copy(splits = splits)
    }

    fun getUserDebt(userId: Long): Double {
        return BillSplitsDAO.getTotalDebtByUser(userId)
    }

 */
}