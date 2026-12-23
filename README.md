# Fix the "My requests" screen (Kotlin)

In a health benefits app, people ask to be paid back for medical expenses they paid themselves; each ask is a
"request". `Requests.kt` is the logic behind the "My requests" screen: one row per request (newest first, 20 per
page, more load as the user scrolls) and the total of the requests shown. Data comes through the `RequestsApi` interface.
Plain Kotlin, no UI.

See it working, from the repository folder:

```
sh run.sh
```

You need a JDK 17 or newer and the Kotlin command-line compiler (`java -version` and `kotlinc -version` should both
work in a terminal; on a Mac, `brew install kotlin`). Each run compiles first, about 15 seconds. You may use your usual AI tool; we will watch how you use it. Please think out loud.

## Your task: 8 minutes

Users report **3 problems** in production. Fix each one in `Requests.kt`. They are independent: you can fix them
in any order.

1. **The app crashes on a new status.** The server added a status, `ON_HOLD`, and the screen crashes. A status
   the app doesn't know must show as `Unknown`, and the other requests must still show.
2. **Amounts are off by a cent.** A request of $1.15 shows as `$1.14`, and the total can be wrong too. Every row and
   the total must show the exact amount, to the cent.
3. **Some requests appear twice.** If new requests arrive while the user scrolls, the next page repeats requests
   already shown. Each request must appear once, newest first, none skipped.

If one problem takes you more than 3 minutes, move on to the next.

At 8 minutes we stop. Then run, from the repository folder:

```
sh check/check.sh
```

It shows which fixes work. Do not edit the `check` folder.
