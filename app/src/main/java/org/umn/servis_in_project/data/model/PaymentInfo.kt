package org.umn.servis_in_project.data.model

data class PaymentInfo(
    val negotiatedFare: Long
) {
    val maintenanceFee = 10_000L
    val serviceFee = 5_000L

    val subtotal = negotiatedFare + maintenanceFee + serviceFee

    val tax = (subtotal * 0.025).toLong()

    val total = subtotal + tax

    companion object {
        /** Reconstructs [PaymentInfo] from a stored [total] (including fees and 2.5% tax). */
        fun fromTotal(total: Long): PaymentInfo {
            val baseFees = 10_000L + 5_000L
            val approxNegotiated = ((total / 1.025).toLong() - baseFees).coerceAtLeast(0L)
            for (delta in longArrayOf(0L, 1L, -1L, 2L, -2L)) {
                val candidate = (approxNegotiated + delta).coerceAtLeast(0L)
                val info = PaymentInfo(candidate)
                if (info.total == total) return info
            }
            return PaymentInfo(approxNegotiated)
        }
    }
}
