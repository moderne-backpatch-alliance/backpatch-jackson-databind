package com.fasterxml.jackson.databind.node;

import java.io.*;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.databind.BaseMapTest;
import com.fasterxml.jackson.databind.JsonNode;

// [databind#3328]: a JDK-serialized JsonNode whose length prefix claims far more
// content than the stream holds must fail reading, not allocate the claimed length
public class NodeJDKSerializationLengthTest extends BaseMapTest
{
    public void testClaimedLengthBeyondContentFailsWithoutAllocating() throws Exception
    {
        ObjectNode root = newJsonMapper().createObjectNode();
        root.put("a", 1);
        byte[] json = "{\"a\":1}".getBytes(StandardCharsets.UTF_8);

        byte[] ser = jdkSerialize(root);
        int at = indexOf(ser, json) - 4;
        assertTrue("length prefix not found", at >= 0);
        assertEquals(json.length, readInt(ser, at));
        // Integer.MAX_VALUE: an eager allocation fails at once, without filling the heap
        writeInt(ser, at, Integer.MAX_VALUE);

        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(ser))) {
            Object result = in.readObject();
            fail("Should not deserialize, got: " + result);
        } catch (IOException e) {
            // expected: content ends before the claimed length
        }
    }

    private static byte[] jdkSerialize(JsonNode node) throws IOException
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(node);
        }
        return bytes.toByteArray();
    }

    private static int indexOf(byte[] haystack, byte[] needle)
    {
        outer:
        for (int i = 0; i <= haystack.length - needle.length; ++i) {
            for (int j = 0; j < needle.length; ++j) {
                if (haystack[i + j] != needle[j]) {
                    continue outer;
                }
            }
            return i;
        }
        return -1;
    }

    private static int readInt(byte[] b, int at)
    {
        return ((b[at] & 0xFF) << 24) | ((b[at + 1] & 0xFF) << 16)
                | ((b[at + 2] & 0xFF) << 8) | (b[at + 3] & 0xFF);
    }

    private static void writeInt(byte[] b, int at, int v)
    {
        b[at] = (byte) (v >>> 24);
        b[at + 1] = (byte) (v >>> 16);
        b[at + 2] = (byte) (v >>> 8);
        b[at + 3] = (byte) v;
    }
}
