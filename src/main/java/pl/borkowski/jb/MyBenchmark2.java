package pl.borkowski.jb;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import org.openjdk.jmh.annotations.Threads;

@Threads(4)
@State(Scope.Thread)
public class MyBenchmark2 {
    int x;

    @Benchmark
    public void testMethod() {
        x++;
    }
    @Benchmark
    public void secondMethod() {
        // This is a demo/sample template for building your JMH benchmarks. Edit as needed.
        // Put your benchmark code here.
    }
}
