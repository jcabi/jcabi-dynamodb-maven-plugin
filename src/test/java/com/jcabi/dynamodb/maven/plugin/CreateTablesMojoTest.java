/*
 * SPDX-FileCopyrightText: Copyright (c) 2012-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.jcabi.dynamodb.maven.plugin;

import java.lang.reflect.Field;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import org.apache.maven.plugin.MojoFailureException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test case for {@link CreateTablesMojo} (more detailed test is in maven
 * invoker).
 *
 * @since 0.1
 */
final class CreateTablesMojoTest {

    @Test
    void skipsExecutionWhenRequired() {
        final CreateTablesMojo mojo = new CreateTablesMojo();
        mojo.setSkip(true);
        Assertions.assertDoesNotThrow(
            mojo::execute,
            "skipped execution cannot fail"
        );
    }

    @Test
    void doesNothingWhenTablesAreOmitted() throws ReflectiveOperationException {
        final CreateTablesMojo mojo = CreateTablesMojoTest.configured();
        Assertions.assertDoesNotThrow(
            mojo::execute, "omitting the optional tables parameter must be a no-op"
        );
    }

    @Test
    void doesNotBuildClientForAnEmptyList() throws ReflectiveOperationException {
        final CreateTablesMojo mojo = CreateTablesMojoTest.configured();
        CreateTablesMojoTest.set(mojo, CreateTablesMojo.class, "tables", List.of());
        CreateTablesMojoTest.set(mojo, CreateTablesMojo.class, "key", null);
        Assertions.assertDoesNotThrow(
            mojo::execute, "an empty list must not build an AWS client"
        );
    }

    @Test
    void stillReportsMissingConfiguredFile(@TempDir final Path dir)
        throws ReflectiveOperationException {
        final CreateTablesMojo mojo = CreateTablesMojoTest.configured();
        CreateTablesMojoTest.set(
            mojo, CreateTablesMojo.class, "tables", List.of(dir.resolve("missing.json").toString())
        );
        final MojoFailureException failure = Assertions.assertThrows(
            MojoFailureException.class, mojo::execute,
            "a configured but missing file must still fail"
        );
        Assertions.assertInstanceOf(NoSuchFileException.class, failure.getCause());
    }

    private static CreateTablesMojo configured() throws ReflectiveOperationException {
        final CreateTablesMojo mojo = new CreateTablesMojo();
        CreateTablesMojoTest.set(mojo, AbstractDynamoMojo.class, "port", 10101);
        CreateTablesMojoTest.set(mojo, CreateTablesMojo.class, "endpoint", "http://127.0.0.1");
        CreateTablesMojoTest.set(mojo, CreateTablesMojo.class, "key", "AWS-Key");
        CreateTablesMojoTest.set(mojo, CreateTablesMojo.class, "secret", "AWS-Secret");
        return mojo;
    }

    private static void set(
        final CreateTablesMojo mojo, final Class<?> type, final String name, final Object value
    ) throws ReflectiveOperationException {
        final Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(mojo, value);
    }
}
