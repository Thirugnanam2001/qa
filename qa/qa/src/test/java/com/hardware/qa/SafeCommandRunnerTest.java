package com.hardware.qa;

import com.hardware.qa.tools.SafeCommandRunner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SafeCommandRunnerTest {
    @Test
    void rejectsUnknownCommand() {
        assertThrows(SecurityException.class,
                () -> new SafeCommandRunner().run("rm -rf /"));
    }
}