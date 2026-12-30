package com.lushprojects.circuitjs1.client;

/** The JK control board's share of the E10 sequential board contracts. */
public final class E10JkControlContractTest {
    private E10JkControlContractTest() { }

    public static void main(String[] args) {
        System.out.println("PASS: E10 JK control contracts assertions=" +
            E10SequentialBoardsContractTest.run(2, 3, false));
    }
}
