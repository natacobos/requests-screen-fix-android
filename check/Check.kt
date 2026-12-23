// Checks the three fixes. Do not edit this folder. Run from the android folder: sh check/check.sh

class CheckServer(items: List<Pair<Double, String>>) : RequestsApi {
    val all: MutableList<RequestRecord> = items.mapIndexed { i, (amount, status) ->
        RequestRecord(items.size - i, "R${items.size - i}", amount, status)
    }.toMutableList()

    override fun requests(offset: Int, limit: Int): List<RequestRecord> =
        if (offset >= all.size) emptyList() else all.subList(offset, minOf(offset + limit, all.size)).toList()
}

fun checkUnknownStatus(): Boolean {
    val model = RequestsViewModel(CheckServer(listOf(10.0 to "PAID", 20.0 to "ON_HOLD", 30.0 to "IN_REVIEW", 40.0 to "")))
    model.loadNextPage()
    return model.shown.map { model.rowText(it) } ==
        listOf("R4 $10.00 Paid", "R3 $20.00 Unknown", "R2 $30.00 In review", "R1 $40.00 Unknown")
}

fun checkAmounts(): Boolean {
    val amounts = listOf(1.15, 4.35, 0.10, 19.99, 2.05, 8.70)
    val model = RequestsViewModel(CheckServer(amounts.map { it to "APPROVED" }))
    model.loadNextPage()
    val expected = listOf("R6 $1.15 Approved", "R5 $4.35 Approved", "R4 $0.10 Approved",
        "R3 $19.99 Approved", "R2 $2.05 Approved", "R1 $8.70 Approved")
    val big = RequestsViewModel(CheckServer(listOf(1234.5 to "PAID", 0.07 to "PAID")))
    big.loadNextPage()
    return model.shown.map { model.rowText(it) } == expected && model.totalText() == "Total: $36.34" &&
        big.totalText() == "Total: $1234.57"
}

fun checkPaging(): Boolean {
    val server = CheckServer(List(45) { 1.0 to "PAID" })
    val model = RequestsViewModel(server)
    model.loadNextPage()
    for (id in listOf(46, 47)) server.all.add(0, RequestRecord(id, "New$id", 1.0, "IN_REVIEW"))
    repeat(3) { model.loadNextPage() }
    return model.shown.map { it.id } == (45 downTo 1).toList()
}

fun main() {
    val cases = listOf(
        "1. A new status shows as \"Unknown\" (no crash)" to ::checkUnknownStatus,
        "2. Amounts and total to the cent" to ::checkAmounts,
        "3. No repeated requests while scrolling" to ::checkPaging,
    )
    var working = 0
    for ((label, check) in cases) {
        val ok = try { check() } catch (e: Throwable) { false }
        if (ok) working++
        println((if (ok) "pass  " else "-     ") + label)
    }
    println("Fixes working: $working/3")
}
