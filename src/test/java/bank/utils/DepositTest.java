package bank.utils;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class DepositTest {
    FeesCalculator feesCalculator = new FeesCalculator();

    //Deposit section test cases:
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "1, true, 200, 2000, 2.00",
        "2, true, 200, 500, 1.00",
        "3, true, 50, 10000, 0.25",
        "4, true, 50, 2500, 0.00",
        "5, false, 1000, 10000, 10.00",
        "6, false, 1000, 2500, 5.00",
        "7, false, 250, 20000, 1.25",
        "8, false, 250, 5000, 0.00"
    })
    void depositInterestTest(String ID, boolean student, double amount, double balance, double expectedFee) {
        assertEquals(expectedFee, feesCalculator.calculateDepositInterest(amount, balance, student), 0.0001);
    }  
}


