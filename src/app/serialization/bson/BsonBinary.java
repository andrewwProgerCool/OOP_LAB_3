package app.serialization.bson;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/**
 * Reads and writes the subset of BSON needed by this project.
 */
public final class BsonBinary {
    private static final byte TYPE_DOUBLE = 0x01;
    private static final byte TYPE_STRING = 0x02;
    private static final byte TYPE_DOCUMENT = 0x03;
    private static final byte TYPE_ARRAY = 0x04;
    private static final byte TYPE_BOOLEAN = 0x08;
    private static final byte TYPE_INT32 = 0x10;
    private static final byte TYPE_INT64 = 0x12;

    private static final Map<Class<?>, ValueWriter> WRITERS = createWriters();
    private static final Map<Byte, ValueReader> READERS = createReaders();

    /**
     * Prevents manual instantiation.
     */
    private BsonBinary() {
    }

    /**
     * Writes one BSON document into a file.
     *
     * @param path target file path
     * @param document document to write
     * @throws IOException when the file cannot be written
     */
    public static void write(Path path, BsonDocument document) throws IOException {
        Objects.requireNonNull(path);
        Objects.requireNonNull(document);
        try (OutputStream outputStream = new BufferedOutputStream(Files.newOutputStream(path))) {
            outputStream.write(encodeDocument(document));
        }
    }

    /**
     * Reads one BSON document from a file.
     *
     * @param path source file path
     * @return decoded BSON document
     * @throws IOException when the file cannot be read or decoded
     */
    public static BsonDocument read(Path path) throws IOException {
        Objects.requireNonNull(path);
        try (InputStream inputStream = new BufferedInputStream(Files.newInputStream(path))) {
            return decodeDocument(inputStream);
        }
    }

    /**
     * Encodes one document into its binary BSON representation.
     *
     * @param document source document
     * @return BSON bytes
     * @throws IOException when the document cannot be encoded
     */
    private static byte[] encodeDocument(BsonDocument document) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        for (Map.Entry<String, Object> entry : document.entries()) {
            ValueWriter writer = resolveWriter(entry.getValue());
            body.write(writer.typeCode());
            writeCString(body, entry.getKey());
            writer.writePayload(body, entry.getValue());
        }
        body.write(0);

        byte[] bodyBytes = body.toByteArray();
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        writeInt32(result, bodyBytes.length + Integer.BYTES);
        result.write(bodyBytes);
        return result.toByteArray();
    }

    /**
     * Decodes one BSON document from the provided stream.
     *
     * @param inputStream source input stream
     * @return decoded document
     * @throws IOException when the BSON payload is invalid
     */
    private static BsonDocument decodeDocument(InputStream inputStream) throws IOException {
        int documentLength = readInt32(inputStream);
        if (documentLength < 5) {
            throw new IOException("Invalid BSON document length: " + documentLength);
        }

        byte[] payload = readFully(inputStream, documentLength - Integer.BYTES);
        ByteArrayInputStream body = new ByteArrayInputStream(payload);
        BsonDocument document = new BsonDocument();

        while (true) {
            int typeCode = body.read();
            if (typeCode < 0) {
                throw new EOFException("Unexpected end of BSON document.");
            }
            if (typeCode == 0) {
                break;
            }

            String fieldName = readCString(body);
            ValueReader reader = READERS.get((byte) typeCode);
            if (reader == null) {
                throw new IOException("Unsupported BSON type code: " + typeCode);
            }
            document.putRaw(fieldName, reader.readPayload(body));
        }

        if (body.available() != 0) {
            throw new IOException("Unexpected bytes after the BSON document terminator.");
        }

        return document;
    }

    /**
     * Encodes an array of documents using BSON array semantics.
     *
     * @param array source array
     * @return BSON bytes
     * @throws IOException when the array cannot be encoded
     */
    private static byte[] encodeArray(BsonArray array) throws IOException {
        BsonDocument proxy = new BsonDocument();
        for (int index = 0; index < array.size(); index++) {
            proxy.putDocument(String.valueOf(index), array.getDocument(index));
        }
        return encodeDocument(proxy);
    }

    /**
     * Decodes an array of documents from BSON array bytes.
     *
     * @param inputStream source input stream
     * @return decoded array
     * @throws IOException when the BSON payload is invalid
     */
    private static BsonArray decodeArray(InputStream inputStream) throws IOException {
        BsonDocument proxy = decodeDocument(inputStream);
        BsonArray array = new BsonArray();
        for (Map.Entry<String, Object> entry : proxy.entries()) {
            Object value = entry.getValue();
            if (!(value instanceof BsonDocument document)) {
                throw new IOException("This project supports only arrays of BSON documents.");
            }
            array.addDocument(document);
        }
        return array;
    }

    /**
     * Resolves the writer responsible for the provided Java value type.
     *
     * @param value source value
     * @return matching writer
     * @throws IOException when the type is not supported
     */
    private static ValueWriter resolveWriter(Object value) throws IOException {
        ValueWriter writer = WRITERS.get(value.getClass());
        if (writer == null) {
            throw new IOException("Unsupported BSON Java type: " + value.getClass().getName());
        }
        return writer;
    }

    /**
     * Writes a null-terminated C string.
     *
     * @param outputStream target output stream
     * @param value text value
     * @throws IOException when the string cannot be written
     */
    private static void writeCString(OutputStream outputStream, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        outputStream.write(bytes);
        outputStream.write(0);
    }

    /**
     * Reads a null-terminated C string.
     *
     * @param inputStream source input stream
     * @return decoded text
     * @throws IOException when the string cannot be read
     */
    private static String readCString(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        while (true) {
            int nextByte = inputStream.read();
            if (nextByte < 0) {
                throw new EOFException("Unexpected end of BSON C string.");
            }
            if (nextByte == 0) {
                break;
            }
            buffer.write(nextByte);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /**
     * Writes a BSON UTF-8 string including its BSON length prefix.
     *
     * @param outputStream target output stream
     * @param value string value
     * @throws IOException when the string cannot be written
     */
    private static void writeString(OutputStream outputStream, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        writeInt32(outputStream, bytes.length + 1);
        outputStream.write(bytes);
        outputStream.write(0);
    }

    /**
     * Reads a BSON UTF-8 string including its BSON length prefix.
     *
     * @param inputStream source input stream
     * @return decoded text
     * @throws IOException when the string cannot be read
     */
    private static String readString(InputStream inputStream) throws IOException {
        int byteCount = readInt32(inputStream);
        if (byteCount < 1) {
            throw new IOException("Invalid BSON string length: " + byteCount);
        }
        byte[] bytes = readFully(inputStream, byteCount);
        if (bytes[bytes.length - 1] != 0) {
            throw new IOException("BSON string is missing the trailing null byte.");
        }
        return new String(bytes, 0, bytes.length - 1, StandardCharsets.UTF_8);
    }

    /**
     * Writes a 32-bit integer in little-endian order.
     *
     * @param outputStream target output stream
     * @param value integer value
     * @throws IOException when the value cannot be written
     */
    private static void writeInt32(OutputStream outputStream, int value) throws IOException {
        outputStream.write(value & 0xFF);
        outputStream.write((value >>> 8) & 0xFF);
        outputStream.write((value >>> 16) & 0xFF);
        outputStream.write((value >>> 24) & 0xFF);
    }

    /**
     * Reads a 32-bit integer in little-endian order.
     *
     * @param inputStream source input stream
     * @return decoded integer
     * @throws IOException when the value cannot be read
     */
    private static int readInt32(InputStream inputStream) throws IOException {
        byte[] bytes = readFully(inputStream, Integer.BYTES);
        return (bytes[0] & 0xFF)
                | ((bytes[1] & 0xFF) << 8)
                | ((bytes[2] & 0xFF) << 16)
                | ((bytes[3] & 0xFF) << 24);
    }

    /**
     * Writes a 64-bit integer in little-endian order.
     *
     * @param outputStream target output stream
     * @param value long value
     * @throws IOException when the value cannot be written
     */
    private static void writeInt64(OutputStream outputStream, long value) throws IOException {
        for (int index = 0; index < Long.BYTES; index++) {
            outputStream.write((int) ((value >>> (index * 8)) & 0xFF));
        }
    }

    /**
     * Reads a 64-bit integer in little-endian order.
     *
     * @param inputStream source input stream
     * @return decoded long value
     * @throws IOException when the value cannot be read
     */
    private static long readInt64(InputStream inputStream) throws IOException {
        byte[] bytes = readFully(inputStream, Long.BYTES);
        long result = 0L;
        for (int index = 0; index < Long.BYTES; index++) {
            result |= (long) (bytes[index] & 0xFF) << (index * 8);
        }
        return result;
    }

    /**
     * Writes a double value in BSON form.
     *
     * @param outputStream target output stream
     * @param value double value
     * @throws IOException when the value cannot be written
     */
    private static void writeDouble(OutputStream outputStream, double value) throws IOException {
        writeInt64(outputStream, Double.doubleToLongBits(value));
    }

    /**
     * Reads a double value in BSON form.
     *
     * @param inputStream source input stream
     * @return decoded double value
     * @throws IOException when the value cannot be read
     */
    private static double readDouble(InputStream inputStream) throws IOException {
        return Double.longBitsToDouble(readInt64(inputStream));
    }

    /**
     * Reads an exact number of bytes or fails if the stream ends early.
     *
     * @param inputStream source input stream
     * @param byteCount required byte count
     * @return fully read byte array
     * @throws IOException when the required bytes cannot be read
     */
    private static byte[] readFully(InputStream inputStream, int byteCount) throws IOException {
        byte[] bytes = inputStream.readNBytes(byteCount);
        if (bytes.length != byteCount) {
            throw new EOFException("Unexpected end of file while reading BSON data.");
        }
        return bytes;
    }

    /**
     * Creates the Java-type-to-writer registry.
     *
     * @return writer registry
     */
    private static Map<Class<?>, ValueWriter> createWriters() {
        return Map.ofEntries(
                Map.entry(String.class, new SimpleWriter(TYPE_STRING, (outputStream, value) -> writeString(outputStream, (String) value))),
                Map.entry(Integer.class, new SimpleWriter(TYPE_INT32, (outputStream, value) -> writeInt32(outputStream, (Integer) value))),
                Map.entry(Long.class, new SimpleWriter(TYPE_INT64, (outputStream, value) -> writeInt64(outputStream, (Long) value))),
                Map.entry(Double.class, new SimpleWriter(TYPE_DOUBLE, (outputStream, value) -> writeDouble(outputStream, (Double) value))),
                Map.entry(Boolean.class, new SimpleWriter(TYPE_BOOLEAN, (outputStream, value) -> outputStream.write((Boolean) value ? 1 : 0))),
                Map.entry(BsonDocument.class, new SimpleWriter(TYPE_DOCUMENT, (outputStream, value) -> outputStream.write(encodeDocument((BsonDocument) value)))),
                Map.entry(BsonArray.class, new SimpleWriter(TYPE_ARRAY, (outputStream, value) -> outputStream.write(encodeArray((BsonArray) value))))
        );
    }

    /**
     * Creates the BSON-type-to-reader registry.
     *
     * @return reader registry
     */
    private static Map<Byte, ValueReader> createReaders() {
        return Map.ofEntries(
                Map.entry(TYPE_STRING, BsonBinary::readString),
                Map.entry(TYPE_INT32, BsonBinary::readInt32),
                Map.entry(TYPE_INT64, BsonBinary::readInt64),
                Map.entry(TYPE_DOUBLE, BsonBinary::readDouble),
                Map.entry(TYPE_BOOLEAN, inputStream -> {
                    int value = inputStream.read();
                    if (value < 0) {
                        throw new EOFException("Unexpected end of BSON boolean.");
                    }
                    return value != 0;
                }),
                Map.entry(TYPE_DOCUMENT, BsonBinary::decodeDocument),
                Map.entry(TYPE_ARRAY, BsonBinary::decodeArray)
        );
    }

    /**
     * Writes the payload bytes of one BSON value.
     */
    private interface PayloadWriter {

        /**
         * Writes one typed BSON payload.
         *
         * @param outputStream target output stream
         * @param value Java value
         * @throws IOException when the payload cannot be written
         */
        void write(OutputStream outputStream, Object value) throws IOException;
    }

    /**
     * Reads the payload bytes of one BSON value.
     */
    private interface ValueReader {

        /**
         * Reads one typed BSON payload.
         *
         * @param inputStream source input stream
         * @return decoded Java value
         * @throws IOException when the payload cannot be read
         */
        Object readPayload(InputStream inputStream) throws IOException;
    }

    /**
     * Exposes the BSON type code and writer of one supported Java type.
     */
    private interface ValueWriter {

        /**
         * Returns the BSON type code of this writer.
         *
         * @return BSON type code
         */
        byte typeCode();

        /**
         * Writes the BSON payload of the provided value.
         *
         * @param outputStream target output stream
         * @param value Java value
         * @throws IOException when the payload cannot be written
         */
        void writePayload(OutputStream outputStream, Object value) throws IOException;
    }

    /**
     * Stores a simple writer implementation.
     */
    private static final class SimpleWriter implements ValueWriter {
        private final byte typeCode;
        private final PayloadWriter payloadWriter;

        /**
         * Creates a writer for one concrete Java value type.
         *
         * @param typeCode BSON type code
         * @param payloadWriter payload writer
         */
        private SimpleWriter(byte typeCode, PayloadWriter payloadWriter) {
            this.typeCode = typeCode;
            this.payloadWriter = payloadWriter;
        }

        /**
         * Returns the BSON type code handled by this writer.
         *
         * @return BSON type code
         */
        @Override
        public byte typeCode() {
            return typeCode;
        }

        /**
         * Writes the payload of the provided Java value.
         *
         * @param outputStream target output stream
         * @param value Java value
         * @throws IOException when the payload cannot be written
         */
        @Override
        public void writePayload(OutputStream outputStream, Object value) throws IOException {
            payloadWriter.write(outputStream, value);
        }
    }
}
