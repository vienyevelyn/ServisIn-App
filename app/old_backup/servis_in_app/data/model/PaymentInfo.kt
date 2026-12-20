package org.umn.servis_in_app.data.model

data class PaymentInfo(
    val negotiatedFare: Long
) {
    val maintenanceFee = 10_000L
    val serviceFee = 5_000L

    val subtotal = negotiatedFare + maintenanceFee + serviceFee

    val tax = (subtotal * 0.025).toLong()

    val total = subtotal + tax
}
