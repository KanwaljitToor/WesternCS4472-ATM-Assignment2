package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Withdrawal bucket: statement coverage of the slice on FinalUse(fee),
 * i.e. the criterion &lt;30, fee&gt; (the statement "return fee").
 * Each row covers one feePercentage definition in the slice (S13, S15, S19, S21, S23).
 * dayOfWeek uses java.util.Calendar constants: 4 = WEDNESDAY, 7 = SATURDAY.
 * Expected fees come from the Assignment 2 specification, not from the code.
 */
public class WithdrawalTest {
    private final FeesCalculator calculator = new FeesCalculator();

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "W1 (S13: student weekend), 200, 500, true, 7, 0.00",
        "W2 (S15: student weekday), 200, 500, true, 4, 0.20",
        "W3 (S19: non-student balance < 1000), 200, 500, false, 4, 0.40",
        "W4 (S21: non-student 1000 <= balance < 10000), 200, 5000, false, 4, 0.20",
        "W5 (S23: non-student balance > 10000), 200, 20000, false, 4, 0.00"
    })
    void withdrawalFeeSliceTest(String id, double amount, double balance, boolean student,
            int dayOfWeek, double expectedFee) {
        assertEquals(expectedFee, calculator.calculateWithdrawalFee(amount, balance, student, dayOfWeek),
                0.0001, "Incorrect withdrawal fee for " + id);
    }
}
