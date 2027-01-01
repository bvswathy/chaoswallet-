## Experiment 1: lock removed

Setup: Ravi balance 1000, Priya 0, 20 parallel transfers of 100 each.

Result WITHOUT lock:
- OK: 16, FAIL 422: 4
- transactions rows: 16, sum = 1600
- Ravi = 0, Priya = 1000 (only 1000 actually moved)

Result WITH lock:
- OK: 10, FAIL 422: 10
- transactions rows: 10, sum = 1000
- Ravi = 0, Priya = 1000
## Reconciliation check
Query: SELECT count(*), sum(amount) FROM transactions;
- Without lock: 16 rows, sum 1600 (but Ravi only had 1000)
- With lock:    10 rows, sum 1000 (matches real money moved)

Cause: lost update. Two requests read the same stale balance,
both subtract 100, second write overwrites the first.
Fix: pessimistic write lock (SELECT ... FOR UPDATE),
wallets locked in id order to avoid deadlocks.