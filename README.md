<div align="center">

# 🏠 iStay

**The rent companion for tenants in India.**
Track rent, never miss a due date, and generate HRA rent receipts in one tap.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26-3DDC84?logo=android&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-orange)
![License](https://img.shields.io/badge/License-MIT-blue)

[**⬇ Download the APK**](../../releases/latest)

</div>

---

## 💡 Why iStay?

Millions of people in India live in rented homes and pay rent every month, yet most track it in a notebook or a WhatsApp chat. That leads to real problems:

- **Missed or late rent:** there's no reminder before the due date.
- **No proof of payment:** disputes with landlords over what was paid and when.
- **The HRA receipt scramble:** salaried employees need monthly rent receipts (with the landlord's PAN above ₹1 lakh/year) to claim HRA tax exemption, and usually hunt for templates at the last minute.
- **Deposit disputes:** no record of the agreement, the deposit or the room's condition at move-in.

iStay solves these in one simple, **offline-first** app. No sign-up, and your data stays on your phone.

## 📸 Screenshots

| Home | Log payment | Payments | Bills |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/dashboard.png" width="200"/> | <img src="docs/screenshots/log-payment.png" width="200"/> | <img src="docs/screenshots/payments.png" width="200"/> | <img src="docs/screenshots/bills.png" width="200"/> |

| Rent receipts | Receipt PDF | My rental | Reminder |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/receipts.png" width="200"/> | <img src="docs/screenshots/receipt-pdf.png" width="200"/> | <img src="docs/screenshots/my-rental.png" width="200"/> | <img src="docs/screenshots/reminder.png" width="200"/> |

## ✨ Features

- **Rent dashboard:** a live status card: *"Rent due in 3 days"*, *"Paid ✓"* or *"Overdue by 2 days"*, plus the financial-year total.
- **Payment log:** month, amount, date, mode (UPI / cash / bank / cheque) and the transaction reference. Smart defaults pre-fill the rent and month, and a duplicate-payment warning prevents mistakes.
- **HRA rent receipt PDF:** one tap creates receipts for the whole financial year (April–March), 2 per A4 page, with the amount in words using the Indian system (lakh/crore), the landlord PAN, a signature line and a revenue-stamp box for cash above ₹5,000. Share to WhatsApp, email or Drive.
- **Smart reminders:** notifications 3 days before, 1 day before and on the due date; overdue nudges; bill due dates; and agreement expiry (30/7/1 days). They work even when the app is closed.
- **Bills:** electricity, water, maintenance and more, showing *true monthly housing cost* = rent + bills.
- **Agreement and deposit tracker:** expiry countdown, deposit amount, landlord details.
- **Documents:** attach the rent agreement, ID proofs and move-in photos (evidence for deposit disputes).
- **Offline and private:** everything is stored locally, with no account and no internet needed.

## 🛠 Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, type-safe Navigation Compose |
| Architecture | MVVM + Repository, unidirectional data flow, `StateFlow` |
| Dependency injection | Hilt (including `@HiltWorker`) |
| Database | Room (SQLite) with Flow queries and a schema migration |
| Async | Kotlin Coroutines & Flow (`combine`, `flatMapLatest`, `stateIn`) |
| Background work | WorkManager (daily periodic reminders) |
| PDF | Android `PdfDocument` + `StaticLayout` (no third-party library) |
| File sharing | `FileProvider`, Storage Access Framework (`OpenDocument`) |
| Testing | JUnit (40 unit tests on business logic) |
| Build | Gradle Kotlin DSL, version catalog, KSP, AGP 9 |

## 🏗 Architecture

```mermaid
flowchart TD
    subgraph UI["UI layer (Jetpack Compose)"]
        S[Screens] -->|events| VM[ViewModels]
        VM -->|StateFlow UI state| S
    end
    subgraph Domain["Domain layer (pure Kotlin, unit tested)"]
        D1[RentStatusCalculator]
        D2[ReceiptBuilder]
        D3[ReminderPlanner]
        D4[AmountInWords]
    end
    subgraph Data["Data layer"]
        R[Repositories] --> DAO[Room DAOs] --> DB[(SQLite)]
    end
    VM --> R
    VM --> Domain
    W[ReminderWorker<br/>WorkManager] --> R
    W --> D3
    W --> N[Notifications]
```

- **The UI only displays state and sends events.** All logic lives in ViewModels and the domain layer.
- **The domain layer has no Android dependencies**, so rules like *"is rent overdue?"* or *"which reminder goes out today?"* are covered by fast JVM unit tests that take `today` as a parameter.
- **Repositories are the single source of truth.** ViewModels never touch the database directly, so adding cloud sync later only changes the data layer.

## 📂 Project structure

```
com.tarun.istay
├── data/            # Room entities, DAOs, database, repositories
├── di/              # Hilt modules
├── domain/          # Pure business logic (rent status, receipts, reminders)
├── worker/          # WorkManager reminder worker, scheduler, notifier
├── util/            # Formatting (₹, dates), PDF generator
└── ui/              # Compose screens + ViewModels, one package per feature
    ├── dashboard/  payments/  bills/  receipts/  rental/  onboarding/
    ├── components/ # Reusable composables (form fields, dialogs, selectors)
    └── navigation/ # Type-safe routes and NavHost with bottom bar
```

## 🧠 Engineering decisions & problems solved

| Challenge | Solution |
|---|---|
| **Money precision**: `Double` can't represent money exactly | Amounts stored as `Long` (whole rupees) |
| **KSP failed on AGP 9** ("kotlin.sourceSets DSL not allowed with built-in Kotlin") | Diagnosed the incompatibility and upgraded KSP instead of disabling AGP features with workaround flags |
| **Adding a column without wiping user data** (tenant name for receipts) | Wrote a Room `Migration(1, 2)` with `ALTER TABLE` |
| **Due day 31 doesn't exist in February** | Due day limited to 1–28, plus clamping logic covered by tests |
| **Notification spam** | Reminders fire only on specific days (3/1/0 before, 1/3/7… after) |
| **Background work killed on Realme/Xiaomi phones** | Tested on a real Realme device; documented the battery-optimisation setting users need |
| **Sharing a private PDF safely** | `FileProvider` grants temporary read access to only the receipts folder, with no storage permission |
| **Keeping access to user-picked files after restart** | `OpenDocument` + `takePersistableUriPermission` |
| **Android 13 notification permission** | Asked only when the user taps *"Turn on"*; falls back to Settings if denied before |

## 🚀 Getting started

**Requirements:** a recent Android Studio, JDK 17+ (bundled), and an Android 8.0+ device or emulator.

```bash
git clone https://github.com/tarunsheoran/istay-android.git
```
1. Open the project in Android Studio and let Gradle sync.
2. Select the `app` configuration and press **Run ▶**.
3. Run unit tests: right-click `app/src/test` → **Run 'Tests in istay'**.

## 🗺 Roadmap

- [ ] Roommate split: share rent and bills, see who owes whom
- [ ] Cloud backup and restore (Firebase)
- [ ] Landlord view: landlord confirms payments, shared maintenance requests
- [ ] Play Store release

## 👤 Author

**Tarun**: [LinkedIn](https://www.linkedin.com/in/taruncchaudhary/) · [Email](mailto:YOUR_EMAIL)

If you live on rent, try iStay and tell me what you think. Feedback and issues are welcome.

## 📄 License

[MIT](LICENSE)
