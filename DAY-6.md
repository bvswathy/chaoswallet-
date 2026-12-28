\# Day 6 – Wallet Concurrency Testing



\## Objective

Test concurrent wallet transfers and verify that database locking prevents overspending.



\## Test Scenario

\- Source wallet: Ravi (ID: 1)

\- Destination wallet: Priya (ID: 3)

\- Initial Ravi balance: ₹800

\- Transfer amount: ₹100

\- Concurrent requests: 20



\## Test Execution

Used Windows PowerShell 5.1 background jobs (`Start-Job`) to execute 20 transfer requests.



\## Test Results



| Result | Count |

|---|---:|

| Successful transfers | 8 |

| Failed transfers (HTTP 422) | 12 |

| Total requests | 20 |



\## Final Wallet Balances



| Wallet | Balance |

|---|---:|

| Ravi (ID: 1) | ₹0.00 |

| Ravi (ID: 2) | ₹0.00 |

| Priya (ID: 3) | ₹1000.00 |



\## Verification

\- Only affordable transfers succeeded.

\- Insufficient-balance requests were rejected.

\- Total wallet balance remained ₹1000.

\- No overspending occurred in this test.



\## Pending Work

\- Intentionally remove the locking mechanism.

\- Reproduce a race condition.

\- Restore locking and verify the fix.



\*\*Status:\*\* Day 6 – Partially completed.



