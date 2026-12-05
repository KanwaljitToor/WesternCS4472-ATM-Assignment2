# CS4472 - Assignment 2: White Box Testing

## 1 Withdrawal

### 1.1 Process and Assumption

Slice-based testing was performed on the calculateWithdrawalFee method in the FeesCalculator class. The slicing criterion is FinalUse(fee), i.e. S(fee, 30), the statement `return fee;` on line 30. As allowed by the assignment, the call to a round function is ignored (the provided code has no rounding anyway).

The slice was computed backwards from line 30:

1. `return fee` (30) uses `fee`, whose only definition is line 28: `double fee = amount * feePercentage;`.
2. Line 28 uses `amount` (an input parameter, line 6) and `feePercentage`.
3. `feePercentage` is defined in five mutually exclusive places: lines 13, 15, 19, 21 and 23. All five can reach line 28, so all five are in the slice (data dependence).
4. Each of those definitions is control dependent on the predicates that guard it: line 10 (`if (student)`), line 12 (weekend check, which uses `dayOfWeek`), line 18 (`accountBalance < 1000.00`) and line 20 (`accountBalance < 10000.00`). These predicates, and the parameters they use (`student`, `dayOfWeek`, `accountBalance`), are therefore in the slice too (control dependence).

The result is that every executable statement of the method belongs to the slice. Comment lines and blank lines are not statements and are excluded. The declaration `double feePercentage;` (line 8) does not assign a value, so it isn't a definition. It is listed only because the variable must be declared.

Statement coverage of the slice requires every statement in it to execute at least once. The predicates and lines 6, 28 and 30 run on every call, so the deciding statements are the five `feePercentage` definitions. Only one of them runs per call, so exactly 5 test cases are needed: one per definition. For each test, the inputs were chosen to satisfy the predicates leading to that definition, using values well inside each range (away from the boundaries). The expected fee was calculated from the Assignment 2 specification, not from the code.

Assumptions:

- All inputs are valid (non-negative amount and balance, `dayOfWeek` a valid `java.util.Calendar` constant). The specification does not define behaviour for invalid inputs and the method does no validation.
- `dayOfWeek` uses the `java.util.Calendar` constants the code compares against: SATURDAY = 7 is used as a weekend day and WEDNESDAY = 4 as a weekday. For non-student tests the day is irrelevant (no non-student statement in the slice depends on it), and 4 is passed.
- The specification says "more than $10,000" gives no fee and "less than $10,000" gives 0.1%, so a balance of exactly $10,000 is unspecified. The test for that branch therefore uses $20,000, which is unambiguous.
- Statement coverage does not require exercising both operands of the compound weekend condition (line 12), so a Sunday test is not part of the slice-coverage set.

### 1.2 Analysis Artifact: Slice

Slice S(fee, 30) of `calculateWithdrawalFee` (line numbers from `src/main/java/bank/utils/FeesCalculator.java`):

| Line | Statement | Reason it is in the slice |
|---|---|---|
| 6 | `calculateWithdrawalFee(double amount, double accountBalance, boolean student, int dayOfWeek)` | Defines the inputs `amount`, `accountBalance`, `student`, `dayOfWeek` |
| 8 | `double feePercentage;` | Declaration of `feePercentage` (not a definition) |
| 10 | `if (student)` | Control dependence for lines 12–23 |
| 12 | `if ((dayOfWeek == Calendar.SATURDAY) \|\| (dayOfWeek == Calendar.SUNDAY))` | Control dependence for lines 13, 15 |
| 13 | `feePercentage = 0.0;` | Definition of `feePercentage` used at line 28 |
| 15 | `feePercentage = 0.001;` | Definition of `feePercentage` used at line 28 |
| 18 | `if (accountBalance < 1000.00)` | Control dependence for lines 19–23 |
| 19 | `feePercentage = 0.002;` | Definition of `feePercentage` used at line 28 |
| 20 | `else if (accountBalance < 10000.00)` | Control dependence for lines 21, 23 |
| 21 | `feePercentage = 0.001;` | Definition of `feePercentage` used at line 28 |
| 23 | `feePercentage = 0.0;` | Definition of `feePercentage` used at line 28 |
| 28 | `double fee = amount * feePercentage;` | Definition of `fee` used at line 30 |
| 30 | `return fee;` | Slicing criterion |

Slice = {6, 8, 10, 12, 13, 15, 18, 19, 20, 21, 23, 28, 30}

### 1.3 Test Cases

Implemented in `src/test/java/bank/utils/WithdrawalTest.java`. Each test calls `FeesCalculator.calculateWithdrawalFee`.

| Test ID | Slice statements covered | Student? | Day of week | Amount withdrawn | Account balance | Expected fee (spec) |
|---|---|---|---|---|---|---|
| W1 | 6, 8, 10, 12, **13**, 28, 30 | Yes | Saturday (7) | $200 | $500 | $0.00 (weekend, no fee) |
| W2 | 6, 8, 10, 12, **15**, 28, 30 | Yes | Wednesday (4) | $200 | $500 | $0.20 (0.1%) |
| W3 | 6, 8, 10, 18, **19**, 28, 30 | No | Wednesday (4) | $200 | $500 | $0.40 (0.2%) |
| W4 | 6, 8, 10, 18, 20, **21**, 28, 30 | No | Wednesday (4) | $200 | $5,000 | $0.20 (0.1%) |
| W5 | 6, 8, 10, 18, 20, **23**, 28, 30 | No | Wednesday (4) | $200 | $20,000 | $0.00 (no fee) |

Together, W1–W5 execute every statement in the slice.

### 1.4 Test Results

| Test ID | Expected fee | Actual fee | Result |
|---|---|---|---|
| W1 | $0.00 | $0.00 | Pass |
| W2 | $0.20 | $0.20 | Pass |
| W3 | $0.40 | $0.40 | Pass |
| W4 | $0.20 | $0.20 | Pass |
| W5 | $0.00 | $0.00 | Pass |

JaCoCo results for `calculateWithdrawalFee`: 100% instruction coverage (36/36), 100% line coverage (11/11), and 90% branch coverage (9/10). Every statement in the slice is executed, so statement coverage of the slice is achieved. The one missed branch is the `dayOfWeek == Calendar.SUNDAY` operand of the compound condition on line 12. Statement coverage does not require it, because W1 (Saturday) already reaches line 13.

### 1.5 Fault Localization

All five slice-coverage tests pass. Wherever the slice was exercised, the withdrawal fee logic matches the Assignment 2 specification, so these tests localize no fault in `calculateWithdrawalFee`.

| Failing Test | Suspected fault (file, method, line) | One-line justification |
|---|---|---|
| None | — | All statements in the slice S(fee, 30) produce the fee required by the specification. |



## 2. Deposit — DU-Path Testing

### 2.1 Process and Assumptions

### 2.2 Analysis Artifact: DU-Path Table

### 2.3 Test Cases

### 2.4 Test Results

### 2.5 Fault Localization



## 3. Transfer — Basis Path Testing

### 3.1 Process and Assumptions

### 3.2 Analysis Artifact: Control-Flow Graph and Basis Paths

### 3.3 Test Cases

### 3.4 Test Results

### 3.5 Fault Localization