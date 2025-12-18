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

    record TestData(String text, List<Integer> expectedPosition) {
    }

    private static final List<TestData> testData = List.of(
            new TestData("1;2;3;", List.of(2, 4, 6)),
            new TestData("123", List.of()),
            new TestData("1234567890".repeat(5) + ";" + "1234567890".repeat(6) + ";" + "1234567890".repeat(6),
                    List.of(10 * 5 + 1, 10 * 5 + 1 + 10 * 6 + 1)
            )
    );

    private record NamedFunction(String name,BiFunction<String,Byte, List<Integer>> function){}

    private static final List<NamedFunction> functions = List.of(
            new NamedFunction("loopBased",ReadCharPosition::loopBased),
            new NamedFunction("indexOf",ReadCharPosition::indexOfBased),
            new NamedFunction("vectorBased",ReadCharPosition::vectorBased)
    );

    record Pair<L,R>(L one, R two){}

    @TestFactory
    Stream<DynamicTest> tests(){
        return functions.stream().flatMap(fn->testData.stream().map(t->new Pair<>(fn, t)))
                .map(pair-> createTest(pair.one,pair.two));
    }

    private DynamicTest createTest(NamedFunction namedFunction, TestData testData) {
        return dynamicTest("Searching " + testData.text + " for " + TEST_CHAR + " using " + namedFunction.name, ()->{
            var found = namedFunction.function.apply(testData.text,  TEST_CHAR);
            Assertions.assertIterableEquals(testData.expectedPosition, found);
        });
    }
}
