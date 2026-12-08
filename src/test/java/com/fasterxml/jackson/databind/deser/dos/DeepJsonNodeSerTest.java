package com.fasterxml.jackson.databind.deser.dos;

import com.fasterxml.jackson.databind.BaseMapTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class DeepJsonNodeSerTest extends BaseMapTest
{
    private final ObjectMapper MAPPER = newJsonMapper();

    public void testVeryDeepNodeSer() throws Exception
    {
        // 2.12's readTree() recurses per level itself, so the tree is built directly
        int depth = 50000;
        ObjectNode root = MAPPER.createObjectNode();
        ObjectNode curr = root;
        for (int i=0; i < depth; i++) {
            curr = curr.putObject("abc"+i);
        }

        String json = root.toString();
        assertNotNull(json);
    }
}
