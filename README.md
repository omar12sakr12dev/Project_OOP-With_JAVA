# SETS · Smart Event Ticketing & Reservation System

Java console project for the Object-Oriented Programming course at Badr University in Assiut. A customer can combine event tickets, apply a discount, pay, then cancel a refundable purchase. Payments and notifications are simulations. Bookings live in memory for one run.

## Run locally

Use a JDK (17 or newer recommended) with both `java` and `javac` on PATH. No libraries or build tools are required.

**Quick start** — From the project root, run `javac Main.java` followed by `java Main`. Keep the `src` folder beside `Main.java`.

**Windows** — Clone or extract the project, then double-click `run.bat`. It compiles the code, runs the tests and prints the three scenarios. The window stays open for review.

**Linux / macOS / Git Bash**

```sh
mkdir -p out
javac -encoding UTF-8 -d out Main.java src/*/*.java
java -cp out src.test.BookingTest
java -cp out Main
```

**IntelliJ IDEA** — Open the project folder, select a JDK and mark the project folder as Sources Root. Open [Main.java](Main.java) and run main().

## Demo and expected results

Concert CNC-01 costs 400 + 100 = 500 per ticket. Two tickets cost 1,000 before the 10% discount and 900 after it.

| Booking | Payment | Result | Notification |
| --- | --- | --- | --- |
| B1 | 16-digit demo card | Paid 900, refunded 900, net 0 | Two emails |
| B2 | Wallet starting at 2,000 | Paid 900, refunded 450, balance 1,550 | Two SMS messages |
| B3 | Wallet starting at 100 | PaymentFailedException, unpaid, balance 100 | None |

A second cancellation of B1 or B2 throws `IllegalStateException` before any further refund. The same payment object must receive the refund. Cash implements only `Payable`, so passing it directly to `cancel` fails at compile time.

## Code guide

| Package | Responsibility |
| --- | --- |
| [model](src/model) | Event prices, catalog uniqueness, validated input, customers, items and booking state |
| [discount](src/discount) | No discount, percentage or fixed deduction with a zero floor |
| [payment](src/payment) | Simulated card, wallet and cash payments |
| [refund](src/refund) | Full or half of the recorded payment, even if an event price changes |
| [notification](src/notification) | Console email and SMS addressed to the customer's email or phone |
| [repository](src/repository) | Save, replace and retrieve bookings by ID using ArrayList |
| [service](src/service) | Create a booking, add items, select a discount, check out and cancel |
| [exception](src/exception) | PaymentFailedException and BookingNotFoundException |

## OOP and SOLID checklist

| Concept | Evidence in the implementation |
| --- | --- |
| Inheritance | Concert, Conference and SportsMatch inherit the code, title and base price from Event. |
| Encapsulation | Event keeps its core data private and final. Concert validates stage fees in its setter, and Booking returns a copy of its item list. |
| Abstract class | Event cannot be instantiated. Every concrete event supplies calculateTicketPrice(). |
| Polymorphism | BookingItem.subtotal() calls calculateTicketPrice() on an Event reference. The actual event selects the formula. |
| SRP | HalfRefundPolicy calculates the amount, WalletPayment credits the balance, and SmsNotification delivers the message. |
| OCP | Implement DiscountStrategy to add a new discount and pass it to applyDiscount(). Booking and BookingService stay unchanged. |
| LSP | EventCatalog and BookingItem accept any Event subtype. All three implementations preserve nonnegative ticket prices. |
| ISP | CashPayment needs only Payable. CreditCardPayment and WalletPayment also provide Refundable. |
| DIP | BookingService receives BookingRepository, RefundPolicy and NotificationChannel through its constructor. Its operations accept DiscountStrategy, Payable and Refundable. |

## Verification

[BookingTest](src/test/BookingTest.java) runs 19 checks including mixed event types, duplicate codes, invalid fees and cards, retry after a decline, notification counts, duplicate operations and missing IDs. [GitHub Actions](../../actions) compiles the project and runs both entry points on pushes and pull requests.

The assignment uses double for money. Card validation checks format only. No real transactions, external messages or persistent storage are involved.
