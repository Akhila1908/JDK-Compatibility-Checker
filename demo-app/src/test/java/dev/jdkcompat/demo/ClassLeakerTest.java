package dev.jdkcompat.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ClassLeakerTest {

    @Test
    void leakRetainsOneNewClassPerCall() {
        ClassLeaker leaker = new ClassLeaker();
        assertThat(leaker.leak(5)).isEqualTo(5);
        assertThat(leaker.leak(3)).isEqualTo(8);
        assertThat(leaker.retainedClasses()).isEqualTo(8);
    }

    @Test
    void zeroCountLeavesStateUnchanged() {
        ClassLeaker leaker = new ClassLeaker();
        assertThat(leaker.leak(0)).isZero();
    }
}
