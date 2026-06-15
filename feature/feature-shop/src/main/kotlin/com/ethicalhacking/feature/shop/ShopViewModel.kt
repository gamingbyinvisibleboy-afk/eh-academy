package com.ethicalhacking.feature.shop

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ShopViewModel : ViewModel() {
    private val _state = MutableStateFlow(ShopState())
    val state: StateFlow<ShopState> = _state

    fun buy(item: ShopItem) {
        val s = _state.value
        when {
            item.maxOwnable != -1 && s.ownedItemIds.count { it == item.id } >= item.maxOwnable ->
                _state.value = s.copy(purchaseResult = PurchaseResult.AlreadyOwned(item))
            s.totalXp < item.costXp ->
                _state.value = s.copy(purchaseResult = PurchaseResult.NotEnoughXp(item.costXp, s.totalXp))
            else -> {
                // TODO: deduct XP from GamificationRepository, add item to inventory
                _state.value = s.copy(
                    ownedItemIds = s.ownedItemIds + item.id,
                    totalXp = s.totalXp - item.costXp,
                    purchaseResult = PurchaseResult.Success(item),
                )
            }
        }
    }

    fun clearResult() { _state.value = _state.value.copy(purchaseResult = null) }
}
