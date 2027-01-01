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