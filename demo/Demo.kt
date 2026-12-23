// A small demo with an in-memory server. Run it from the android folder with: sh run.sh

class DemoServer(count: Int) : RequestsApi {
    private val titles = listOf("Dentist", "Eye exam", "Pharmacy", "Lab test", "Physical therapy")
    private val amounts = listOf(1.15, 4.35, 120.00, 8.70, 2.05)
    private val statuses = listOf("IN_REVIEW", "APPROVED", "PAID")
    val all: MutableList<RequestRecord> = MutableList(count) { i ->
        RequestRecord(count - i, titles[i % titles.size], amounts[i % amounts.size], statuses[i % statuses.size])
    }

    override fun requests(offset: Int, limit: Int): List<RequestRecord> =
        if (offset >= all.size) emptyList() else all.subList(offset, minOf(offset + limit, all.size)).toList()

    fun newRequestArrives(title: String, amount: Double, status: String) {
        all.add(0, RequestRecord((all.firstOrNull()?.id ?: 0) + 1, title, amount, status))
    }
}

fun main() {
    val server = DemoServer(45)
    val model = RequestsViewModel(server)
    model.loadNextPage()
    println("First rows:")
    model.shown.take(3).forEach { println("  " + model.rowText(it)) }

    server.newRequestArrives("Hearing test", 5.00, "IN_REVIEW")
    server.newRequestArrives("Urgent care", 7.50, "IN_REVIEW")
    println("Two new requests arrived while the user was scrolling.")
    model.loadNextPage()
    model.loadNextPage()

    val ids = model.shown.map { it.id }
    println("Requests shown: ${ids.size}, repeated: ${ids.size - ids.toSet().size}")
    println(model.totalText())

    println("The server starts sending a new status, ON_HOLD:")
    val newer = DemoServer(3)
    newer.newRequestArrives("Vision", 40.00, "ON_HOLD")
    val later = RequestsViewModel(newer)
    later.loadNextPage()
    println("  " + later.rowText(later.shown[0]))
}
