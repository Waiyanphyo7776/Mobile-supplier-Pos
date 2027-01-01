# Mobile Supplier POS

Android supplier-ledger MVP for a mobile phone and spare-parts shop.

## Current Android features
- Supplier records (name, phone, address)
- Credit purchase entries with invoice references
- Supplier balance tracking
- Supplier payment methods: Cash, KPay, WavePay, Bank Transfer, Other
- Automatic FIFO payment allocation
- Manual invoice-by-invoice payment allocation
- Per-supplier ledger and transaction history
- Current-month and current-year purchase/payment summaries
- Local SQLite storage for offline use

## Important limitations
- Data currently stays on the device. Cloud sync, shared multi-user access, and automatic cloud backup are not implemented.
- The current reports show the current month and current year; custom date-range reports and export files are not yet implemented.
- No Windows desktop client is included in this Android build.
- This release APK is signed with the standard debug key for direct testing. It is not a Play Store production signing setup.

## Build
GitHub Actions builds an Android release APK when changes are pushed to the main branch. Download the artifact named `Mobile-Supplier-POS-Release-APK` from the successful workflow run.
