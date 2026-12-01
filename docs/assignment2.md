# CS4472 - Assignment 2: White Box Testing

## 1 Withdrawal

### 1.1 Process and Assumption

### 1.2 Analysis Artifact: Slice

### 1.3 Test Cases

### 1.4 Test Results

### 1.5 Fault Localization



## 2. Deposit — DU-Path Testing

### 2.1 Process and Assumptions

DU-path testing was performed on the calculateDepositInterest method in the FeesCalculator class. In my process I first created the DU-path table in section 2.2, identifying the various DU-paths present in the method by tracing where interestPercentage was defined and used, excluding the declaration on line 35, since it only declares the variable and doesn't assign a value. The interestPercentage variable is defined 8 times, giving 8 DU-paths. The only USE node is on line 70, which is a C-use node since interestPercentage is used in a computation, not a condition. Every path is definition clear because they are all in mutually exclusive if/else blocks, so only one runs per call and nothing redefines interestPercentage before line 70. And the DU-path table also includes a column containing the conditions required to reach the DEF node of that row to go down that DU-path.

There is one test case per DU-path, totaling 8 test cases. Inputs for each test case were chosen based on the conditions required to go down each path from the DU-path table's conditions column, using values inside the range away from the boundaries. The expected fee was calculated using the chosen inputs and the Assignment 2 specification, not the code. Each test executes every statement on its DU-path, so the 8 tests achieve statement coverage for every DU-path.

Assumptions that were made when designing tests are that inputs are all valid. The specification does not define behaviour for invalid inputs and the method has no input validation.


### 2.2 Analysis Artifact: DU-Path Table

| DU-Path | Path(beginning, end) | Definition Clear | Conditions to reach DEF node |
|---|---|---|---|
| 1 | 42 → 70 | Yes | Student, amount > $100, balance > $1000 |
| 2 | 44 → 70 | Yes | Student, amount > $100, balance ≤ $1000 |
| 3 | 48 → 70 | Yes | Student, amount ≤ $100, balance > $5000 |
| 4 | 50 → 70 | Yes | Student, amount ≤ $100, balance ≤ $5000 | 
| 5 | 56 → 70 | Yes | Non-student, amount > $500, balance > $5000 |
| 6 | 58 → 70 | Yes | Non-student, amount > $500, balance ≤ $5000 |
| 7 | 62 → 70 | Yes | Non-student, amount ≤ $500, balance > $10000 |
| 8 | 64 → 70 | Yes | Non-student, amount ≤ $500, balance ≤ $10000 |
 

### 2.3 Test Cases

| Test ID | DU-Path | Student? | Amount deposited | Account balance | Expected fee |
|---|---|---|---|---|---|
| 1 | 1 (42 → 70) | Yes | $200 | $2000 | $2.00 |
| 2 | 2 (44 → 70) | Yes | $200 | $500 | $1.00 |
| 3 | 3 (48 → 70) | Yes | $50 | $10000 | $0.25 |
| 4 | 4 (50 → 70) | Yes | $50 | $2500 | $0.00 |
| 5 | 5 (56 → 70) | No | $1000 | $10000 | $10.00 |
| 6 | 6 (58 → 70) | No | $1000 | $2500 | $5.00 |
| 7 | 7 (62 → 70) | No | $250 | $20000 | $1.25 |
| 8 | 8 (64 → 70) | No | $250 | $5000 | $0.00 |


### 2.4 Test Results

| Test ID | Expected fee | Actual fee | Result |
|---|---|---|---|
| 1 | $2.00 | $2.00 | Pass |
| 2 | $1.00 | $1.00 | Pass |
| 3 | $0.25 | $0.25 | Pass |
| 4 | $0.00 | $0.10 | Fail |
| 5 | $10.00 | $10.00 | Pass |
| 6 | $5.00 | $5.00 | Pass |
| 7 | $1.25 | $1.25 | Pass |
| 8 | $0.00 | $0.00 | Pass |

JaCoCo coverage report results: 100% line, instruction, and branch coverage for calculateDepositInterest, meaning that all 8 DU-path tests achieve statement coverage. 


### 2.5 Fault Localization

| Failing Test | Suspected fault (file, method, line) | One-line justification |
|---|---|---|
| DepositTest 4 (DU-path 4: 50 → 70) | FeesCalculator.java, calculateDepositInterest, line 50 (interestPercentage = 0.002) |The specification states there is no fee for a student depositing ≤ $100 with a balance ≤ $5000, but line 50 sets the interestPercentage to 0.2% instead. | 



## 3. Transfer — Basis Path Testing

### 3.1 Process and Assumptions

### 3.2 Analysis Artifact: Control-Flow Graph and Basis Paths

### 3.3 Test Cases

### 3.4 Test Results

### 3.5 Fault Localization