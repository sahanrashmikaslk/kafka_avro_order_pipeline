package com.orders.consumer.util;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.apache.avro.io.BinaryDecoder;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.specific.SpecificDatumReader;

import com.orders.avro.Order;

public final class OrderAvroParser {

    private OrderAvroParser() {
    }

    public static Order fromBytes(byte[] payload) {
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(payload)) {
            SpecificDatumReader<Order> reader = new SpecificDatumReader<>(Order.getClassSchema());
            BinaryDecoder decoder = DecoderFactory.get().directBinaryDecoder(inputStream, null);
            return reader.read(null, decoder);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to deserialize Avro payload", e);
        }
    }
}
