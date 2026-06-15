package com.ethicalhacking.core.billing.model

sealed class PurchaseState {
    object Idle : PurchaseState()
    object Loading : PurchaseState()
    data class Success(val courseId: String) : PurchaseState()
    data class Error(val message: String) : PurchaseState()
}
