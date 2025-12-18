package pl.borkowski.jb.code;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static org.junit.jupiter.api.DynamicTest.dynamicTest;

public class ReadCharPositionTest {

    private static final byte TEST_CHAR = ';';

    record TestData(String name, String text, List<Integer> expectedPosition) {
    }

    private static TestData nameAsText(String text, List<Integer> positions){
        return new TestData(text,text, positions);
    }

    public static final String TEN = "1234567890";
    private static final List<TestData> testData = List.of(
             nameAsText("1;2;3;", List.of(2, 4, 6)),
             nameAsText("123", List.of()),
             nameAsText(TEN.repeat(5) + ";" + TEN.repeat(6) + ";" + TEN.repeat(6),
                    List.of(10 * 5 + 1, 10 * 5 + 1 + 10 * 6 + 1)
            ),
            new TestData("large",TEN.repeat(5)+";"+ TEN.repeat(200)+";" + TEN,
                    List.of(10*5+1, 10*5+1+200*10+1))
    );

    private record NamedFunction(String name,BiFunction<String,Byte, List<Integer>> function){}

    private static final List<NamedFunction> functions = List.of(
            new NamedFunction("loopBased",ReadCharPosition::loopBased),
            new NamedFunction("indexOf",ReadCharPosition::indexOfBased),
            new NamedFunction("vectorBased",ReadCharPosition::vectorBased),
            new NamedFunction("vectorBasedTrailingZeros",ReadCharPosition::vectorBasedNumberOfTrailingZeros),
            new NamedFunction("vectorBasedOther",ReadCharPosition::vectorBasedOther)
    );

    record Pair<L,R>(L one, R two){}

    @TestFactory
    Stream<DynamicTest> tests(){
        return functions.stream().flatMap(fn->testData.stream().map(t->new Pair<>(fn, t)))
                .map(pair-> createTest(pair.one,pair.two));
    }

    private DynamicTest createTest(NamedFunction namedFunction, TestData testData) {
        return dynamicTest("Searching " + testData.name + " for " + TEST_CHAR + " using " + namedFunction.name, ()->{
            var found = namedFunction.function.apply(testData.text,  TEST_CHAR);
            Assertions.assertIterableEquals(testData.expectedPosition, found);
        });
    }
}
