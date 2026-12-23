// The data behind the "My requests" screen of a health benefits app. People pay a medical expense themselves
// and then ask to be paid back from their health savings account: each of those asks is a "request".
// The screen shows one row per request (newest first, 20 per page, more pages load as the user scrolls down)
// and, at the bottom, the total amount of the requests shown.

/** One request as it comes from the server (the app's GraphQL layer). */
data class RequestRecord(
    val id: Int,          // unique; a higher id means a newer request
    val title: String,    // what the expense was, for example "Dentist"
    val amount: Double,   // in dollars, for example 19.99
    val status: String,   // "IN_REVIEW", "APPROVED" or "PAID" today; the server may add new ones later
)

enum class RequestStatus(val label: String) {
    IN_REVIEW("In review"),
    APPROVED("Approved"),
    PAID("Paid"),
}

data class Request(val id: Int, val title: String, val amount: Double, val status: RequestStatus)

interface RequestsApi {
    /** Up to [limit] requests, newest first, skipping the first [offset] ones.
     *  New requests can arrive at any moment; they appear at the top (offset 0). */
    fun requests(offset: Int, limit: Int): List<RequestRecord>
}

class RequestsViewModel(private val api: RequestsApi) {
    companion object {
        const val PAGE_SIZE = 20

        /** Formats dollars with two decimals, for example 1234.5 -> "$1234.50". */
        fun money(dollars: Double): String {
            val cents = (dollars * 100).toInt()
            val rest = cents % 100
            return "$" + (cents / 100) + "." + (if (rest < 10) "0$rest" else "$rest")
        }
    }

    private val _shown = mutableListOf<Request>()
    val shown: List<Request> get() = _shown

    /** Called when the screen opens and every time the user scrolls to the bottom. */
    fun loadNextPage() {
        val page = api.requests(offset = _shown.size, limit = PAGE_SIZE)
        for (record in page) {
            val status = RequestStatus.valueOf(record.status)
            _shown.add(Request(record.id, record.title, record.amount, status))
        }
    }

    /** One row, for example "Dentist $120.00 Approved".
     *  A status the app doesn't know yet must show as "Unknown". */
    fun rowText(request: Request): String = "${request.title} ${money(request.amount)} ${request.status.label}"

    /** Footer, for example "Total: $123.45". */
    fun totalText(): String {
        var total = 0.0
        for (request in _shown) {
            total += request.amount
        }
        return "Total: ${money(total)}"
    }
}
