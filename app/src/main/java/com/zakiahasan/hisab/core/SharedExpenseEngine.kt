package com.zakiahasan.hisab.core

import com.zakiahasan.hisab.data.local.SharedGroupAdjustmentEntity
import com.zakiahasan.hisab.data.local.SharedGroupExpenseEntity
import com.zakiahasan.hisab.data.local.SharedGroupMemberEntity
import com.zakiahasan.hisab.data.local.SharedGroupSettlementEntity
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

data class ExpenseShareEntry(
    val memberKey: String,
    val name: String,
    val shareMinor: Long,
)

data class MemberBalanceSummary(
    val member: SharedGroupMemberEntity,
    val paidMinor: Long,
    val owedMinor: Long,
    val settledSentMinor: Long,
    val settledReceivedMinor: Long,
    val adjustmentMinor: Long,
    val netMinor: Long, // >0 means others owe this member; <0 means this member owes others
) {
    val unsettledMinor: Long get() = abs(netMinor)
    val isSettled: Boolean get() = netMinor == 0L
}

data class GroupBalanceSnapshot(
    val groupId: String,
    val totalExpenseMinor: Long,
    val memberSummaries: List<MemberBalanceSummary>,
    val transfers: List<SettlementTransfer>,
)

enum class MemberRemovalError {
    NONE,
    NOT_OWNER,
    CANNOT_REMOVE_OWNER,
    UNSETTLED_BALANCE,
}

object SharedExpenseEngine {
    const val ROLE_OWNER = "OWNER"
    const val ROLE_MEMBER = "MEMBER"
    const val SPLIT_EQUAL = "EQUAL"
    const val SPLIT_CUSTOM = "CUSTOM"

    /**
     * Exact minor-unit equal split with deterministic remainder assignment (first [remainder] members get +1 minor unit).
     * Guarantees sum(shareMinor) == totalMinor always.
     */
    fun splitEqually(
        totalMinor: Long,
        members: List<Pair<String, String>>, // memberKey to displayName
    ): List<ExpenseShareEntry> {
        if (totalMinor <= 0L || members.isEmpty()) return emptyList()
        val count = members.size.toLong()
        val base = totalMinor / count
        val remainder = (totalMinor % count).toInt()
        return members.mapIndexed { idx, (key, name) ->
            val extra = if (idx < remainder) 1L else 0L
            ExpenseShareEntry(memberKey = key, name = name, shareMinor = base + extra)
        }
    }

    /**
     * Validates custom/unequal shares strictly in minor units: no negative values, at least one participant,
     * and exact sum == totalMinor.
     */
    fun validateCustomShares(totalMinor: Long, shares: List<ExpenseShareEntry>): Boolean {
        if (totalMinor <= 0L || shares.isEmpty()) return false
        if (shares.any { it.shareMinor < 0L }) return false
        return shares.sumOf { it.shareMinor } == totalMinor
    }

    fun serializeShares(shares: List<ExpenseShareEntry>): String {
        val arr = JSONArray()
        shares.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("memberKey", entry.memberKey)
                    put("name", entry.name)
                    put("shareMinor", entry.shareMinor)
                }
            )
        }
        return arr.toString()
    }

    fun parseShares(json: String?): List<ExpenseShareEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val key = obj.optString("memberKey").trim()
                    val name = obj.optString("name").trim()
                    val share = obj.optLong("shareMinor", 0L)
                    if (key.isNotEmpty() && share >= 0L) {
                        add(ExpenseShareEntry(memberKey = key, name = name.ifBlank { key }, shareMinor = share))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun computeGroupSummary(
        groupId: String,
        members: List<SharedGroupMemberEntity>,
        expenses: List<SharedGroupExpenseEntity>,
        settlements: List<SharedGroupSettlementEntity>,
        adjustments: List<SharedGroupAdjustmentEntity>,
    ): GroupBalanceSnapshot {
        val paidMap = HashMap<String, Long>()
        val owedMap = HashMap<String, Long>()
        val sentMap = HashMap<String, Long>()
        val recvMap = HashMap<String, Long>()
        val adjMap = HashMap<String, Long>()
        val nameByKey = LinkedHashMap<String, String>()

        members.forEach { nameByKey[it.memberKey] = it.displayName }

        var totalExpense = 0L
        for (exp in expenses) {
            totalExpense += exp.amountMinor
            paidMap[exp.paidByMemberKey] = (paidMap[exp.paidByMemberKey] ?: 0L) + exp.amountMinor
            nameByKey.putIfAbsent(exp.paidByMemberKey, exp.paidByName)
            val parsedShares = parseShares(exp.sharesJson)
            if (parsedShares.isNotEmpty()) {
                for (sh in parsedShares) {
                    owedMap[sh.memberKey] = (owedMap[sh.memberKey] ?: 0L) + sh.shareMinor
                    nameByKey.putIfAbsent(sh.memberKey, sh.name)
                }
            } else if (members.isNotEmpty()) {
                val eq = splitEqually(exp.amountMinor, members.map { it.memberKey to it.displayName })
                for (sh in eq) {
                    owedMap[sh.memberKey] = (owedMap[sh.memberKey] ?: 0L) + sh.shareMinor
                }
            }
        }

        for (st in settlements) {
            sentMap[st.fromMemberKey] = (sentMap[st.fromMemberKey] ?: 0L) + st.amountMinor
            recvMap[st.toMemberKey] = (recvMap[st.toMemberKey] ?: 0L) + st.amountMinor
            nameByKey.putIfAbsent(st.fromMemberKey, st.fromName)
            nameByKey.putIfAbsent(st.toMemberKey, st.toName)
        }

        for (adj in adjustments) {
            adjMap[adj.memberKey] = (adjMap[adj.memberKey] ?: 0L) + adj.amountDeltaMinor
            nameByKey.putIfAbsent(adj.memberKey, adj.memberName)
        }

        val summaries = members.map { m ->
            val paid = paidMap[m.memberKey] ?: 0L
            val owed = owedMap[m.memberKey] ?: 0L
            val sent = sentMap[m.memberKey] ?: 0L
            val recv = recvMap[m.memberKey] ?: 0L
            val adj = adjMap[m.memberKey] ?: 0L
            val net = paid - owed + sent - recv + adj
            MemberBalanceSummary(
                member = m,
                paidMinor = paid,
                owedMinor = owed,
                settledSentMinor = sent,
                settledReceivedMinor = recv,
                adjustmentMinor = adj,
                netMinor = net,
            )
        }

        val netByName = LinkedHashMap<String, Long>()
        for (s in summaries) {
            if (s.netMinor != 0L) {
                val label = uniqueLabel(s.member.displayName, s.member.memberKey, netByName.keys)
                netByName[label] = s.netMinor
            }
        }
        val transfers = minCashFlowTransfers(netByName)

        return GroupBalanceSnapshot(
            groupId = groupId,
            totalExpenseMinor = totalExpense,
            memberSummaries = summaries,
            transfers = transfers,
        )
    }

    private fun uniqueLabel(name: String, key: String, existing: Set<String>): String =
        if (name !in existing) name else "$name (${key.takeLast(4)})"

    private fun minCashFlowTransfers(netBalances: Map<String, Long>): List<SettlementTransfer> {
        val debtors = netBalances.filterValues { it < 0L }
            .map { it.key to -it.value }
            .sortedByDescending { it.second }
            .toMutableList()
        val creditors = netBalances.filterValues { it > 0L }
            .map { it.key to it.value }
            .sortedByDescending { it.second }
            .toMutableList()
        val out = mutableListOf<SettlementTransfer>()
        var i = 0
        var j = 0
        while (i < debtors.size && j < creditors.size) {
            val (dName, dAmt) = debtors[i]
            val (cName, cAmt) = creditors[j]
            val pay = minOf(dAmt, cAmt)
            if (pay > 0L) {
                out.add(SettlementTransfer(from = dName, to = cName, amountMinor = pay))
            }
            val dLeft = dAmt - pay
            val cLeft = cAmt - pay
            debtors[i] = dName to dLeft
            creditors[j] = cName to cLeft
            if (dLeft == 0L) i++
            if (cLeft == 0L) j++
        }
        return out
    }

    fun validateRemoveMember(
        actorRole: String,
        targetMember: SharedGroupMemberEntity,
        targetBalance: MemberBalanceSummary?,
    ): MemberRemovalError = when {
        !actorRole.equals(ROLE_OWNER, ignoreCase = true) -> MemberRemovalError.NOT_OWNER
        targetMember.role.equals(ROLE_OWNER, ignoreCase = true) -> MemberRemovalError.CANNOT_REMOVE_OWNER
        targetBalance != null && targetBalance.netMinor != 0L -> MemberRemovalError.UNSETTLED_BALANCE
        else -> MemberRemovalError.NONE
    }

    /**
     * Returns the current user's personal split obligation across group expenses inside [startMillis, endExclusiveMillis).
     * Never inflates personal reports with other members' shares or total group bill amounts.
     */
    fun computePersonalShareInRange(
        userMemberKeys: Set<String>,
        expenses: List<SharedGroupExpenseEntity>,
        startMillis: Long,
        endExclusiveMillis: Long,
    ): Long {
        if (userMemberKeys.isEmpty() || expenses.isEmpty()) return 0L
        var sum = 0L
        for (exp in expenses) {
            if (exp.timestampMillis !in startMillis until endExclusiveMillis) continue
            for (sh in parseShares(exp.sharesJson)) {
                if (sh.memberKey in userMemberKeys) {
                    sum += sh.shareMinor
                }
            }
        }
        return sum
    }

    fun sanitizeMemberKey(displayName: String, uid: String? = null): String {
        if (!uid.isNullOrBlank()) return uid.trim()
        val slug = displayName.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        return "local_${slug.ifBlank { "member" }}"
    }
}
