package com.ProjV.services

import com.ProjV.data.BillSplitsDAO
import com.ProjV.data.BillsDAO
import com.ProjV.domain.BillSplitDTO
import com.ProjV.domain.BillsDTO

object BillsService {


    fun getMyHouseholdBills(userId: Long): List<BillsDTO> {
        return BillsDAO.getBillsByMemberUser(userId)
    }

    fun createBillWithSplits(bill: BillsDTO, splits: List<BillSplitDTO>): Long {
        val billId = BillsDAO.createBill(bill)
        val splitsWithId = splits.map { it.copy(billId = billId) }
        BillSplitsDAO.createSplits(splitsWithId)
        return billId
    }
}