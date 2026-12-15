package com.uxplima.multilobby.adapter.outbound;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

public final class ServerListPing {

    public record Answer(int players, int maximum) {}

    private static final int MAX_RESPONSE_BYTES = 64 * 1024;

    private static final int PROTOCOL_UNKNOWN = -1;
    private static final int STATE_STATUS = 1;
    private static final int PACKET_HANDSHAKE = 0x00;
    private static final int PACKET_STATUS_REQUEST = 0x00;

    public Optional<Answer> query(String host, int port, Duration timeout) {
        Objects.requireNonNull(host, "host");
        Objects.requireNonNull(timeout, "timeout");
        int millis = (int) Math.max(1L, Math.min(timeout.toMillis(), Integer.MAX_VALUE));

        try (Socket socket = new Socket()) {
            socket.setSoTimeout(millis);
            socket.setTcpNoDelay(true);
            socket.connect(new InetSocketAddress(host, port), millis);

            OutputStream raw = socket.getOutputStream();
            writePacket(raw, handshake(host, port));
            writePacket(raw, statusRequest());
            raw.flush();

            DataInputStream in = new DataInputStream(socket.getInputStream());
            readVarInt(in);
            int packetId = readVarInt(in);
            if (packetId != PACKET_STATUS_REQUEST) {
                return Optional.empty();
            }
            return parse(readString(in));
        } catch (IOException | RuntimeException noAnswer) {
            return Optional.empty();
        }
    }

    private static byte[] handshake(String host, int port) {
        java.io.ByteArrayOutputStream body = new java.io.ByteArrayOutputStream();
        writeVarInt(body, PACKET_HANDSHAKE);
        writeVarInt(body, PROTOCOL_UNKNOWN);
        writeString(body, host);
        body.write((port >> 8) & 0xFF);
        body.write(port & 0xFF);
        writeVarInt(body, STATE_STATUS);
        return body.toByteArray();
    }

    private static byte[] statusRequest() {
        java.io.ByteArrayOutputStream body = new java.io.ByteArrayOutputStream();
        writeVarInt(body, PACKET_STATUS_REQUEST);
        return body.toByteArray();
    }

    static Optional<Answer> parse(String json) {
        Objects.requireNonNull(json, "json");
        try {
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonObject()) {
                return Optional.empty();
            }
            JsonElement players = root.getAsJsonObject().get("players");
            if (players == null || !players.isJsonObject()) {
                return Optional.empty();
            }
            JsonObject counts = players.getAsJsonObject();
            JsonElement online = counts.get("online");
            JsonElement max = counts.get("max");
            if (online == null || max == null) {
                return Optional.empty();
            }
            return Optional.of(new Answer(Math.max(0, online.getAsInt()), Math.max(0, max.getAsInt())));
        } catch (JsonSyntaxException | IllegalStateException | NumberFormatException notAStatus) {
            return Optional.empty();
        }
    }

    private static void writePacket(OutputStream out, byte[] body) throws IOException {
        java.io.ByteArrayOutputStream framed = new java.io.ByteArrayOutputStream();
        writeVarInt(framed, body.length);
        framed.write(body);
        framed.writeTo(out);
    }

    private static void writeString(java.io.ByteArrayOutputStream out, String value) {
        byte[] utf8 = value.getBytes(StandardCharsets.UTF_8);
        writeVarInt(out, utf8.length);
        out.write(utf8, 0, utf8.length);
    }

    private static void writeVarInt(java.io.ByteArrayOutputStream out, int value) {
        int remaining = value;
        while ((remaining & ~0x7F) != 0) {
            out.write((remaining & 0x7F) | 0x80);
            remaining >>>= 7;
        }
        out.write(remaining);
    }

    private static String readString(DataInputStream in) throws IOException {
        int length = readVarInt(in);
        if (length < 0 || length > MAX_RESPONSE_BYTES) {
            throw new IOException("a status document of " + length + " bytes is not credible");
        }
        byte[] utf8 = new byte[length];
        in.readFully(utf8);
        return new String(utf8, StandardCharsets.UTF_8);
    }

    private static int readVarInt(DataInputStream in) throws IOException {
        int result = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            int read = in.readUnsignedByte();
            result |= (read & 0x7F) << shift;
            if ((read & 0x80) == 0) {
                return result;
            }
        }
        throw new IOException("a varint longer than five bytes is malformed");
    }
}
