# Simplify Money – Manual QA Report (Digital Gold: Buy · Sell · Gift · SIP)

| | |
|---|---|
| Tester | _<your name>_ |
| Date(s) tested | _<dd-mm-yyyy>_ |
| App version / build | _<Settings → About>_ |
| Device / OS | _<e.g. Pixel 7, Android 14>_ |
| Network | _<Wi-Fi / 4G>_ |
| Account state | _<KYC done? existing gold balance? linked bank / UPI app>_ |

Status key: **Pass** · **Fail** (link the bug ID) · **Blocked** · **N/T** (not tested)

---

## 1. Buy gold

| ID | Scenario | Steps | Expected | Actual | Status |
|---|---|---|---|---|---|
| BUY-01 | Buy by rupee amount | Gold → Buy → enter ₹10 → pay via UPI | Order succeeds; grams = (amount − GST) ÷ locked rate; balance and history update | | |
| BUY-02 | Buy by grams | Switch to grams → enter 0.01 g → pay | Rupee total = grams × rate + 3% GST, shown before payment | | |
| BUY-03 | Minimum amount | Enter ₹9, ₹0, blank | Buy disabled or clear min-amount error | | |
| BUY-04 | Maximum / limit | Enter an amount above the stated max / KYC limit | Clear error; KYC prompt if the limit is KYC-based | | |
| BUY-05 | Invalid input | Paste `abc`, `-10`, `10.555`, leading zeros, emoji | Rejected or sanitised; no crash | | |
| BUY-06 | Rate lock expiry | Start buy, wait past the rate-lock timer, then pay | New rate shown and re-confirmed before payment | | |
| BUY-07 | Payment cancelled | Back out of the UPI app | No gold credited, no debit, clear "payment cancelled" state; retry works | | |
| BUY-08 | Payment failed / pending | Use an account with low balance, or kill network mid-payment | Status shows Failed/Pending, not Success; pending resolves later | | |
| BUY-09 | Double tap on Pay | Tap Pay twice quickly | Only one order / one debit | | |
| BUY-10 | Invoice & history | Open the order in history | Invoice shows correct grams, rate, GST, order ID, date | | |
| BUY-11 | Buy via Kuber.AI chat | "₹10 ka gold kharido" in Kuber chat | Same amounts/rate as the Buy screen; confirmation before paying | | |

**Bugs found – Buy**

| Bug ID | Title | Steps to reproduce | Expected | Actual | Severity | Evidence |
|---|---|---|---|---|---|---|
| BUG-BUY-01 | | | | | | _screenshot / recording_ |

_If none: write "No bug found"._

---

## 2. Sell gold

| ID | Scenario | Steps | Expected | Actual | Status |
|---|---|---|---|---|---|
| SELL-01 | Sell by amount | Gold → Sell → enter ₹ amount → confirm | Sell rate (not buy rate) used; grams deducted correctly; payout amount shown | | |
| SELL-02 | Sell by grams | Enter grams ≤ balance | Correct rupee payout at sell rate | | |
| SELL-03 | Sell more than balance | Enter balance + 0.0001 g | Blocked with clear error | | |
| SELL-04 | Sell entire balance | Use "Sell all" (if present) | Balance becomes exactly 0, no rounding residue | | |
| SELL-05 | Lock-in / holding period | Sell gold bought minutes ago | Follows the stated rule (allowed or clear message) | | |
| SELL-06 | Payout account | Check bank / UPI shown for payout | Verified bank account shown; can't proceed without one | | |
| SELL-07 | Payout status | Track the sale in history | Status moves Processing → Credited; amount matches bank credit | | |
| SELL-08 | Rate lock expiry | Wait past the timer before confirming | Re-quote shown before confirming | | |
| SELL-09 | Double tap on Confirm | Tap twice | Only one sell order | | |

**Bugs found – Sell**

| Bug ID | Title | Steps to reproduce | Expected | Actual | Severity | Evidence |
|---|---|---|---|---|---|---|
| BUG-SELL-01 | | | | | | |

---

## 3. Gift gold

| ID | Scenario | Steps | Expected | Actual | Status |
|---|---|---|---|---|---|
| GIFT-01 | Gift to a registered user | Gold → Gift → pick contact → ₹ amount → pay | Receiver gets the grams; sender's history shows gift | | |
| GIFT-02 | Gift to a non-user | Gift to a number not on the app | Clear flow: invite / claim link, or a clear "not registered" message | | |
| GIFT-03 | Gift to self | Enter your own number | Blocked with a message | | |
| GIFT-04 | Invalid number | 9 digits, 11 digits, letters, +91 prefix, spaces | Validated; +91 and spaces handled | | |
| GIFT-05 | Gift from existing balance (if offered) | Gift grams you already hold | Balance reduces by exactly the gifted grams | | |
| GIFT-06 | Min / max gift | ₹0, ₹9, above max | Clear errors | | |
| GIFT-07 | Message / occasion | Add a note with emoji, long text | Saved and shown to receiver; length limit enforced | | |
| GIFT-08 | Payment cancelled | Back out of UPI | No gift sent, no debit | | |
| GIFT-09 | Receiver notification | Check the receiver's device | Notification + gift visible in their gold balance | | |
| GIFT-10 | Gift via Kuber.AI | "Mummy ko ₹500 ka gold gift karo" | Asks which contact; confirms amount before paying | | |

**Bugs found – Gift**

| Bug ID | Title | Steps to reproduce | Expected | Actual | Severity | Evidence |
|---|---|---|---|---|---|---|
| BUG-GIFT-01 | | | | | | |

---

## 4. Gold SIP

| ID | Scenario | Steps | Expected | Actual | Status |
|---|---|---|---|---|---|
| SIP-01 | Create daily / weekly / monthly SIP | Gold → SIP → pick frequency + amount → set up UPI AutoPay | Mandate created; SIP shows Active with correct next date | | |
| SIP-02 | Start date | Pick today, a past date, the 29th–31st | Past dates blocked; month-end handled (e.g. Feb) | | |
| SIP-03 | Minimum amount | Below minimum | Clear error | | |
| SIP-04 | Mandate declined | Decline in the UPI app | SIP not shown as Active; can retry | | |
| SIP-05 | Pause / resume | Pause, then resume | Status and next date update; no debit while paused | | |
| SIP-06 | Change amount | Edit the SIP amount | New amount applies from the next instalment; mandate limit respected | | |
| SIP-07 | Cancel SIP | Cancel | Status Cancelled; mandate revoked; no further debits | | |
| SIP-08 | Duplicate SIP | Create a second SIP with the same details | Allowed with a warning, or blocked – but consistent | | |
| SIP-09 | Instalment credit | After the first instalment | Grams credited at that day's rate; shows in history | | |
| SIP-10 | SIP via Kuber.AI | "₹100 ka daily gold SIP start karo" | Same setup flow, confirms before creating the mandate | | |

**Bugs found – SIP**

| Bug ID | Title | Steps to reproduce | Expected | Actual | Severity | Evidence |
|---|---|---|---|---|---|---|
| BUG-SIP-01 | | | | | | |

---

## 5. Cross-flow checks
- Gold balance (grams and ₹ value) matches across Home, Gold screen, Portfolio and Kuber.AI.
- Live rate on Buy vs Sell screens: buy rate > sell rate, both refresh, timestamp shown.
- Kill and reopen the app mid-flow: no duplicate orders, state recovers.
- Airplane mode at each step: clear offline message, no stuck spinner.
- Back button at each step: no accidental confirmation.

## 6. Suggestions (UX – not counted as bugs)
1. _<suggestion>_
2. _<suggestion>_

## 7. Automation
Kuber.AI Deep Think QnA automation: https://github.com/Donniedarko45/simplifyMoney – stack and run steps are in its README.
