/*
 * SPDX-FileCopyrightText: Copyright (c) 2012-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.jcabi.dynamo.mock;

import com.jcabi.dynamo.Attributes;
import com.jcabi.dynamo.Frame;
import com.jcabi.dynamo.Item;
import com.jcabi.dynamo.Region;
import com.jcabi.dynamo.Table;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.AttributeValueUpdate;

/**
 * Test case for {@link MkItem}.
 *
 * @since 0.10
 */
final class MkItemTest {

    @Test
    void returnsFrameReference() throws Exception {
        final String name = "främe";
        final String key = "kéy";
        final String attr = "ättr";
        final Region region = new MkRegion(
            new H2Data().with(name, new String[]{key}, attr)
        );
        final Table table = region.table(name);
        table.put(
            new Attributes()
                .with(key, "28173")
                .with(attr, "välue")
        );
        MatcherAssert.assertThat(
            "does not return frame from item",
            table.frame().iterator().next().frame(),
            Matchers.notNullValue()
        );
    }

    @Test
    void checksAbsentAttributeReturnsFalse() throws Exception {
        final String name = "häs";
        final String key = "kéy";
        final String attr = "ättr";
        final Region region = new MkRegion(
            new H2Data().with(name, new String[]{key}, attr)
        );
        final Table table = region.table(name);
        table.put(
            new Attributes()
                .with(key, "91823")
                .with(attr, "välue")
        );
        MatcherAssert.assertThat(
            "does not return false for absent attribute",
            table.frame().iterator().next().has("nonexistent"),
            Matchers.is(false)
        );
    }

    @Test
    void putsMultipleAttributes() throws Exception {
        final String name = "mülti";
        final String key = "kéy";
        final String first = "fírst";
        final String second = "sécond";
        final Region region = new MkRegion(
            new H2Data().with(
                name, new String[]{key}, first, second
            )
        );
        final Table table = region.table(name);
        table.put(
            new Attributes()
                .with(key, "71234")
                .with(first, "oldöne")
                .with(second, "oldötwo")
        );
        final Item item = table.frame().iterator().next();
        item.put(
            first,
            AttributeValueUpdate.builder().value(
                AttributeValue.builder().s("néw").build()
            ).build()
        );
        MatcherAssert.assertThat(
            "does not update attribute correctly",
            item.get(first).s(),
            Matchers.equalTo("néw")
        );
    }

    @Test
    void retainsTheFilteredOriginFrame() throws Exception {
        final String name = "origin";
        final String key = "identity";
        final String state = "status";
        final String team = "groupname";
        final Table table = new MkRegion(
            new H2Data().with(name, new String[]{key}, state, team)
        ).table(name);
        table.put(new Attributes().with(key, "a").with(state, "open").with(team, "red"));
        table.put(new Attributes().with(key, "b").with(state, "closed").with(team, "red"));
        table.put(new Attributes().with(key, "c").with(state, "open").with(team, "blue"));
        final Frame filtered = table.frame().where(state, "open").where(team, "red");
        final Frame actual = filtered.iterator().next().frame();
        Assertions.assertAll(
            () -> Assertions.assertSame(
                filtered, actual, "The originating frame must be retained"
            ),
            () -> Assertions.assertEquals(
                1, actual.size(), "Both original conditions must remain active"
            )
        );
    }

    @Test
    void keepsTheUnfilteredFrameOfAnInsertedItem() throws Exception {
        final String name = "inserted";
        final String key = "member";
        final Table table = new MkRegion(
            new H2Data().with(name, new String[]{key})
        ).table(name);
        final Item first = table.put(new Attributes().with(key, "initial"));
        table.put(new Attributes().with(key, "later"));
        Assertions.assertEquals(
            2, first.frame().size(), "An inserted item's frame must be unfiltered"
        );
    }
}
