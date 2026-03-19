package ru.netology

fun main() {
    println("Test 1: Mir, transfer 10000 rub")
    println(calculateCommission("Mir", 0, 10000, false))

    println("\nTest 2: Mastercard, transfer 50000 rub, previous 0 rub")
    println(calculateCommission("Mastercard", 0, 50000, false))

    println("\nTest 3: Mastercard, transfer 50000 rub, previous 50000 rub")
    println(calculateCommission("Mastercard", 50000, 50000, false))

    println("\nTest 4: Visa, transfer 10000 rub")
    println(calculateCommission("Visa", 0, 10000, false))

    println("\nTest 5: Visa, transfer 100 rub")
    println(calculateCommission("Visa", 0, 100, false))

    println("\nTest 6: Daily limit exceeded (200000 rub)")
    println(calculateCommission("Mastercard", 0, 200000, false))

    println("\nTest 7: Monthly limit exceeded (transfer 100000 rub with previous 550000 rub)")
    println(calculateCommission("Mastercard", 550000, 100000, false))
}

fun calculateCommission(
    cardType: String = "Mir",
    previousTransfers: Int = 0,
    transferAmount: Int,
    showDebugLogs: Boolean = false
): String {
    val DAILY_LIMIT = 150000
    val MONTHLY_LIMIT = 600000

    if (transferAmount > DAILY_LIMIT) {
        return "Error: daily limit of $DAILY_LIMIT rub exceeded"
    }

    if (previousTransfers + transferAmount > MONTHLY_LIMIT) {
        return "Error: monthly limit of $MONTHLY_LIMIT rub exceeded"
    }

    val commission = when (cardType.lowercase()) {
        "mastercard" -> calculateMastercardCommission(previousTransfers, transferAmount, showDebugLogs)
        "visa" -> calculateVisaCommission(transferAmount, showDebugLogs)
        "mir" -> 0.0
        else -> return "Error: unknown card type"
    }

    val totalAmount = transferAmount + commission
    val commissionMessage = if (commission > 0) {
        String.format("Commission: %.2f rub", commission)
    } else {
        "No commission"
    }

    return """
        Transfer amount: $transferAmount rub
        $commissionMessage
        Total to debit: $totalAmount rub
    """.trimIndent()
}

fun calculateMastercardCommission(previousTransfers: Int, transferAmount: Int, showDebugLogs: Boolean): Double {
    val MASTERCARD_LIMIT = 75000
    val COMMISSION_RATE = 0.006
    val FIXED_FEE = 20.0

    if (showDebugLogs) {
        println("  [Mastercard calculation] Previous transfers: $previousTransfers rub, Free limit: $MASTERCARD_LIMIT rub")
    }

    if (previousTransfers >= MASTERCARD_LIMIT) {
        val commission = transferAmount * COMMISSION_RATE + FIXED_FEE
        if (showDebugLogs) {
            println("  [Mastercard calculation] Over limit, commission: ${String.format("%.2f", commission)} rub")
        }
        return commission
    }

    val remainingFreeAmount = MASTERCARD_LIMIT - previousTransfers
    if (showDebugLogs) {
        println("  [Mastercard calculation] Remaining free amount: $remainingFreeAmount rub")
    }

    return if (transferAmount > remainingFreeAmount) {
        val taxableAmount = transferAmount - remainingFreeAmount
        val commission = taxableAmount * COMMISSION_RATE + FIXED_FEE
        if (showDebugLogs) {
            println("  [Mastercard calculation] Taxable amount: $taxableAmount rub, commission: ${String.format("%.2f", commission)} rub")
        }
        commission
    } else {
        if (showDebugLogs) {
            println("  [Mastercard calculation] Within free limit, no commission")
        }
        0.0
    }
}

fun calculateVisaCommission(transferAmount: Int, showDebugLogs: Boolean): Double {
    val COMMISSION_RATE = 0.0075
    val MIN_COMMISSION = 35.0

    val commission = transferAmount * COMMISSION_RATE
    val finalCommission = maxOf(commission, MIN_COMMISSION)

    if (showDebugLogs) {
        println("  [Visa calculation] Amount: $transferAmount rub, Rate: ${COMMISSION_RATE*100}%, Commission calculated: ${String.format("%.2f", commission)} rub")
        println("  [Visa calculation] Min commission: $MIN_COMMISSION rub, Final: ${String.format("%.2f", finalCommission)} rub")
    }

    return finalCommission
}