package exchange.transport;

import io.aeron.Aeron;
import io.aeron.Publication;
import io.aeron.driver.MediaDriver;
import org.agrona.concurrent.UnsafeBuffer;

import java.nio.ByteBuffer;

/**
 * Phase 1 - the WRITE end of an Aeron stream.
 * Run the subscriber first, then this: ./gradlew runPublisher
 */
public class EchoPublisher {

    // A "channel" = transport + endpoint. UDP loopback so two separate JVMs can
    // talk.
    static final String CHANNEL = "aeron:udp?endpoint=localhost:40123";
    // Many logical streams can share a channel; the stream id disambiguates them.
    static final int STREAM_ID = 1001;

    public static void main(String[] args) {
        // try-with-resources: each of these is Closeable and shuts down cleanly at the
        // end. Closable / Autoclosable is a Java interface with one close() method.
        // with try, java autocalls .close() on each of them at the end.
        try (MediaDriver driver = MediaDriver.launchEmbedded();
                Aeron aeron = Aeron.connect(new Aeron.Context().aeronDirectoryName(driver.aeronDirectoryName()));
                Publication publication = aeron.addPublication(CHANNEL, STREAM_ID)) {

            // Reusable off-heap buffer.
            // unsafe = Fast.
            // no exceptions, it does no bounds checking, or when you write to bad offset.
            // It gives memory crash.
            UnsafeBuffer buffer = new UnsafeBuffer(ByteBuffer.allocateDirect(256));

            for (int i = 0; i < 20; i++) {
                int length = buffer.putStringAscii(0, "hello " + i); // writes a length-prefixed string

                // TODO: publish via publication.offer(buffer, 0, length).
                // >= 0 -> accepted (new stream position); < 0 -> status code
                // (Publication.BACK_PRESSURED, NOT_CONNECTED, ADMIN_ACTION, CLOSED,
                // MAX_POSITION_EXCEEDED). On BACK_PRESSURED/NOT_CONNECTED the message
                // was NOT sent: retry without advancing i, idling between attempts.
            }
        }
    }
}
